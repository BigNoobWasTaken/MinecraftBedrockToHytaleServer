package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.world;

import com.hypixel.hytale.protocol.packets.world.PaletteType;
import com.hypixel.hytale.protocol.packets.world.SetFluids;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.MappingRegistry;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry.HytaleToBedrockRegistries;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.ChunkSection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.palette.DataPalette;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.chunk.ChunkCoordIntPair;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.data.HyPalette;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;

import java.util.List;

public class SetFluidsHandler implements PacketHandler<SetFluids> {
    private static final BlockDefinition MINECRAFT_AIR_ID = HytaleToBedrockRegistries.INSTANCE.blockReg.getDefinition("minecraft:air");
    @Override
    public void handle(SetFluids packet, BedrockClientConnection connection) {
        byte[] chunkData = packet.data;

        BedrockClientConnection.ChunkBuffer chunkBuffer = connection.getChunkBuffer();

        if (chunkData == null) {
            for (int dy = 0; dy < 2; dy++) {
                for (int dz = 0; dz < 2; dz++) {
                    for (int dx = 0; dx < 2; dx++) {
                        int newX = packet.x * 2 + dx;
                        int newY = packet.y * 2 + dy;
                        int newZ = packet.z * 2 + dz;

                        ChunkCoordIntPair chunkCoords = new ChunkCoordIntPair(newX, newZ);

                        //chunkBuffer.setChunkSection(chunkCoords, newY, ChunkSection.getEmptyAir(newY));
                        chunkBuffer.sendChunk(chunkCoords);
                    }
                }
            }
            return;
        }

        ByteBuf buf1 = Unpooled.wrappedBuffer(chunkData);

        PaletteType chunkSectionPaletteType = PaletteType.fromValue(buf1.readByte());

        HyPalette hyPalette = HyPalette.create(chunkSectionPaletteType);
        assert hyPalette != null;
        hyPalette.deserialize(buf1);

        buf1.release();

        int bitsPerEntry = this.getBitsPerEntry(hyPalette.getPaletteSize());

        for (int dy = 0; dy < 2; dy++) {
            for (int dz = 0; dz < 2; dz++) {
                for (int dx = 0; dx < 2; dx++) {
                    int newX = packet.x * 2 + dx;
                    int newY = packet.y * 2 + dy;
                    int newZ = packet.z * 2 + dz;

                    ChunkCoordIntPair chunkCoords = new ChunkCoordIntPair(newX, newZ);
                    ChunkSection oldSection = chunkBuffer.getChunkSection(chunkCoords, newY); //new ChunkSection(new DataPalette[]{mcPalette}, newY);

                    if (chunkSectionPaletteType.equals(PaletteType.Empty)) {
                        //chunkBuffer.setChunkSection(chunkCoords, newY, ChunkSection.getEmptyAir(newY));
                        chunkBuffer.sendChunk(chunkCoords);
                        continue;
                    }

                    DataPalette mcPaletteOld = oldSection.storage().getFirst();
                    DataPalette mcPalette = DataPalette.createPalette(Math.max(mcPaletteOld.getBitsPerEntry(), bitsPerEntry) + 1, true);
                    DataPalette mcPaletteWaterlogged = DataPalette.createPalette(bitsPerEntry, true);

                    for (int localY = 0; localY < 16; localY++) {
                        for (int localZ = 0; localZ < 16; localZ++) {
                            for (int localX = 0; localX < 16; localX++) {

                                int globalX = dx * 16 + localX;
                                int globalY = dy * 16 + localY;
                                int globalZ = dz * 16 + localZ;

                                int sourceIndex = (globalY * 1024) + (globalZ * 32) + globalX;
                                int localIndex = (localX * 256) + (localZ * 16) + localY;

                                int hytaleBlockId = hyPalette.getBlock(sourceIndex);
                                int minecraftBlockId = MappingRegistry.INSTANCE.getFluidMapper().getMapping(hytaleBlockId);

                                mcPalette.set
                                        (localIndex, mcPaletteOld.get(localIndex) == MINECRAFT_AIR_ID.getRuntimeId() ? minecraftBlockId : mcPaletteOld.get(localIndex));
                                mcPaletteWaterlogged.set
                                        (localIndex, mcPaletteOld.get(localIndex) != MINECRAFT_AIR_ID.getRuntimeId() ? minecraftBlockId : MINECRAFT_AIR_ID.getRuntimeId());
                            }
                        }
                    }

                    ChunkSection section = new ChunkSection(List.of(mcPalette, mcPaletteWaterlogged), newY);
                    chunkBuffer.setChunkSection(chunkCoords, newY, section);
                    chunkBuffer.sendChunk(chunkCoords);
                }
            }
        }
    }


    public int getBitsPerEntry(int size) {
        int bitsPerEntry = 0x1f - Integer.numberOfLeadingZeros(size);;
        return Math.max(4, bitsPerEntry);
    }
}
