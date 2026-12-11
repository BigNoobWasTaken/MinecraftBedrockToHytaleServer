package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.chunk;

import com.hypixel.hytale.protocol.packets.setup.ViewRadius;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.ChunkRadiusUpdatedPacket;
import org.cloudburstmc.protocol.bedrock.packet.NetworkChunkPublisherUpdatePacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayStatusPacket;
import org.cloudburstmc.protocol.bedrock.packet.RequestChunkRadiusPacket;

public class RequestChunkRadiusHandler implements PacketHandler<RequestChunkRadiusPacket> {
    @Override
    public void handle(RequestChunkRadiusPacket packet, BedrockClientConnection connection) {
        System.out.println("You get chunk radius: " + packet.getRadius());

        connection.setViewDistance(packet.getRadius());

        ChunkRadiusUpdatedPacket chunkRadiusUpdatedPacket = new ChunkRadiusUpdatedPacket();
        chunkRadiusUpdatedPacket.setRadius(connection.getViewDistance());
        connection.getSession().sendPacket(chunkRadiusUpdatedPacket);

        NetworkChunkPublisherUpdatePacket networkChunkPublisherUpdatePacket = new NetworkChunkPublisherUpdatePacket();
        networkChunkPublisherUpdatePacket.setPosition(connection.getNextRespawnPos().toInt());
        networkChunkPublisherUpdatePacket.setRadius(connection.getViewDistance() * 16);
        connection.getSession().sendPacket(networkChunkPublisherUpdatePacket);

        connection.setReadyToPlay(true);

        if (connection.isInitialized())
            sendRad(connection);
        else
            connection.whenInitialized().thenRun(() -> sendRad(connection));

    }

    private static void sendRad(BedrockClientConnection connection) {
        connection.setNextRespawnPos(null);

        PlayStatusPacket playStatusPacket = new PlayStatusPacket();
        playStatusPacket.setStatus(PlayStatusPacket.Status.PLAYER_SPAWN);
        connection.getSession().sendPacket(playStatusPacket);

        sendViewRad(connection);
    }

    private static void sendViewRad(BedrockClientConnection connection) {
        ViewRadius viewRadiusPacket = new ViewRadius(connection.getViewDistance() * 16);
        connection.getHytaleChannel().sendPacket(viewRadiusPacket);
    }
}
