package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.palette.DataPalette;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.palette.EmptyPalette;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry.HytaleToBedrockRegistries;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.chunk.ChunkSectionImpl;
import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;

import java.util.Collections;
import java.util.List;

public record ChunkSection(List<DataPalette> storage, int subChunkIndex) implements ChunkSectionImpl {
    private static final BlockDefinition MINECRAFT_AIR_ID = HytaleToBedrockRegistries.INSTANCE.blockReg.getDefinition("minecraft:air");
    public static final EmptyPalette EMPTY_AIR_PALETTE = new EmptyPalette(MINECRAFT_AIR_ID.getRuntimeId(), true);

    public static ChunkSection getEmptyAir(int subChunkIndex) {
        return new ChunkSection(Collections.singletonList(EMPTY_AIR_PALETTE), subChunkIndex);
    }

    private static final int CHUNK_SECTION_VERSION = 9;

    @Override
    public void serialize(ByteBuf buffer) {
        buffer.writeByte(CHUNK_SECTION_VERSION);
        buffer.writeByte(this.storage.size());
        // Required for chunk version 9+
        buffer.writeByte(this.subChunkIndex);
        for (DataPalette blockStorage : this.storage) {
            blockStorage.serialize(buffer);
        }
    }
}
