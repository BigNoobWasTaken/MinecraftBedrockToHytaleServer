package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.hytale.player;

import com.hypixel.hytale.protocol.packets.player.SetClientId;
import com.hypixel.hytale.server.core.HytaleServer;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry.BiomeLoader;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.PacketHandler;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry.HytaleToBedrockRegistries;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity.LocalPlayerEntity;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.*;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataMap;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.common.util.OptionalBoolean;

import java.util.*;

public class SetClientIdHandler implements PacketHandler<SetClientId> {
    @Override
    public void handle(SetClientId packet, BedrockClientConnection connection) {
        connection.setNetworkId(packet.clientId);
        if (connection.isInitialized()) return;

        JigsawStructureDataPacket jigsawStructureDataPacket = new JigsawStructureDataPacket();
        jigsawStructureDataPacket.setJigsawStructureDataTag(NbtMap.fromMap(Map.of(
                "processors", NbtList.EMPTY,
                "template_pools", NbtList.EMPTY,
                "jigsaws", NbtList.EMPTY,
                "structure_sets", NbtList.EMPTY
        )));
        connection.getSession().sendPacket(jigsawStructureDataPacket);

        VoxelShapesPacket voxelShapesPacket = new VoxelShapesPacket();
        voxelShapesPacket.setNameMap(new HashMap<>());
        voxelShapesPacket.setShapes(new ArrayList<>());
        connection.getSession().sendPacket(voxelShapesPacket);

        connection.getSession().getPeer().getCodecHelper().setBlockDefinitions(HytaleToBedrockRegistries.INSTANCE.blockReg);
        connection.getSession().getPeer().getCodecHelper().setItemDefinitions(HytaleToBedrockRegistries.INSTANCE.itemReg);

        StartGamePacket startGamePacket = buildStartGamePacket(connection);
        startGamePacket.setServerConfigurationJoinInfo(null);

        startGamePacket.setServerId("");
        startGamePacket.setWorldId("");
        startGamePacket.setScenarioId("");
        startGamePacket.setOwnerId("");

        connection.getSession().sendPacket(startGamePacket);
        connection.setNextWorldRespawn(null);

        ItemComponentPacket itemComponentPacket = new ItemComponentPacket();
        itemComponentPacket.getItems().addAll(HytaleToBedrockRegistries.INSTANCE.itemDefinitionList);
        connection.getSession().sendPacket(itemComponentPacket);

        BiomeDefinitionListPacket biomeDefinitionListPacket = new BiomeDefinitionListPacket();
        biomeDefinitionListPacket.setBiomes(BiomeLoader.BIOME_DEFINITIONS);
        connection.getSession().sendPacket(biomeDefinitionListPacket);

        NbtMap playerEntity = NbtMap.builder()
                .putString("id", "minecraft:player")
                .putString("bid", "")
                .putBoolean("hasspawnegg", false)
                .putInt("rid", 1)
                .putBoolean("summonable", false)
                .build();

        AvailableEntityIdentifiersPacket entityPacket = new AvailableEntityIdentifiersPacket();
        entityPacket.setIdentifiers(HytaleToBedrockRegistries.INSTANCE.entityNbtMap);
        connection.getSession().sendPacket(entityPacket);

        CreativeContentPacket creativeContentPacket = new CreativeContentPacket();
        connection.getSession().sendPacket(creativeContentPacket);

        PlayStatusPacket playStatusPacket = new PlayStatusPacket();
        playStatusPacket.setStatus(PlayStatusPacket.Status.PLAYER_SPAWN);
        connection.getSession().sendPacket(playStatusPacket);

        LocalPlayerEntity localPlayerEntity = new LocalPlayerEntity(connection);

        SetCommandsEnabledPacket setCommandsEnabledPacket = new SetCommandsEnabledPacket();
        setCommandsEnabledPacket.setCommandsEnabled(false);
        connection.getSession().sendPacket(setCommandsEnabledPacket);

        localPlayerEntity.getAttributeDataList().setAttributeData(new AttributeData("minecraft:movement", 0, 0.125f, 0.125f));
        localPlayerEntity.sendAttribute(connection);

        EntityDataMap metadata = new EntityDataMap();
        metadata.setFlag(EntityFlag.HAS_GRAVITY, true);
        metadata.setFlag(EntityFlag.CAN_CLIMB, true);
        metadata.setFlag(EntityFlag.BREATHING, true);
        metadata.setFlag(EntityFlag.HAS_COLLISION, true);

        localPlayerEntity.setMetadata(metadata);
        localPlayerEntity.sendMetadata(connection);

        GameRulesChangedPacket gamerulePacket = new GameRulesChangedPacket();
        // Only allow the server to send health information
        // Setting this to false allows natural regeneration to work false but doesn't break it being true
        gamerulePacket.getGameRules().add(new GameRuleData<>("naturalregeneration", false));
        // Don't let the client modify the inventory on death
        // Setting this to true allows keep inventory to work if enabled but doesn't break functionality being false
        gamerulePacket.getGameRules().add(new GameRuleData<>("keepinventory", true));
        // Ensure client doesn't try and do anything funky; the server handles this for us
        gamerulePacket.getGameRules().add(new GameRuleData<>("spawnradius", 0));
        // Recipe unlocking
        gamerulePacket.getGameRules().add(new GameRuleData<>("recipesunlock", true));

        // On bedrock 26.10 and above, the client only shows the locator bar when there are
        // waypoints on it, so we're fine doing this
        gamerulePacket.getGameRules().add(new GameRuleData<>("locatorBar", true));

        connection.getSession().sendPacket(gamerulePacket);
    }

    private static StartGamePacket buildStartGamePacket(BedrockClientConnection connection) {
        StartGamePacket startGamePacket = new StartGamePacket();
        startGamePacket.setUniqueEntityId(connection.getNetworkId());
        startGamePacket.setRuntimeEntityId(connection.getNetworkId());
        GameType gameType = GameType.SURVIVAL;
        startGamePacket.setPlayerGameType(gameType);
        startGamePacket.setPlayerPosition(Vector3f.from(0, 1, 0));
        startGamePacket.setRotation(Vector2f.from(0, 0));

        startGamePacket.setSeed(-1L);
        startGamePacket.setDimensionId(0);
        startGamePacket.setGeneratorId(1);
        startGamePacket.setLevelGameType(GameType.SURVIVAL);
        startGamePacket.setDifficulty(1);
        startGamePacket.setDefaultSpawn(Vector3i.ZERO);
        startGamePacket.setAchievementsDisabled(true);
        startGamePacket.setCurrentTick(-1);
        startGamePacket.setEduEditionOffers(0);
        startGamePacket.setEduFeaturesEnabled(false);
        startGamePacket.setRainLevel(0);
        startGamePacket.setLightningLevel(0);
        startGamePacket.setMultiplayerGame(true);
        startGamePacket.setBroadcastingToLan(true);
        startGamePacket.setPlatformBroadcastMode(GamePublishSetting.PUBLIC);
        startGamePacket.setXblBroadcastMode(GamePublishSetting.PUBLIC);
        startGamePacket.setCommandsEnabled(false);
        startGamePacket.setTexturePacksRequired(false);
        startGamePacket.setBonusChestEnabled(false);
        startGamePacket.setStartingWithMap(false);
        startGamePacket.setTrustingPlayers(true);
        startGamePacket.setDefaultPlayerPermission(PlayerPermission.MEMBER);
        startGamePacket.setServerChunkTickRange(4);
        startGamePacket.setBehaviorPackLocked(false);
        startGamePacket.setResourcePackLocked(false);
        startGamePacket.setFromLockedWorldTemplate(false);
        startGamePacket.setUsingMsaGamertagsOnly(false);
        startGamePacket.setFromWorldTemplate(false);
        startGamePacket.setWorldTemplateOptionLocked(false);
        startGamePacket.setSpawnBiomeType(SpawnBiomeType.DEFAULT);
        startGamePacket.setCustomBiomeName("");
        startGamePacket.setEducationProductionId("");
        startGamePacket.setForceExperimentalGameplay(OptionalBoolean.empty());

        String serverName = HytaleServer.get().getServerName();
        startGamePacket.setLevelId(serverName);
        startGamePacket.setLevelName(serverName);

        startGamePacket.setPremiumWorldTemplateId("00000000-0000-0000-0000-000000000000");
        // startGamePacket.setCurrentTick(0);
        startGamePacket.setEnchantmentSeed(0);
        startGamePacket.setMultiplayerCorrelationId("");

        // Needed for custom block mappings and custom skulls system
        //startGamePacket.getBlockProperties().addAll(HytaleToBedrockRegistries.INSTANCE.blockPropertyDataList);
        startGamePacket.setBlockNetworkIdsHashed(true);

        startGamePacket.setVanillaVersion("*");
        startGamePacket.setInventoriesServerAuthoritative(true);
        startGamePacket.setServerEngine(""); // Do we want to fill this in?

        startGamePacket.setPlayerPropertyData(NbtMap.EMPTY);
        startGamePacket.setWorldTemplateId(UUID.randomUUID());

        startGamePacket.setChatRestrictionLevel(ChatRestrictionLevel.NONE);

        startGamePacket.setRewindHistorySize(0);
        // Server authorative block breaking results in the client always sending
        // positions for block breaking actions, which is easier to validate
        // It does *not* mean we can dictate the break speed server-sided :(
        startGamePacket.setServerAuthoritativeBlockBreaking(true);
        return startGamePacket;
    }
}
