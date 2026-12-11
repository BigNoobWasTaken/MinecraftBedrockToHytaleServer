package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.player.auth.action;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.MappingRegistry;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry.HytaleToBedrockRegistries;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;

public class BlockBreakAction {
    public static void handleStartBreak(BedrockClientConnection connection, Vector3i pos) {
        connection.getBlockBreakManager().handleStartDigging(pos, 0);
    }

    public static void handlePredictDestroy(BedrockClientConnection connection, Vector3i pos) {
        PlayerRef playerRefWrapper = connection.getPlayerRef();
        Ref<EntityStore> entityRef = playerRefWrapper.getReference();
        assert entityRef != null;
        Store<EntityStore> store = entityRef.getStore();
        EntityStore entityStore = store.getExternalData();
        World world = entityStore.getWorld();

        world.execute(() -> {
            ChunkStore chunkStore = world.getChunkStore();
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();
            Ref<ChunkStore> sectionRef = chunkStore.getChunkSectionReferenceAtBlock(x, y, z);

            if (sectionRef != null && sectionRef.isValid()) {
                BlockSection blockSection = sectionRef.getStore().getComponent(sectionRef, BlockSection.getComponentType());
                if (blockSection == null) return;

                int hytaleBlockId = blockSection.get(x, y, z);
                int minecraftBlockId = MappingRegistry.INSTANCE.getBlockMapper().getMapping(hytaleBlockId);
                BlockDefinition blockDefinition = HytaleToBedrockRegistries.INSTANCE.blockReg.getDefinition(minecraftBlockId);

                UpdateBlockPacket updateBlockPacket = new UpdateBlockPacket();
                updateBlockPacket.setBlockPosition(pos);
                updateBlockPacket.setDefinition(blockDefinition); // Block runtime ID at that position
                updateBlockPacket.setDataLayer(0);
                updateBlockPacket.getFlags().add(UpdateBlockPacket.Flag.NETWORK);
                connection.getSession().sendPacket(updateBlockPacket);
            }
        });
    }
}
