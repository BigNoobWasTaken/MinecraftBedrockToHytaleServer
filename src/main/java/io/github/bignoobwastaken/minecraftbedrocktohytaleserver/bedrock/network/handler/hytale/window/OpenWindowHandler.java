package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.window;

import com.hypixel.hytale.protocol.packets.window.OpenWindow;
import com.hypixel.hytale.protocol.packets.window.WindowType;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.manager.window.WindowManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;

public class OpenWindowHandler implements PacketHandler<OpenWindow> {
    @Override
    public void handle(OpenWindow packet, BedrockClientConnection connection) {
        if (packet.windowType.equals(WindowType.Container) && packet.inventory != null)
            WindowManager.INSTANCE.openContainer(packet.id, connection, packet.inventory);
    }
}
