package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.chunk;

import io.netty.buffer.ByteBuf;

public interface ChunkSectionImpl {
    void serialize(ByteBuf buffer);
}
