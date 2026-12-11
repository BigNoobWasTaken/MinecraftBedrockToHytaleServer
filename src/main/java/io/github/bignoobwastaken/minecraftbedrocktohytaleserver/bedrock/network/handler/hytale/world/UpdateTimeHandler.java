package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.world;

import com.hypixel.hytale.protocol.packets.world.UpdateTime;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.SetTimePacket;

public class UpdateTimeHandler implements PacketHandler<UpdateTime> {
    @Override
    public void handle(UpdateTime packet, BedrockClientConnection connection) {
        if (packet.gameTime == null) return;

        long seconds = packet.gameTime.seconds;
        long secondsOfDay = ((seconds % 86400) + 86400) % 86400;
        long timeOfDay = ((secondsOfDay * 24000 / 86400) + 18000) % 24000;

        SetTimePacket setTimePacket = new SetTimePacket();
        setTimePacket.setTime((int) timeOfDay);
        connection.getSession().sendPacket(setTimePacket);
    }
}
