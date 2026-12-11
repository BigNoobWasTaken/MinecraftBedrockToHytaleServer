package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.palette;

import io.netty.buffer.ByteBuf;

public class DirectPalette extends DataPalette {
    public static final DirectPalette INSTANCE = new DirectPalette();

    private DirectPalette() {
        super(0, true);
    }

    @Override
    protected int getPaletteIndex(int blockId) {
        return blockId;
    }

    @Override
    protected int getPaletteBlockId(int index) {
        return index;
    }

    @Override
    protected void innerSerialize(ByteBuf buffer) {
    }
}
