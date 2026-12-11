package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.interact;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.gui.ContainerGui;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.manager.gui.GuiManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.packet.InteractPacket;

public class InteractHandler implements PacketHandler<InteractPacket> {
    @Override
    public void handle(InteractPacket packet, BedrockClientConnection connection) {
        switch (packet.getAction()) {
            case OPEN_INVENTORY -> {
                ContainerGui gui = new ContainerGui((byte) ContainerId.INVENTORY, ContainerType.INVENTORY, Vector3i.ZERO, null);
                connection.getOpenedGui().put(null, gui);
                GuiManager.INSTANCE.sendGuiPackets(connection, null);
            }
        }
    }
}
