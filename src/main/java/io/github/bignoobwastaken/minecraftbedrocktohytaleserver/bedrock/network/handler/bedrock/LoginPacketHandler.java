package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.util.BedrockVersionsUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.CompressionStrategy;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.SimpleCompressionStrategy;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.ZlibCompression;
import org.cloudburstmc.protocol.bedrock.netty.codec.encryption.BedrockEncryptionDecoder;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.cloudburstmc.protocol.common.util.Zlib;

public class LoginPacketHandler extends LoggingPacketHandler {
    private final CompressionStrategy compressionStrategy;

    public LoginPacketHandler(BedrockClientConnection connection) {
        super(connection);
        ZlibCompression compression = new ZlibCompression(Zlib.RAW);
        compression.setLevel(1);
        this.compressionStrategy = new SimpleCompressionStrategy(compression);
    }

    private boolean isSupportedVersion(int protocolVersion) {
        BedrockCodec bedrockCodec = BedrockVersionsUtil.getSupportedCodec(protocolVersion);
        if (bedrockCodec == null) {
            return false;
        }
        this.getConnection().getSession().setCodec(bedrockCodec);
        return true;
    }

    @Override
    public PacketSignal handle(RequestNetworkSettingsPacket packet) {
        if (!this.isSupportedVersion(packet.getProtocolVersion())) {
            this.getConnection().getSession().disconnect("Protocol version Not supported.", false);
            return PacketSignal.HANDLED;
        }
        NetworkSettingsPacket responsePacket = new NetworkSettingsPacket();
        responsePacket.setCompressionAlgorithm(PacketCompressionAlgorithm.ZLIB);
        responsePacket.setCompressionThreshold(512);
        this.getConnection().getSession().sendPacketImmediately(responsePacket);
        this.getConnection().getSession().getPeer().setCompression(compressionStrategy);
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(LoginPacket packet) {
        boolean awaitingHandshake = this.getConnection().encryptConnectionWithCert(packet.getAuthPayload(), packet.getClientJwt());
        if (awaitingHandshake) {
            markEncryptedInput();
            return PacketSignal.HANDLED;
        }
        finishLogin();
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ClientToServerHandshakePacket packet) {
        finishLogin();
        return PacketSignal.HANDLED;
    }

    /**
     * Notes the first batch read through the decryptor.
     */
    private void markEncryptedInput() {
        this
                .getConnection()
                .getSession()
                .getPeer()
                .getChannel()
                .pipeline()
                .addAfter(BedrockEncryptionDecoder.NAME, "encrypted-input-marker", new ChannelInboundHandlerAdapter() {
                    @Override
                    public void channelRead(ChannelHandlerContext ctx, Object msg) {
                        ctx.pipeline().remove(this);
                        ctx.fireChannelRead(msg);
                    }
                });
    }

    private void finishLogin() {
        PlayStatusPacket playStatus = new PlayStatusPacket();
        playStatus.setStatus(PlayStatusPacket.Status.LOGIN_SUCCESS);
        this.getConnection().getSession().sendPacket(playStatus);

        UpStreamPacketHandler handler = new UpStreamPacketHandler(this.getConnection());
        this.getConnection().getSession().setPacketHandler(handler);
        handler.sendResourcePacksInfo();
    }
}
