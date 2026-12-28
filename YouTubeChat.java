package com.starfix.giveaway.chat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads a public live chat the way the YouTube web page does, so no Google account or API key of
 * your own is needed. This is unofficial and may stop working if YouTube changes the page.
 */
public final class YouTubeChat extends ChatSource {
    private static final Pattern VIDEO =
        Pattern.compile("(?:v=|youtu\\.be/|/live/|^)([A-Za-z0-9_-]{11})(?:[?&#/]|$)");
    private static final String AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36";

    private final String videoId;
    private final long since = System.currentTimeMillis() * 1000;
    private final HttpClient http = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NORMAL).build();

    public YouTubeChat(String link, Listener listener) {
        super(listener);
        videoId = videoId(link);
    }

    static String videoId(String link) {
        Matcher m = VIDEO.matcher(link.trim());
        return m.find() ? m.group(1) : null;
    }

    private static String find(String page, String regex) throws IOException {
        Matcher m = Pattern.compile(regex).matcher(page);
        if (!m.find()) throw new IOException("no live chat found (is the stream live?)");
        return m.group(1);
    }

    private String send(HttpRequest.Builder b) throws IOException, InterruptedException {
        HttpRequest request = b.timeout(Duration.ofSeconds(20))
            .header("User-Agent", AGENT).header("Accept-Language", "en").header("Cookie", "SOCS=CAI").build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("YouTube answered " + response.statusCode());
        return response.body();
    }

    @Override
    protected void connect() throws Exception {
        if (videoId == null) {
            status("bad link");
            stopped = true;
            return;
        }
        String page = send(HttpRequest.newBuilder(
            URI.create("https://www.youtube.com/live_chat?is_popout=1&v=" + videoId)));
        String key = find(page, "\"INNERTUBE_API_KEY\":\"([^\"]+)\"");
        String version = find(page, "\"INNERTUBE_CONTEXT_CLIENT_VERSION\":\"([^\"]+)\"");
        String continuation = find(page, "\"continuation\":\"([^\"]+)\"");
        status("connected");

        while (!stopped) {
            JsonObject client = new JsonObject();
            client.addProperty("clientName", "WEB");
            client.addProperty("clientVersion", version);
            JsonObject context = new JsonObject();
            context.add("client", client);
            JsonObject body = new JsonObject();
            body.add("context", context);
            body.addProperty("continuation", continuation);

            String json = send(HttpRequest.newBuilder(URI.create(
                    "https://www.youtube.com/youtubei/v1/live_chat/get_live_chat?prettyPrint=false&key=" + key))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString())));
            Reply reply = parse(json, since, listener);
            if (reply == null) throw new IOException("chat ended");
            continuation = reply.continuation;
            Thread.sleep(Math.max(1000, Math.min(5000, reply.waitMs)));
        }
    }

    record Reply(String continuation, long waitMs) {}

    static Reply parse(String json, long since, Listener listener) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        if (!root.has("continuationContents")) return null;
        JsonObject chat = root.getAsJsonObject("continuationContents").getAsJsonObject("liveChatContinuation");

        if (chat.has("actions")) {
            for (JsonElement e : chat.getAsJsonArray("actions")) {
                JsonObject add = e.getAsJsonObject().getAsJsonObject("addChatItemAction");
                if (add == null) continue;
                JsonObject m = add.getAsJsonObject("item").getAsJsonObject("liveChatTextMessageRenderer");
                if (m == null || !m.has("authorExternalChannelId") || !m.has("authorName")) continue;
                if (m.has("timestampUsec") && m.get("timestampUsec").getAsLong() < since) continue;
                StringBuilder text = new StringBuilder();
                for (JsonElement run : m.getAsJsonObject("message").getAsJsonArray("runs")) {
                    if (run.getAsJsonObject().has("text")) text.append(run.getAsJsonObject().get("text").getAsString());
                }
                listener.message("youtube:" + m.get("authorExternalChannelId").getAsString(),
                    m.getAsJsonObject("authorName").get("simpleText").getAsString(), text.toString());
            }
        }

        JsonArray next = chat.getAsJsonArray("continuations");
        if (next == null || next.isEmpty()) return null;
        for (var entry : next.get(0).getAsJsonObject().entrySet()) {
            JsonObject data = entry.getValue().getAsJsonObject();
            if (data.has("continuation")) {
                return new Reply(data.get("continuation").getAsString(),
                    data.has("timeoutMs") ? data.get("timeoutMs").getAsLong() : 2000);
            }
        }
        return null;
    }
}
