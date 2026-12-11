package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.palette;

import io.netty.buffer.ByteBuf;
import lombok.Getter;

public abstract class DataPalette {
    @Getter
    private final int bitsPerEntry;
    private final int[] blocksData = new int[4096];
    private final boolean runtime;

    public DataPalette(int bitsPerEntry, boolean runtime) {
        this.bitsPerEntry = bitsPerEntry;
        this.runtime = runtime;
    }

    public static DataPalette createPalette(int bits, boolean runtime) {
        if (bits == 0) return DirectPalette.INSTANCE;
        if (bits == 7 || bits == 8) return new IndirectPalette(8, runtime);
        if (bits > 8 && bits <= 16) return new IndirectPalette(16, runtime);
        if (bits > 16) throw new RuntimeException("Undefined bits");
        return new IndirectPalette(bits, runtime);
    }

    protected abstract int getPaletteIndex(int blockId);
    protected abstract int getPaletteBlockId(int index);
    protected abstract void innerSerialize(ByteBuf buffer);

    public void set(int index, int blockId) {
        blocksData[index] = getPaletteIndex(blockId);
    }

    public int get(int index) {
        return getPaletteBlockId(blocksData[index]);
    }

    public void serialize(ByteBuf buffer) {
        buffer.writeByte((bitsPerEntry << 1) | (runtime ? 1 : 0));

        if (bitsPerEntry == 0) {
            innerSerialize(buffer);
            return;
        }

        int entriesPerInt = 32 / bitsPerEntry;
        int numInt = Math.ceilDiv(blocksData.length, entriesPerInt);

        int[] dataArray = new int[numInt];

        for (int i = 0; i < blocksData.length; i++) {
            int longIndex = i / entriesPerInt;
            int bitIndex = (i % entriesPerInt) * bitsPerEntry;

            dataArray[longIndex] |= blocksData[i] << bitIndex;
        }

        for (int value : dataArray) {
            buffer.writeIntLE(value);
        }

        innerSerialize(buffer);
    }
}
