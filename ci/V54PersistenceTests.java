package com.moyan.mekae2infusion.test;

import com.moyan.mekae2infusion.content.converter.InfusionConverterBlockEntity;
import com.moyan.mekae2infusion.registry.ModBlocks;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.api.chemical.infuse.InfusionStack;
import mekanism.api.math.FloatingLong;
import mekanism.api.text.EnumColor;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.registries.MekanismInfuseTypes;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.interfaces.IRedstoneControl.RedstoneControl;
import mekanism.common.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("mekae2infusion")
@PrefixGameTestTemplate(false)
public class V54PersistenceTests {
    private static final String[] KEYS = {"componentUpgrade", "componentConfig", "componentEjector",
          "controlType", "Items", "EnergyContainers", "InfusionTanks"};

    @GameTest(templateNamespace = "forge", template = "empty", timeoutTicks = 200)
    public static void wrenchRoundTrip(GameTestHelper h) { roundTrip(h, true); }

    @GameTest(templateNamespace = "forge", template = "empty", timeoutTicks = 200)
    public static void breakRoundTrip(GameTestHelper h) { roundTrip(h, false); }

    private static void roundTrip(GameTestHelper h, boolean wrench) {
        var world = h.getLevel();
        var player = FakePlayerFactory.getMinecraft(world);
        // GameTestServer has no Mojang profile cache; seed Forge's normal name cache
        // for its synthetic player, as a real login would do on a regular server.
        try {
            var setUsername = net.minecraftforge.common.UsernameCache.class.getDeclaredMethod(
                  "setUsername", java.util.UUID.class, String.class);
            setUsername.setAccessible(true);
            setUsername.invoke(null, player.getUUID(), player.getGameProfile().getName());
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Cannot initialize the GameTest player's username cache", e);
        }
        player.setGameMode(GameType.SURVIVAL);
        var block = ModBlocks.INFUSION_CONVERTER.getBlock();
        h.assertTrue(block.asItem().getMaxStackSize() == 1, "Machines must not stack");
        BlockPos pos = h.absolutePos(new BlockPos(1, 2, 1));
        world.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        world.setBlockAndUpdate(pos, block.defaultBlockState());
        var tile = (InfusionConverterBlockEntity) world.getBlockEntity(pos);
        tile.setCustomName(Component.literal("V5.4 persistence"));
        tile.getComponent().addUpgrades(Upgrade.SPEED, 3);
        tile.getComponent().addUpgrades(Upgrade.ENERGY, 4);
        tile.getInventorySlots(null).get(0).setStack(new ItemStack(Items.COAL, 7));
        tile.getInventorySlots(null).get(1).setStack(new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("mekanism", "basic_chemical_tank"))));
        tile.getInventorySlots(null).get(2).setStack(new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("mekanism", "energy_tablet"))));
        tile.getComponent().getUpgradeSlot().setStack(new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("mekanism", "speed_upgrade")), 2));
        tile.getComponent().getUpgradeOutputSlot().setStack(new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("mekanism", "energy_upgrade"))));
        tile.getEnergyContainer().setEnergy(FloatingLong.create(12345));
        tile.infusionTank.setStack(new InfusionStack(MekanismInfuseTypes.CARBON.get(), 321));
        tile.getConfig().getConfig(TransmissionType.ITEM).setDataType(DataType.NONE, RelativeSide.FRONT);
        tile.getConfig().getConfig(TransmissionType.INFUSION).setDataType(DataType.OUTPUT, RelativeSide.LEFT);
        tile.getConfig().getConfig(TransmissionType.INFUSION).setEjecting(true);
        tile.getEjector().setStrictInput(true);
        tile.getEjector().setOutputColor(EnumColor.RED);
        tile.getEjector().setInputColor(RelativeSide.BACK, EnumColor.values()[1]);
        CompoundTag expected = tile.saveWithoutMetadata();

        for (int cycle = 0; cycle < 8; cycle++) {
            tile.setFacing(Direction.from2DDataValue(cycle % 4));
            tile.setControlType(RedstoneControl.values()[cycle % RedstoneControl.values().length]);
            expected = tile.saveWithoutMetadata();
            var state = world.getBlockState(pos);
            // Repeated loot previews must not mutate live containers or create drops.
            var previews = net.minecraft.world.level.block.Block.getDrops(state, world, pos, tile);
            h.assertTrue(previews.size() == 1 && previews.get(0).getCount() == 1, "Exactly one machine in loot");
            checkData(h, expected, previews.get(0).getOrCreateTag().getCompound("mekData"), "loot preview");
            h.assertTrue(expected.equals(tile.saveWithoutMetadata()), "Loot preview mutated source");
            if (wrench) {
                WorldUtils.dismantleBlock(state, world, pos, tile);
            } else {
                h.assertTrue(world.destroyBlock(pos, true, player), "Normal destruction failed");
                h.assertTrue(!world.destroyBlock(pos, true, player), "Removed block destroyed twice");
            }
            h.assertTrue(world.getBlockEntity(pos) == null, "Old machine still exists");
            var drops = world.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(1.5));
            h.assertTrue(drops.size() == 1, "Extra item drops/duplicated contents: " + drops.size());
            ItemStack carried = drops.get(0).getItem().copy();
            h.assertTrue(carried.is(block.asItem()) && carried.getCount() == 1, "Wrong machine count");
            checkData(h, expected, carried.getOrCreateTag().getCompound("mekData"), "carried item");
            drops.get(0).discard();
            pos = h.absolutePos(new BlockPos(1 + cycle % 2, 2, 1));
            world.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            // The real BlockItem placement path must consume the only carried item.
            player.setItemInHand(InteractionHand.MAIN_HAND, carried);
            var hit = new BlockHitResult(Vec3.atCenterOf(pos.below()).add(0, 0.5, 0),
                  Direction.UP, pos.below(), false);
            var context = new BlockPlaceContext(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
            var result = ((BlockItem) carried.getItem()).place(context);
            h.assertTrue(result.consumesAction(), "Placement failed");
            h.assertTrue(carried.isEmpty(), "Placed item was not consumed");
            tile = (InfusionConverterBlockEntity) world.getBlockEntity(pos);
            h.assertTrue(tile != null, "Placed machine missing");
            checkData(h, expected, tile.saveWithoutMetadata(), "placed machine");
            h.assertTrue(tile.getCustomName() != null && tile.getCustomName().getString().equals("V5.4 persistence"), "Name lost");
        }
        // Save/load once more without placement, exercising world persistence of restored data.
        var saved = tile.saveWithoutMetadata();
        tile.load(saved.copy());
        checkData(h, saved, tile.saveWithoutMetadata(), "world NBT reload");
        h.succeed();
    }

    private static void checkData(GameTestHelper h, CompoundTag expected, CompoundTag actual, String phase) {
        for (String key : KEYS) {
            h.assertTrue(expected.contains(key), "Fixture missing " + key);
            h.assertTrue(expected.get(key).equals(actual.get(key)), phase + " lost/changed " + key);
        }
    }
}
