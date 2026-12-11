package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.HandlerRegistry;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.chunk.RequestChunkRadiusHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.chunk.SubChunkRequestHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.container.ContainerCloseHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.interact.InteractHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.inventory.InventoryTransactionHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.itemstack.ItemStackRequestHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.player.MobEquipmentHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.player.auth.PlayerAuthInputHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.player.RespawnPacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.player.SetLocalPlayerAsInitializedHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.textchat.CommandRequestHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.textchat.TextHandler;
import org.cloudburstmc.protocol.bedrock.packet.*;

public class BedrockServerPacketHandlerRegistry extends HandlerRegistry<BedrockPacket> {
    {
        this.addHandler(PlayerAuthInputPacket.class, new PlayerAuthInputHandler());
        this.addHandler(RequestChunkRadiusPacket.class, new RequestChunkRadiusHandler());
        this.addHandler(SetLocalPlayerAsInitializedPacket.class, new SetLocalPlayerAsInitializedHandler());
        this.addHandler(SubChunkRequestPacket.class, new SubChunkRequestHandler());
        this.addHandler(RespawnPacket.class, new RespawnPacketHandler());
        this.addHandler(InventoryTransactionPacket.class, new InventoryTransactionHandler());
        this.addHandler(MobEquipmentPacket.class, new MobEquipmentHandler());
        this.addHandler(ContainerClosePacket.class, new ContainerCloseHandler());
        this.addHandler(InteractPacket.class, new InteractHandler());
        this.addHandler(ItemStackRequestPacket.class, new ItemStackRequestHandler());
        this.addHandler(TextPacket.class, new TextHandler());
        this.addHandler(CommandRequestPacket.class, new CommandRequestHandler());
    }
    public static final BedrockServerPacketHandlerRegistry INSTANCE = new BedrockServerPacketHandlerRegistry();

    private BedrockServerPacketHandlerRegistry() {}
}
