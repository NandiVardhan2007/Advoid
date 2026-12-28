package dev.adavoid.web;

final class Policy {
    static boolean block(String host, String path) {
        if (host == null) return false;
        String h = "." + host.toLowerCase(java.util.Locale.ROOT);
        return h.endsWith(".doubleclick.net") || h.endsWith(".googlesyndication.com")
            || h.endsWith(".googleadservices.com")
            || (h.endsWith(".youtube.com") && path != null && path.startsWith("/pagead/"));
    }
}
