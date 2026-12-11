package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.container;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.ContainerOpenPacket;

public class ContainerOpenHandler implements PacketHandler<ContainerOpenPacket> {
    @Override
    public void handle(ContainerOpenPacket packet, BedrockClientConnection connection) {
    }
}
