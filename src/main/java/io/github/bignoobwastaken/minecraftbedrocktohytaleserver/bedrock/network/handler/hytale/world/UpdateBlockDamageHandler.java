package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.world;

import com.hypixel.hytale.protocol.packets.world.UpdateBlockDamage;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.util.BedrockStopBlockBreakUtil;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;

public class UpdateBlockDamageHandler implements PacketHandler<UpdateBlockDamage> {
    private static final int TOTAL_BREAK = 65536;

    @Override
    public void handle(UpdateBlockDamage packet, BedrockClientConnection connection) {
        int destroyStage = calculateDestroyStage(packet.damage);

        assert packet.blockPosition != null;

        Vector3i blockPos = Vector3i.from(
                packet.blockPosition.x,
                packet.blockPosition.y,
                packet.blockPosition.z
        );

        if (destroyStage == 65536 || packet.delta > 0) {
            BedrockStopBlockBreakUtil.stop(connection, blockPos);
            return;
        }

        Long a = connection.getBlockDamaged().get(blockPos);
        long newData = connection.getClientTick();

        System.out.println("Damage: " + packet.damage + " Delta: " + packet.delta);

        LevelEventPacket levelEventPacket = new LevelEventPacket();
        levelEventPacket.setPosition(blockPos.toFloat());

        if (a == null) {
            levelEventPacket.setType(LevelEvent.BLOCK_START_BREAK);
            levelEventPacket.setData(0);
        } else  {
            long tickDiff = newData - a;
            if (tickDiff == 0) return;

            levelEventPacket.setType(LevelEvent.BLOCK_UPDATE_BREAK);
            if (a == -1)
                levelEventPacket.setData(0);
            else
                levelEventPacket.setData((int) (-packet.delta / tickDiff * TOTAL_BREAK));
        }

        connection.getBlockDamaged().put(blockPos, newData);

        connection.getSession().sendPacket(levelEventPacket);
    }

    private static int calculateDestroyStage(float damage) {
        if (damage >= 0.95f) return TOTAL_BREAK;
        if (damage <= 0.0f) return TOTAL_BREAK;

        float damagePercent = 1.0f - damage;
        int stage = (int)(damagePercent * TOTAL_BREAK);

        return Math.clamp(stage, 0, TOTAL_BREAK - 1);
    }
}
