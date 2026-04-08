package mod.tongzhuangwanwu;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(TongzhuangWanwuMod.MOD_ID)
public final class TongzhuangWanwuMod {
    public static final String MOD_ID = "tongzhuangwanwu";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredItem<CapturedMobBucketItem> CAPTURED_MOB_BUCKET = ITEMS.registerItem(
            "captured_mob_bucket",
            CapturedMobBucketItem::new,
            props -> props.stacksTo(1));

    public TongzhuangWanwuMod(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(TongzhuangWanwuMod::addCreative);
        NeoForge.EVENT_BUS.register(BucketCaptureEvents.class);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(CAPTURED_MOB_BUCKET);
        }
    }
}
