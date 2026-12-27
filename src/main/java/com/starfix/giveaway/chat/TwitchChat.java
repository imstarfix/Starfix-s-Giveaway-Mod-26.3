package com.starfix.giveaway.chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Writer;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.SSLSocketFactory;

/** Anonymous Twitch IRC: no login or token, cannot post. */
public final class TwitchChat extends ChatSource {
    static final Pattern MESSAGE = Pattern.compile("^(?:@\\S+ )?:(\\w+)!\\S+ PRIVMSG #\\w+ :(.*)$");
    private final String channel;
    private volatile Socket socket;

    public TwitchChat(String channel, Listener listener) {
        super(listener);
        String c = channel.trim().toLowerCase(Locale.ROOT).replaceAll("/+$", "");
        c = c.substring(c.lastIndexOf('/') + 1);
        this.channel = c.replaceAll("[^a-z0-9_]", "");
    }

    @Override
    public void stop() {
        super.stop();
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
            // closing anyway
        }
    }

    @Override
    protected void connect() throws IOException {
        try (Socket s = SSLSocketFactory.getDefault().createSocket("irc.chat.twitch.tv", 6697)) {
            socket = s;
            s.setSoTimeout(360_000);
            Writer out = new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8);
            out.write("NICK justinfan" + (10000 + (int) (Math.random() * 80000)) + "\r\nJOIN #" + channel + "\r\n");
            out.flush();
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            String line;
            while (!stopped && (line = in.readLine()) != null) {
                if (line.startsWith("PING")) {
                    out.write("PONG" + line.substring(4) + "\r\n");
                    out.flush();
                } else if (line.contains(" 366 ")) {
                    status("connected to " + channel);
                } else {
                    Matcher m = MESSAGE.matcher(line);
                    if (m.matches()) listener.message("twitch:" + m.group(1), m.group(1), m.group(2));
                }
            }
        }
        if (!stopped) status("disconnected, retrying");
    }
}
