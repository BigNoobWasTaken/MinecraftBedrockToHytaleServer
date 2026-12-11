package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.player;

import com.hypixel.hytale.protocol.packets.player.SetGameMode;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.SetPlayerGameTypePacket;

public class SetGameModeHandler implements PacketHandler<SetGameMode> {
    @Override
    public void handle(SetGameMode packet, BedrockClientConnection connection) {
        SetPlayerGameTypePacket setPlayerGameTypePacket = new SetPlayerGameTypePacket();
        setPlayerGameTypePacket.setGamemode(packet.gameMode.getValue());
        connection.getSession().sendPacket(setPlayerGameTypePacket);
    }
}
