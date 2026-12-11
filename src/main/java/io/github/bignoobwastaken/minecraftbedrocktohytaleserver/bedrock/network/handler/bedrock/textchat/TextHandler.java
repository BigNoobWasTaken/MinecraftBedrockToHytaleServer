package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.textchat;

import com.hypixel.hytale.protocol.packets.interface_.ChatMessage;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;

public class TextHandler implements PacketHandler<TextPacket> {
    @Override
    public void handle(TextPacket packet, BedrockClientConnection connection) {
        ChatMessage chatMessage = new ChatMessage(packet.getMessage());
        connection.getHytaleChannel().sendPacket(chatMessage);
    }
}
