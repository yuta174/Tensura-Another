package com.vance.tensura_another;
import net.neoforged.neoforge.common.ModConfigSpec;
public final class ClientOptions {
    public enum Feedback { MINIMAL, STANDARD, CINEMATIC }
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.DoubleValue CAMERA;
    static final ModConfigSpec.IntValue LANGUAGE;
    static final ModConfigSpec.EnumValue<Feedback> FEEDBACK;
    static {
        var builder=new ModConfigSpec.Builder();
        CAMERA=builder.defineInRange("cameraRollDegrees",180d,0d,180d);
        LANGUAGE=builder.defineInRange("linguisticIntensity",2,0,3);
        FEEDBACK=builder.defineEnum("feedback",Feedback.STANDARD);
        SPEC=builder.build();
    }
}
