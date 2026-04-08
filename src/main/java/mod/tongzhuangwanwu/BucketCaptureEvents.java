package mod.tongzhuangwanwu;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.entity.PartEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class BucketCaptureEvents {

    private BucketCaptureEvents() {
    }

    @SubscribeEvent
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (tryCapture(event.getEntity(), event.getHand(), event.getTarget(), event.getLevel())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (tryCapture(event.getEntity(), event.getHand(), event.getTarget(), event.getLevel())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    /**
     * @return true if this mod handled the interaction (caller should cancel the NeoForge event).
     */
    private static boolean tryCapture(Player player, net.minecraft.world.InteractionHand hand, Entity target, net.minecraft.world.level.Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.WATER_BUCKET)) {
            return false;
        }
        Entity capture = target;
        if (capture instanceof PartEntity<?> part) {
            capture = part.getParent();
        }
        if (!(capture instanceof LivingEntity living) || !living.isAlive()) {
            return false;
        }
        if (living instanceof Player) {
            return false;
        }
        if (living instanceof Bucketable) {
            return false;
        }

        living.stopRiding();
        living.ejectPassengers();

        ItemStack bucket = CapturedMobBucketItem.createFromLiving(
                serverLevel,
                living,
                TongzhuangWanwuMod.CAPTURED_MOB_BUCKET.get());
        if (bucket.isEmpty()) {
            return false;
        }

        living.discard();

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        if (stack.isEmpty()) {
            player.setItemInHand(hand, bucket);
        } else if (!player.getInventory().add(bucket)) {
            player.drop(bucket, false);
        }

        player.playSound(SoundEvents.BUCKET_FILL_FISH, 1.0F, 1.0F);
        return true;
    }
}
