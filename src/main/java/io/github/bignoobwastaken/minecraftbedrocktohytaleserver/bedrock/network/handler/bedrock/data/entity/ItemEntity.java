package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.AddItemEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.TakeItemEntityPacket;

public class ItemEntity extends Entity {
    private final ItemData item;

    public ItemEntity(long runtimeEntityId, ItemData item) {
        super(runtimeEntityId, "minecraft:item");
        this.item = item;
    }

    @Override
    public void spawn(BedrockClientConnection connection) {
        AddItemEntityPacket addItemEntityPacket = new AddItemEntityPacket();
        addItemEntityPacket.setUniqueEntityId(this.getUniqueEntityId());
        addItemEntityPacket.setRuntimeEntityId(this.getRuntimeEntityId());
        addItemEntityPacket.setPosition(this.getPosition());
        addItemEntityPacket.setMotion(this.getMotion());
        addItemEntityPacket.setMetadata(this.getMetadata());
        addItemEntityPacket.setItemInHand(this.item);
        connection.getSession().sendPacket(addItemEntityPacket);
    }

    public void take(BedrockClientConnection connection, long takerId) {
        TakeItemEntityPacket takeItemEntityPacket = new TakeItemEntityPacket();
        takeItemEntityPacket.setItemRuntimeEntityId(this.getRuntimeEntityId());
        takeItemEntityPacket.setRuntimeEntityId(takerId);
        connection.getSession().sendPacket(takeItemEntityPacket);
    }
}
