package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.interface_;

import com.hypixel.hytale.protocol.packets.interface_.RemoveFromServerPlayerList;
import com.hypixel.hytale.server.core.modules.entity.tracker.NetworkId;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;

import java.awt.*;
import java.util.UUID;

public class RemoveFromServerPlayerListHandler implements PacketHandler<RemoveFromServerPlayerList> {
    @Override
    public void handle(RemoveFromServerPlayerList packet, BedrockClientConnection connection) {
        PlayerListPacket playerListPacket = new PlayerListPacket();
        for (UUID uuid: packet.players) {
            PlayerListPacket.Entry entry = new PlayerListPacket.Entry(uuid);

            PlayerRef playerRef = Universe.get().getPlayer(uuid);
            if (playerRef == null || !playerRef.isValid()) continue;
//            Ref<EntityStore> entityRef = playerRef.getReference();
//            if (entityRef == null || !entityRef.isValid()) continue;
//
//            Store<EntityStore> entityStore = entityRef.getStore();

            NetworkId networkId = playerRef.getComponentConcurrent(NetworkId.getComponentType());
            if (networkId == null) continue;

            entry.setEntityId(networkId.getId());
            entry.setName(playerRef.getUsername());
            entry.setXuid("");

            entry.setAction(PlayerListPacket.Action.REMOVE);
            entry.setPlatformChatId("");
            entry.setColor(Color.WHITE);
            playerListPacket.getEntries().add(entry);
        }
        connection.getSession().sendPacket(playerListPacket);
    }
}
