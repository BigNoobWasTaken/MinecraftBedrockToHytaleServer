package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.inventory;

import com.hypixel.hytale.protocol.InventorySection;
import com.hypixel.hytale.protocol.packets.inventory.UpdatePlayerInventory;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.item.ItemStackUtil;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.manager.other.inventory.InventoryCursor;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.InventoryContentPacket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UpdatePlayerInventoryHandler implements PacketHandler<UpdatePlayerInventory> {
    @Override
    public void handle(UpdatePlayerInventory packet, BedrockClientConnection connection) {
        if (packet.hotbar != null) {
            connection.setCachedHotbar(packet.hotbar);
        }
        if (packet.storage != null) {
            connection.setCachedStorage(packet.storage);
        }
        if (packet.armor != null) {
            connection.setCachedArmor(packet.armor);
        }

        InventorySection hotbar = connection.getCachedHotbar();
        InventorySection storage = connection.getCachedStorage();
        InventorySection armor = connection.getCachedArmor();

        List<ItemData> inventoryItems = new ArrayList<>(Collections.nCopies(hotbar.capacity + storage.capacity, ItemData.AIR));

        hotbar.items.forEach((index, item) -> {
            ItemData itemData = item != null ? ItemStackUtil.fromHytale(item) : ItemData.AIR;
            inventoryItems.set(index, itemData);
        });

        storage.items.forEach((index, item) -> {
            ItemData itemData = item != null ? ItemStackUtil.fromHytale(item) : ItemData.AIR;
            inventoryItems.set(index + hotbar.capacity, itemData);
        });

        InventoryContentPacket inventoryContentPacket = new InventoryContentPacket();
        inventoryContentPacket.setContainerId(ContainerId.INVENTORY);
        inventoryContentPacket.setContents(inventoryItems);
        inventoryContentPacket.setContainerNameData(new FullContainerName(ContainerSlotType.INVENTORY, null));
        connection.getSession().sendPacket(inventoryContentPacket);
//
//        List<ItemData> hotbarItems = new ArrayList<>();
//        hotbar.items.values().forEach(item -> {
//            ItemData itemData = item != null ? ItemStackUtil.fromHytale(item) : ItemData.AIR;
//            hotbarItems.add(itemData);
//        });
//
//        InventoryContentPacket hotbarInventoryContentPacket = new InventoryContentPacket();
//        hotbarInventoryContentPacket.setContainerId(ContainerId.HOTBAR);
//        hotbarInventoryContentPacket.setContents(hotbarItems);
//        hotbarInventoryContentPacket.setContainerNameData(new FullContainerName(ContainerSlotType.HOTBAR, null));
//        connection.getSession().sendPacket(hotbarInventoryContentPacket);

        List<ItemData> armorItems = new ArrayList<>(Collections.nCopies(armor.capacity, ItemData.AIR));
        armor.items.forEach((index, item) -> {
            ItemData itemData = item != null ? ItemStackUtil.fromHytale(item) : ItemData.AIR;
            index = switch (index) {
                case 2 -> 3;
                case 3 -> 2;
                default -> index;
            };
            armorItems.set(index, itemData);
        });

        InventoryContentPacket armorInventoryContentPacket = new InventoryContentPacket();
        armorInventoryContentPacket.setContainerId(ContainerId.ARMOR);
        armorInventoryContentPacket.setContents(armorItems);
        armorInventoryContentPacket.setContainerNameData(new FullContainerName(ContainerSlotType.ARMOR, null));
        connection.getSession().sendPacket(armorInventoryContentPacket);

        InventoryContentPacket offhandInventoryContentPacket = new InventoryContentPacket();
        offhandInventoryContentPacket.setContainerId(ContainerId.OFFHAND);
        offhandInventoryContentPacket.setContents(Collections.singletonList(ItemData.AIR));
        offhandInventoryContentPacket.setContainerNameData(new FullContainerName(ContainerSlotType.OFFHAND, null));
        connection.getSession().sendPacket(offhandInventoryContentPacket);

        InventoryCursor cursor = connection.getCursor();
        ItemData cursorItem = cursor.heldItem != null ? ItemStackUtil.fromHytale(cursor.heldItem.toPacket()) : ItemData.AIR;

        InventoryContentPacket cursorInventoryContentPacket = new InventoryContentPacket();
        cursorInventoryContentPacket.setContainerId(ContainerId.UI);
        cursorInventoryContentPacket.setContents(Collections.singletonList(cursorItem));
        cursorInventoryContentPacket.setContainerNameData(new FullContainerName(ContainerSlotType.CURSOR, null));
        connection.getSession().sendPacket(cursorInventoryContentPacket);
    }

}
