package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;

import java.util.HashMap;
import java.util.Map;

public class HandlerRegistry<T> {
    public final Map<Class<? extends T>, PacketHandler<? extends T>> packetHandlerMap = new HashMap<>();

    protected HandlerRegistry() {}

    @SuppressWarnings("unchecked")
    public final <P extends T> void handlePacket(P packet, BedrockClientConnection connection) {
        PacketHandler<P> handler = (PacketHandler<P>) packetHandlerMap.get(packet.getClass());
        if (handler == null)
            return;
        this.handle(handler, packet, connection);
    }

    protected final boolean hasHandler(Class<? extends T> clazz) {
        return packetHandlerMap.containsKey(clazz);
    }

    protected final <P extends T> void addHandler(Class<P> clazz, PacketHandler<P> handler) {
        packetHandlerMap.put(clazz, handler);
    }

    private <P extends T> void handle(PacketHandler<P> handler, P packet, BedrockClientConnection connection) {
        handler.handle(packet, connection);
    }
}
