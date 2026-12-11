package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.util;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/**
 * The Operation Systems where Bedrock players can connect with
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum DeviceOs {
    UNKNOWN("Unknown"),
    GOOGLE("Android"),
    IOS("iOS"),
    OSX("macOS"),
    AMAZON("Amazon"),
    GEARVR("Gear VR"),
    @Deprecated HOLOLENS("Hololens"),
    UWP("Windows"),
    WIN32("Windows x86"),
    DEDICATED("Dedicated"),
    @Deprecated TVOS("Apple TV"),
    /**
     * This is for all PlayStation platforms not just PS4
     */
    PS4("PlayStation"),
    NX("Switch"),
    XBOX("Xbox"),
    @Deprecated WINDOWS_PHONE("Windows Phone"),
    LINUX("Linux");

    private static final DeviceOs[] VALUES = values();

    private final String displayName;

    /**
     * Get the DeviceOs instance from the identifier.
     *
     * @param id the DeviceOs identifier
     * @return The DeviceOs or {@link #UNKNOWN} if the DeviceOs wasn't found
     */
    public static DeviceOs fromId(int id) {
        return id < VALUES.length ? VALUES[id] : VALUES[0];
    }

    /**
     * @return friendly display name of platform.
     */
    @Override
    public String toString() {
        return displayName;
    }
}
