package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;

public interface PacketHandler<P> {
    void handle(P packet, BedrockClientConnection connection);
}
