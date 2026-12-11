package gtmorewires.common;

import gregtech.common.pipelike.cable.Insulation;

/**
 * Definitions of the extra {@link Insulation} entries injected by {@code InsulationMixin}.
 * <p>
 * They are appended after GTCEu's own 10 entries, so existing worlds keep their ordinals
 * (pipe tiles save the Insulation ordinal to NBT).
 */
public final class GTWInsulations {

    public static final String WIRE_32X = "WIRE_32X";
    public static final String WIRE_64X = "WIRE_64X";
    public static final String CABLE_32X = "CABLE_32X";
    public static final String CABLE_64X = "CABLE_64X";

    private GTWInsulations() {}

    public static Insulation wire32() {
        return Insulation.valueOf(WIRE_32X);
    }

    public static Insulation wire64() {
        return Insulation.valueOf(WIRE_64X);
    }

    public static Insulation cable32() {
        return Insulation.valueOf(CABLE_32X);
    }

    public static Insulation cable64() {
        return Insulation.valueOf(CABLE_64X);
    }

    /** 0 = not a gtmorewires entry, 32 or 64 = size. Used by the renderer, so no enum lookups here. */
    public static int getSize(Insulation insulation) {
        String name = insulation.name();
        if (name.equals(WIRE_32X) || name.equals(CABLE_32X)) return 32;
        if (name.equals(WIRE_64X) || name.equals(CABLE_64X)) return 64;
        return 0;
    }

    public static void verify() {
        try {
            Insulation w32 = wire32(), w64 = wire64(), c32 = cable32(), c64 = cable64();
            if (Insulation.VALUES.length < 14 || Insulation.VALUES[w32.ordinal()] != w32 ||
                    Insulation.VALUES[c64.ordinal()] != c64) {
                throw new IllegalStateException("Insulation.VALUES does not contain the gtmorewires entries");
            }
            if (w32.isCable() || w64.isCable() || !c32.isCable() || !c64.isCable()) {
                throw new IllegalStateException("Insulation.isCable() patch did not apply");
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("gtmorewires mixin into GTCEu Insulation did not apply. " +
                    "Is MixinBooter installed and is the GTCEu version supported?", e);
        }
    }
}
