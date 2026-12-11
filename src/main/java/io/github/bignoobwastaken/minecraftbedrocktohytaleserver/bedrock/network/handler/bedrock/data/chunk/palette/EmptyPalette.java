package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.palette;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.common.util.VarInts;

public class EmptyPalette extends DataPalette {
    private final int blockId;

    public EmptyPalette(int blockId, boolean runtime) {
        super(0, runtime);
        this.blockId = blockId;
    }

    @Override
    protected int getPaletteIndex(int blockId) {
        return 0;
    }

    @Override
    protected int getPaletteBlockId(int index) {
        return blockId;
    }

    @Override
    protected void innerSerialize(ByteBuf buffer) {
        VarInts.writeInt(buffer, this.blockId);
    }
}
