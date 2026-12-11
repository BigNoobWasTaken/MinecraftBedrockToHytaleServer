package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import lombok.Getter;
import lombok.Setter;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.Ability;
import org.cloudburstmc.protocol.bedrock.data.AbilityLayer;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.AddPlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket;

import java.util.*;

@Getter
@Setter
public class PlayerEntity extends Entity {
    public static final double Y_POS_DIFF = 1.62001; // test
    public static final double Y_POS_DIFF_ROUND = 1.62;

    private final UUID uuid;
    private final String username;

    private GameType gameType;

    public PlayerEntity(long runtimeEntityId, UUID uuid, String username) {
        super(runtimeEntityId, "minecraft:player");
        this.uuid = uuid;
        this.username = username;
        this.gameType = GameType.SURVIVAL;
        this.getMetadata().setFlag(EntityFlag.HAS_GRAVITY, true);
        this.getMetadata().setFlag(EntityFlag.CAN_CLIMB, true);
        this.setUniqueEntityId(uuid.getLeastSignificantBits());
    }

    @Override
    public void spawn(BedrockClientConnection connection) {
        AbilityLayer abilityLayer = new AbilityLayer();
        Set<Ability> abilitySet = abilityLayer.getAbilitiesSet();

        abilitySet.add(Ability.BUILD);
        abilitySet.add(Ability.MINE);
        abilityLayer.setWalkSpeed(1.0f);
        abilityLayer.setFlySpeed(0.5f);
        abilityLayer.setVerticalFlySpeed(1.0f);
        abilityLayer.setLayerType(AbilityLayer.Type.BASE);


        AddPlayerPacket addPlayerPacket = new AddPlayerPacket();
        addPlayerPacket.setUuid(this.uuid);
        addPlayerPacket.setUsername(this.username);
        addPlayerPacket.setUniqueEntityId(this.getUniqueEntityId());
        addPlayerPacket.setRuntimeEntityId(this.getRuntimeEntityId());
        addPlayerPacket.setPosition(this.getPosition());
        addPlayerPacket.setRotation(this.getRotation());
        addPlayerPacket.setMetadata(this.getMetadata());
        addPlayerPacket.getAbilityLayers().add(abilityLayer);
        addPlayerPacket.setGameType(this.gameType);
        addPlayerPacket.setHand(ItemData.AIR);
        addPlayerPacket.setDeviceId("");
        addPlayerPacket.setPlatformChatId("");
        addPlayerPacket.setMotion(this.getMotion());
        connection.getSession().sendPacket(addPlayerPacket);
    }

    @Override
    public void moveTo(BedrockClientConnection connection, Vector3f position, Vector3f rotation, boolean mustTeleport) {
        MovePlayerPacket movePlayerPacket = new MovePlayerPacket();
        if (mustTeleport)
            movePlayerPacket.setMode(MovePlayerPacket.Mode.TELEPORT);
        else
            movePlayerPacket.setMode(MovePlayerPacket.Mode.NORMAL);
        movePlayerPacket.setRuntimeEntityId(this.getRuntimeEntityId());
        movePlayerPacket.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        movePlayerPacket.setPosition(position.add(0, Y_POS_DIFF, 0));
        movePlayerPacket.setRotation(rotation);
        movePlayerPacket.setOnGround(this.isOnGround());
        connection.getSession().sendPacket(movePlayerPacket);

        this.setPosition(position);
        this.setRotation(rotation);
    }
}
