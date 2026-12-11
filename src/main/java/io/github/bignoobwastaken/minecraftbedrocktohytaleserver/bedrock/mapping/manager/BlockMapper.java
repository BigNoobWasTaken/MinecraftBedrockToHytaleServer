package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.manager;

import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry.HytaleToBedrockRegistries;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.mapping.Mapper;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class BlockMapper extends Mapper<Integer> {
    private final Map<String, Integer> minecraftDefaultStates = new HashMap<>();

    public BlockMapper() {
        super("blocks.json");
    }

    @Override
    protected void preloadMappingValueIds(Set<String> stringIds) {
        int loaded = 0;
        for (String stringId: stringIds) {
            minecraftDefaultStates.put(stringId, extractDefaultStateId(stringId));
        }
    }

    @Override
    protected int getMappingValueId(String key) {
        return this.minecraftDefaultStates.getOrDefault(key, -1);
    }

    @Override
    protected Integer getMappingKeyId(String key) {
        return BlockType.getAssetMap().getIndex(key);
    }

    @Override
    protected void cleanup() {

    }

    private static int extractDefaultStateId(String minecraftStringId) {
        if (!minecraftStringId.contains("minecraft:")) minecraftStringId = "minecraft:" + minecraftStringId;
        BlockDefinition blockDefinition = HytaleToBedrockRegistries.INSTANCE.blockReg.getDefinition(minecraftStringId);
        if (blockDefinition == null)
            return -1;
        return blockDefinition.getRuntimeId();
    }
}
