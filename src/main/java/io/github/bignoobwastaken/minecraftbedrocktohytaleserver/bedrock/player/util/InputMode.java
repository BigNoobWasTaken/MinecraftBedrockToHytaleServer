package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.util;

public enum InputMode {
    UNKNOWN,
    KEYBOARD_MOUSE,
    TOUCH,
    CONTROLLER,
    VR;

    private static final InputMode[] VALUES = values();

    /**
     * Get the InputMode instance from the identifier.
     *
     * @param id the InputMode identifier
     * @return The InputMode or {@link #UNKNOWN} if the DeviceOs wasn't found
     */
    public static InputMode fromId(int id) {
        return VALUES.length > id ? VALUES[id] : VALUES[0];
    }
}
