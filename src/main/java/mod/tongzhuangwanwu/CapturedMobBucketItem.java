package mod.tongzhuangwanwu;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.TagValueInput;
import org.jspecify.annotations.Nullable;

public class CapturedMobBucketItem extends BucketItem {
    private static final String ENTITY_KEY = "Entity";

    public CapturedMobBucketItem(Item.Properties properties) {
        super(Fluids.WATER, properties);
    }

    public static ItemStack createFromLiving(ServerLevel level, LivingEntity living, Item item) {
        try (ProblemReporter.ScopedCollector scoped = new ProblemReporter.ScopedCollector(TongzhuangWanwuMod.LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(scoped, level.registryAccess());
            if (!living.save(output)) {
                return ItemStack.EMPTY;
            }
            CompoundTag entityTag = output.buildResult();
            entityTag.remove("Pos");
            entityTag.remove("Motion");
            entityTag.remove("Rotation");
            entityTag.remove("UUID");
            entityTag.remove("WorldUUIDLeast");
            entityTag.remove("WorldUUIDMost");

            CompoundTag root = new CompoundTag();
            root.put(ENTITY_KEY, entityTag);

            ItemStack stack = new ItemStack(item);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
            return stack;
        }
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay tooltipDisplay,
            Consumer<Component> tooltipAdder,
            TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, tooltipFlag);
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return;
        }
        CompoundTag root = customData.copyTag();
        if (!root.contains(ENTITY_KEY)) {
            return;
        }
        CompoundTag entityTag = root.getCompoundOrEmpty(ENTITY_KEY);
        HolderLookup.@Nullable Provider registries = context.registries();
        if (registries == null) {
            return;
        }
        try (ProblemReporter.ScopedCollector scoped = new ProblemReporter.ScopedCollector(TongzhuangWanwuMod.LOGGER)) {
            EntityType.by(TagValueInput.create(scoped, registries, entityTag))
                    .ifPresent(t -> tooltipAdder.accept(
                            Component.translatable(t.getDescriptionId()).withStyle(ChatFormatting.GRAY)));
        }
    }

    @Override
    protected void playEmptySound(@Nullable LivingEntity entity, LevelAccessor level, BlockPos pos) {
        level.playSound(entity, pos, SoundEvents.BUCKET_EMPTY_FISH, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    public void checkExtraContent(@Nullable LivingEntity maybePlayer, Level level, ItemStack stack, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel && stack.has(DataComponents.CUSTOM_DATA)) {
            CompoundTag root = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            if (root.contains(ENTITY_KEY)) {
                CompoundTag entityTag = root.getCompoundOrEmpty(ENTITY_KEY);
                Entity entity = EntityType.loadEntityRecursive(
                        entityTag, serverLevel, EntitySpawnReason.BUCKET, EntityProcessor.NOP);
                if (entity != null) {
                    double x = pos.getX() + 0.5;
                    double z = pos.getZ() + 0.5;
                    double y = pos.getY() + 0.65;
                    entity.snapTo(x, y, z, entity.getYRot(), entity.getXRot());
                    serverLevel.addFreshEntityWithPassengers(entity);
                    entity.playSound(SoundEvents.BUCKET_EMPTY_FISH, 1.0F, 1.0F);
                    level.gameEvent(maybePlayer, net.minecraft.world.level.gameevent.GameEvent.ENTITY_PLACE, pos);
                }
            }
        }
        super.checkExtraContent(maybePlayer, level, stack, pos);
    }
}
