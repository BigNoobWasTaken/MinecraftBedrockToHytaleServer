package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.interface_;

import com.hypixel.hytale.protocol.packets.interface_.AddToServerPlayerList;
import com.hypixel.hytale.protocol.packets.interface_.ServerPlayerListPlayer;
import com.hypixel.hytale.server.core.modules.entity.tracker.NetworkId;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;

import java.awt.*;

public class AddToServerPlayerListHandler implements PacketHandler<AddToServerPlayerList> {
    @Override
    public void handle(AddToServerPlayerList packet, BedrockClientConnection connection) {
        PlayerListPacket playerListPacket = new PlayerListPacket();
        for (ServerPlayerListPlayer player: packet.players) {
            PlayerListPacket.Entry entry = new PlayerListPacket.Entry(player.uuid);

            PlayerRef playerRef = Universe.get().getPlayer(player.uuid);
            if (playerRef == null || !playerRef.isValid()) continue;
//            Ref<EntityStore> entityRef = playerRef.getReference();
//            if (entityRef == null || !entityRef.isValid()) continue;
//
//            Store<EntityStore> entityStore = entityRef.getStore();

            NetworkId networkId = playerRef.getComponentConcurrent(NetworkId.getComponentType());
            if (networkId == null) continue;

            entry.setEntityId(networkId.getId());
            entry.setName(player.username);
            entry.setXuid("");

            entry.setAction(PlayerListPacket.Action.ADD);
            entry.setPlatformChatId("");
            entry.setColor(Color.WHITE);
            playerListPacket.getEntries().add(entry);
        }
        connection.getSession().sendPacket(playerListPacket);
    }
}
