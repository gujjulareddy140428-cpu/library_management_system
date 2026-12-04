package com.library.util;

public final class Text {

    private Text() {
    }

    public static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }

    public static int id(String raw, String message) {
        try {
            int id = Integer.parseInt(clean(raw));
            if (id <= 0) {
                throw new IllegalArgumentException(message);
            }
            return id;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(message);
        }
    }

    /** Make a string safe to drop into HTML. */
    public static String esc(String value) {
        if (value == null || value.length() == 0) {
            return "";
        }
        StringBuilder out = new StringBuilder(value.length() + 8);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '&':
                    out.append("&amp;");
                    break;
                case '<':
                    out.append("&lt;");
                    break;
                case '>':
                    out.append("&gt;");
                    break;
                case '"':
                    out.append("&quot;");
                    break;
                case '\'':
                    out.append("&#39;");
                    break;
                default:
                    out.append(c);
                    break;
            }
        }
        return out.toString();
    }
}
