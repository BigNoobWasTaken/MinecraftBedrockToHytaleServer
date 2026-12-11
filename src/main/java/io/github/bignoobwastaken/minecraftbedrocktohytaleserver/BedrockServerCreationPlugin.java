package io.github.bignoobwastaken.minecraftbedrocktohytaleserver;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.BedrockServerBootstrap;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class BedrockServerCreationPlugin extends JavaPlugin {
    //public final HttpClient httpClient = HttpClient.newHttpClient();
    private static BedrockServerCreationPlugin INSTANCE;
    private final BedrockServerBootstrap bedrockBootstrap = new BedrockServerBootstrap();
    //private final HttpServerBootstrap httpBootstrap = new HttpServerBootstrap();
    public static BedrockServerCreationPlugin getInstance() {
        return INSTANCE;
    }

    public BedrockServerCreationPlugin(@NonNullDecl JavaPluginInit init) {
        super(init);
        INSTANCE = this;
    }

    @Override
    protected void setup() {

//        PacketAdapters.registerInbound((PacketWatcher) (packetHandler, packet) -> {
//            System.out.println("inbound packet track: " + packetHandler.getIdentifier() + ' ' + packet.getClass().getName());
//            if (!(packet instanceof SmartMoveItemStack movePacket)) return;
//
//            System.out.println("move packet: " + movePacket.fromSectionId);
//        });
//
//        PacketAdapters.registerOutbound((PacketWatcher) (packetHandler, packet) -> {
//            if (packet instanceof NetworkTick) return;
//            if (packet instanceof CachedPacket<?> cachedPacket)
//                System.out.println("outbound cached packet track: " + packetHandler.getIdentifier() + ' ' + cachedPacket.getPacketType().getName());
//            else
//                System.out.println("outbound raw    packet track: " + packetHandler.getIdentifier() + ' ' + packet.getClass().getName());
//        });
    }

    @Override
    protected void start() {
        bedrockBootstrap.init();
    }

    @Override
    protected void shutdown() {
        bedrockBootstrap.close();
    }
}
