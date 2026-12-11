package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player;

import com.hypixel.hytale.protocol.Direction;
import com.hypixel.hytale.protocol.ToClientPacket;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.MappingRegistry;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry.HytaleToBedrockRegistries;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.Chunk;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.ChunkSection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.palette.DataPalette;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.chunk.palette.EmptyPalette;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity.Entity;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity.PlayerEntity;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.gui.ContainerGui;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.ClientConnection;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.HytaleClientPacketHandlerRegistry;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.nethernet.NetherNetPeer;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.util.JsonUtils;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.chunk.ChunkCoordIntPair;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.manager.other.blockbreak.BlockBreakManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.manager.other.blockbreak.BlockBreakTracker;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.manager.other.use.UseManager;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.util.HytaleUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import lombok.Getter;
import lombok.Setter;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.BedrockServerSession;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthType;
import org.cloudburstmc.protocol.bedrock.data.auth.CertificateChainPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.TokenPayload;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.bedrock.util.ChainValidationResult;
import org.cloudburstmc.protocol.bedrock.util.EncryptionUtils;
import org.jose4j.jwt.consumer.InvalidJwtException;
import org.jose4j.lang.JoseException;

import javax.crypto.SecretKey;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.util.*;

@Getter
@Setter
public class BedrockClientConnection extends ClientConnection<ChunkSection, Chunk, Entity, ContainerGui> {
    public static final double Y_POS_DIFF = 1.62001;

    private long clientTick;

    private final BedrockServerSession session;

    private String token;
    private List<String> certChainData;
    private BedrockClientData clientData;
    private ChainValidationResult.IdentityData extraData;

    private int networkId;

    private Vector3f nextRespawnPos = null;

    private final Map<Vector3i, Long> blockDamaged = new HashMap<>();

    private final UseManager useManager = new UseManager() {
        @Override
        public void animate() {
            AnimatePacket animatePacket = new AnimatePacket();
            animatePacket.setAction(AnimatePacket.Action.CRITICAL_HIT);
            animatePacket.setRuntimeEntityId(BedrockClientConnection.this.getNetworkId());
            BedrockClientConnection.this.getSession().sendPacket(animatePacket);
        }
    };

    private final BlockBreakManager blockBreakManager = new BlockBreakManager(this) {
        private static final BlockDefinition MINECRAFT_AIR_ID = HytaleToBedrockRegistries.INSTANCE.blockReg.getDefinition("minecraft:air");
        @Override
        protected void blockChanged(BlockBreakTracker tracker) {
            UpdateBlockPacket updateBlockPacket = new UpdateBlockPacket();
            updateBlockPacket.setBlockPosition(tracker.position);
            updateBlockPacket.setDefinition(MINECRAFT_AIR_ID);
            BedrockClientConnection.this.getSession().sendPacket(updateBlockPacket);
        }

        @Override
        protected void blockDestroyed(BlockBreakTracker tracker, BlockType blockType) {
            UpdateBlockPacket updateBlockPacket = new UpdateBlockPacket();
            updateBlockPacket.setBlockPosition(tracker.position);

            int blockBreakId = MappingRegistry.INSTANCE.getBlockMapper().getMapping(BlockType.getAssetMap().getIndex(blockType.getId()));
            updateBlockPacket.setDefinition(HytaleToBedrockRegistries.INSTANCE.blockReg.getDefinition(blockBreakId));
            updateBlockPacket.setDefinition(MINECRAFT_AIR_ID);

            BedrockClientConnection.this.getSession().sendPacket(updateBlockPacket);
        }

        @Override
        public void changePlayerMiningSpeed() {

        }
    };

    public BedrockClientConnection(BedrockServerSession session) {
        this.session = session;
    }

    public boolean encryptConnectionWithCert(AuthPayload authPayload, String jwt) {
        if (authPayload.getAuthType() == AuthType.GUEST) {
            session.disconnect();
            return false;
        }
        try {
            ChainValidationResult result = EncryptionUtils.validatePayload(authPayload);

            if (!result.signed()) {
                session.disconnect();
                return false;
            }

            Long rawIssuedAt = (Long) result.rawIdentityClaims().get("iat");
            long issuedAt = rawIssuedAt != null ? rawIssuedAt : -1;

            if (authPayload instanceof TokenPayload tokenPayload) {
                this.token = tokenPayload.getToken();
            } else if (authPayload instanceof CertificateChainPayload certificateChainPayload) {
                this.certChainData = certificateChainPayload.getChain();
            } else {
                //GeyserImpl.getInstance().getLogger().warning("Unknown auth payload! Skin uploading will not work");
            }

            PublicKey identityPublicKey = result.identityClaims().parsedIdentityPublicKey();

            byte[] clientDataPayload = EncryptionUtils.verifyClientData(jwt, identityPublicKey);
            if (clientDataPayload == null) {
                throw new IllegalStateException("Client data isn't signed by the given chain data");
            }

            BedrockClientData data = JsonUtils.fromJson(clientDataPayload, BedrockClientData.class);
            data.setOriginalString(jwt);
            this.clientData = data;

            this.extraData = result.identityClaims().extraData;

            return this.startEncryptionHandshake(identityPublicKey);
        } catch (
                InvalidJwtException |
                JoseException |
                NoSuchAlgorithmException |
                InvalidKeySpecException |
                InvalidKeyException e
        ) {
            throw new RuntimeException(e);
        }
    }

    private boolean startEncryptionHandshake(PublicKey key) throws JoseException, InvalidKeyException {
        if (this.session.getPeer() instanceof NetherNetPeer) {
            return false;
        }

        KeyPair serverKeyPair = EncryptionUtils.createKeyPair();
        byte[] token = EncryptionUtils.generateRandomToken();

        ServerToClientHandshakePacket packet = new ServerToClientHandshakePacket();
        packet.setJwt(EncryptionUtils.createHandshakeJwt(serverKeyPair, token));
        this.session.sendPacket(packet);

        SecretKey encryptionKey = EncryptionUtils.getSecretKey(serverKeyPair.getPrivate(), key, token);
        this.session.enableEncryption(encryptionKey);
        return true;
    }

    @Override
    protected Channel getChannel() {
        return session.getPeer().getChannel();
    }

    @Override
    protected int yDiffSubChunk(int y) {
        return y + 4;
    }

    @Override
    protected Chunk newChunk(ChunkCoordIntPair chunkCoords) {
        return new Chunk(chunkCoords);
    }

    @Override
    protected void handlePacket(ToClientPacket packet) {
        HytaleClientPacketHandlerRegistry.INSTANCE.handlePacket(packet, this);
    }

    private Set<ChunkCoordIntPair> sentChunkCoords = new HashSet<>();
    @Override
    protected void sendChunk(Chunk chunk) {
        if (sentChunkCoords.contains(chunk.getChunkCoords())) return;
        sentChunkCoords.add(chunk.getChunkCoords());
        LevelChunkPacket levelChunkPacket = new LevelChunkPacket();
        levelChunkPacket.setChunkX(chunk.getChunkCoords().x());
        levelChunkPacket.setChunkZ(chunk.getChunkCoords().z());
        //levelChunkPacket.setSubChunksLength(chunk.getChunkSections().size());
        levelChunkPacket.setCachingEnabled(false);
        levelChunkPacket.setRequestSubChunks(true);
        levelChunkPacket.setSubChunkLimit(24);
        levelChunkPacket.setDimension(0);

        DataPalette dataPalette = new EmptyPalette(0, true);

        ByteBuf buf2 = Unpooled.buffer();

        try {
//            for (ChunkSection section: chunk.getChunkSections())
//                section.serialize(buf2);
            for (int i = 0; i < (384 >> 4); i++) {
                dataPalette.serialize(buf2);
            }
            buf2.writeByte(0);
            levelChunkPacket.setData(buf2.retain());

            this.session.sendPacket(levelChunkPacket);
        } finally {
            buf2.release();
        }
    }

    @Override
    protected UUID getUuid() {
        return this.extraData.identity;
    }

    @Override
    protected String getUsername() {
        return this.extraData.displayName;
    }

    @Override
    protected void respawnSendPackets(double x, double y, double z, Direction direction) {
        this.nextRespawnPos = Vector3f.from(x, y + PlayerEntity.Y_POS_DIFF, z);
        if (this.getNextWorldRespawn() != null) {
            RespawnPacket respawnPacket = new RespawnPacket();
            respawnPacket.setPosition(this.nextRespawnPos);
            respawnPacket.setState(RespawnPacket.State.SERVER_SEARCHING);
            respawnPacket.setRuntimeEntityId(this.getNetworkId());
            this.getSession().sendPacket(respawnPacket);
        }

        HytaleUtil.MinecraftYawPitch minecraftYawPitch = HytaleUtil.getMinecraftYawPitch(direction);

        MovePlayerPacket movePlayerPacket = new MovePlayerPacket();
        movePlayerPacket.setPosition(this.nextRespawnPos);
        movePlayerPacket.setRotation(Vector3f.from(minecraftYawPitch.mcYaw(), minecraftYawPitch.mcPitch(), 0));
        movePlayerPacket.setRuntimeEntityId(this.getNetworkId());
        movePlayerPacket.setTeleportationCause(MovePlayerPacket.TeleportationCause.UNKNOWN);
        movePlayerPacket.setMode(MovePlayerPacket.Mode.TELEPORT);
        this.getSession().sendPacket(movePlayerPacket);
    }

    @Override
    protected void changePlayerMiningSpeed() {
        this.blockBreakManager.changePlayerMiningSpeed();
    }

    public void checkLastCenterChunk(Vector3i position) {
        ChunkCoordIntPair newChunk =  new ChunkCoordIntPair(position.getX() >> 4, position.getZ() >> 4);
        if (newChunk.equals(this.getChunkBuffer().getLastChunkSent())) return;

        NetworkChunkPublisherUpdatePacket networkChunkPublisherUpdatePacket = new NetworkChunkPublisherUpdatePacket();
        networkChunkPublisherUpdatePacket.setRadius(this.getViewDistance() * 16);
        networkChunkPublisherUpdatePacket.setPosition(position);
        this.getSession().sendPacket(networkChunkPublisherUpdatePacket);
        this.getChunkBuffer().setLastChunkSent(newChunk);
    }
}
