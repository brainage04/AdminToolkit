package io.github.brainage04.brainageserverutils.util;

import net.minecraft.server.MinecraftServer;

public final class CurrentServer {
    private static volatile MinecraftServer server;

    private CurrentServer() {}

    public static MinecraftServer get() {
        return server;
    }

    public static void onServerStarting(final MinecraftServer startingServer) {
        server = startingServer;
    }

    public static void onServerStopped(final MinecraftServer stoppedServer) {
        if (server == stoppedServer) {
            server = null;
        }
    }
}
