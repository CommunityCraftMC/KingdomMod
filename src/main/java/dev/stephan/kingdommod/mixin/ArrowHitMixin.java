package dev.stephan.kingdommod.mixin;

import dev.stephan.kingdommod.ability.Ability;
import dev.stephan.kingdommod.ability.AbilityManager;
import dev.stephan.kingdommod.ability.TriggerType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class ArrowHitMixin {

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void onEntityHit(EntityHitResult entityHitResult, CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;

        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        if (arrow.getOwner() != client.player) return;

        ItemStack held = client.player.getMainHandItem();
        for (Ability ability : AbilityManager.ABILITIES) {
            if (ability.trigger != TriggerType.SHOOT_BOW) continue;
            if (!AbilityManager.hasAbility(held, ability.abilityName)) continue;
            ability.tryActivate();
        }
    }
}
