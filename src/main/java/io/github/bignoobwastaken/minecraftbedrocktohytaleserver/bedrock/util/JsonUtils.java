package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.hytaledev.util.GsonUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

public class JsonUtils {
    public static <T> T fromJson(byte[] bytes, Class<T> type) {
        return GsonUtil.GSON.fromJson(new String(bytes, StandardCharsets.UTF_8), type);
    }

    public static JsonObject fromJson(InputStream stream) {
        return (JsonObject) new JsonParser().parse(new InputStreamReader(stream));
    }

    public static JsonObject parseJson(String s) {
        var output = new JsonParser().parse(s);
        if (output instanceof JsonObject jsonObject) {
            return jsonObject;
        }
        throw new IllegalArgumentException("Invalid JSON: " + s);
    }

    public static <T> T fromJson(InputStream stream, Type type) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(stream)) {
            return GsonUtil.GSON.fromJson(reader, type);
        }
    }

    public static Gson createGson() {
        GsonBuilder builder = new GsonBuilder().setPrettyPrinting();
        try {
            //new Gson().fromJson("{\"version\":[1,0,0],\"uuid\":\"eebb4ea8-a701-11eb-95ba-047d7bb283ba\"}", GeyserResourcePackManifest.Dependency.class);
        } catch (Throwable e) {
            // 1.16.5 and 1.17.1 (at minimum) have an outdated Gson version that doesn't support records.
            // Remove this workaround when all platforms support Gson 2.10+
            // (Explicitly allow missing component values - the dependencies module for resource packs, for example, can be missing)
            //builder.registerTypeAdapterFactory(RecordTypeAdapterFactory.builder().allowMissingComponentValues().create())
                    // Since this is a record, the above will take precedence unless we explicitly declare it.
                    //.registerTypeAdapter(GeyserResourcePackManifest.Version.class, new GeyserResourcePackManifest.Version.VersionDeserializer());
            throw new RuntimeException(e);
        }
        return builder.create();
    }

    private JsonUtils() {
    }
}
