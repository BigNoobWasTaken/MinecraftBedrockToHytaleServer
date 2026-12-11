package io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player;

import com.google.gson.*;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.util.DeviceOs;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.util.InputMode;
import io.github.bignoobwastaken.minecraftbedrocktohytaleserver.bedrock.player.util.UiProfile;
import lombok.Getter;
import lombok.Setter;

import javax.annotation.Nullable;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Pattern;

@Getter
public class BedrockClientData {
    /**
     * Shape of the codes Bedrock sends, such as en_US.
     */
    private static final Pattern LANGUAGE_CODE = Pattern.compile("[a-zA-Z]{2,3}_[a-zA-Z]{2,3}");

    @SerializedName(value = "GameVersion")
    private String gameVersion;
    @SerializedName(value = "ServerAddress")
    private String serverAddress;
    @SerializedName(value = "ThirdPartyName")
    private String username;
    @SerializedName(value = "LanguageCode")
    private String languageCode;

    @SerializedName(value = "SkinId")
    private String skinId;
    @SerializedName(value = "SkinData")
    @JsonAdapter(value = StringToByteDeserializer.class)
    private byte[] skinData;
    @SerializedName(value = "SkinImageHeight")
    private int skinImageHeight;
    @SerializedName(value = "SkinImageWidth")
    private int skinImageWidth;
    @SerializedName(value = "CapeId")
    private String capeId;
    @SerializedName(value = "CapeData")
    @JsonAdapter(value = StringToByteDeserializer.class)
    private byte[] capeData;
    @SerializedName(value = "CapeImageHeight")
    private int capeImageHeight;
    @SerializedName(value = "CapeImageWidth")
    private int capeImageWidth;
    @SerializedName(value = "CapeOnClassicSkin")
    private boolean capeOnClassicSkin;
    @SerializedName(value = "SkinResourcePatch")
    @JsonAdapter(value = StringToByteDeserializer.class)
    private byte[] geometryName;
    @SerializedName(value = "SkinGeometryData")
    @JsonAdapter(value = StringToByteDeserializer.class)
    private byte[] geometryData;
    @SerializedName(value = "PersonaSkin")
    private boolean personaSkin;
    @SerializedName(value = "PremiumSkin")
    private boolean premiumSkin;
    @SerializedName(value = "ProfileHash")
    private String profileHash;

    @SerializedName(value = "DeviceId")
    private String deviceId;
    @SerializedName(value = "DeviceModel")
    private String deviceModel;
    @SerializedName(value = "DeviceOS")
    @JsonAdapter(value = IntToEnumTypeFactory.class)
    private DeviceOs deviceOs;
    @SerializedName(value = "UIProfile")
    @JsonAdapter(value = IntToEnumTypeFactory.class)
    private UiProfile uiProfile;
    @SerializedName(value = "GuiScale")
    private int guiScale;
    @SerializedName(value = "CurrentInputMode")
    @JsonAdapter(value = IntToEnumTypeFactory.class)
    private InputMode currentInputMode;
    @SerializedName(value = "DefaultInputMode")
    @JsonAdapter(value = IntToEnumTypeFactory.class)
    private InputMode defaultInputMode;
    @SerializedName("PlatformOnlineId")
    private String platformOnlineId;
    @SerializedName(value = "PlatformOfflineId")
    private String platformOfflineId;
    @SerializedName(value = "SelfSignedId")
    @Nullable
    private String selfSignedId;
    @SerializedName(value = "ClientRandomId")
    private long clientRandomId;

    @SerializedName(value = "ArmSize")
    private String armSize;
    @SerializedName(value = "SkinAnimationData")
    private String skinAnimationData;
    @SerializedName(value = "SkinColor")
    private String skinColor;
    @SerializedName(value = "ThirdPartyNameOnly")
    private boolean thirdPartyNameOnly;

    @SerializedName(value = "Waterdog_IP")
    private String waterdogIp;
    @SerializedName(value = "Waterdog_XUID")
    private String waterdogXuid;
    @SerializedName("PartyId")
    private String partyId;
    @SerializedName("IsPartyLeader")
    private boolean isPartyLeader;

    @Setter
    private transient String originalString = null;

    public String getLanguageCode() {
        return languageCode != null && LANGUAGE_CODE.matcher(languageCode).matches() ? languageCode : "en_US";
    }

    public DeviceOs getDeviceOs() {
        return deviceOs != null ? deviceOs : DeviceOs.UNKNOWN;
    }

    public InputMode getCurrentInputMode() {
        return currentInputMode != null ? currentInputMode : InputMode.UNKNOWN;
    }

    public InputMode getDefaultInputMode() {
        return defaultInputMode != null ? defaultInputMode : InputMode.UNKNOWN;
    }

    public UiProfile getUiProfile() {
        return uiProfile != null ? uiProfile : UiProfile.CLASSIC;
    }

    private static final class StringToByteDeserializer implements JsonDeserializer<byte[]> {
        @Override
        public byte[] deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            return Base64.getDecoder().decode(json.getAsString().getBytes(StandardCharsets.UTF_8));
        }
    }

    /**
     * Creates a JSON parser that reads the incoming enum ordinal and converts it to the enum constant.
     */
    private static final class IntToEnumTypeFactory implements TypeAdapterFactory {
        @Override
        public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
            //noinspection unchecked
            Class<T> rawType = (Class<T>) type.getRawType();
            if (!rawType.isEnum()) {
                return null;
            }

            T[] constants = rawType.getEnumConstants();
            return new TypeAdapter<>() {
                @Override
                public void write(JsonWriter out, T value) {
                }

                @Override
                public T read(JsonReader in) throws IOException {
                    int ordinal = in.nextInt();
                    if (ordinal < 0 || ordinal >= constants.length) {
                        return null;
                    }
                    return constants[ordinal];
                }
            };
        }
    }
}
