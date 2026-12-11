package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.item;

import com.hypixel.hytale.protocol.ItemWithAllMetadata;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.MappingRegistry;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry.HytaleToBedrockRegistries;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.util.ItemUtil;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.util.LanguageUtil;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;

import java.util.ArrayList;
import java.util.List;

public class ItemStackUtil {
    public static ItemData fromHytale(ItemWithAllMetadata item) {
        int itemId = MappingRegistry.INSTANCE.getItemMapper().getMapping(item.itemId);
        Item itemConfig = ItemUtil.getItemConfig(item.itemId);
        if (itemConfig == null) return ItemData.AIR;

        String name = LanguageUtil.getMessage(itemConfig.getTranslationProperties().getName());
        String desc = LanguageUtil.getMessage(itemConfig.getTranslationProperties().getDescription());

        ItemDefinition itemDefinition = HytaleToBedrockRegistries.INSTANCE.itemReg.getDefinition(itemId);
        BlockDefinition blockDefinition = HytaleToBedrockRegistries.INSTANCE.blockReg.getDefinition(itemDefinition.getIdentifier());

        List<String> lore = new ArrayList<>();
        lore.add("§8ID: " + item.itemId);

        if (desc != null) {
            lore.add("§r");
            lore.addAll(ItemUtil.hytaleItemDescToList(desc));
        }

        NbtMap display = NbtMap.builder()
                .putString("Name", "§f"+name)
                .putList("Lore", NbtType.STRING, lore)
                .build();

        NbtMap tag = NbtMap.builder()
                .putCompound("display", display)
                .build();

        ItemData.Builder itemData = ItemData.builder()
                .definition(itemDefinition)
                .blockDefinition(blockDefinition)
                .damage((item.maxDurability > 0) ? (int) (item.maxDurability-item.durability) : 0)
                .tag(tag)
                .count(item.quantity);
        return itemData.build();
    }

    public static ItemData fromHytaleItemId(String itemId) {
        return fromHytale(new ItemWithAllMetadata(itemId, 1, 1, 1, 1, false, null));
    }
}
