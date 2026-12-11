package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry;

import org.cloudburstmc.nbt.NBTOutputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class BedrockBlockHash {
    private static final int FNV1_32_INIT = 0x811c9dc5;
    private static final int FNV1_PRIME_32 = 0x01000193;

    /**
     * Returns the block state hash for the given block name and states compound.
     *
     * @param name   full block identifier
     * @param states the states compound from the palette entry
     */
    public static int compute(String name, NbtMap states) {
        if ("minecraft:unknown".equals(name)) {
            return -2;
        }

        NbtMap tag = NbtMap.builder()
                .putString("name", name)
                .putCompound("states", states)
                .build();
        return fnv1a32(tag);
    }

    /**
     * Hashes the NBT tag and returns the FNV-1a 32-bit result.
     */
    private static int fnv1a32(NbtMap tag) {
        byte[] bytes;
        try (ByteArrayOutputStream stream = new ByteArrayOutputStream(); NBTOutputStream writer = NbtUtils.createWriterLE(stream)) {
            writer.writeTag(tag);
            bytes = stream.toByteArray();
        } catch (IOException e) {
            System.out.println("Failed to serialize NBT for block state hash" + e.getMessage());
            throw new RuntimeException(e);
        }
        return fnv1a32(bytes);
    }

    /**
     * FNV-1a 32-bit hash over raw bytes.
     */
    private static int fnv1a32(byte[] data) {
        int hash = FNV1_32_INIT;
        for (byte b : data) {
            hash ^= (b & 0xff);
            hash *= FNV1_PRIME_32;
        }
        return hash;
    }
}
