package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.container;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.manager.gui.GuiManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.ContainerClosePacket;

public class ContainerCloseHandler implements PacketHandler<ContainerClosePacket> {
    @Override
    public void handle(ContainerClosePacket packet, BedrockClientConnection connection) {
        GuiManager.INSTANCE.onCloseGui(connection, null);
    }
}
