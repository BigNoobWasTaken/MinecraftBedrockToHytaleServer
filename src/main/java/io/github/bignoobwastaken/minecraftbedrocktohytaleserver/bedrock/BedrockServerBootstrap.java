package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock;

import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.io.netty.NettyUtil;
import com.hypixel.hytale.server.core.universe.Universe;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.ModdingConstant;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.nethernet.NetherNetChannelInitialiser;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.util.BedrockVersionsUtil;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.EventLoopGroup;
import org.cloudburstmc.netty.channel.nethernet.NetherNetChannelFactory;
import org.cloudburstmc.netty.channel.nethernet.config.NetherChannelOption;
import org.cloudburstmc.netty.channel.nethernet.signaling.ClientInfo;
import org.cloudburstmc.netty.channel.nethernet.signaling.NetherNetHTTPServerSignaling;
import org.cloudburstmc.netty.channel.nethernet.signaling.NetherNetServerSignaling;
import org.cloudburstmc.netty.channel.nethernet.signaling.PongData;
import org.cloudburstmc.netty.util.nethernet.OperatorIdentity;
import org.cloudburstmc.netty.util.nethernet.TokenTrust;
import org.jose4j.lang.JoseException;

import javax.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.security.GeneralSecurityException;

public class BedrockServerBootstrap implements AutoCloseable {
    private final EventLoopGroup bossGroup = NettyUtil.getEventLoopGroup(1, "MC-BossGroup");
    private final EventLoopGroup workerGroup = NettyUtil.getEventLoopGroup("MC-WorkerGroup");
    private Channel channel;

    private PongData queryStatus(String hostname, InetSocketAddress address, @Nullable ClientInfo clientInfo) {
        return new PongData.Builder()
                .setServerName(HytaleServer.get().getConfig().getServerName())
                .setLevelName(HytaleServer.get().getConfig().getMotd())
                .setProtocol(BedrockVersionsUtil.getLatestBedrockCodec().getProtocolVersion())
                .setVersion(BedrockVersionsUtil.getLatestBedrockCodec().getMinecraftVersion())
                .setPlayerCount(Universe.get().getPlayerCount())
                .setMaxPlayerCount(HytaleServer.get().getConfig().getMaxPlayers())
                .setSelfSignedAuth(false)
                .build();
    }

    public void init() {
        OperatorIdentity identity;
        try {
            identity = OperatorIdentity.fromPemOrCreate(
                    new File(ModdingConstant.PATH + "/pem", "test.pem"),
                    HytaleServer.get().getServerName()
            );
        } catch (JoseException | GeneralSecurityException | IOException e) {
            throw new RuntimeException(e);
        }
        if (identity == null) return;
        NetherNetHTTPServerSignaling.Builder signalingBuilder = new NetherNetHTTPServerSignaling.Builder()
                .setIdentity(identity)
                .setTokenTrust(TokenTrust.MINECRAFT_AUTH)
                .setMaxConnectionsPerAddress(HytaleServer.get().getConfig().getMaxPlayers())
                .setMaxPendingJoins(HytaleServer.get().getConfig().getMaxPlayers())
                .setMotdProvider(this::queryStatus);
        NetherNetServerSignaling signaling = signalingBuilder.build();
        ServerBootstrap bootstrap = new ServerBootstrap()
                .group(workerGroup)
                .channelFactory(NetherNetChannelFactory.server(signaling))
                .option(NetherChannelOption.NETHER_SERVER_ICE_ADDRESS, new InetSocketAddress(19133))
                .childHandler(new NetherNetChannelInitialiser());
        try {
            channel = bootstrap.bind(19132).sync().channel();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public void close() {
        if (channel == null) return;
        channel.close();
        workerGroup.shutdownGracefully();
    }
}
