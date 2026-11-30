package com.silkpanda.artilian.pet;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/**
 * Commandable behavior stances for tamed Artilian pets, cycled via {@link PetWhistleItem}.
 */
public enum PetStance {
    GUARD("guard", 0x38BDF8),
    AGGRESSIVE("aggressive", 0xFF6B35),
    PASSIVE("passive", 0x4CD964),
    HOLD("hold", 0xFBBF24);

    private static final PetStance[] VALUES = values();

    private final String serializedName;
    private final int colorRgb;

    PetStance(String serializedName, int colorRgb) {
        this.serializedName = serializedName;
        this.colorRgb = colorRgb;
    }

    public String serializedName() {
        return this.serializedName;
    }

    public int colorRgb() {
        return this.colorRgb;
    }

    public String translationKey() {
        return "stance.artilian." + this.serializedName;
    }

    public MutableComponent displayName() {
        return Component.translatable(this.translationKey())
                .withStyle(Style.EMPTY.withColor(this.colorRgb));
    }

    public PetStance next() {
        return VALUES[(this.ordinal() + 1) % VALUES.length];
    }

    public static PetStance byId(int id) {
        if (id < 0 || id >= VALUES.length) {
            return GUARD;
        }
        return VALUES[id];
    }
}
