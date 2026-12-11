package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.player.auth;

import com.hypixel.hytale.protocol.*;
import com.hypixel.hytale.protocol.packets.player.ClientMovement;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity.PlayerEntity;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.player.auth.action.BlockBreakAction;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.manager.other.drop.DropManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.util.HytaleUtil;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.PlayerAuthInputData;
import org.cloudburstmc.protocol.bedrock.data.PlayerBlockActionData;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;

public class PlayerAuthInputHandler implements PacketHandler<PlayerAuthInputPacket> {
    @Override
    public void handle(PlayerAuthInputPacket packet, BedrockClientConnection connection) {
        if (!connection.isInitialized()) return;

        connection.setClientTick(packet.getTick());

        MovementStates movementStates = connection.getMovementStates();

        Vector3f pos = packet.getPosition();
        Vector3f rot = packet.getRotation();
        Direction lookAt = HytaleUtil.getHytaleDirection(rot.getZ(), rot.getX());
        Direction bodyAt = HytaleUtil.getHytaleDirection(rot.getY(), 0);
        Position position = new Position(pos.getX(), pos.getY() - PlayerEntity.Y_POS_DIFF_ROUND, pos.getZ());
        Vector3f packetDelta = packet.getDelta();
        Vector3d posDelta = new Vector3d(packetDelta.getX(), packetDelta.getY(), packetDelta.getZ());

        final float minMoveSpeed = 1f / 256f;
        movementStates.idle = (packetDelta.length() < minMoveSpeed);
        movementStates.horizontalIdle = (packetDelta.toVector2(true).length() < minMoveSpeed);
        movementStates.walking = (packetDelta.length() > minMoveSpeed);
        movementStates.running = (packetDelta.length() > minMoveSpeed * 4);
        if (movementStates.jumping && packetDelta.getY() < minMoveSpeed)
            movementStates.jumping = false;

        for (PlayerAuthInputData input: packet.getInputData())
            switch (input) {
                case START_SPRINTING -> movementStates.sprinting = true;
                case STOP_SPRINTING -> movementStates.sprinting = false;
                case START_JUMPING -> movementStates.jumping = true;
                case START_SNEAKING -> movementStates.crouching = true;
                case STOP_SNEAKING -> movementStates.crouching = false;
                case START_CRAWLING -> movementStates.sliding = true;
                case STOP_CRAWLING -> movementStates.sliding = false;
                case START_FLYING -> movementStates.flying = true;
                case STOP_FLYING -> movementStates.flying = false;
                case START_GLIDING -> movementStates.gliding = true;
                case STOP_GLIDING -> movementStates.gliding = false;
                case START_SWIMMING -> movementStates.swimming = true;
                case STOP_SWIMMING -> movementStates.swimming = false;
                //case PERFORM_ITEM_INTERACTION -> ItemUseOnAction.handleItemInteraction(connection, packet.getItemUseTransaction());
                case PERFORM_BLOCK_ACTIONS -> {
                    for (PlayerBlockActionData action: packet.getPlayerActions())
                        switch (action.getAction()) {
                            case START_BREAK -> connection.getBlockBreakManager().handleStartDigging(action.getBlockPosition(), 0);
                            case ABORT_BREAK -> {
                                connection.getBlockBreakManager().cancelBreaking();
                                Long a = connection.getBlockDamaged().get(action.getBlockPosition());

                                LevelEventPacket levelEventPacket = new LevelEventPacket();
                                levelEventPacket.setType(LevelEvent.BLOCK_UPDATE_BREAK);
                                levelEventPacket.setPosition(action.getBlockPosition().toFloat());
                                levelEventPacket.setData(0);

                                connection.getBlockDamaged().put(action.getBlockPosition(), -1L);

                                connection.getSession().sendPacket(levelEventPacket);
                            }
                            case BLOCK_PREDICT_DESTROY -> BlockBreakAction.handlePredictDestroy(connection, action.getBlockPosition());
                            case DROP_ITEM -> DropManager.handleItemDrop(connection, false);
                        }
                }
                default -> {}
            }

        connection.checkLastCenterChunk(pos.toInt());

        ClientMovement movement = new ClientMovement(
                movementStates,
                null,
                position,
                bodyAt,
                lookAt,
                null,
                null,
                posDelta,
                0,
                null
        );
        connection.getHytaleChannel().sendPacket(movement);
    }
}
