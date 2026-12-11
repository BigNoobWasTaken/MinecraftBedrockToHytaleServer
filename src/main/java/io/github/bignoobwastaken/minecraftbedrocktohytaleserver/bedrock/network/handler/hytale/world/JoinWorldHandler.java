package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.world;

import com.hypixel.hytale.protocol.packets.player.ClientReady;
import com.hypixel.hytale.protocol.packets.player.JoinWorld;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.util.HytaleUtil;
import org.cloudburstmc.protocol.bedrock.data.definitions.DimensionDefinition;
import org.cloudburstmc.protocol.bedrock.packet.DimensionDataPacket;

public class JoinWorldHandler implements PacketHandler<JoinWorld> {
    @Override
    public void handle(JoinWorld packet, BedrockClientConnection connection) {
        connection.setNextWorldRespawn(packet.worldUuid);
        ClientReady hytaleClientReadyPacket = new ClientReady(true, false);
        connection.getHytaleChannel().sendPacket(hytaleClientReadyPacket);

        DimensionDataPacket dimensionDataPacket = new DimensionDataPacket();
        dimensionDataPacket.getDefinitions().add(new DimensionDefinition(
                HytaleUtil.getDimensionName(connection.getNextWorldRespawn()),
                319,
                -64,
                5,
                3,
                packet.worldUuid,
                "",
                192,
                true
        ));
        connection.getSession().sendPacket(dimensionDataPacket);
    }
}
