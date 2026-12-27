package com.starfix.giveaway.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Who joined. One entry per chat account and one per Minecraft name. */
public final class Entries {
    public static final int MAX = 200;
    private static final Pattern JOIN =
        Pattern.compile("^\\s*!join(?:\\s+(\\.?[A-Za-z0-9_]{1,16}))?(?:\\s.*)?$", Pattern.CASE_INSENSITIVE);
    private static final Pattern NAME = Pattern.compile("\\.?[A-Za-z0-9_]{1,16}");

    public record Entry(String name, long at) {}

    private final Map<String, Entry> byName = new LinkedHashMap<>();
    private final Map<String, String> byViewer = new LinkedHashMap<>();

    /** viewer is a stable id such as "twitch:steve". Returns true when a new player got in. */
    public boolean chat(String viewer, String display, String message, long now) {
        Matcher m = JOIN.matcher(message);
        if (!m.matches()) return false;
        String name = m.group(1);
        if (name == null) {
            name = display.startsWith("@") ? display.substring(1) : display;
            if (!NAME.matcher(name).matches()) return false;
        }
        String key = name.toLowerCase(Locale.ROOT);
        if (byName.size() >= MAX || byViewer.containsKey(viewer) || byName.containsKey(key)) return false;
        byViewer.put(viewer, key);
        byName.put(key, new Entry(name, now));
        return true;
    }

    public int size() {
        return byName.size();
    }

    public List<Entry> list() {
        return new ArrayList<>(byName.values());
    }

    public List<String> names() {
        List<String> n = new ArrayList<>();
        for (Entry e : byName.values()) n.add(e.name());
        return n;
    }

    public void clear() {
        byName.clear();
        byViewer.clear();
    }
}
