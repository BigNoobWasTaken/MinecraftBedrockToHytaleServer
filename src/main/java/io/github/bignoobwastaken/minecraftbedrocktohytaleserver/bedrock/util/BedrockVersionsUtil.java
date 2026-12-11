package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.util;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2168.Bedrock_v2168_hotfix4;
import org.cloudburstmc.protocol.bedrock.codec.v2169.Bedrock_v2169;
import org.cloudburstmc.protocol.bedrock.codec.v2193.Bedrock_v2193;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;

import java.util.Comparator;
import java.util.SortedSet;
import java.util.TreeSet;

public class BedrockVersionsUtil {
    private static final SortedSet<BedrockCodec> SUPPORTED_BEDROCK_CODECS;

    static {
        SUPPORTED_BEDROCK_CODECS = new TreeSet<>(Comparator.comparingInt(BedrockCodec::getProtocolVersion));
        register(Bedrock_v2168_hotfix4.CODEC);
        register(Bedrock_v2169.CODEC);
        register(Bedrock_v2193.CODEC);
        register(Bedrock_v2225.CODEC);
        register(Bedrock_v2259.CODEC);
    }

    private static void register(BedrockCodec bedrockCodec) {
        SUPPORTED_BEDROCK_CODECS.add(bedrockCodec);
    }

    public static BedrockCodec getSupportedCodec(int version) {
        for (BedrockCodec bedrockCodec : SUPPORTED_BEDROCK_CODECS)
            if (bedrockCodec.getProtocolVersion() == version)
                return bedrockCodec;
        return null;
    }

    public static BedrockCodec getLatestBedrockCodec() {
        return SUPPORTED_BEDROCK_CODECS.getLast();
    }
}
