package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.palette;

import io.netty.buffer.ByteBuf;
import org.cloudburstmc.protocol.common.util.VarInts;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class IndirectPalette extends DataPalette {
    private final List<Integer> internalToExternal = new LinkedList<>();
    private final Map<Integer, Integer> externalToInternal = new HashMap<>();

    public IndirectPalette(int bitsPerEntry, boolean runtime) {
        super(bitsPerEntry, runtime);
    }

    @Override
    protected int getPaletteIndex(int blockId) {
        Integer index = externalToInternal.get(blockId);
        if (index == null) {
            index = internalToExternal.size();
            internalToExternal.add(blockId);
            externalToInternal.put(blockId, index);
        }

        return index;
    }

    @Override
    protected int getPaletteBlockId(int index) {
        return internalToExternal.get(index);
    }

    @Override
    protected void innerSerialize(ByteBuf buffer) {
        VarInts.writeInt(buffer, internalToExternal.size());
        internalToExternal.forEach(external -> VarInts.writeInt(buffer, external));
    }
}
