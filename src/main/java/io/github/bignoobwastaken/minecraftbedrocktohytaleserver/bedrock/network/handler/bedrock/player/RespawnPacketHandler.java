package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.player;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.RespawnPacket;

public class RespawnPacketHandler implements PacketHandler<RespawnPacket> {
    @Override
    public void handle(RespawnPacket packet, BedrockClientConnection connection) {
        if (packet.getState() == RespawnPacket.State.CLIENT_READY) {
            packet.setState(RespawnPacket.State.SERVER_READY);
            connection.getSession().sendPacket(packet);
        }
    }
}
