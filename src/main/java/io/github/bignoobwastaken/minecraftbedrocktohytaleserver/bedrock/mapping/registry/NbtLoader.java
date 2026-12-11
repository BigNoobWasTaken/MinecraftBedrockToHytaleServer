package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry;

import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;

import java.io.IOException;
import java.io.InputStream;

public class NbtLoader implements Loader<String, NbtMap> {
    private final boolean GZIP;

    public NbtLoader(boolean gzip) {
        GZIP = gzip;
    }

    @Override
    public NbtMap load(String name) {
        try (
                InputStream inputStream = getClass().getResourceAsStream(name);
                NBTInputStream nbtInputStream = (this.GZIP) ?
                        NbtUtils.createGZIPReader(inputStream):
                        NbtUtils.createNetworkReader(inputStream)
        ) {
            return (NbtMap) nbtInputStream.readTag();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
