package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.gui;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;

import java.util.Map;

@AllArgsConstructor
@Getter
public class ContainerGui {
    private final byte containerId;
    private final ContainerType type;
    private final Vector3i blockPosition;
    private final Map<Integer, ItemData> items;

    public void clearItems() {
        items.clear();
    }
}
