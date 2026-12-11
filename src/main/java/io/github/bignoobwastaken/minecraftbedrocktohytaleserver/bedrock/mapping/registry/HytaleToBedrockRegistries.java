package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry;

import com.google.common.reflect.TypeToken;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.util.JsonUtils;
import org.cloudburstmc.nbt.*;
import org.cloudburstmc.protocol.bedrock.data.BlockPropertyData;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleBlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemVersion;
import org.cloudburstmc.protocol.common.SimpleDefinitionRegistry;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class HytaleToBedrockRegistries {
    public final SimpleDefinitionRegistry<BlockDefinition> blockReg;
    public final SimpleDefinitionRegistry<ItemDefinition> itemReg;

    public static final HytaleToBedrockRegistries INSTANCE = new HytaleToBedrockRegistries();

    public final List<BlockPropertyData> blockPropertyDataList = new ArrayList<>();
    public final List<ItemDefinition> itemDefinitionList = new ArrayList<>();

    public final NbtMap entityNbtMap = new NbtLoader(false).load("/CloudburstMCData/entity_identifiers.dat");

    private static final String MINECRAFT_BLOCKS_FILE = "/CloudburstMCData/block_palette.nbt";
    private static final String MINECRAFT_ITEMS_FILE = "/CloudburstMCData/runtime_item_states.json";
    private static final String MINECRAFT_ITEM_COMPONENTS_FILE = "/CloudburstMCData/item_components.nbt";

    private HytaleToBedrockRegistries() {
        this.blockReg = this.buildBlockData();
        this.itemReg = this.buildItemData();
    }

    private SimpleDefinitionRegistry<BlockDefinition> buildBlockData() {
        SimpleDefinitionRegistry.Builder<BlockDefinition> blockRegBuilder = SimpleDefinitionRegistry.builder();
        NbtMap root = new NbtLoader(true).load(MINECRAFT_BLOCKS_FILE);

        List<NbtMap> vanillaPalette = root.getList("blocks", NbtType.COMPOUND);
        if (vanillaPalette.isEmpty()) {
            throw new IllegalStateException("Vanilla block palette is empty");
        }
        for (NbtMap entry : vanillaPalette) {
            //NbtMap entry = vanillaPalette.get(runtimeId);
            NbtMap key = stateKey(entry);

            int blockRuntimeId = BedrockBlockHash.compute(key.getString("name"), key.getCompound("states"));

            BlockDefinition blockDefinition = new SimpleBlockDefinition(key.getString("name"), blockRuntimeId, key.getCompound("states"));
            blockRegBuilder.add(blockDefinition);
        }

        return blockRegBuilder.build();
    }

    private SimpleDefinitionRegistry<ItemDefinition> buildItemData() {
        SimpleDefinitionRegistry.Builder<ItemDefinition> itemRegBuilder = SimpleDefinitionRegistry.builder();

        List<PaletteItem> paletteItemList;
        Type paletteItemType = new TypeToken<List<PaletteItem>>(){}.getType();
        try (InputStream inputStream = getClass().getResourceAsStream(MINECRAFT_ITEMS_FILE)){
            paletteItemList = JsonUtils.fromJson(inputStream, paletteItemType);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        NbtMap vanillaComponents = new NbtLoader(true).load(MINECRAFT_ITEM_COMPONENTS_FILE);

        int nextFreeBedrockId = 0;
        for (PaletteItem entry: paletteItemList) {
            int id = entry.getId();
            if (id >= nextFreeBedrockId)
                nextFreeBedrockId = id + 1;

            NbtMap components = vanillaComponents.getCompound(entry.getName());
            if (components == null && entry.isComponentBased()) {
                // FIXME needs a proper item components file update
                if (!entry.getName().contains("lava_chicken")) {
                    throw new RuntimeException("Could not find vanilla components for vanilla component based item! " + entry.getName());
                } else {
                    components = NbtMap.EMPTY;
                }
            }

            ItemDefinition itemDefinition = new SimpleItemDefinition(entry.getName(), id, ItemVersion.from(entry.getVersion()), entry.isComponentBased(), components);
            itemRegBuilder.add(itemDefinition);
            itemDefinitionList.add(itemDefinition);
        }
        return itemRegBuilder.build();
    }

    private static NbtMap stateKey(NbtMap tag) {
        return NbtMap.builder()
                .putString("name", tag.getString("name"))
                .putCompound("states", tag.getCompound("states", NbtMap.EMPTY))
                .build();
    }
}
