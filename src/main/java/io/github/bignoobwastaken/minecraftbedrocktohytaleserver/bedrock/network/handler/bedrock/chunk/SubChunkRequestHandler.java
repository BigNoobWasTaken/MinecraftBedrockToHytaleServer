package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.chunk;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.ChunkSection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.chunk.ChunkCoordIntPair;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.HeightMapDataType;
import org.cloudburstmc.protocol.bedrock.data.SubChunkData;
import org.cloudburstmc.protocol.bedrock.data.SubChunkRequestResult;
import org.cloudburstmc.protocol.bedrock.packet.SubChunkPacket;
import org.cloudburstmc.protocol.bedrock.packet.SubChunkRequestPacket;

import java.util.ArrayList;
import java.util.List;

public class SubChunkRequestHandler implements PacketHandler<SubChunkRequestPacket> {
    @Override
    public void handle(SubChunkRequestPacket packet, BedrockClientConnection connection) {
        List<SubChunkData> subChunkDataList = new ArrayList<>();
        for (Vector3i chunkPosOffset: packet.getPositionOffsets()) {
            int posX = packet.getSubChunkPosition().getX() + chunkPosOffset.getX();
            int posZ = packet.getSubChunkPosition().getZ() + chunkPosOffset.getZ();
            int posY = packet.getSubChunkPosition().getY() + chunkPosOffset.getY();

            ChunkSection chunkSection = connection.getChunkBuffer().getChunkSection(
                    new ChunkCoordIntPair(posX, posZ), posY
            );

            if (chunkSection == null) {
                SubChunkData subChunkData = new SubChunkData();
                subChunkData.setPosition(chunkPosOffset);
                subChunkData.setResult(SubChunkRequestResult.CHUNK_NOT_FOUND);
                subChunkData.setHeightMapType(HeightMapDataType.NO_DATA);
                subChunkData.setRenderHeightMapType(HeightMapDataType.NO_DATA);
                subChunkDataList.add(subChunkData);
                continue;
            }

            SubChunkData subChunkData = new SubChunkData();
            subChunkData.setPosition(chunkPosOffset);

            if (chunkSection.storage().getFirst() == ChunkSection.EMPTY_AIR_PALETTE) {
                subChunkData.setResult(SubChunkRequestResult.SUCCESS_ALL_AIR);
            } else {
                subChunkData.setResult(SubChunkRequestResult.SUCCESS);
                ByteBuf byteBuf = Unpooled.buffer();
                try {
                    chunkSection.serialize(byteBuf);
                    subChunkData.setData(byteBuf.retain());
                } finally {
                    byteBuf.release();
                }
            }

            subChunkData.setHeightMapType(HeightMapDataType.TOO_LOW);
            subChunkData.setRenderHeightMapType(HeightMapDataType.TOO_LOW);

            subChunkDataList.add(subChunkData);
        }

        SubChunkPacket subChunkPacket = new SubChunkPacket();
        subChunkPacket.setCenterPosition(packet.getSubChunkPosition());
        subChunkPacket.setCacheEnabled(false);
        subChunkPacket.setDimension(0);
        subChunkPacket.setSubChunks(subChunkDataList);
        connection.getSession().sendPacket(subChunkPacket);
    }
}
