package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.window;

import com.hypixel.hytale.protocol.packets.window.UpdateWindow;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.manager.window.WindowManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;

public class UpdateWindowHandler implements PacketHandler<UpdateWindow> {
    @Override
    public void handle(UpdateWindow packet, BedrockClientConnection connection) {
        if (packet.inventory != null)
            WindowManager.INSTANCE.updateContainer(packet.id, connection, packet.inventory);
    }
}
