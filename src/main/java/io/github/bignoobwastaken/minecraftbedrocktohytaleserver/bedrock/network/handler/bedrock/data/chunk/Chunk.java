package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.chunk.ChunkCoordIntPair;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.chunk.ChunkImpl;

import java.util.ArrayList;
import java.util.Collections;

public class Chunk extends ChunkImpl<ChunkSection> {
    private static final int SECTION_COUNT = 24;
    private static final int MAX_HEIGHT = 319;
    private static final int MIN_HEIGHT = -64;
    private static final int START_EMPTY_SECTIONS = 4;

    public Chunk(ChunkCoordIntPair chunkCoords) {
        super(chunkCoords, new ArrayList<>(Collections.nCopies(SECTION_COUNT, null)));
    }
}
