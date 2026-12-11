package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.manager.gui;

import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.gui.ContainerGui;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.manager.inventory.InventoryManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.ContainerClosePacket;
import org.cloudburstmc.protocol.bedrock.packet.ContainerOpenPacket;
import org.cloudburstmc.protocol.bedrock.packet.InventoryContentPacket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class GuiManager {
    public static final GuiManager INSTANCE = new GuiManager();

    private GuiManager() {}

    public void sendGuiPackets(BedrockClientConnection connection, Integer dynamicId) {
        ContainerGui gui = connection.getOpenedGui().get(dynamicId);

        ContainerOpenPacket containerOpenPacket = new ContainerOpenPacket();
        containerOpenPacket.setId(gui.getContainerId());
        //containerOpenPacket.setUniqueEntityId(connection.getNetworkId());
        containerOpenPacket.setType(gui.getType());
        containerOpenPacket.setBlockPosition(gui.getBlockPosition());

        connection.getSession().sendPacket(containerOpenPacket);

        if (dynamicId != null) {
            InventoryContentPacket inventoryContentPacket = new InventoryContentPacket();
            inventoryContentPacket.setContainerId(gui.getContainerId());
            inventoryContentPacket.setContainerNameData(new FullContainerName(ContainerSlotType.DYNAMIC_CONTAINER, dynamicId));
            inventoryContentPacket.setContents(itemsToList(gui.getItems()));
            connection.getSession().sendPacket(inventoryContentPacket);
        }
    }

    public void onCloseGui(BedrockClientConnection connection, Integer dynamicId) {
        onCloseGui(connection, dynamicId, true);
    }

    public void onCloseGui(BedrockClientConnection connection, Integer dynamicId, boolean triggerOnClose) {
        ContainerGui gui = connection.getOpenedGui().remove(dynamicId);
        if (gui == null) return;
        if (triggerOnClose) {
            ContainerClosePacket containerClosePacket = new ContainerClosePacket();
            containerClosePacket.setId(gui.getContainerId());
            containerClosePacket.setType(gui.getType());
            connection.getSession().sendPacket(containerClosePacket);
        }
    }

    public void closeGui(BedrockClientConnection connection, Integer dynamicId) {
        closeGui(connection, dynamicId, true);
    }

    public void closeGui(BedrockClientConnection connection, Integer dynamicId, boolean triggerOnClose) {
        onCloseGui(connection, dynamicId, triggerOnClose);
        ContainerGui gui = connection.getOpenedGui().remove(dynamicId);
        if (gui == null) return;
        ContainerClosePacket containerClosePacket = new ContainerClosePacket();
        containerClosePacket.setId(gui.getContainerId());
        containerClosePacket.setType(gui.getType());
        connection.getSession().sendPacket(containerClosePacket);
    }

    public void clickGui(BedrockClientConnection connection, Integer dynamicId, ComponentAccessor<EntityStore> store, Ref<EntityStore> ref) {
        ContainerGui gui = connection.getOpenedGui().remove(dynamicId);

        if (gui == null) {
            closeGui(connection, dynamicId);
            InventoryManager.INSTANCE.resyncInventory(connection, store, ref);
            return;
        }
    }

    private List<ItemData> itemsToList(Map<Integer, ItemData> items) {
        List<ItemData> list = new ArrayList<>(Collections.nCopies(54, ItemData.AIR));
        items.forEach(list::set);

        return list;
    }
}
