package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.player;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.SetLocalPlayerAsInitializedPacket;

public class SetLocalPlayerAsInitializedHandler implements PacketHandler<SetLocalPlayerAsInitializedPacket> {
    @Override
    public void handle(SetLocalPlayerAsInitializedPacket packet, BedrockClientConnection connection) {
//        PlayStatusPacket playStatusPacket = new PlayStatusPacket();
//        playStatusPacket.setStatus(PlayStatusPacket.Status.PLAYER_SPAWN);
//        connection.getSession().sendPacket(playStatusPacket);
    }
}
