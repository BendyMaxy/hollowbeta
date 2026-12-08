package com.hollowbeta.client;

import com.hollowbeta.HollowBeta;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogShape;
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
        if (!ClientHaunt.inHollow() || event.getType() != FogType.NONE) return;
        event.setNearPlaneDistance(0.0F);
        event.setFarPlaneDistance(26.0F);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (!ClientHaunt.inHollow()) return;
        event.setRed(0.10F);
        event.setGreen(0.09F);
        event.setBlue(0.06F);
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
        }
    }

    /** En la dimension liminal no suena musica: solo silencio y zumbido. */
    @SubscribeEvent
    public static void onSound(PlaySoundEvent event) {
        if (!ClientHaunt.inHollow()) return;
        SoundInstance s = event.getSound();
        if (s != null && s.getSource() == SoundSource.MUSIC) {
            event.setSound(null);
        }
    }

    private ClientEvents() {}
}
