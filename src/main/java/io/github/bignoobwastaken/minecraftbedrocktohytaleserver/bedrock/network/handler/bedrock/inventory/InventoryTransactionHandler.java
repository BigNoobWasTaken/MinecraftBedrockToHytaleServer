package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.inventory;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.BlockPosition;
import com.hypixel.hytale.protocol.InteractionChainData;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.packets.inventory.DropItemStack;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.InteractionManager;
import com.hypixel.hytale.server.core.modules.entity.tracker.NetworkId;
import com.hypixel.hytale.server.core.modules.interaction.InteractionModule;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.RootInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkGrid;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.UUIDUtil;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.manager.inventory.InventoryManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.manager.hytale.interaction.ForcedLocalClientChain;
import org.cloudburstmc.protocol.bedrock.data.inventory.HandSlot;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryActionData;
import org.cloudburstmc.protocol.bedrock.packet.InventoryTransactionPacket;

public class InventoryTransactionHandler implements PacketHandler<InventoryTransactionPacket> {
    @Override
    public void handle(InventoryTransactionPacket packet, BedrockClientConnection connection) {
        switch (packet.getTransactionType()) {
            case ITEM_USE -> handleUse(packet, connection);
            case NORMAL -> handleNormal(packet, connection);
            default -> {}
        }
    }

    private static void handleNormal(InventoryTransactionPacket packet, BedrockClientConnection connection) {
        for (InventoryActionData a: packet.getActions()) {
            if (a.getSource().getContainerId() == 0) {
                DropItemStack dropItemStack = new DropItemStack(-1, a.getSlot(), a.getFromItem().getCount() - a.getToItem().getCount());
                connection.getHytaleChannel().sendPacket(dropItemStack);
            }
        }
        //DropItemStack dropItemStack = new DropItemStack();
        //connection.getHytaleChannel().sendPacket(dropItemStack);
    }

    private static void handleUse(InventoryTransactionPacket packet, BedrockClientConnection connection) {
        if (packet.getHand() == HandSlot.OFFHAND) return;

        PlayerRef playerRefWrapper = connection.getPlayerRef();
        Ref<EntityStore> entityRef = playerRefWrapper.getReference();
        assert entityRef != null;
        Store<EntityStore> store = entityRef.getStore();
        EntityStore entityStore = store.getExternalData();
        World world = entityStore.getWorld();

        world.execute(() -> {
            if (packet.getActionType() == 1) {
                InventoryManager.INSTANCE.resyncInventory(connection, store, entityRef);
                return;
            }
            BlockPosition blockPosition = new BlockPosition(packet.getBlockPosition().getX(), packet.getBlockPosition().getY(), packet.getBlockPosition().getZ());
            ChunkStore chunkStore = world.getChunkStore();
            Ref<ChunkStore> sectionRef = chunkStore.getChunkSectionReferenceAtBlock(blockPosition.x, blockPosition.y, blockPosition.z);
            assert sectionRef != null;
            BlockSection blockSection = sectionRef.getStore().getComponent(sectionRef, BlockSection.getComponentType());
            assert blockSection != null;
            int blockId = blockSection.get(blockPosition.x, blockPosition.y, blockPosition.z);

            BlockType blockType = BlockType.getAssetMap().getAsset(blockId);
            String interactionId = getInteractionFromBlockType(blockType);

            if (interactionId != null) {
                RootInteraction interaction = RootInteraction.getAssetMap().getAsset(interactionId);

                InteractionManager interactionManager = store.getComponent(entityRef, InteractionModule.get().getInteractionManagerComponent());
                assert interactionManager != null;
                InteractionContext context = InteractionContext.forInteraction(interactionManager, entityRef, InteractionType.Use, store);
                context.getMetaStore().putMetaObject(Interaction.TARGET_BLOCK, blockPosition);
                context.getMetaStore().putMetaObject(Interaction.TARGET_BLOCK_RAW, blockPosition);

                ForcedLocalClientChain chain = initChain(interaction, context, blockPosition);
                interactionManager.queueExecuteChain(chain);
            } else {
                boolean harvest = connection.getUseManager().harvestBlock(packet.getBlockPosition(), world, store, entityRef);
                if (harvest) return;
                connection.getUseManager().placeBlock(packet.getBlockPosition(), packet.getBlockFace(), world, store, entityRef);
            }
        });
    }

    private static String getInteractionFromBlockType(BlockType blockType) {
        InteractionType[] types = new InteractionType[]{InteractionType.Use, InteractionType.Pickup, InteractionType.Pick};

        for (InteractionType type : types) {
            String interactionId = blockType.getInteractions().get(type);
            if (interactionId != null) return interactionId;
        }

        return null;
    }

    private static ForcedLocalClientChain initChain(RootInteraction root, InteractionContext context, BlockPosition blockPosition) {
        InteractionChainData data = new InteractionChainData(
                -1,
                UUIDUtil.EMPTY_UUID,
                null,
                null,
                -1,
                blockPosition,
                Integer.MIN_VALUE,
                null
        );
        return new ForcedLocalClientChain(InteractionType.Use, context, data, root, null, false);
    }
}
