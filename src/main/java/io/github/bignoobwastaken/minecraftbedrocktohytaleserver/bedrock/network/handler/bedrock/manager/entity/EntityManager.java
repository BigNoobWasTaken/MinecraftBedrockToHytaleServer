package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.manager.entity;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.*;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathComponent;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity.Entity;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity.ItemEntity;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity.PlayerEntity;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.item.ItemStackUtil;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.util.HytaleUtil;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.RemoveEntityPacket;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class EntityManager {
    public static final EntityManager INSTANCE = new EntityManager();

    private EntityManager() {}

    public void handleEntityUpdate(BedrockClientConnection connection, int entityId, ComponentUpdate[] components) {
        if (connection.getNetworkId() == entityId) {
            handleOwnConnection(connection, components);
            return;
        }

        boolean isEntitySpawned = connection.isEntitySpawned(entityId);
        if (!isEntitySpawned) addEntity(connection, entityId, components);
        else updateEntity(connection, entityId, components);
    }

    public void removeEntities(BedrockClientConnection connection, int[] entityIds) {
        for (int entityId: entityIds) {
            Entity entity = connection.getSpawnedEntity(entityId);
            RemoveEntityPacket removeEntityPacket = new RemoveEntityPacket();
            removeEntityPacket.setUniqueEntityId(entity.getUniqueEntityId());
            connection.getSession().sendPacket(removeEntityPacket);
        }
        connection.removeEntities(entityIds);
    }

    private void handleOwnConnection(BedrockClientConnection connection, ComponentUpdate[] components) {
        for (ComponentUpdate componentUpdate : components) {
            switch (componentUpdate) {
                /*case EntityEffectsUpdate effectsUpdate: //
                    for (EntityEffectUpdate entityEffectUpdate : effectsUpdate.entityEffectUpdates) {
                        System.out.println("effect: " + entityEffectUpdate.id);
                        System.out.println(EntityEffect.getAssetMap().getAsset(entityEffectUpdate.id).getId());
                        System.out.println("infinite: " + entityEffectUpdate.infinite);
                        System.out.println("time: " + entityEffectUpdate.remainingTime);
                    }
                    break;*/
                case TransformUpdate transformUpdate1:
                    ModelTransform transformUpdate = transformUpdate1.transform;

                    assert transformUpdate.position != null;
                    assert transformUpdate.bodyOrientation != null;
                    connection.respawn(
                            transformUpdate.position.x,
                            transformUpdate.position.y,
                            transformUpdate.position.z,
                            transformUpdate.bodyOrientation.yaw,
                            transformUpdate.bodyOrientation.pitch
                    );
                    break;
                case EntityStatsUpdate entityStatsUpdate:
                    EntityStatUpdate[] healthUpdates = entityStatsUpdate.entityStatUpdates.get(DefaultEntityStatTypes.getHealth());
                    if (healthUpdates == null) continue;
                    float health = connection.getHealth();
                    for (EntityStatUpdate statUpdate : healthUpdates) {
                        switch (statUpdate) {
                            case EntityStatInitUpdate update -> connection.setHealth(update.value);
                            case EntityStatSetUpdate update -> connection.setHealth(update.value);
                            case EntityStatResetUpdate update -> connection.setHealth(100);
                            case EntityStatAddUpdate update -> connection.setHealth(health + update.amount);
                            /*case PutModifier -> {
                                System.out.println("amount modifier: " + statUpdate.modifier.amount);
                                System.out.println("type modifier: " + statUpdate.modifier.calculationType.name());
                            }*/
                            default -> {}
                        }
                    }

                    if (connection.getHealth() <= 0) {
                        //ClientboundSoundEntityPacket deathSoundPacket = new ClientboundSoundEntityPacket(BuiltinSound.from(1250), SoundCategory.from(7), connection.getNetworkId(), 1, 1, 0);
                        //connection.getSession().send(deathSoundPacket);
                        PlayerRef playerRef = connection.getPlayerRef();
                        Ref<EntityStore> entityRef = playerRef.getReference();
                        assert entityRef != null;
                        Store<EntityStore> store = entityRef.getStore();
                        store.getExternalData().getWorld().execute(() -> DeathComponent.respawn(store, entityRef));
                        /*GameEventPacket respawnScreenPacket = new GameEventPacket(11, 1);
                        connection.getChannel().writeAndFlush(respawnScreenPacket);

                        CombatDeathPacket deathPacket = new CombatDeathPacket(connection.getNetworkId(), "You died!");
                        connection.getChannel().writeAndFlush(deathPacket);*/
                    } else {
                        //ClientboundSetHealthPacket healthPacket = new ClientboundSetHealthPacket(connection.getHealth()/5, 20, 0);
                        //connection.getSession().send(healthPacket);
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private void addEntity(BedrockClientConnection connection, int entityId, ComponentUpdate[] components) {
        Store<EntityStore> entityStore = Objects.requireNonNull(connection.getPlayerRef().getReference()).getStore();

        entityStore.getExternalData().getWorld().execute(() -> {
            String possibleHologram = null;
            String assetId = null;
            List<ComponentUpdate> updates = new ArrayList<>();
            Entity entity = new Entity(entityId);

            for (ComponentUpdate component : components) {
                updates.add(component);
                switch (component) {
                    case NameplateUpdate nameplateUpdate:
                        possibleHologram = nameplateUpdate.text;
                        //if (entity instanceof PlayerEntity playerEntity) playerEntity.setUsername(possibleHologram);
                        break;
                    case EntityStatsUpdate entityStatsUpdate:
                        EntityStatUpdate[] healthUpdates = entityStatsUpdate.entityStatUpdates.get(DefaultEntityStatTypes.getHealth());
                        if (healthUpdates == null) continue;
                        float health = entity.getHealth();
                        for (EntityStatUpdate statUpdate : healthUpdates) {
                            switch (statUpdate) {
                                case EntityStatInitUpdate update -> connection.setHealth(update.value);
                                case EntityStatSetUpdate update -> connection.setHealth(update.value);
                                case EntityStatResetUpdate update -> connection.setHealth(100);
                                case EntityStatAddUpdate update -> connection.setHealth(health + update.amount);
                                /*case PutModifier -> {
                                    System.out.println("amount modifier: " + statUpdate.modifier.amount);
                                    System.out.println("type modifier: " + statUpdate.modifier.calculationType.name());
                                }*/
                                default -> {}
                            }
                        }
                        break;
                    case ModelUpdate modelUpdate:
                        Model model = modelUpdate.model;
                        if (model == null) continue;
                        assetId = model.assetId;
                        assert assetId != null;
                        entity.setIdentifier("hytale:" + assetId);
                        if (assetId.equalsIgnoreCase("player")) {
                            Ref<EntityStore> targetPlayer = entityStore.getExternalData().getRefFromNetworkId(entityId);
                            assert targetPlayer != null;
                            PlayerRef targetPlayerRef = entityStore.getComponent(targetPlayer, PlayerRef.getComponentType());

                            assert targetPlayerRef != null;
                            PlayerEntity playerEntity = new PlayerEntity(entityId, targetPlayerRef.getUuid(), targetPlayerRef.getUsername());
                            playerEntity.copy(entity);
                            entity = playerEntity;
                        }
                        break;
                    case TransformUpdate transformUpdate1:
                        ModelTransform transformUpdate = transformUpdate1.transform;
                        Position position = transformUpdate.position;
                        assert position != null;
                        entity.setPosition(Vector3f.from(
                                position.x,
                                position.y,
                                position.z
                        ));
                        assert transformUpdate.bodyOrientation != null;
                        assert transformUpdate.lookOrientation != null;
                        HytaleUtil.MinecraftYawPitch rotation = HytaleUtil.getMinecraftYawPitch(transformUpdate.bodyOrientation);
                        HytaleUtil.MinecraftYawPitch headRotation = HytaleUtil.getMinecraftYawPitch(transformUpdate.lookOrientation);
                        entity.setRotation(Vector3f.from(headRotation.mcPitch(), rotation.mcYaw(), headRotation.mcYaw()));
                        break;
                    case EquipmentUpdate equipmentUpdate:
                        String mainHand = equipmentUpdate.rightHandItemId;
                        String offHand = equipmentUpdate.leftHandItemId;
                        String[] armor = equipmentUpdate.armorIds;

                        if (mainHand != null) entity.sendEquipment(connection, ContainerId.INVENTORY, ItemStackUtil.fromHytaleItemId(mainHand));
                        if (offHand != null) entity.sendEquipment(connection, ContainerId.OFFHAND, ItemStackUtil.fromHytaleItemId(offHand));

                        if (armor != null) {
                            entity.sendArmorEquipment(
                                    connection,
                                    ItemStackUtil.fromHytaleItemId(armor[0]),
                                    ItemStackUtil.fromHytaleItemId(armor[1]),
                                    ItemStackUtil.fromHytaleItemId(armor[3]),
                                    ItemStackUtil.fromHytaleItemId(armor[2]),
                                    ItemData.AIR
                            );
//                            for (int i=0; i<armor.length; i++) {
//                                String piece = armor[i];
//                                if (piece == null || piece.isEmpty()) piece = "Empty";
//                                EquipmentSlot type = EquipmentSlot.fromId(5-i);
//                                entity.setEquipment(type, ItemStackUtil.fromHytaleItemId(piece));
//                            }
                        }

                        break;
                    case ItemUpdate itemUpdate:
                        ItemWithAllMetadata item = itemUpdate.item;
                        ItemEntity itemEntity = new ItemEntity(entityId, ItemStackUtil.fromHytale(item));
                        itemEntity.copy(entity);
                        entity = itemEntity;
                        break;

                    default:
                        break;
                }
            }

            connection.addSpawnedEntity(entityId, entity);
            entity.spawn(connection);
        });
    }

    private void updateEntity(BedrockClientConnection connection, int entityId, ComponentUpdate[] components) {
        Entity entity = connection.getSpawnedEntity(entityId);
        if (entity == null) return;

        for (ComponentUpdate componentUpdate : components) {
            switch (componentUpdate) {
                case EquipmentUpdate equipmentUpdate:
                    String mainHand = equipmentUpdate.rightHandItemId;
                    String offHand = equipmentUpdate.leftHandItemId;
                    String[] armor = equipmentUpdate.armorIds;

                    if (mainHand != null) entity.sendEquipment(connection, ContainerId.INVENTORY, ItemStackUtil.fromHytaleItemId(mainHand));
                    if (offHand != null) entity.sendEquipment(connection, ContainerId.OFFHAND, ItemStackUtil.fromHytaleItemId(offHand));

                    if (armor != null) {
                        entity.sendArmorEquipment(
                                connection,
                                ItemStackUtil.fromHytaleItemId(armor[0]),
                                ItemStackUtil.fromHytaleItemId(armor[1]),
                                ItemStackUtil.fromHytaleItemId(armor[3]),
                                ItemStackUtil.fromHytaleItemId(armor[2]),
                                ItemData.AIR
                        );
//                        for (int i=0; i<armor.length; i++) {
//                            String piece = armor[i];
//                            if (piece == null || piece.isEmpty()) piece = "Empty";
//                            EquipmentSlot type = EquipmentSlot.fromId(5-i);
//                            entity.setEquipment(type, ItemStackUtil.fromHytaleItemId(piece));
//                        }
                    }

                    //entity.sendEquipment(connection);
                    break;
                case EntityStatsUpdate entityStatsUpdate:
                    EntityStatUpdate[] healthUpdates = entityStatsUpdate.entityStatUpdates.get(DefaultEntityStatTypes.getHealth());
                    if (healthUpdates == null) continue;

                    for (EntityStatUpdate statUpdate : healthUpdates) {
                        switch (statUpdate) {
                            case EntityStatResetUpdate update -> {
                                entity.setHealth(100);
                                entity.despawn(connection);
                                entity.spawn(connection);
                                entity.sendAttribute(connection);
                            }
                            default -> {}
                        }
                    }

                    break;
                case TransformUpdate transformUpdate1:
                    ModelTransform transformUpdate = transformUpdate1.transform;
                    Position position = transformUpdate.position;
                    assert position != null;
                    teleportEntity(connection, entity, position.x, position.y, position.z, transformUpdate);
                    break;
                case MovementStatesUpdate movementStatesUpdate:
                    MovementStates movementStates = movementStatesUpdate.movementStates;
                    entity.setOnGround(movementStates.onGround);

                    entity.getMetadata().setFlag(EntityFlag.SWIMMING, movementStates.swimming);
                    entity.getMetadata().setFlag(EntityFlag.SNEAKING, movementStates.crouching);
                    entity.getMetadata().setFlag(EntityFlag.GLIDING, movementStates.gliding);
                    entity.getMetadata().setFlag(EntityFlag.SPRINTING, movementStates.sprinting);
                    entity.getMetadata().setFlag(EntityFlag.CRAWLING, movementStates.sliding);
                    entity.sendMetadata(connection);
                    break;
                case CombatTextUpdate textUpdate:
//                    Entity textEntity = new Entity(ThreadLocalRandom.current().nextInt(5_000_000, 10_000_000));
//                    textEntity.setText(textUpdate.text);
//                    textEntity.setFace((byte) 1);
//                    textEntity.setBackgroundColor(0, 0, 0, 0);
//                    textEntity.setPosition(entity.getX(), entity.getY() + 2, entity.getZ());
//                    textEntity.spawn(connection);
//
//                    double angle = ThreadLocalRandom.current().nextDouble(0, Math.PI * 2);
//                    double radius = ThreadLocalRandom.current().nextDouble(0.5, 1.5);
//                    ParabolicMoveGoal goal = getGoal(textEntity, angle, radius);
//                    goal.setConnection(connection);
//                    goal.setEntity(textEntity);
//                    goal.setEndRunnable(() -> textEntity.despawn(connection));
//                    goal.init();

                    break;
                default:
                    break;
            }
        }
    }

    public void teleportEntity(BedrockClientConnection connection, Entity entity, double x, double y, double z, ModelTransform transformUpdate) {
        Vector3f currentPos = Vector3f.from(x, y, z);
        Vector3f deltaPos = currentPos.sub(entity.getPosition());

        boolean positionChanged = deltaPos.length() > 0;
        boolean mustTeleport = deltaPos.length() > 7.9;

        assert transformUpdate.bodyOrientation != null;
        HytaleUtil.MinecraftYawPitch rotation = HytaleUtil.getMinecraftYawPitch(transformUpdate.bodyOrientation);
        assert transformUpdate.lookOrientation != null;
        HytaleUtil.MinecraftYawPitch headRotation = HytaleUtil.getMinecraftYawPitch(transformUpdate.lookOrientation);

        entity.moveTo(
                connection,
                currentPos,
                Vector3f.from(headRotation.mcPitch(), rotation.mcYaw(), headRotation.mcYaw()),
                mustTeleport
        );
    }
}
