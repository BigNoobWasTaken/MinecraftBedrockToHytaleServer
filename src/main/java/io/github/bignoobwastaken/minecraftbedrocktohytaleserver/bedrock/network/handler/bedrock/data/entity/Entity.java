package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import lombok.Getter;
import lombok.Setter;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataMap;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.*;

import java.util.*;

@Getter
@Setter
public class Entity {
    private final long runtimeEntityId;
    private long uniqueEntityId;
    private Vector3f position;
    private Vector3f motion = Vector3f.ZERO;
    private Vector3f rotation; // head is Z axis
    private float bodyRotation;
    private EntityDataMap metadata;
    private boolean onGround;
    private String identifier;

    public static class AttributeDataList {
        private final Map<String, AttributeData> attributeDataMap = new HashMap<>();
        private final Set<String> dirtyAttributeDataName = new HashSet<>();

        public void setAttributeData(AttributeData attributeData) {
            this.attributeDataMap.put(attributeData.getName(), attributeData);
            this.dirtyAttributeDataName.add(attributeData.getName());
        }

        public AttributeData getAttributeData(String attributeName) {
            return attributeDataMap.get(attributeName);
        }

        public List<AttributeData> pushDirtyAttributeData() {
            List<AttributeData> attributeDataList = new ArrayList<>(dirtyAttributeDataName.size());
            this.dirtyAttributeDataName.forEach(dirtyName -> attributeDataList.add(attributeDataMap.get(dirtyName)));
            this.dirtyAttributeDataName.clear();
            return Collections.unmodifiableList(attributeDataList);
        }
    }

    private final AttributeDataList attributeDataList = new AttributeDataList();

    public Entity(long runtimeEntityId) {
        this(runtimeEntityId, null);
    }

    public Entity(long runtimeEntityId, String identifier) {
        this.runtimeEntityId = runtimeEntityId;
        this.uniqueEntityId = UUID.randomUUID().getLeastSignificantBits();
        this.identifier = identifier;
        this.metadata = new EntityDataMap();
    }

    public void copy(Entity other) {
        this.position = other.position;
        this.motion = other.motion;
        this.rotation = other.rotation;
        this.bodyRotation = other.bodyRotation;
        this.metadata = other.metadata;
        this.onGround = other.onGround;
        this.attributeDataList.dirtyAttributeDataName.clear();
        this.attributeDataList.attributeDataMap.clear();
        this.attributeDataList.attributeDataMap.putAll(other.attributeDataList.attributeDataMap);
        this.attributeDataList.dirtyAttributeDataName.addAll(other.attributeDataList.dirtyAttributeDataName);
    }

    public void spawn(BedrockClientConnection connection) {
        AddEntityPacket addEntityPacket = new AddEntityPacket();
        addEntityPacket.setRuntimeEntityId(this.runtimeEntityId);
        addEntityPacket.setUniqueEntityId(this.uniqueEntityId);
        addEntityPacket.setPosition(this.position);
        addEntityPacket.setRotation(Vector2f.from(this.rotation));
        addEntityPacket.setMotion(this.motion);
        addEntityPacket.setHeadRotation(this.rotation.getZ());
        addEntityPacket.setBodyRotation(this.bodyRotation);
        addEntityPacket.setMetadata(this.metadata);
        addEntityPacket.setAttributes(this.attributeDataList.pushDirtyAttributeData());
        addEntityPacket.setIdentifier(this.identifier);
        connection.getSession().sendPacket(addEntityPacket);
    }

    public void sendMetadata(BedrockClientConnection connection) {
        SetEntityDataPacket setEntityDataPacket = new SetEntityDataPacket();
        setEntityDataPacket.setMetadata(this.metadata);
        //setEntityDataPacket.setProperties();
        //setEntityDataPacket.setTick();
        setEntityDataPacket.setRuntimeEntityId(this.runtimeEntityId);
        connection.getSession().sendPacket(setEntityDataPacket);
    }

    public void sendAttribute(BedrockClientConnection connection) {
        UpdateAttributesPacket updateAttributesPacket = new UpdateAttributesPacket();
        updateAttributesPacket.setAttributes(this.attributeDataList.pushDirtyAttributeData());
        updateAttributesPacket.setRuntimeEntityId(this.runtimeEntityId);
        connection.getSession().sendPacket(updateAttributesPacket);
    }

    public void sendEquipment(BedrockClientConnection connection, int containerId, ItemData itemData) {
        MobEquipmentPacket mobEquipmentPacket = new MobEquipmentPacket();
        mobEquipmentPacket.setRuntimeEntityId(this.runtimeEntityId);
        mobEquipmentPacket.setContainerId(containerId);
        mobEquipmentPacket.setItem(itemData);
        mobEquipmentPacket.setHotbarSlot(-1);
        mobEquipmentPacket.setInventorySlot(0);
        connection.getSession().sendPacket(mobEquipmentPacket);
    }

    public void sendArmorEquipment(
            BedrockClientConnection connection,
            ItemData helmet,
            ItemData chestplate,
            ItemData leggings,
            ItemData boots,
            ItemData body
    ) {
        MobArmorEquipmentPacket mobArmorEquipmentPacket = new MobArmorEquipmentPacket();
        mobArmorEquipmentPacket.setHelmet(helmet);
        mobArmorEquipmentPacket.setChestplate(chestplate);
        mobArmorEquipmentPacket.setLeggings(leggings);
        mobArmorEquipmentPacket.setBoots(boots);
        mobArmorEquipmentPacket.setBody(body);
        mobArmorEquipmentPacket.setRuntimeEntityId(this.runtimeEntityId);
        connection.getSession().sendPacket(mobArmorEquipmentPacket);
    }

    public void despawn(BedrockClientConnection connection) {
        RemoveEntityPacket removeEntityPacket = new RemoveEntityPacket();
        removeEntityPacket.setUniqueEntityId(this.uniqueEntityId);
        connection.getSession().sendPacket(removeEntityPacket);
    }

    public void moveTo(BedrockClientConnection connection, Vector3f position, Vector3f rotation, boolean mustTeleport) {
        MoveEntityAbsolutePacket movePlayerPacket = new MoveEntityAbsolutePacket();
        movePlayerPacket.setRuntimeEntityId(this.runtimeEntityId);
        movePlayerPacket.setTeleported(mustTeleport);
        movePlayerPacket.setPosition(position);
        movePlayerPacket.setRotation(rotation);
        movePlayerPacket.setOnGround(this.onGround);
        connection.getSession().sendPacket(movePlayerPacket);

        this.position = position;
        this.rotation = rotation;
    }

    public void setHealth(float health) {
        AttributeData healthAttribute = new AttributeData(
                "minecraft:health", // Attribute name
                0.0f,               // Minimum value
                100f,          // Maximum value (e.g., 20.0f = 10 hearts)
                health,      // Current health value
                100f           // Default value
        );
        this.attributeDataList.setAttributeData(healthAttribute);
    }

    public float getHealth() {
        if (this.attributeDataList.getAttributeData("minecraft:health") == null) this.setHealth(100);
        return this.attributeDataList.getAttributeData("minecraft:health").getValue();
    }

}
