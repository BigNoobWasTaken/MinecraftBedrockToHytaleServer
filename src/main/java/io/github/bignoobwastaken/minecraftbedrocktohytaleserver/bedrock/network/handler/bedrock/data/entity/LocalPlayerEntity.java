package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.network.handler.bedrock.data.entity;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.BedrockClientConnection;

public class LocalPlayerEntity extends PlayerEntity {
    public LocalPlayerEntity(BedrockClientConnection connection) {
        super(connection.getNetworkId(), connection.getExtraData().identity, connection.getExtraData().displayName);
    }
}
