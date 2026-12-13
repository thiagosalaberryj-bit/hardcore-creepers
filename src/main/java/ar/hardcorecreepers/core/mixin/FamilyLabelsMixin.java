package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.Collectibles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.PaintingTextureManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PaintingTextureManager.class)
abstract class FamilyLabelsMixin {
    @Unique private static final ResourceLocation hc5$spanish = ResourceLocation.parse("hc5core:family_es");

    // Only the client chooses the labels. The painting saved in the world stays the same.
    @ModifyArg(method = "get", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/resources/PaintingTextureManager;getSprite(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"),
        index = 0)
    private ResourceLocation hc5$localizedPortrait(ResourceLocation sprite) {
        if (Collectibles.FAMILY.location().equals(sprite)
            && Minecraft.getInstance().getLanguageManager().getSelected().startsWith("es_")) {
            return hc5$spanish;
        }
        return sprite;
    }
}
