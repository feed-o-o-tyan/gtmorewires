package gtmorewires.mixins;

import gregtech.common.pipelike.cable.Insulation;

import gtmorewires.common.GTWInsulations;
import gtmorewires.common.GTWOrePrefixes;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

@Mixin(value = Insulation.class, remap = false)
public abstract class InsulationMixin {

    @Shadow
    @Final
    @Mutable
    private static Insulation[] $VALUES;

    @Shadow
    @Final
    public int insulationLevel;

    /**
     * Appends the new entries right after the synthetic $VALUES array is built,
     * i.e. before {@code Insulation.VALUES = values()} runs, so VALUES contains them too.
     * GTCEu's MetaBlocks then creates a BlockCable for each of them automatically.
     */
    @Inject(method = "<clinit>",
            at = @At(value = "FIELD",
                     opcode = Opcodes.PUTSTATIC,
                     target = "Lgregtech/common/pipelike/cable/Insulation;$VALUES:[Lgregtech/common/pipelike/cable/Insulation;",
                     shift = At.Shift.AFTER))
    private static void gtmorewires$addInsulations(CallbackInfo ci) {
        Insulation[] old = $VALUES;
        int wire32Ordinal = old.length;
        int wire64Ordinal = old.length + 1;

        Insulation[] values = Arrays.copyOf(old, old.length + 4);
        // name, thickness, amperage multiplier, loss multiplier (same as 4x-16x wires / all cables), prefix,
        // insulation level (-1 = bare wire; for cables: ordinal of the wire it burns down to)
        values[wire32Ordinal] = InsulationAccessor.gtmorewires$create(GTWInsulations.WIRE_32X, wire32Ordinal,
                "wire_32x", 0.875f, 32, 3, GTWOrePrefixes.wireGt32, -1);
        values[wire64Ordinal] = InsulationAccessor.gtmorewires$create(GTWInsulations.WIRE_64X, wire64Ordinal,
                "wire_64x", 1.0f, 64, 3, GTWOrePrefixes.wireGt64, -1);
        values[old.length + 2] = InsulationAccessor.gtmorewires$create(GTWInsulations.CABLE_32X, old.length + 2,
                "cable_32x", 1.0f, 32, 1, GTWOrePrefixes.cableGt32, wire32Ordinal);
        values[old.length + 3] = InsulationAccessor.gtmorewires$create(GTWInsulations.CABLE_64X, old.length + 3,
                "cable_64x", 1.0f, 64, 1, GTWOrePrefixes.cableGt64, wire64Ordinal);
        $VALUES = values;
    }

    /**
     * Original: {@code return ordinal() > 4;} which would treat the appended wires as cables.
     */
    @Inject(method = "isCable", at = @At("HEAD"), cancellable = true)
    private void gtmorewires$isCable(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(this.insulationLevel >= 0);
    }
}
