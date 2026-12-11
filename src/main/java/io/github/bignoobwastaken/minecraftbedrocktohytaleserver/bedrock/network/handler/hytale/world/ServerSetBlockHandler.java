package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.world;

import com.hypixel.hytale.protocol.packets.world.ServerSetBlock;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.MappingRegistry;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.util.BedrockStopBlockBreakUtil;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;

public class ServerSetBlockHandler implements PacketHandler<ServerSetBlock> {
    @Override
    public void handle(ServerSetBlock packet, BedrockClientConnection connection) {
        int mcBlockId = MappingRegistry.INSTANCE.getBlockMapper().getMapping(packet.blockId);
        BlockDefinition minecraftBlockId1 = connection.getSession().getPeer().getCodecHelper().getBlockDefinitions().getDefinition(mcBlockId);

        Vector3i blockPos = Vector3i.from(packet.x, packet.y, packet.z);

        UpdateBlockPacket updateBlockPacket = new UpdateBlockPacket();
        updateBlockPacket.setBlockPosition(blockPos);
        updateBlockPacket.setDataLayer(0);
        updateBlockPacket.setDefinition(minecraftBlockId1);
        connection.getSession().sendPacket(updateBlockPacket);

        BedrockStopBlockBreakUtil.stop(connection, blockPos);
    }
}
