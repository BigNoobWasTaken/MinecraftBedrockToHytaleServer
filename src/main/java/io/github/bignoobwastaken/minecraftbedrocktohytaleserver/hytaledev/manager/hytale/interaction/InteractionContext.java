package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.manager.hytale.interaction;

import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.api.ClientConnection;

import java.util.Map;

public record InteractionContext(ClientConnection<?, ?, ?, ?> connection, Map<String, String> vars) {
}
