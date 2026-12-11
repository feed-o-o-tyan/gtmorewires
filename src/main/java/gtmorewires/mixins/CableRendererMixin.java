package gtmorewires.mixins;

import gregtech.api.pipenet.block.BlockPipe;
import gregtech.api.pipenet.block.IPipeType;
import gregtech.api.pipenet.tile.IPipeTile;
import gregtech.api.unification.material.Material;
import gregtech.client.renderer.pipe.CableRenderer;
import gregtech.client.renderer.pipe.PipeRenderer.PipeRenderContext;
import gregtech.common.pipelike.cable.Insulation;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

import gtmorewires.common.GTWInsulations;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Rendering of the gtmorewires sizes in GTCEu's CableRenderer.
 * <ul>
 * <li>32x/64x wires (and the conductor visible at cable ends) use wire_32 / wire_64 instead of wire.png</li>
 * <li>32x/64x cable sides use insulation_5_32 / insulation_5_64 instead of insulation_5.png</li>
 * <li>Cable end rings keep using the 16x ring (insulation_4.png)</li>
 * </ul>
 */
@Mixin(value = CableRenderer.class, remap = false)
public abstract class CableRendererMixin {

    @Shadow
    private TextureAtlasSprite wireTexture;

    @Shadow
    @Final
    private TextureAtlasSprite[] insulationTextures;

    /** Insulation currently being rendered. Chunks are built on several threads, hence ThreadLocal. */
    @Unique
    private static final ThreadLocal<Insulation> gtmorewires$currentType = new ThreadLocal<>();

    @Unique
    private TextureAtlasSprite gtmorewires$wire32;
    @Unique
    private TextureAtlasSprite gtmorewires$wire64;
    @Unique
    private TextureAtlasSprite gtmorewires$cable32;
    @Unique
    private TextureAtlasSprite gtmorewires$cable64;

    @Inject(method = "registerIcons", at = @At("TAIL"))
    private void gtmorewires$registerIcons(TextureMap map, CallbackInfo ci) {
        gtmorewires$wire32 = map.registerSprite(new ResourceLocation("gtmorewires", "blocks/cable/wire_32"));
        gtmorewires$wire64 = map.registerSprite(new ResourceLocation("gtmorewires", "blocks/cable/wire_64"));
        gtmorewires$cable32 = map.registerSprite(new ResourceLocation("gtmorewires", "blocks/cable/insulation_5_32"));
        gtmorewires$cable64 = map.registerSprite(new ResourceLocation("gtmorewires", "blocks/cable/insulation_5_64"));
    }

    @Inject(method = "buildRenderer", at = @At("HEAD"))
    private void gtmorewires$captureType(PipeRenderContext renderContext,
                                     BlockPipe<?, ?, ?> blockPipe, IPipeTile<?, ?> pipeTile, IPipeType<?> pipeType,
                                     Material material, CallbackInfo ci) {
        gtmorewires$currentType.set(pipeType instanceof Insulation ? (Insulation) pipeType : null);
    }

    /**
     * The gtmorewires cables use the ordinal of their bare wire (10, 11) as insulation level so that burnt
     * cables turn into the correct wire block, so clamp it to the 16x ring texture (insulation_4).
     */
    @ModifyVariable(method = "buildRenderer", at = @At("STORE"), ordinal = 0)
    private int gtmorewires$clampInsulationLevel(int insulationLevel) {
        return Math.min(insulationLevel, 4);
    }

    /** Swaps the sprite passed to every {@code new IconTransformation(sprite)} in buildRenderer. */
    @ModifyArg(method = "buildRenderer",
               at = @At(value = "INVOKE",
                        target = "Lcodechicken/lib/vec/uv/IconTransformation;<init>(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"))
    private TextureAtlasSprite gtmorewires$swapSprite(TextureAtlasSprite sprite) {
        Insulation type = gtmorewires$currentType.get();
        int size = type == null ? 0 : GTWInsulations.getSize(type);
        if (size == 0) return sprite;

        boolean is64 = size == 64;
        if (sprite == wireTexture) {
            TextureAtlasSprite replacement = is64 ? gtmorewires$wire64 : gtmorewires$wire32;
            return replacement != null ? replacement : sprite;
        }
        if (sprite == insulationTextures[5]) {
            TextureAtlasSprite replacement = is64 ? gtmorewires$cable64 : gtmorewires$cable32;
            return replacement != null ? replacement : sprite;
        }
        return sprite;
    }
}
