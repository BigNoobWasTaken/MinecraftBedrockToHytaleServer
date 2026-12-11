package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.player;

import com.hypixel.hytale.protocol.TeleportAck;
import com.hypixel.hytale.protocol.packets.player.ClientMovement;
import com.hypixel.hytale.protocol.packets.player.ClientTeleport;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity.PlayerEntity;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.util.HytaleUtil;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket;

public class ClientTeleportHandler implements PacketHandler<ClientTeleport> {
    @Override
    public void handle(ClientTeleport packet, BedrockClientConnection connection) {
        assert packet.modelTransform.position != null;
        Vector3f tpPos = Vector3f.from(
                packet.modelTransform.position.x,
                packet.modelTransform.position.y + PlayerEntity.Y_POS_DIFF,
                packet.modelTransform.position.z
        );

        assert packet.modelTransform.bodyOrientation != null;
        HytaleUtil.MinecraftYawPitch mcYawPitch = HytaleUtil.getMinecraftYawPitch(packet.modelTransform.bodyOrientation);

        assert packet.modelTransform.lookOrientation != null;
        Vector3f tpRot = Vector3f.from(
                mcYawPitch.mcYaw(),
                mcYawPitch.mcPitch(),
                packet.modelTransform.lookOrientation.pitch
        );

        connection.checkLastCenterChunk(tpPos.toInt());

        MovePlayerPacket movePlayerPacket = new MovePlayerPacket();
        movePlayerPacket.setRuntimeEntityId(connection.getNetworkId());
        movePlayerPacket.setMode(MovePlayerPacket.Mode.TELEPORT);
        movePlayerPacket.setPosition(tpPos);
        movePlayerPacket.setRotation(tpRot);
        movePlayerPacket.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        connection.getSession().sendPacket(movePlayerPacket);

        ClientMovement ackTpPacket = new ClientMovement(
                connection.getMovementStates(),
                null,
                packet.modelTransform.position,
                packet.modelTransform.bodyOrientation,
                packet.modelTransform.lookOrientation,
                new TeleportAck(packet.teleportId),
                null,
                null,
                0,
                null
        );
        connection.getHytaleChannel().sendPacket(ackTpPacket);
    }
}
