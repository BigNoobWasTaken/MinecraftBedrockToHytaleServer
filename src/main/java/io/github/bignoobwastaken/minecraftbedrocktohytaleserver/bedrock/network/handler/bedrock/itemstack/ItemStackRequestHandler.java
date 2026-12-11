package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.itemstack;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.entity.LivingEntity;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.manager.inventory.InventoryManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseContainer;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseStatus;
import org.cloudburstmc.protocol.bedrock.packet.ItemStackRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.ItemStackResponsePacket;

import java.util.ArrayList;
import java.util.List;

public class ItemStackRequestHandler implements PacketHandler<ItemStackRequestPacket> {
    @Override
    public void handle(ItemStackRequestPacket packet, BedrockClientConnection connection) {
        PlayerRef playerRef = connection.getPlayerRef();
        if (playerRef == null) return;

        Ref<EntityStore> entityRef = playerRef.getReference();
        assert entityRef != null;
        Store<EntityStore> store = entityRef.getStore();
        store.getExternalData().getWorld().execute(() -> {
            LivingEntity entity = store.getComponent(entityRef, Player.getComponentType());
            if (entity == null) return;

            ItemStackResponsePacket itemStackResponsePacket = new ItemStackResponsePacket();
            for (ItemStackRequest request: packet.getRequests()) {
                List<ItemStackResponseContainer> responseContainerList = new ArrayList<>();
                for (ItemStackRequestAction requestAction: request.getActions()) {
                    List<ItemStackResponseContainer> a = InventoryManager.INSTANCE.handleData(connection, store, entityRef, requestAction);
                    if (a != null) responseContainerList.addAll(a);
                }
                ItemStackResponse response = new ItemStackResponse(ItemStackResponseStatus.OK, request.getRequestId(), responseContainerList);
                itemStackResponsePacket.getEntries().add(response);
            }
            connection.getSession().sendPacket(itemStackResponsePacket);
        });
    }
}
