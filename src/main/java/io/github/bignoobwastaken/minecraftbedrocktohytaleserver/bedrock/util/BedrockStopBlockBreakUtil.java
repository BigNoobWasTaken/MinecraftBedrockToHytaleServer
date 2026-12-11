package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.util;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;

public class BedrockStopBlockBreakUtil {
    public static void stop(BedrockClientConnection connection, Vector3i blockPos) {
        Long a = connection.getBlockDamaged().get(blockPos);
        if (a != null) {
            LevelEventPacket levelEventPacket = new LevelEventPacket();
            levelEventPacket.setType(LevelEvent.BLOCK_STOP_BREAK);
            levelEventPacket.setPosition(blockPos.toFloat());
            levelEventPacket.setData(0);
            connection.getBlockDamaged().remove(blockPos);
            connection.getSession().sendPacket(levelEventPacket);
        }
    }
}
