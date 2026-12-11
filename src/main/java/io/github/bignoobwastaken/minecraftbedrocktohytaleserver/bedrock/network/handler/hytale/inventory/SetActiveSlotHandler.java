package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.inventory;

import com.hypixel.hytale.protocol.packets.inventory.SetActiveSlot;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId;
import org.cloudburstmc.protocol.bedrock.packet.PlayerHotbarPacket;

public class SetActiveSlotHandler implements PacketHandler<SetActiveSlot> {
    private final static int INVENTORY_HOTBAR_SECTION_ID = -1;

    @Override
    public void handle(SetActiveSlot packet, BedrockClientConnection connection) {
        if (packet.inventorySectionId != INVENTORY_HOTBAR_SECTION_ID) return;

        PlayerHotbarPacket playerHotbarPacket = new PlayerHotbarPacket();
        playerHotbarPacket.setContainerId(ContainerId.INVENTORY);
        playerHotbarPacket.setSelectedHotbarSlot(packet.activeSlot);
        playerHotbarPacket.setSelectHotbarSlot(true);
        connection.getSession().sendPacket(playerHotbarPacket);
    }
}
