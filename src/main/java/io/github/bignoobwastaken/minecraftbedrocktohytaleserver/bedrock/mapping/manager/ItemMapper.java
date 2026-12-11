package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.manager;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry.HytaleToBedrockRegistries;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.mapping.Mapper;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ItemMapper extends Mapper<String> {
    private final Map<String, Integer> minecraftDefaultStates = new HashMap<>();

    public ItemMapper() {
        super("items.json");
    }

    @Override
    protected void preloadMappingValueIds(Set<String> stringIds) {
        for (String stringId: stringIds) {
            minecraftDefaultStates.put(stringId, extractDefaultStateId(stringId));
        }
    }

    @Override
    protected int getMappingValueId(String key) {
        return minecraftDefaultStates.get(key);
    }

    @Override
    protected String getMappingKeyId(String key) {
        return key;
    }

    @Override
    protected void cleanup() {

    }

    private static int extractDefaultStateId(String minecraftStringId) {
        if (!minecraftStringId.contains("minecraft:")) minecraftStringId = "minecraft:" + minecraftStringId;
        ItemDefinition itemDefinition = HytaleToBedrockRegistries.INSTANCE.itemReg.getDefinition(minecraftStringId);
        if (itemDefinition == null)
            return -1;
        return itemDefinition.getRuntimeId();
    }
}
