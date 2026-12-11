package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.window;

import com.hypixel.hytale.protocol.packets.window.CloseWindow;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.manager.gui.GuiManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;

public class CloseWindowHandler implements PacketHandler<CloseWindow> {
    @Override
    public void handle(CloseWindow packet, BedrockClientConnection connection) {
        GuiManager.INSTANCE.closeGui(connection, packet.id, false);
    }
}
