package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.world;

import com.hypixel.hytale.protocol.packets.world.ServerSetFluid;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.MappingRegistry;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;

public class ServerSetFluidHandler implements PacketHandler<ServerSetFluid> {
    @Override
    public void handle(ServerSetFluid packet, BedrockClientConnection connection) {
        int mcBlockId = MappingRegistry.INSTANCE.getFluidMapper().getMapping(packet.fluidId);
        BlockDefinition minecraftBlockId1 = connection.getSession().getPeer().getCodecHelper().getBlockDefinitions().getDefinition(mcBlockId);

        UpdateBlockPacket updateBlockPacket = new UpdateBlockPacket();
        updateBlockPacket.setBlockPosition(Vector3i.from(packet.x, packet.y, packet.z));
        updateBlockPacket.setDataLayer(0);
        updateBlockPacket.setDefinition(minecraftBlockId1);
        connection.getSession().sendPacket(updateBlockPacket);
    }
}
