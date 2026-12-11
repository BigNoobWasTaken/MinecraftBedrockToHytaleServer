package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.util.reflection;

public interface MethodAccessor {
    Object invoke(Object target, Object... args);
    boolean hasMethod(Object target);
}
