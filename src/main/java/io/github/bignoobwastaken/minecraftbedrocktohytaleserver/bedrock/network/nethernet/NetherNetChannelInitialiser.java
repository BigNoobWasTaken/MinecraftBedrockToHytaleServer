package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.nethernet;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.LoginPacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.nethernet.codec.NetherNetFrameCodec;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.nethernet.codec.NetherNetPacketEncoder;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.netty.channel.Channel;
import org.cloudburstmc.protocol.bedrock.BedrockPeer;
import org.cloudburstmc.protocol.bedrock.BedrockServerSession;
import org.cloudburstmc.protocol.bedrock.PacketDirection;
import org.cloudburstmc.protocol.bedrock.netty.codec.batch.BedrockBatchEncoder;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.CompressionCodec;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.CompressionStrategy;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.NoopCompression;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.SimpleCompressionStrategy;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec_v3;
import org.cloudburstmc.protocol.bedrock.netty.initializer.BedrockServerInitializer;

public class NetherNetChannelInitialiser extends BedrockServerInitializer {
    private static final CompressionStrategy NOOP_STRATEGY = new SimpleCompressionStrategy(new NoopCompression());
    private static final String CONNECTION_GATE = "geyser-connection-gate";

    @Override
    protected void preInitChannel(Channel channel) {
        // Extensions refuse peers by address before a session exists, as on RakNet. A NetherNet channel only knows
        // where its peer is once active, so the gate goes first in the pipeline and waits for that
        //channel.pipeline().addLast(CONNECTION_GATE, new ConnectionGate());

        // Set by the overridden BedrockServerInitializer method; without it clientbound packets would be decoded too
        channel.attr(PacketDirection.ATTRIBUTE).set(PacketDirection.CLIENT_BOUND);

        // Nothing is compressed until the peer sets compression after RequestNetworkSettings
        channel.pipeline()
                .addLast(NetherNetFrameCodec.NAME, new NetherNetFrameCodec())
                .addLast(CompressionCodec.NAME, new CompressionCodec(NOOP_STRATEGY, false));
    }

    @Override
    protected void initPacketCodec(Channel channel) {
        // The parent picks this by RakNet protocol version, which a NetherNet channel does not have
        channel.pipeline().addLast(BedrockPacketCodec.NAME, new BedrockPacketCodec_v3());
    }

    @Override
    protected void postInitChannel(Channel channel) throws Exception {
        super.postInitChannel(channel);

        // TODO TEST batching: the BedrockBatchEncoder added by BedrockChannelInitializer batches every packet written between
        //  flushes into one message, like RakNet. The channel fragments large messages itself, so dropping this replace should
        //  be all that's needed. Until that is tested, keep sending one packet per message.
        channel.pipeline().replace(BedrockBatchEncoder.NAME, NetherNetPacketEncoder.NAME, new NetherNetPacketEncoder());

    }

    @Override
    protected BedrockPeer createPeer(Channel channel) {
        return new NetherNetPeer(channel, this::createSession);
    }

    @Override
    protected void initSession(BedrockServerSession session) {
        BedrockClientConnection connection = new BedrockClientConnection(session);

        session.setPacketHandler(new LoginPacketHandler(connection));
    }
}
