package com.hollowbeta.client;

import com.hollowbeta.HollowBeta;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Ambiente "Beta liminal": niebla cercana, silencio, camara que se inclina con el miedo. */
@Mod.EventBusSubscriber(modid = HollowBeta.MODID, value = Dist.CLIENT)
public final class ClientEvents {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ClientHaunt.tick();
        }
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog event) {
        if (event.getType() != FogType.NONE) return;
        float far = -1.0F;
        if (ClientHaunt.inHollow()) {
            far = ourFar();
        } else {
            float inten = ClientHaunt.intensity();
            if (inten > 60.0F) far = Math.max(22.0F, event.getFarPlaneDistance() * (1.0F - (inten - 60.0F) / 70.0F));
            if (ClientHaunt.eclipseTicks > 0) far = far < 0.0F ? 34.0F : Math.min(far, 34.0F);
        }
        if (far < 0.0F) return;
        event.setNearPlaneDistance(0.0F);
        event.setFarPlaneDistance(far);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    /** Distancia de niebla por mundo: los exteriores dejan ver mas lejos (el color lo pone cada bioma). */
    private static float ourFar() {
        Minecraft mc = Minecraft.getInstance();
        com.hollowbeta.world.Realms.Realm r = mc.level == null ? null : com.hollowbeta.world.Realms.byKey(mc.level.dimension());
        if (r == null) return 30.0F;
        return switch (r.index()) {
            case 1, 8, 11 -> 52.0F;
            case 13 -> 34.0F;
            case 15, 16 -> 48.0F;
            default -> 32.0F;
        };
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (ClientHaunt.eclipseTicks > 0 && !ClientHaunt.inHollow()) {
            event.setRed(0.20F);
            event.setGreen(0.02F);
            event.setBlue(0.02F);
        }
    }

    /** El campo de vision "respira" y tiembla con el miedo. */
    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float inten = ClientHaunt.intensity();
        if (ClientHaunt.inHollow()) inten = Math.max(inten, 55.0F);
        if (inten <= 40.0F && ClientHaunt.glitchTicks <= 0) return;
        double t = (mc.level.getGameTime() + event.getPartialTick()) / 20.0D;
        double amp = Math.max(0.0D, (inten - 40.0D) / 60.0D) * 2.2D;
        double fov = event.getFOV() + Math.sin(t * 1.3D) * amp;
        if (ClientHaunt.glitchTicks > 0) fov += (ClientHaunt.RAND.nextDouble() - 0.5D) * 6.0D;
        event.setFOV(fov);
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float inten = ClientHaunt.intensity();
        if (ClientHaunt.inHollow()) inten = Math.max(inten, 55.0F);
        if (inten > 50.0F) {
            double t = (mc.level.getGameTime() + event.getPartialTick()) / 20.0D;
            float roll = (float) (Math.sin(t * 0.7D) * 0.6D * (inten - 50.0F) / 50.0F);
            if (ClientHaunt.glitchTicks > 0) {
                roll += (ClientHaunt.RAND.nextFloat() - 0.5F) * 3.0F;
            }
            event.setRoll(event.getRoll() + roll);
            // tics: sacudidas cortas e involuntarias de la camara
            long gt = mc.level.getGameTime();
            if (inten > 72.0F && (gt / 7L) % 11L == 0L) {
                event.setYaw(event.getYaw() + (ClientHaunt.RAND.nextFloat() - 0.5F) * 2.4F);
                event.setPitch(event.getPitch() + (ClientHaunt.RAND.nextFloat() - 0.5F) * 1.6F);
            }
        }
    }

    /** En la dimension liminal no suena musica: solo silencio y zumbido. */
    @SubscribeEvent
    public static void onSound(PlaySoundEvent event) {
        SoundInstance s = event.getSound();
        if (s == null) return;
        if (ClientHaunt.silenceTicks > 0) {
            event.setSound(null); // silencio total
            return;
        }
        if (ClientHaunt.inHollow() && s.getSource() == SoundSource.MUSIC) {
            event.setSound(null);
        }
    }

    private ClientEvents() {}
}
