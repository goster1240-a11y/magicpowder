package com.magicpowder;

/**
 * Remembers that the current right-button press has already done something.
 * While it is set, the client ignores the automatic repeats Minecraft generates
 * for a held button. Only client-side game logic sets it. This class has no
 * client imports, so it is safe to load on a dedicated server.
 */
public final class InputLatch {
    private static boolean latched;

    public static void latch() {
        latched = true;
    }

    public static void release() {
        latched = false;
    }

    public static boolean isLatched() {
        return latched;
    }

    private InputLatch() {
    }
}
