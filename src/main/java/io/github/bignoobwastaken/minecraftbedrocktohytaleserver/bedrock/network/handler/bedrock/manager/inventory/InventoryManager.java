package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.manager.inventory;

import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.packets.inventory.DropItemStack;
import com.hypixel.hytale.protocol.packets.inventory.MoveItemStack;
import com.hypixel.hytale.protocol.packets.inventory.UpdatePlayerInventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.HytaleClientPacketHandlerRegistry;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.ClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.manager.other.inventory.InventoryCursor;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.manager.other.inventory.InventoryManagerImpl;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.DropAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.SwapAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.TransferItemStackRequestAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseContainer;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseSlot;

import java.util.Collections;
import java.util.List;

public class InventoryManager extends InventoryManagerImpl {
    public static InventoryManager INSTANCE = new InventoryManager();

    private InventoryManager() {}

    @Override
    protected void handlePacket(UpdatePlayerInventory packet, ClientConnection<?, ?, ?, ?> connection) {
        if (connection instanceof BedrockClientConnection connection1)
            HytaleClientPacketHandlerRegistry.INSTANCE.handlePacket(packet, connection1);
    }

    public List<ItemStackResponseContainer> handleData(BedrockClientConnection connection, ComponentAccessor<EntityStore> store, Ref<EntityStore> ref, ItemStackRequestAction action) {
        return switch (action) {
            case TransferItemStackRequestAction action1 -> handleTransferAction(connection, store, ref, action1);
            case SwapAction action1 -> handleSwapAction(connection, store, ref, action1);
            case DropAction action1 -> handleDropAction(connection, store, ref, action1);
            default -> null; // temporary not implemented
        };
    }

    private List<ItemStackResponseContainer> moveToCursor(BedrockClientConnection connection, ComponentAccessor<EntityStore> store, Ref<EntityStore> ref, TransferItemStackRequestAction action) {
        InventoryCursor cursor = connection.getCursor();

        HytaleSlot hytaleSlotSource = mcSlotToHytale(action.getSource());

        if (hytaleSlotSource == null || action.getDestination().getContainerName().getContainer() != ContainerSlotType.CURSOR) {
            resyncInventory(connection, store, ref);
            return null;
        }

        ItemContainer containerSource = getSectionById(store, ref, hytaleSlotSource.sectionId());
        if (containerSource == null) return null;

        ItemStack slotItemSource = containerSource.getItemStack((short) hytaleSlotSource.slotId());

        boolean slotEmptySource = isHytaleItemEmpty(slotItemSource);
        boolean cursorEmpty = cursor.heldItem == null;

        if (!cursorEmpty) return null;
        if (slotEmptySource) return null;
        cursor.heldItem = slotItemSource.withQuantity(action.getCount());
        cursor.lastClickedSection = hytaleSlotSource.sectionId();
        cursor.lastClickedSlot = hytaleSlotSource.slotId();
        cursor.itemSlot = action.getSource().getSlot();
        return sendThis(action, slotItemSource, cursor.heldItem);
    }

    private List<ItemStackResponseContainer> moveFromCursor(BedrockClientConnection connection, ComponentAccessor<EntityStore> store, Ref<EntityStore> ref, TransferItemStackRequestAction action) {
        InventoryCursor cursor = connection.getCursor();

        HytaleSlot hytaleSlotDestination = mcSlotToHytale(action.getDestination());

        if (hytaleSlotDestination == null || action.getSource().getContainerName().getContainer() != ContainerSlotType.CURSOR) {
            resyncInventory(connection, store, ref);
            return null;
        }

        ItemContainer containerDestination = getSectionById(store, ref, hytaleSlotDestination.sectionId());
        if (containerDestination == null) return null;

        ItemStack slotItemDestination = containerDestination.getItemStack((short) hytaleSlotDestination.slotId());

        boolean slotEmptyDestination = isHytaleItemEmpty(slotItemDestination);
        boolean cursorEmpty = cursor.heldItem == null;

        ItemStack heldPastItem = null;

        if (cursorEmpty) return null;
        if (slotEmptyDestination) {
            MoveItemStack movePacket = new MoveItemStack(
                    cursor.lastClickedSection, cursor.lastClickedSlot,
                    cursor.heldItem.getQuantity(),
                    hytaleSlotDestination.sectionId(), hytaleSlotDestination.slotId()
            );
            connection.getHytaleChannel().sendPacket(movePacket);
            heldPastItem = cursor.heldItem;
            clearCursor(cursor);
        } else {
            boolean sameType = cursor.heldItem.getItemId().equals(slotItemDestination.getItemId());
            if (sameType) {
                int total = cursor.heldItem.getQuantity() + slotItemDestination.getQuantity();
                int maxStack = cursor.heldItem.getItem().getMaxStack();

                if (total <= maxStack) {
                    MoveItemStack movePacket = new MoveItemStack(
                            cursor.lastClickedSection, cursor.lastClickedSlot,
                            cursor.heldItem.getQuantity(),
                            hytaleSlotDestination.sectionId(), hytaleSlotDestination.slotId()
                    );
                    connection.getHytaleChannel().sendPacket(movePacket);
                    heldPastItem = cursor.heldItem;
                    clearCursor(cursor);
                } else {
                    int canMove = maxStack - slotItemDestination.getQuantity();
                    if (canMove > 0) {
                        MoveItemStack movePacket = new MoveItemStack(
                                cursor.lastClickedSection, cursor.lastClickedSlot,
                                canMove,
                                hytaleSlotDestination.sectionId(), hytaleSlotDestination.slotId()
                        );
                        connection.getHytaleChannel().sendPacket(movePacket);
                        heldPastItem = cursor.heldItem;
                        cursor.heldItem = cursor.heldItem.withQuantity(cursor.heldItem.getQuantity() - canMove);
                    }
                }
            } else {
                MoveItemStack movePacket = new MoveItemStack(
                        cursor.lastClickedSection, cursor.lastClickedSlot,
                        cursor.heldItem.getQuantity(),
                        hytaleSlotDestination.sectionId(), hytaleSlotDestination.slotId()
                );
                connection.getHytaleChannel().sendPacket(movePacket);

                heldPastItem = cursor.heldItem;
                cursor.heldItem = slotItemDestination;
                if (cursor.itemSlot < 0) cursor.itemSlot = action.getDestination().getSlot();
            }
        }

        return (heldPastItem == null) ? null : sendThis(action, heldPastItem, slotItemDestination);
    }

    private List<ItemStackResponseContainer> moveToCursor(BedrockClientConnection connection, ComponentAccessor<EntityStore> store, Ref<EntityStore> ref, SwapAction action) {
        InventoryCursor cursor = connection.getCursor();

        HytaleSlot hytaleSlotSource = mcSlotToHytale(action.getSource());

        if (hytaleSlotSource == null || action.getDestination().getContainerName().getContainer() != ContainerSlotType.CURSOR) {
            resyncInventory(connection, store, ref);
            return null;
        }

        ItemContainer containerSource = getSectionById(store, ref, hytaleSlotSource.sectionId());
        if (containerSource == null) return null;

        ItemStack slotItemSource = containerSource.getItemStack((short) hytaleSlotSource.slotId());

        boolean slotEmptySource = isHytaleItemEmpty(slotItemSource);
        boolean cursorEmpty = cursor.heldItem == null;

        if (!cursorEmpty) return null;
        if (slotEmptySource) return null;
        cursor.heldItem = slotItemSource;
        cursor.lastClickedSection = hytaleSlotSource.sectionId();
        cursor.lastClickedSlot = hytaleSlotSource.slotId();
        cursor.itemSlot = action.getSource().getSlot();
        return sendThis(action, slotItemSource, cursor.heldItem);
    }

    private List<ItemStackResponseContainer> moveFromCursor(BedrockClientConnection connection, ComponentAccessor<EntityStore> store, Ref<EntityStore> ref, SwapAction action) {
        InventoryCursor cursor = connection.getCursor();

        HytaleSlot hytaleSlotDestination = mcSlotToHytale(action.getDestination());

        if (hytaleSlotDestination == null || action.getSource().getContainerName().getContainer() != ContainerSlotType.CURSOR) {
            resyncInventory(connection, store, ref);
            return null;
        }

        ItemContainer containerDestination = getSectionById(store, ref, hytaleSlotDestination.sectionId());
        if (containerDestination == null) return null;

        ItemStack slotItemDestination = containerDestination.getItemStack((short) hytaleSlotDestination.slotId());

        boolean slotEmptyDestination = isHytaleItemEmpty(slotItemDestination);
        boolean cursorEmpty = cursor.heldItem == null;

        ItemStack heldPastItem = null;

        if (cursorEmpty) return null;
        if (slotEmptyDestination) {
            MoveItemStack movePacket = new MoveItemStack(
                    cursor.lastClickedSection, cursor.lastClickedSlot,
                    cursor.heldItem.getQuantity(),
                    hytaleSlotDestination.sectionId(), hytaleSlotDestination.slotId()
            );
            connection.getHytaleChannel().sendPacket(movePacket);
            heldPastItem = cursor.heldItem;
            clearCursor(cursor);
        } else {
            boolean sameType = cursor.heldItem.getItemId().equals(slotItemDestination.getItemId());
            if (sameType) {
                int total = cursor.heldItem.getQuantity() + slotItemDestination.getQuantity();
                int maxStack = cursor.heldItem.getItem().getMaxStack();

                if (total <= maxStack) {
                    MoveItemStack movePacket = new MoveItemStack(
                            cursor.lastClickedSection, cursor.lastClickedSlot,
                            cursor.heldItem.getQuantity(),
                            hytaleSlotDestination.sectionId(), hytaleSlotDestination.slotId()
                    );
                    connection.getHytaleChannel().sendPacket(movePacket);
                    heldPastItem = cursor.heldItem;
                    clearCursor(cursor);
                } else {
                    int canMove = maxStack - slotItemDestination.getQuantity();
                    if (canMove > 0) {
                        MoveItemStack movePacket = new MoveItemStack(
                                cursor.lastClickedSection, cursor.lastClickedSlot,
                                canMove,
                                hytaleSlotDestination.sectionId(), hytaleSlotDestination.slotId()
                        );
                        connection.getHytaleChannel().sendPacket(movePacket);
                        heldPastItem = cursor.heldItem;
                        cursor.heldItem = cursor.heldItem.withQuantity(cursor.heldItem.getQuantity() - canMove);
                    }
                }
            } else {
                MoveItemStack movePacket = new MoveItemStack(
                        cursor.lastClickedSection, cursor.lastClickedSlot,
                        cursor.heldItem.getQuantity(),
                        hytaleSlotDestination.sectionId(), hytaleSlotDestination.slotId()
                );
                connection.getHytaleChannel().sendPacket(movePacket);

                heldPastItem = cursor.heldItem;
                cursor.heldItem = slotItemDestination;
                if (cursor.itemSlot < 0) cursor.itemSlot = action.getDestination().getSlot();
            }
        }

        return (heldPastItem == null) ? null : sendThis(action, heldPastItem, slotItemDestination);
    }

    private List<ItemStackResponseContainer> handleTransferAction(BedrockClientConnection connection, ComponentAccessor<EntityStore> store, Ref<EntityStore> ref, TransferItemStackRequestAction action) {
        //System.out.println("Transfer item from " + action.getSource().getContainerName().getContainer().name() + " to " + action.getDestination().getContainerName().getContainer().name());
        HytaleSlot hytaleSlotSource = mcSlotToHytale(action.getSource());
        HytaleSlot hytaleSlotDestination = mcSlotToHytale(action.getDestination());

        if (hytaleSlotSource == null && hytaleSlotDestination == null) {
            resyncInventory(connection, store, ref);
            return null;
        } else {
            if (hytaleSlotSource == null) return moveFromCursor(connection, store, ref, action);
            if (hytaleSlotDestination == null) return moveToCursor(connection, store, ref, action);
        }

        MoveItemStack movePacket = new MoveItemStack(
                hytaleSlotSource.sectionId(), hytaleSlotSource.slotId(),
                action.getCount(),
                hytaleSlotDestination.sectionId(), hytaleSlotDestination.slotId()
        );
        connection.getHytaleChannel().sendPacket(movePacket);

        return null;
    }

    private List<ItemStackResponseContainer> handleSwapAction(BedrockClientConnection connection, ComponentAccessor<EntityStore> store, Ref<EntityStore> ref, SwapAction action) {
        HytaleSlot hytaleSlotSource = mcSlotToHytale(action.getSource());
        HytaleSlot hytaleSlotDestination = mcSlotToHytale(action.getDestination());

        if (hytaleSlotSource == null && hytaleSlotDestination == null) {
            resyncInventory(connection, store, ref);
            return null;
        } else {
            if (hytaleSlotSource == null) return moveFromCursor(connection, store, ref, action);
            if (hytaleSlotDestination == null) return moveToCursor(connection, store, ref, action);
        }

        MoveItemStack movePacket = new MoveItemStack(
                hytaleSlotSource.sectionId(), hytaleSlotSource.slotId(),
                1,
                hytaleSlotDestination.sectionId(), hytaleSlotDestination.slotId()
        );
        connection.getHytaleChannel().sendPacket(movePacket);

        return null;
    }

    private static List<ItemStackResponseContainer> sendThis(TransferItemStackRequestAction action, ItemStack slotItemSource, ItemStack slotItemDestination) {
        ItemStackResponseSlot responseSlotSource = !isHytaleItemEmpty(slotItemDestination) ? new ItemStackResponseSlot(
                action.getSource().getSlot(),
                action.getSource().getSlot(),
                slotItemDestination.getQuantity(),
                action.getSource().getStackNetworkId(),
                slotItemDestination.getItemId(),
                slotItemDestination.getQualityIndex(),
                slotItemDestination.getItemId()
        ): new ItemStackResponseSlot(
                action.getSource().getSlot(),
                action.getSource().getSlot(),
                0,
                action.getSource().getStackNetworkId(),
                "",
                0,
                ""
        );

        ItemStackResponseSlot responseSlotDestination = new ItemStackResponseSlot(
                action.getDestination().getSlot(),
                action.getDestination().getSlot(),
                slotItemSource.getQuantity(),
                action.getSource().getStackNetworkId(),
                slotItemSource.getItemId(),
                slotItemSource.getQualityIndex(),
                slotItemSource.getItemId()
        );

        return  (action.getSource().getContainerName() == action.getDestination().getContainerName()) ?
                Collections.singletonList(new ItemStackResponseContainer(action.getSource().getContainerName().getContainer(), List.of(responseSlotSource, responseSlotDestination), action.getSource().getContainerName())) :
                List.of(
                        new ItemStackResponseContainer(action.getSource().getContainerName().getContainer(), Collections.singletonList(responseSlotSource), action.getSource().getContainerName()),
                        new ItemStackResponseContainer(action.getDestination().getContainerName().getContainer(), Collections.singletonList(responseSlotDestination), action.getDestination().getContainerName())
                );
    }

    private static List<ItemStackResponseContainer> sendThis(SwapAction action, ItemStack slotItemSource, ItemStack slotItemDestination) {
        ItemStackResponseSlot responseSlotSource = !isHytaleItemEmpty(slotItemDestination) ? new ItemStackResponseSlot(
                action.getSource().getSlot(),
                action.getSource().getSlot(),
                slotItemDestination.getQuantity(),
                action.getSource().getStackNetworkId(),
                slotItemDestination.getItemId(),
                slotItemDestination.getQualityIndex(),
                slotItemDestination.getItemId()
        ): new ItemStackResponseSlot(
                action.getSource().getSlot(),
                action.getSource().getSlot(),
                0,
                action.getSource().getStackNetworkId(),
                "",
                0,
                ""
        );

        ItemStackResponseSlot responseSlotDestination = new ItemStackResponseSlot(
                action.getDestination().getSlot(),
                action.getDestination().getSlot(),
                slotItemSource.getQuantity(),
                action.getSource().getStackNetworkId(),
                slotItemSource.getItemId(),
                slotItemSource.getQualityIndex(),
                slotItemSource.getItemId()
        );

        return  (action.getSource().getContainerName() == action.getDestination().getContainerName()) ?
                Collections.singletonList(new ItemStackResponseContainer(action.getSource().getContainerName().getContainer(), List.of(responseSlotSource, responseSlotDestination), action.getSource().getContainerName())) :
                List.of(
                        new ItemStackResponseContainer(action.getSource().getContainerName().getContainer(), Collections.singletonList(responseSlotSource), action.getSource().getContainerName()),
                        new ItemStackResponseContainer(action.getDestination().getContainerName().getContainer(), Collections.singletonList(responseSlotDestination), action.getDestination().getContainerName())
                );
    }

    private List<ItemStackResponseContainer> handleDropAction(BedrockClientConnection connection, ComponentAccessor<EntityStore> store, Ref<EntityStore> ref, DropAction action) {
        if (action.getSource().getContainerName().getContainer() == ContainerSlotType.CURSOR) return handleCursorDropAction(connection, store, ref, action);

        HytaleSlot hytaleSlot = mcSlotToHytale(action.getSource());
        if (hytaleSlot == null) {
            resyncInventory(connection, store, ref);
            return null;
        }

        ItemContainer container = getSectionById(store, ref, hytaleSlot.sectionId());
        if (container == null) return null;

        ItemStack item = container.getItemStack((short) hytaleSlot.slotId());
        if (item == null || item.isEmpty()) {
            resyncInventory(connection, store, ref);
            return null;
        }
        DropItemStack packet = new DropItemStack(hytaleSlot.sectionId(), hytaleSlot.slotId(), action.getCount());
        connection.getHytaleChannel().sendPacket(packet);

        ItemStack itemStack1 = item.withQuantity(item.getQuantity() - action.getCount());
        ItemStackResponseSlot responseSlot = new ItemStackResponseSlot(
                action.getSource().getSlot(),
                action.getSource().getSlot(),
                itemStack1 == null ? 0 : itemStack1.getQuantity(),
                action.getSource().getStackNetworkId(),
                item.getItemId(),
                item.getQuantity(),
                item.getItemId()
        );

        return Collections.singletonList(new ItemStackResponseContainer(
                action.getSource().getContainerName().getContainer(),
                Collections.singletonList(responseSlot),
                action.getSource().getContainerName()
        ));
    }

    private List<ItemStackResponseContainer> handleCursorDropAction(BedrockClientConnection connection, ComponentAccessor<EntityStore> store, Ref<EntityStore> ref, DropAction action) {

        InventoryCursor cursor = connection.getCursor();

        ItemContainer container = getSectionById(store, ref, cursor.lastClickedSection);
        if (container == null) return null;

        ItemStack item = container.getItemStack((short) cursor.lastClickedSlot);
        if (item == null || item.isEmpty()) {
            resyncInventory(connection, store, ref);
            return null;
        }
        DropItemStack packet = new DropItemStack(cursor.lastClickedSection, cursor.lastClickedSlot, action.getCount());
        connection.getHytaleChannel().sendPacket(packet);

        ItemStackResponseSlot responseSlot = new ItemStackResponseSlot(
                action.getSource().getSlot(),
                action.getSource().getSlot(),
                0,
                action.getSource().getStackNetworkId(),
                item.getItemId(),
                item.getQuantity(),
                item.getItemId()
        );

        clearCursor(cursor);

        return Collections.singletonList(new ItemStackResponseContainer(
                action.getSource().getContainerName().getContainer(),
                Collections.singletonList(responseSlot),
                action.getSource().getContainerName()
        ));
    }

    private static HytaleSlot mcSlotToHytale(ItemStackRequestSlotData mcItemStack) {
        switch (mcItemStack.getContainerName().getContainer()) {
            case INVENTORY:
                if (mcItemStack.getSlot() >= 0 && mcItemStack.getSlot() <= 8)
                    return newHytaleSlot(-1, mcItemStack.getSlot());
                else if (mcItemStack.getSlot() >= 9 && mcItemStack.getSlot() <= 35)
                    return newHytaleSlot(-2, mcItemStack.getSlot() - 9);
                else
                    return null;
            case HOTBAR:
                return newHytaleSlot(-1, mcItemStack.getSlot());
            case ARMOR:
                int newSlot = switch (mcItemStack.getSlot()) {
                    case 3 -> 2;
                    case 2 -> 3;
                    default -> mcItemStack.getSlot();
                };
                return newHytaleSlot(-3, newSlot);
            case OFFHAND:
                return newHytaleSlot(-5, mcItemStack.getSlot());
            case DYNAMIC_CONTAINER:
                return newHytaleSlot(mcItemStack.getContainerName().getDynamicId(), mcItemStack.getSlot());
            default:
                return null;
        }
    }
}
