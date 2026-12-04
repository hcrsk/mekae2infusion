package ci.compat;

import com.moyan.mekae2infusion.content.converter.InfusionConverterBlockEntity;
import com.moyan.mekae2infusion.registry.ModBlocks;
import mekanism.api.math.FloatingLong;
import mekanism.common.registries.MekanismInfuseTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import appeng.api.config.Actionable;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.blockentity.crafting.PatternProviderBlockEntity;
import java.nio.file.Files;
import java.nio.file.Path;

@Mod("compat_harness")
public class CompatibilityHarness {
    private MinecraftServer server;
    private InfusionConverterBlockEntity converter;
    private PatternProviderBlockEntity provider;
    private int ticks;
    private boolean done, pushed;
    private FloatingLong initialEnergy;
    private String phase = "persistence";
    public CompatibilityHarness() { MinecraftForge.EVENT_BUS.register(this); }
    private void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    @SubscribeEvent
    public void started(ServerStartedEvent event) {
        server = event.getServer();
        try {
            var world = server.overworld();
            world.setChunkForced(0,0,true);
            world.setChunkForced(1,0,true);
            V54PersistenceTests.wrenchRoundTrip(new CompatibilityHelper(world, new BlockPos(0,200,0)));
            V54PersistenceTests.breakRoundTrip(new CompatibilityHelper(world, new BlockPos(8,200,0)));
            System.out.println("COMPAT_ASSERT persistence_roundtrips PASS");
            phase = "functional_conversion";
            BlockPos pos = new BlockPos(20,200,0);
            world.setBlockAndUpdate(pos, ModBlocks.INFUSION_CONVERTER.getBlock().defaultBlockState());
            converter = (InfusionConverterBlockEntity)world.getBlockEntity(pos);
            converter.getEnergyContainer().setEnergy(converter.getEnergyContainer().getMaxEnergy());
            initialEnergy = converter.getEnergyContainer().getEnergy().copy();
            converter.getInventorySlots(null).get(0).setStack(new ItemStack(Items.COAL, 1));
            // A real AE2 provider points at the converter's default BACK item input.
            var providerPos = pos.relative(converter.getDirection().getOpposite());
            var block = ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("ae2","pattern_provider"));
            check(block != null, "AE2 pattern provider not registered");
            world.setBlockAndUpdate(providerPos,block.defaultBlockState());
            provider = (PatternProviderBlockEntity)world.getBlockEntity(providerPos);
        } catch (Throwable t) { finish(t); }
    }
    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || server == null || done) return;
        try {
            ticks++;
            if (provider.getMainNode().getGrid() != null)
                provider.getMainNode().getGrid().getEnergyService().injectPower(1000,Actionable.MODULATE);
            if (ticks == 160) {
                check(converter.getInventorySlots(null).get(0).isEmpty(), "Coal was not consumed by real ticks");
                check(converter.infusionTank.getStack().getType() == MekanismInfuseTypes.CARBON.get(), "Wrong infusion type");
                check(converter.infusionTank.getStored() == 10, "One coal must yield exactly 10 carbon");
                check(converter.getEnergyContainer().getEnergy().compareTo(initialEnergy) < 0, "Conversion consumed no energy");
                System.out.println("COMPAT_ASSERT coal_conversion PASS");
                phase = "ae2_provider";
                var pattern = PatternDetailsHelper.encodeProcessingPattern(
                    new GenericStack[]{new GenericStack(AEItemKey.of(Items.COAL),1)},
                    new GenericStack[]{new GenericStack(AEItemKey.of(Items.DIAMOND),1)});
                // Declared item output is only a placeholder: this tests provider delivery,
                // not a CPU crafting job or return of an Applied Mekanistics chemical key.
                provider.getLogic().getPatternInv().setItemDirect(0,pattern);
                provider.getLogic().updatePatterns();
            }
            if (ticks >= 180 && !pushed && provider.getMainNode().isActive()) {
                var details = provider.getLogic().getAvailablePatterns().get(0);
                var inputs = new KeyCounter();
                inputs.add(AEItemKey.of(Items.COAL),1);
                check(provider.getLogic().pushPattern(details,new KeyCounter[]{inputs}),"AE2 provider rejected delivery");
                pushed = true;
                System.out.println("COMPAT_ASSERT ae2_provider_delivery PASS");
            }
            if (ticks == 400) {
                check(pushed,"AE2 provider never became active/pushed");
                check(converter.infusionTank.getStored() == 20,"Provider coal did not convert to exactly 10 more carbon");
                check(converter.getInventorySlots(null).get(0).isEmpty(),"Provider input remains");
                System.out.println("COMPAT_ASSERT provider_conversion_conservation PASS");
                finish(null);
            }
        } catch (Throwable t) { finish(t); }
    }
    private void finish(Throwable failure) {
        if (done) return;
        done=true;
        try {
            var versions = new com.google.gson.JsonObject();
            for (var mod : ModList.get().getMods()) versions.addProperty(mod.getModId(),mod.getVersion().toString());
            var result = new com.google.gson.JsonObject();
            result.addProperty("status", failure == null ? "PASS" :
                failure instanceof LinkageError ? "API_LINKAGE" : "FUNCTIONAL_REGRESSION");
            result.addProperty("phase",phase);
            result.addProperty("ticks",ticks);
            result.add("loaded_mods",versions);
            result.addProperty("jei_client","NOT_TESTED");
            result.addProperty("full_cpu_crafting","NOT_TESTED");
            if (failure != null) {
                failure.printStackTrace();
                result.addProperty("error",failure.toString());
            }
            Files.writeString(Path.of("harness-result.json"),result.toString());
            System.out.println("COMPAT_RESULT "+result);
        } catch (Throwable t) { t.printStackTrace(); }
        server.halt(false);
    }
}
