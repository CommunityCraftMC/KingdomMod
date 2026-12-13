package dev.stephan.kingdommod.mixin;

import dev.stephan.kingdommod.ability.Ability;
import dev.stephan.kingdommod.ability.AbilityManager;
import dev.stephan.kingdommod.ability.TriggerType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class SoundEventMixin {

    @Inject(method = "handleSoundEvent", at = @At("HEAD"))
    private void onPlaySound(ClientboundSoundPacket packet, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (!client.isSameThread()) return;
        if (client.player == null || client.level == null) return;

        String soundId = packet.getSound().getRegisteredName();
        if (!soundId.equals("minecraft:entity.arrow.hit")) return;

        Vec3 soundPos = new Vec3(packet.getX(), packet.getY(), packet.getZ());

        boolean wasOurArrow = AbilityManager.trackedArrows.values().stream().anyMatch(box -> box.contains(soundPos));
        if (!wasOurArrow) return;

        AABB searchArea = new AABB(soundPos.x - 3, soundPos.y - 3, soundPos.z - 3,
                soundPos.x + 3, soundPos.y + 3, soundPos.z + 3);

        boolean hitLivingEntity = client.level.getEntitiesOfClass(
                LivingEntity.class, searchArea, e -> e != client.player
        ).stream().anyMatch(e -> {
            Vec3 pos = e.position();
            double dx = pos.x - soundPos.x;
            double dz = pos.z - soundPos.z;
            double xzDist = dx * dx + dz * dz;
            double width = e.getBbWidth();
            double threshold = (width * width);
            return xzDist < Math.max(1.0, threshold);
        });

        if (hitLivingEntity) {
            ItemStack held = client.player.getMainHandItem();
            for (Ability ability : AbilityManager.ABILITIES) {
                if (ability.trigger != TriggerType.SHOOT_BOW) continue;
                if (!AbilityManager.hasAbility(held, ability.abilityName)) continue;
                ability.tryActivate();
            }
        }
    }
}
