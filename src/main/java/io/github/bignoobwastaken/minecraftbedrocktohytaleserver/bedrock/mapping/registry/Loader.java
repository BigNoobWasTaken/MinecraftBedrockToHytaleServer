package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry;

public interface Loader<T, L> {
    L load(T name);
}
