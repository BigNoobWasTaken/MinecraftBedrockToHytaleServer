package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.nethernet;

import io.netty.channel.Channel;
import org.cloudburstmc.protocol.bedrock.BedrockPeer;
import org.cloudburstmc.protocol.bedrock.BedrockSessionFactory;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;

public class NetherNetPeer extends BedrockPeer {
    private static final int EQUIVALENT_RAK_VERSION = 11;

    public NetherNetPeer(Channel channel, BedrockSessionFactory sessionFactory) {
        super(channel, sessionFactory);
    }

    @Override
    public void sendPacket(int senderClientId, int targetClientId, BedrockPacket packet) {
        super.sendPacket(senderClientId, targetClientId, packet);
        System.out.println("Packet sent: " + packet.getPacketType().getName());
    }
}
