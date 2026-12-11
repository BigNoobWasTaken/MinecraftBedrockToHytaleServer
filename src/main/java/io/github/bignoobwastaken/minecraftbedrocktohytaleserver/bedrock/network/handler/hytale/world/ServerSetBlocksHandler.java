package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.world;

import com.hypixel.hytale.protocol.packets.world.ServerSetBlocks;
import com.hypixel.hytale.protocol.packets.world.SetBlockCmd;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.MappingRegistry;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry.HytaleToBedrockRegistries;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.BlockChangeEntry;
import org.cloudburstmc.protocol.bedrock.packet.UpdateSubChunkBlocksPacket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServerSetBlocksHandler implements PacketHandler<ServerSetBlocks> {
    private static final int HYTALE_CHUNK_SIZE = 32;
    private static final int MC_SECTION_SIZE = 16;

    @Override
    public void handle(ServerSetBlocks packet, BedrockClientConnection connection) {
        Map<Vector3i, List<BlockChangeEntry>> sectionBlocks = new HashMap<>();

        for (SetBlockCmd blockCmd : packet.cmds) {
            int localX = blockCmd.index % HYTALE_CHUNK_SIZE;
            int localZ = (blockCmd.index / HYTALE_CHUNK_SIZE) % HYTALE_CHUNK_SIZE;
            int localY = blockCmd.index / (HYTALE_CHUNK_SIZE * HYTALE_CHUNK_SIZE);

            int worldX = packet.x * HYTALE_CHUNK_SIZE + localX;
            int worldY = packet.y * HYTALE_CHUNK_SIZE + localY;
            int worldZ = packet.z * HYTALE_CHUNK_SIZE + localZ;

            int sectionX = Math.floorDiv(worldX, MC_SECTION_SIZE);
            int sectionY = Math.floorDiv(worldY, MC_SECTION_SIZE);
            int sectionZ = Math.floorDiv(worldZ, MC_SECTION_SIZE);

            int blockLocalX = Math.floorMod(worldX, MC_SECTION_SIZE);
            int blockLocalY = Math.floorMod(worldY, MC_SECTION_SIZE);
            int blockLocalZ = Math.floorMod(worldZ, MC_SECTION_SIZE);
//            long sectionPos = UpdateSectionBlocksPacket.encodeSectionPosition(sectionX, sectionY, sectionZ);

            int blockId = MappingRegistry.INSTANCE.getBlockMapper().getMapping(blockCmd.blockId);

//            long encodedBlock = UpdateSectionBlocksPacket.encodeBlockChange(
//                    blockId, blockLocalX, blockLocalY, blockLocalZ
//            );

            Vector3i sectionPos = Vector3i.from(sectionX, sectionY, sectionZ);

            BlockChangeEntry blockChangeEntry = new BlockChangeEntry(
                    Vector3i.from(blockLocalX, blockLocalY, blockLocalZ),
                    HytaleToBedrockRegistries.INSTANCE.blockReg.getDefinition(blockId),
                    3,
                    0,
                    BlockChangeEntry.MessageType.CREATE
            );

            sectionBlocks.computeIfAbsent(sectionPos, k -> new ArrayList<>()).add(blockChangeEntry);
        }

        for (Map.Entry<Vector3i, List<BlockChangeEntry>> entry : sectionBlocks.entrySet()) {
            UpdateSubChunkBlocksPacket blocksPacket = new UpdateSubChunkBlocksPacket();
            blocksPacket.setPosition(entry.getKey());
            blocksPacket.getStandardBlocks().addAll(entry.getValue());
            connection.getSession().sendPacket(blocksPacket);
        }
    }
}
