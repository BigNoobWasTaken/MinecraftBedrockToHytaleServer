package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.mapping.registry;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import org.cloudburstmc.protocol.bedrock.data.biome.BiomeDefinitionData;
import org.cloudburstmc.protocol.bedrock.data.biome.BiomeDefinitions;

import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.Map;

public class BiomeLoader implements Loader<String, BiomeDefinitions> {
    public static final BiomeDefinitions BIOME_DEFINITIONS = new BiomeLoader().load("/CloudburstMcData/stripped_biome_definitions.json");

    private final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Color.class, new ColorTypeAdapter())
            .create(); // temporary

    @Override
    public BiomeDefinitions load(String name) {
        Type type = new TypeToken<Map<String, BiomeDefinitionData>>() {}.getType();
        Map<String, BiomeDefinitionData> biomes;
        try (
                InputStream inputStream = BiomeLoader.class.getResourceAsStream(name);
                InputStreamReader reader = new InputStreamReader(inputStream)
        ) {
            biomes = GSON.fromJson(reader, type);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return new BiomeDefinitions(biomes);
    }

    private static class ColorTypeAdapter extends TypeAdapter<Color> {

        @Override
        public void write(JsonWriter out, Color color) throws IOException {
            if (color == null) {
                out.nullValue();
                return;
            }

            out.beginObject();
            out.name("r").value(color.getRed());
            out.name("g").value(color.getGreen());
            out.name("b").value(color.getBlue());
            out.name("a").value(color.getAlpha());
            out.endObject();
        }

        @Override
        public Color read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return null;
            }

            int r = 0, g = 0, b = 0, a = 255;
            in.beginObject();
            while (in.hasNext()) {
                switch (in.nextName()) {
                    case "r": r = in.nextInt(); break;
                    case "g": g = in.nextInt(); break;
                    case "b": b = in.nextInt(); break;
                    case "a": a = in.nextInt(); break;
                    default: in.skipValue(); break;
                }
            }
            in.endObject();
            return new Color(r, g, b, a);
        }
    }
}
