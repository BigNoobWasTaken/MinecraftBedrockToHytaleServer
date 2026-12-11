package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.world;

import com.hypixel.hytale.protocol.packets.world.UnloadChunk;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.chunk.ChunkCoordIntPair;

public class UnloadChunkHandler implements PacketHandler<UnloadChunk> {
    @Override
    public void handle(UnloadChunk packet, BedrockClientConnection connection) {
        BedrockClientConnection.ChunkBuffer chunkBuffer = connection.getChunkBuffer();
        for (int dz = 0; dz < 2; dz++) {
            for (int dx = 0; dx < 2; dx++) {
                int newX = packet.chunkX * 2 + dx;
                int newZ = packet.chunkZ * 2 + dz;

                ChunkCoordIntPair chunkCoords = new ChunkCoordIntPair(newX, newZ);
                chunkBuffer.removeChunk(chunkCoords);
            }
        }
    }
}
