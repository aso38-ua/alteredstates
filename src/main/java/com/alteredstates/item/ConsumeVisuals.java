package com.alteredstates.item;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.RawAnimation;

/** Visuales de un ítem consumible animado. Todo sale del id; sin tints, clips múltiples ni glow. */
public final class ConsumeVisuals {
    private static final String MOD = "alteredstates";
    public static final String DEFAULT_CLIP = "use";

    private final String id;
    private final ResourceLocation model, fpModel, texture, fpAnimation, thirdPerson;
    private final RawAnimation useClip;

    private ConsumeVisuals(String id, String clip) {
        this.id = id;
        this.model = rl("geo/item/" + id + ".geo.json");
        this.fpModel = rl("geo/item/" + id + "_fp.geo.json");
        this.texture = rl("textures/item/" + id + "_fp.png");   // antes: ... + id + ".png"
        this.fpAnimation = rl("animations/item/" + id + ".animation.json");
        this.thirdPerson = rl(id);                       // PAL: player_animations/<id>.json
        this.useClip = RawAnimation.begin().thenPlayAndHold(clip);
    }

    public static ConsumeVisuals of(String id) { return new ConsumeVisuals(id, DEFAULT_CLIP); }

    /** Solo si en el .animation.json la animación no se llama "use". */
    public ConsumeVisuals withClip(String clip) { return new ConsumeVisuals(id, clip); }

    public String id() { return id; }
    public ResourceLocation model() { return model; }
    public ResourceLocation fpModel() { return fpModel; }
    public ResourceLocation texture() { return texture; }
    public ResourceLocation fpAnimation() { return fpAnimation; }
    public ResourceLocation thirdPerson() { return thirdPerson; }
    public RawAnimation useClip() { return useClip; }

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD, path);
    }
}