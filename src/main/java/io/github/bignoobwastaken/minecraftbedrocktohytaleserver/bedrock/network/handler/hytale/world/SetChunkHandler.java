package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.world;

import com.hypixel.hytale.protocol.packets.world.PaletteType;
import com.hypixel.hytale.protocol.packets.world.SetChunk;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.MappingRegistry;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.ChunkSection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.palette.DataPalette;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.data.HyPalette;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.chunk.ChunkCoordIntPair;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

import java.util.Collections;

public class SetChunkHandler implements PacketHandler<SetChunk> {
    @Override
    public void handle(SetChunk packet, BedrockClientConnection connection) {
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

                        chunkBuffer.setChunkSection(chunkCoords, newY, ChunkSection.getEmptyAir(newY));
                        //chunkBuffer.sendChunk(chunkCoords);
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

                    if (chunkSectionPaletteType.equals(PaletteType.Empty)) {
                        chunkBuffer.setChunkSection(chunkCoords, newY, ChunkSection.getEmptyAir(newY));
                        //chunkBuffer.sendChunk(chunkCoords);
                        continue;
                    }

                    DataPalette mcPalette = DataPalette.createPalette(bitsPerEntry, true);

                    for (int localY = 0; localY < 16; localY++) {
                        for (int localZ = 0; localZ < 16; localZ++) {
                            for (int localX = 0; localX < 16; localX++) {

                                int globalX = dx * 16 + localX;
                                int globalY = dy * 16 + localY;
                                int globalZ = dz * 16 + localZ;

                                int sourceIndex = (globalY * 1024) + (globalZ * 32) + globalX;
                                int localIndex = (localX * 256) + (localZ * 16) + localY;

                                int hytaleBlockId = hyPalette.getBlock(sourceIndex);
                                int minecraftBlockId = MappingRegistry.INSTANCE.getBlockMapper().getMapping(hytaleBlockId);

                                mcPalette.set(localIndex, minecraftBlockId);
                            }
                        }
                    }

                    ChunkSection section = new ChunkSection(Collections.singletonList(mcPalette), newY);
                    chunkBuffer.setChunkSection(chunkCoords, newY, section);
                    //chunkBuffer.sendChunk(chunkCoords);
                }
            }
        }
    }


    //public static void testGPU(KernelContext ctx) {}

    public int getBitsPerEntry(int size) {
        int bitsPerEntry = 0x1f - Integer.numberOfLeadingZeros(size);;
        return Math.max(4, bitsPerEntry);
    }
}
