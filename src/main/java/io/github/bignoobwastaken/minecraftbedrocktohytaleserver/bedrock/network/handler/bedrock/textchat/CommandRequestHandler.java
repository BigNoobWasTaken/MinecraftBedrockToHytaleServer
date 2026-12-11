package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.textchat;

import com.hypixel.hytale.protocol.packets.interface_.ChatMessage;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.CommandRequestPacket;

public class CommandRequestHandler implements PacketHandler<CommandRequestPacket> {
    @Override
    public void handle(CommandRequestPacket packet, BedrockClientConnection connection) {
        ChatMessage chatMessage = new ChatMessage(packet.getCommand());
        connection.getHytaleChannel().sendPacket(chatMessage);
    }
}
