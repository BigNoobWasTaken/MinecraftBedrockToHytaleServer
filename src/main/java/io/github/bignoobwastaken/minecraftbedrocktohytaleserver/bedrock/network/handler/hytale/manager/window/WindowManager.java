package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.manager.window;

import com.hypixel.hytale.protocol.InventorySection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.gui.ContainerGui;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.item.ItemStackUtil;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.manager.gui.GuiManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;

import java.util.HashMap;
import java.util.Map;

public class WindowManager {
    public static final WindowManager INSTANCE = new WindowManager();

    private WindowManager() {}

    public void openContainer(int id, BedrockClientConnection connection, InventorySection inventory) {
        Map<Integer, ItemData> items = new HashMap<>();
        assert inventory.items != null;
        inventory.items.forEach((itemId, itemMetadata) -> items.put(itemId, ItemStackUtil.fromHytale(itemMetadata)));
        ContainerGui gui = new ContainerGui((byte) ContainerId.CONTAINER_ID_REGISTRY, ContainerType.CONTAINER, Vector3i.ZERO, items);
        connection.getOpenedGui().put(id, gui);
        GuiManager.INSTANCE.sendGuiPackets(connection, id);
    }

    public void updateContainer(int id, BedrockClientConnection connection, InventorySection inventory) {
        ContainerGui gui = connection.getOpenedGui().get(id);
        gui.clearItems();
        assert inventory.items != null;
        inventory.items.forEach((itemId, itemMetadata) -> gui.getItems().put(itemId, ItemStackUtil.fromHytale(itemMetadata)));
        GuiManager.INSTANCE.sendGuiPackets(connection, id);
    }
}
