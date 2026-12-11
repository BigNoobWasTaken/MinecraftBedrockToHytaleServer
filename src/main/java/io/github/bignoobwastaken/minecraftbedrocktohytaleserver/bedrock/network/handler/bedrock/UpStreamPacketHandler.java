package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.common.PacketSignal;

import java.util.*;

public class UpStreamPacketHandler extends LoggingPacketHandler {
    private boolean finishedResourcePackSending = false;
    private boolean sentResourcePackStack = false;
    private final Deque<String> packsToSend = new ArrayDeque<>();
    private final Map<UUID, BitSet> sentChunks = new HashMap<>();
    private final Set<String> requestedPacks = new HashSet<>();

//    private final ExecutorService workerPool = Executors.newFixedThreadPool(16);
//    private final Consumer<SubChunkRequestPacket> sendChunkFuture = packet ->
//            workerPool.submit(() ->BedrockServerPacketHandlerRegistry.INSTANCE.handlePacket(packet, this.getConnection()));

    public UpStreamPacketHandler(BedrockClientConnection connection) {
        super(connection);
    }

    @Override
    protected PacketSignal defaultHandler(BedrockPacket packet) {
        BedrockServerPacketHandlerRegistry.INSTANCE.handlePacket(packet, this.getConnection());
        return super.defaultHandler(packet);
    }

    /**
     * Starts the resource pack phase, once {@link LoginPacketHandler} has finished the login.
     */
    void sendResourcePacksInfo() {

        ResourcePacksInfoPacket resourcePacksInfo = new ResourcePacksInfoPacket();
        resourcePacksInfo.setWorldTemplateId(new UUID(0,0));
        resourcePacksInfo.setWorldTemplateVersion("");
        resourcePacksInfo.setForcedToAccept(false);
        this.getConnection().getSession().sendPacket(resourcePacksInfo);
    }

    @Override
    public PacketSignal handle(ResourcePackClientResponsePacket packet) {
        if (!this.getConnection().getSession().isConnected()) {
            return PacketSignal.HANDLED;
        }

        if (finishedResourcePackSending) {
            this.getConnection().getSession().disconnect("Illegal duplicate resource pack response packet received!");
            return PacketSignal.HANDLED;
        }

        switch (packet.getStatus()) {
            case COMPLETED -> {
                finishedResourcePackSending = true;
                this.getConnection().createHytalePlayer();
            }
            case SEND_PACKS -> {
                // Bedrock clients can send empty "send_packs" responses, in which case we shouldn't send anything back
                if (!packet.getPackIds().isEmpty()) {
                    // Each pack is sent once, and no more can be asked for than were offered
                    boolean added = false;
                    for (String id : packet.getPackIds()) {
                        /*
                        if (requestedPacks.size() >= resourcePackLoadEvent.getPacks().size()) {
                            break;
                        }
                         */
                        if (requestedPacks.add(id)) {
                            packsToSend.add(id);
                            added = true;
                        }
                    }
                    if (added) {
                        //sendPackDataInfo(packsToSend.pop());
                    }
                    return PacketSignal.HANDLED;
                }
            }
            case HAVE_ALL_PACKS -> {
                // Only needed once
                if (!sentResourcePackStack) {
                    sentResourcePackStack = true;

                    ResourcePackStackPacket stackPacket = new ResourcePackStackPacket();
                    stackPacket.setExperimentsPreviouslyToggled(false);
                    stackPacket.setForcedToAccept(false); // Leaving this as false allows the player to choose to download or not
                    stackPacket.setGameVersion("*");
                    //stackPacket.getResourcePacks().addAll(this.resourcePackLoadEvent.orderedPacks());

                    this.getConnection().getSession().sendPacket(stackPacket);
                }
            }
            case REFUSED -> this.getConnection().getSession().disconnect("disconnectionScreen.resourcePack");
            default -> {
                //GeyserImpl.getInstance().getLogger().debug("received unknown status packet: " + packet);
                this.getConnection().getSession().disconnect("disconnectionScreen.resourcePack");
            }
        }

        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(PacketViolationWarningPacket packet) {
        System.out.println(packet.getContext());
        return super.handle(packet);
    }

//    @Override
//    public PacketSignal handle(SubChunkRequestPacket packet) {
//        sendChunkFuture.accept(packet);
//        return PacketSignal.HANDLED;
//    }
}
