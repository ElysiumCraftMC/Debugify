package dev.isxander.debugify.test;

import com.mojang.authlib.GameProfile;
import dev.isxander.debugify.Debugify;
import dev.isxander.debugify.error.DebugifyErrorHandler;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.BreakDoorGoal;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.phase.PhaseType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CaveSpiderEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.CatVariant;
import net.minecraft.entity.passive.FoxEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.network.packet.c2s.play.UpdateCommandBlockMinecartC2SPacket;
import net.minecraft.network.packet.s2c.play.CommandTreeS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.BannedIpEntry;
import net.minecraft.server.BannedPlayerEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.OperatorEntry;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.command.LocateCommand;
import net.minecraft.server.dedicated.AbstractPropertiesHandler;
import net.minecraft.server.dedicated.ServerPropertiesHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.test.GameTest;
import net.minecraft.test.GameTestException;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.FileNameUtil;
import net.minecraft.util.Hand;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.registry.Registry;
import net.minecraft.village.raid.Raid;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.SaveProperties;
import net.minecraft.world.WorldEvents;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.densityfunction.DensityFunction;
import net.minecraft.world.gen.densityfunction.DensityFunctionTypes;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureKeys;
import net.minecraft.world.level.ServerWorldProperties;
import net.minecraft.world.spawner.CatSpawner;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.spongepowered.asm.mixin.extensibility.IMixinErrorHandler;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Every test named after a bug fails when its fix is disabled, which can be verified by
 * running them with <code>"default_disabled": true</code> in the config. The only exception
 * is MC-271899 if C2ME is installed, because it fixes the bug as well.
 */
public class ServerFixTests implements FabricGameTest {
    private static final String LAST_BATCH = "zz_last";

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc8187(TestContext context) {
        BlockPos sapling = new BlockPos(3, 2, 3);
        fill(context, new BlockPos(1, 1, 1), new BlockPos(6, 1, 6), Blocks.DIRT);
        fill(context, sapling, sapling.add(1, 0, 1), Blocks.SPRUCE_SAPLING);
        context.setBlockState(sapling.north(), Blocks.STONE);
        context.setBlockState(sapling.west(), Blocks.STONE);

        ServerWorld world = context.getWorld();
        BlockPos pos = context.getAbsolutePos(sapling);
        BlockState state = Blocks.SPRUCE_SAPLING.getDefaultState().with(SaplingBlock.STAGE, 1);
        for (int i = 0; i < 100 && world.getBlockState(pos).isOf(Blocks.SPRUCE_SAPLING); i++) {
            ((SaplingBlock) Blocks.SPRUCE_SAPLING).generate(world, pos, state, world.getRandom());
        }
        context.expectBlock(Blocks.SPRUCE_LOG, sapling);
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc44654(TestContext context) {
        TestPlayer player = TestPlayer.join(context, 4.5, 2, 4.5, GameMode.SPECTATOR);
        AreaEffectCloudEntity cloud = context.spawnEntity(EntityType.AREA_EFFECT_CLOUD, new BlockPos(2, 3, 2));
        cloud.setDuration(1000);
        EndCrystalEntity crystal = context.spawnEntity(EntityType.END_CRYSTAL, new BlockPos(6, 3, 6));
        context.waitAndRun(30, () -> {
            player.clearPackets();
            cloud.requestTeleport(cloud.getX() + 1, cloud.getY(), cloud.getZ());
            crystal.requestTeleport(crystal.getX(), crystal.getY() + 1, crystal.getZ());
            context.waitAndRun(10, () -> {
                check(receivedPosition(player, cloud), "area effect cloud position wasn't sent");
                check(receivedPosition(player, crystal), "end crystal position wasn't sent");
                cloud.discard();
                crystal.discard();
                player.leave();
                context.complete();
            });
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc82263(TestContext context) {
        TestPlayer player = TestPlayer.join(context, 4.5, 2, 4.5, GameMode.SPECTATOR);
        context.waitAndRun(20, () -> {
            EnderDragonEntity dragon = context.spawnEntity(EntityType.ENDER_DRAGON, new BlockPos(4, 30, 4));
            dragon.getPhaseManager().setPhase(PhaseType.HOLDING_PATTERN);
            player.clearPackets();
            dragon.damagePart(dragon.head, DamageSource.player(player), 10000);
            check(dragon.getPhaseManager().getCurrent().getType() == PhaseType.DYING, "dragon isn't dying");
            check(!player.heard(SoundEvents.ENTITY_GENERIC_DEATH), "generic death sound was played");
            dragon.discard();
            player.leave();
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc84661(TestContext context) {
        check(StatusEffects.GLOWING.getCategory() == StatusEffectCategory.HARMFUL, "glowing isn't harmful");
        check(StatusEffects.LEVITATION.getCategory() == StatusEffectCategory.HARMFUL, "levitation changed");
        check(StatusEffects.LUCK.getCategory() == StatusEffectCategory.BENEFICIAL, "luck changed");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc170462(TestContext context) {
        check(StatusEffects.BAD_OMEN.getCategory() == StatusEffectCategory.HARMFUL, "bad omen isn't harmful");
        check(StatusEffects.HERO_OF_THE_VILLAGE.getCategory() == StatusEffectCategory.BENEFICIAL, "hero of the village changed");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc94054(TestContext context) {
        CaveSpiderEntity spider = context.spawnMob(EntityType.CAVE_SPIDER, new BlockPos(4, 2, 4));
        BlockPos target = spider.getBlockPos();
        Vec3d pos = Vec3d.ofCenter(target).add(0.9, 0, 0);
        spider.setPosition(pos);
        EntityNavigation navigation = spider.getNavigation();
        navigation.findPathTo(target, 0);
        navigation.stop();
        navigation.tick();
        check(!spider.getMoveControl().isMoving(), "spider keeps circling its target");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc100991(TestContext context) {
        TestPlayer player = TestPlayer.join(context, 4.5, 2, 4.5, GameMode.SURVIVAL);
        ItemStack rod = new ItemStack(Items.FISHING_ROD);
        player.setStackInHand(Hand.MAIN_HAND, rod);
        PigEntity pig = context.spawnMob(EntityType.PIG, new BlockPos(2, 2, 2));
        FishingBobberEntity bobber = new FishingBobberEntity(player, context.getWorld(), 0, 0);
        Reflect.set(FishingBobberEntity.class, bobber, "field_7165", "Lnet/minecraft/class_1297;", pig);
        bobber.use(rod);
        check(pig.getDamageTracker().getBiggestAttacker() == player, "pulling doesn't count as an attack");
        pig.discard();
        player.leave();
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 300)
    public void mc105068(TestContext context) {
        fill(context, new BlockPos(1, 1, 1), new BlockPos(6, 1, 6), Blocks.STONE);
        TestPlayer defender = TestPlayer.join(context, 2.5, 2, 2.5, GameMode.SURVIVAL);
        TestPlayer attacker = TestPlayer.join(context, 2.5, 2, 4.5, GameMode.SURVIVAL);
        defender.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.SHIELD));
        attacker.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        // players are invulnerable for 60 ticks after joining
        context.waitAndRun(80, () -> {
            defender.setCurrentHand(Hand.OFF_HAND);
            context.waitAndRun(20, () -> {
                check(defender.isBlocking(), "defender isn't blocking");
                attacker.clearPackets();
                defender.clearPackets();
                attacker.attack(defender);
                check(defender.getHealth() == defender.getMaxHealth(), "attack wasn't blocked");
                check(!attacker.heard(SoundEvents.ENTITY_PLAYER_HURT), "attacker heard the hurt sound");
                check(attacker.heard(SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS), "attacker didn't hear the shield");
                check(!defender.heard(SoundEvents.ITEM_SHIELD_BLOCK), "defender hears the shield twice");
                defender.clearActiveItem();
                context.waitAndRun(30, () -> {
                    attacker.clearPackets();
                    attacker.attack(defender);
                    check(attacker.heard(SoundEvents.ENTITY_PLAYER_HURT), "attacker didn't hear the unblocked hit");
                    check(!attacker.heard(SoundEvents.ITEM_SHIELD_BLOCK), "attacker heard a shield for an unblocked hit");
                    attacker.leave();
                    defender.leave();
                    context.complete();
                });
            });
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc123450(TestContext context) {
        TestPlayer player = TestPlayer.join(context, 4.5, 2, 4.5, GameMode.SPECTATOR);
        context.setBlockState(new BlockPos(4, 3, 7), Blocks.STONE);
        ItemFrameEntity frame = new ItemFrameEntity(context.getWorld(), context.getAbsolutePos(new BlockPos(4, 3, 6)), Direction.NORTH);
        context.getWorld().spawnEntity(frame);
        frame.setHeldItemStack(new ItemStack(Items.DIAMOND));
        context.waitAndRun(20, () -> {
            player.clearPackets();
            frame.readNbt(frame.writeNbt(new NbtCompound()));
            check(!player.heard(SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM), "sound was played when reading from NBT");
            frame.setHeldItemStack(new ItemStack(Items.EMERALD));
            check(player.heard(SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM), "sound wasn't played when setting the item");
            frame.discard();
            player.leave();
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc123605(TestContext context) {
        GameRules rules = new GameRules();
        ServerWorldProperties worldProperties = (ServerWorldProperties) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[] { ServerWorldProperties.class },
                (proxy, method, args) -> method.getReturnType() == GameRules.class ? rules : null);
        SaveProperties saveProperties = (SaveProperties) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[] { SaveProperties.class },
                (proxy, method, args) -> method.getReturnType() == ServerWorldProperties.class ? worldProperties : null);
        Reflect.call(MinecraftServer.class, context.getWorld().getServer(), "method_17977", "(Lnet/minecraft/class_5219;)V", new Class[] { SaveProperties.class }, saveProperties);
        check(!rules.getBoolean(GameRules.DO_WEATHER_CYCLE), "weather cycle is still enabled");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc131562(TestContext context) {
        TestPlayer player = TestPlayer.join(context, 4.5, 2, 4.5, GameMode.CREATIVE);
        PlayerManager playerManager = context.getWorld().getServer().getPlayerManager();
        playerManager.getOpList().add(new OperatorEntry(player.getGameProfile(), 4, false));
        CommandBlockMinecartEntity minecart = context.spawnEntity(EntityType.COMMAND_BLOCK_MINECART, new BlockPos(2, 2, 2));
        context.waitAndRun(10, () -> {
            player.clearPackets();
            player.networkHandler.onUpdateCommandBlockMinecart(new UpdateCommandBlockMinecartC2SPacket(minecart.getId(), "", true));
            check(player.received(GameMessageS2CPacket.class).findAny().isEmpty(), "message was sent for an empty command");
            player.networkHandler.onUpdateCommandBlockMinecart(new UpdateCommandBlockMinecartC2SPacket(minecart.getId(), "help", true));
            check(player.received(GameMessageS2CPacket.class).count() == 1, "message wasn't sent for a command");
            playerManager.getOpList().remove(player.getGameProfile());
            minecart.discard();
            player.leave();
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc133218(TestContext context) {
        TestPlayer player = TestPlayer.join(context, 4.5, 2, 4.5, GameMode.SURVIVAL);
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.POTION));
        player.setCurrentHand(Hand.MAIN_HAND);
        check(player.isUsingItem(), "player isn't using the potion");
        withGameRule(context, GameRules.KEEP_INVENTORY, true, () -> player.damage(DamageSource.OUT_OF_WORLD, 1000));
        check(player.isDead(), "player is still alive");
        check(!player.isUsingItem(), "player is still using the potion");
        check(player.getMainHandStack().isOf(Items.POTION), "potion wasn't kept");
        player.leave();
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc134110(TestContext context) {
        BlockPos left = new BlockPos(1, 2, 1);
        BlockState chest = Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, Direction.NORTH);
        ServerWorld world = context.getWorld();
        for (BlockMirror mirror : BlockMirror.values()) {
            setBlock(context, left, chest.with(ChestBlock.CHEST_TYPE, ChestType.LEFT));
            setBlock(context, left.east(), chest.with(ChestBlock.CHEST_TYPE, ChestType.RIGHT));
            check(isConnected(context, left) && isConnected(context, left.east()), "test chests aren't connected");

            StructureTemplate template = new StructureTemplate();
            template.saveFromWorld(world, context.getAbsolutePos(left), new Vec3i(2, 1, 1), false, null);
            BlockPos corner = new BlockPos(4, 2, 4);
            StructurePlacementData placement = new StructurePlacementData().setMirror(mirror);
            template.place(world, context.getAbsolutePos(corner), context.getAbsolutePos(corner), placement, world.getRandom(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);

            List<BlockPos> halves = BlockPos.stream(corner.add(-2, 0, -2), corner.add(2, 0, 2))
                    .map(BlockPos::toImmutable)
                    .filter(pos -> context.getBlockState(pos).isOf(Blocks.CHEST))
                    .toList();
            check(halves.size() == 2, "expected 2 chest halves, found " + halves.size());
            halves.forEach(pos -> check(isConnected(context, pos), "chest is broken when mirrored with " + mirror));
            halves.forEach(pos -> setBlock(context, pos, Blocks.AIR.getDefaultState()));
        }
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc136249(TestContext context) {
        fill(context, new BlockPos(1, 1, 1), new BlockPos(6, 1, 6), Blocks.STONE);
        fill(context, new BlockPos(1, 2, 1), new BlockPos(6, 4, 6), Blocks.WATER);
        TestPlayer player = TestPlayer.join(context, 3.5, 2.5, 3.5, GameMode.SURVIVAL);
        context.waitAndRun(5, () -> {
            check(player.isTouchingWater(), "player isn't in water");
            double normal = riptideSpeed(context, player);
            ItemStack boots = new ItemStack(Items.DIAMOND_BOOTS);
            boots.addEnchantment(Enchantments.DEPTH_STRIDER, 3);
            player.equipStack(EquipmentSlot.FEET, boots);
            double withDepthStrider = riptideSpeed(context, player);
            check(normal > 0.3 && Math.abs(normal - withDepthStrider) < 1.0E-6, "speed is " + withDepthStrider + " instead of " + normal);
            player.leave();
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc139041(TestContext context) {
        TestPlayer player = TestPlayer.join(context, 4.5, 2, 4.5, GameMode.CREATIVE);
        context.waitAndRun(20, () -> {
            ItemStack rod = new ItemStack(Items.FISHING_ROD);
            player.setStackInHand(Hand.MAIN_HAND, rod);
            player.clearPackets();
            rod.use(context.getWorld(), player, Hand.MAIN_HAND);
            check(player.heard(SoundEvents.ENTITY_FISHING_BOBBER_THROW, SoundCategory.PLAYERS), "throw sound has the wrong category");
            rod.use(context.getWorld(), player, Hand.MAIN_HAND);
            check(player.heard(SoundEvents.ENTITY_FISHING_BOBBER_RETRIEVE, SoundCategory.PLAYERS), "retrieve sound has the wrong category");
            player.leave();
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc147659(TestContext context) {
        ServerWorld world = context.getWorld();
        Structure structure = world.getRegistryManager().get(Registry.STRUCTURE_KEY).get(StructureKeys.SWAMP_HUT);
        ChunkGenerator generator = world.getChunkManager().getChunkGenerator();
        ChunkPos chunkPos = new ChunkPos(context.getAbsolutePos(new BlockPos(4, 2, 4)));
        StructureStart start = structure.createStructureStart(world.getRegistryManager(), generator, generator.getBiomeSource(), world.getChunkManager().getNoiseConfig(),
                world.getStructureTemplateManager(), world.getSeed(), chunkPos, 0, world, biome -> true);
        BlockBox box = start.getBoundingBox();
        ChunkPos.stream(new ChunkPos(new BlockPos(box.getMinX(), 0, box.getMinZ())), new ChunkPos(new BlockPos(box.getMaxX(), 0, box.getMaxZ())))
                .forEach(pos -> world.getChunk(pos.x, pos.z).addStructureReference(structure, chunkPos.toLong()));
        world.getChunk(chunkPos.x, chunkPos.z).setStructureStart(structure, start);

        BlockPos center = box.getCenter();
        for (int i = 0; i < 20; i++) {
            Reflect.call(CatSpawner.class, new CatSpawner(), "method_20262", "(Lnet/minecraft/class_2338;Lnet/minecraft/class_3218;)I", new Class[] { BlockPos.class, ServerWorld.class }, center, world);
        }
        List<CatEntity> cats = world.getEntitiesByClass(CatEntity.class, Box.from(box), cat -> true);
        check(cats.size() == 20, "expected 20 cats, found " + cats.size());
        check(cats.stream().allMatch(cat -> cat.getVariant() == CatVariant.ALL_BLACK), "not every cat is black");
        cats.forEach(Entity::discard);
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc147784(TestContext context) {
        BlockPos table = new BlockPos(4, 2, 4);
        context.setBlockState(table, Blocks.FLETCHING_TABLE);
        context.setBlockState(table.up(), Blocks.CRAFTING_TABLE);
        TestPlayer player = TestPlayer.join(context, 2.5, 2, 2.5, GameMode.SPECTATOR);
        context.waitAndRun(5, () -> {
            player.clearPackets();
            interactWith(context, player, table);
            check(player.received(OpenScreenS2CPacket.class).findAny().isEmpty(), "fletching table opened a screen");
            interactWith(context, player, table.up());
            check(player.received(OpenScreenS2CPacket.class).findAny().isPresent(), "crafting table didn't open a screen");
            player.leave();
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc153010(TestContext context) {
        BlockPos pos = new BlockPos(4, 2, 4);
        killFox(context, pos, false);
        context.dontExpectItemAt(Items.EMERALD, pos, 3);
        killFox(context, pos, true);
        context.expectItemAt(Items.EMERALD, pos, 3);
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc158900(TestContext context) {
        PlayerManager playerManager = context.getWorld().getServer().getPlayerManager();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "TempBanned");
        InetSocketAddress address = new InetSocketAddress("192.0.2.1", 12345);
        Date past = new Date(System.currentTimeMillis() - 1000);
        Date future = new Date(System.currentTimeMillis() + 100000);

        playerManager.getUserBanList().add(new BannedPlayerEntry(profile, null, null, past, null));
        check(!isBanned(playerManager, address, profile), "expired player ban still applies");
        playerManager.getUserBanList().add(new BannedPlayerEntry(profile, null, null, future, null));
        check(isBanned(playerManager, address, profile), "active player ban doesn't apply");
        playerManager.getUserBanList().remove(profile);

        playerManager.getIpBanList().add(new BannedIpEntry("192.0.2.1", null, null, past, null));
        check(!isBanned(playerManager, address, profile), "expired IP ban still applies");
        playerManager.getIpBanList().add(new BannedIpEntry("192.0.2.1", null, null, future, null));
        check(isBanned(playerManager, address, profile), "active IP ban doesn't apply");
        playerManager.getIpBanList().remove("192.0.2.1");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc159283(TestContext context) {
        DensityFunction endIslands = DensityFunctionTypes.endIslands(1234);
        // vanilla overflows at 370,720 blocks
        int islands = 0;
        for (int x = 380_000; x < 480_000; x += 80) {
            double density = endIslands.sample(new DensityFunction.UnblendedNoisePos(x, 0, 0));
            check(!Double.isNaN(density), "density is NaN at " + x);
            if (density > 0) islands++;
        }
        check(islands > 0, "no islands generate");
        check(endIslands.sample(new DensityFunction.UnblendedNoisePos(0, 0, 0)) == 0.5625, "main island changed");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 300)
    public void mc168573(TestContext context) {
        fill(context, new BlockPos(1, 1, 1), new BlockPos(6, 1, 6), Blocks.STONE);
        TestPlayer defender = TestPlayer.join(context, 2.5, 2, 2.5, GameMode.SURVIVAL);
        TestPlayer attacker = TestPlayer.join(context, 2.5, 2, 4.5, GameMode.SURVIVAL);
        ItemStack shield = new ItemStack(Items.SHIELD);
        shield.setDamage(shield.getMaxDamage() - 1);
        defender.setStackInHand(Hand.OFF_HAND, shield);
        attacker.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        context.waitAndRun(80, () -> {
            defender.setCurrentHand(Hand.OFF_HAND);
            context.waitAndRun(20, () -> {
                check(defender.isBlocking(), "defender isn't blocking");
                attacker.attack(defender);
                check(defender.getOffHandStack().isEmpty(), "shield didn't break");
                check(!defender.isUsingItem(), "defender is still using the broken shield");
                attacker.leave();
                defender.leave();
                context.complete();
            });
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc176806(TestContext context) {
        BlockPos anchor = new BlockPos(4, 2, 4);
        context.setBlockState(anchor, Blocks.RESPAWN_ANCHOR);
        TestPlayer player = TestPlayer.join(context, 2.5, 2, 2.5, GameMode.SURVIVAL);
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.GLOWSTONE));
        interactWith(context, player, anchor);
        check(player.getMainHandStack().isEmpty(), "glowstone wasn't used");
        check(player.getStatHandler().getStat(Stats.USED, Items.GLOWSTONE) == 1, "statistic wasn't increased");
        player.leave();
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc177381(TestContext context) {
        float distance = Reflect.call(LocateCommand.class, null, "method_13439", "(IIII)F", new Class[] { int.class, int.class, int.class, int.class }, 0, 0, 300_000, 400_000);
        check(distance == 500_000, "distance is " + distance);
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc183990(TestContext context) {
        ZombieEntity zombie = context.spawnMob(EntityType.ZOMBIE, new BlockPos(2, 2, 2));
        PigEntity pig = context.spawnMob(EntityType.PIG, new BlockPos(5, 2, 5));
        zombie.setAiDisabled(true);
        zombie.setTarget(pig);
        context.waitAndRun(2, () -> {
            check(zombie.getTarget() == pig, "living target was cleared");
            pig.damage(DamageSource.OUT_OF_WORLD, 1000);
            context.waitAndRun(2, () -> {
                check(zombie.getTarget() == null, "dead target wasn't cleared");
                zombie.discard();
                context.complete();
            });
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc187100(TestContext context) {
        EnderDragonEntity dragon = EntityType.ENDER_DRAGON.create(context.getWorld());
        dragon.setPosition(context.getAbsolute(new Vec3d(4, 5, 4)));
        EndCrystalEntity crystal = context.spawnEntity(EntityType.END_CRYSTAL, new BlockPos(6, 3, 6));
        for (int i = 0; i < 200; i++) tickWithEndCrystals(dragon);
        check(dragon.connectedCrystal == crystal, "living dragon doesn't connect to the crystal");
        dragon.setHealth(0);
        dragon.tick();
        check(dragon.ticksSinceDeath == 1, "dragon isn't dying");
        check(dragon.connectedCrystal == null, "dying dragon is still connected to the crystal");
        crystal.discard();
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc201374(TestContext context) {
        BlockPos campfire = new BlockPos(4, 2, 4);
        BlockPos obstruction = campfire.up(2);
        context.setBlockState(campfire, Blocks.CAMPFIRE);
        BlockPos checked = context.getAbsolutePos(obstruction.up());
        check(CampfireBlock.isLitCampfireInRange(context.getWorld(), checked), "smoke doesn't reach without an obstruction");

        context.setBlockState(obstruction, Blocks.MOVING_PISTON);
        BlockPos pos = context.getAbsolutePos(obstruction);
        PistonBlockEntity piston = new PistonBlockEntity(pos, context.getBlockState(obstruction));
        NbtCompound nbt = new NbtCompound();
        nbt.put("blockState", NbtHelper.fromBlockState(Blocks.STONE.getDefaultState()));
        nbt.putInt("facing", Direction.UP.getId());
        nbt.putFloat("progress", 0.5F);
        piston.readNbt(nbt);
        context.getWorld().addBlockEntity(piston);
        check(!CampfireBlock.isLitCampfireInRange(context.getWorld(), checked), "smoke passes through the moving block");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc202637(TestContext context) {
        TestPlayer player = TestPlayer.join(context, 4.5, 2, 4.5, GameMode.SURVIVAL);
        context.waitAndRun(20, () -> {
            player.clearPackets();
            player.eatFood(context.getWorld(), new ItemStack(Items.COOKED_BEEF));
            check(player.heard(SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.PLAYERS), "eating sound has the wrong category");
            FoxEntity fox = context.spawnMob(EntityType.FOX, new BlockPos(2, 2, 2));
            fox.eatFood(context.getWorld(), new ItemStack(Items.COOKED_BEEF));
            check(player.heard(SoundEvents.ENTITY_FOX_EAT, SoundCategory.NEUTRAL), "mob eating sound changed");
            fox.discard();
            player.leave();
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc219981(TestContext context) {
        ZombieEntity zombie = context.spawnMob(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
        Reflect.call(ZombieEntity.class, zombie, "method_7205", "(F)V", new Class[] { float.class }, 100.0F);
        check(zombie.getMaxHealth() > 20, "zombie isn't a leader");
        check(zombie.getHealth() == zombie.getMaxHealth(), "zombie only has " + zombie.getHealth() + " health");
        zombie.discard();
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc226961(TestContext context) {
        BlockPos lava = new BlockPos(4, 2, 4);
        setBlock(context, lava, Blocks.LAVA.getDefaultState().with(FluidBlock.LEVEL, 7));
        ExperienceOrbEntity orb = context.spawnEntity(EntityType.EXPERIENCE_ORB, new Vec3d(4.5, 2.4, 4.5));
        orb.setVelocity(Vec3d.ZERO);
        orb.tick();
        check(orb.getVelocity().y < 0, "orb floats above flowing lava");
        orb.discard();
        setBlock(context, lava, Blocks.AIR.getDefaultState());
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc227008(TestContext context) {
        ServerWorld world = context.getWorld();
        world.setTimeOfDay(6000);
        context.setBlockState(new BlockPos(4, 1, 4), Blocks.STONE);
        MinecartEntity minecart = context.spawnEntity(EntityType.MINECART, new BlockPos(4, 2, 4));
        EndermanEntity enderman = context.spawnMob(EntityType.ENDERMAN, new BlockPos(4, 2, 4));
        PigEntity target = context.spawnMob(EntityType.PIG, new BlockPos(6, 2, 6));
        target.setInvulnerable(true);
        enderman.startRiding(minecart, true);
        context.waitAndRun(40, () -> {
            check(world.isDay() && world.isSkyVisible(enderman.getBlockPos()) && enderman.getBrightnessAtEyes() > 0.5F, "enderman isn't in daylight");
            enderman.setTarget(target);
            enderman.age += 10000;
            for (int i = 0; i < 1000; i++) {
                Reflect.call(MobEntity.class, enderman, "method_5958", "()V", new Class[0]);
                check(enderman.getTarget() == target, "enderman tried to teleport after " + i + " ticks");
            }
            enderman.discard();
            minecart.discard();
            target.discard();
            context.complete();
        });
    }

    // the time limit is shorter than the levitation effect
    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 150)
    public void mc227337(TestContext context) {
        TestPlayer player = TestPlayer.join(context, 4.5, 2, 4.5, GameMode.SPECTATOR);
        PigEntity shooter = context.spawnMob(EntityType.PIG, new BlockPos(1, 2, 1));
        PigEntity target = context.spawnMob(EntityType.PIG, new BlockPos(6, 2, 6));
        List.of(shooter, target).forEach(pig -> {
            pig.setAiDisabled(true);
            pig.setNoGravity(true);
        });
        context.waitAndRun(20, () -> {
            player.clearPackets();
            context.getWorld().spawnEntity(new ShulkerBulletEntity(context.getWorld(), shooter, target, Direction.Axis.Y));
        });
        context.addInstantFinalTask(() -> {
            check(target.hasStatusEffect(StatusEffects.LEVITATION), "bullet hasn't hit yet");
            check(player.heard(SoundEvents.ENTITY_SHULKER_BULLET_HIT), "no sound was played");
            check(player.received(ParticleS2CPacket.class).anyMatch(packet -> packet.getParameters().getType() == ParticleTypes.EXPLOSION), "no particles were spawned");
            shooter.discard();
            target.discard();
            player.leave();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc245394(TestContext context) {
        TestPlayer player = TestPlayer.join(context, 4.5, 2, 4.5, GameMode.SPECTATOR);
        context.waitAndRun(5, () -> {
            player.clearPackets();
            BlockPos pos = context.getAbsolutePos(new BlockPos(1, 2, 1));
            Reflect.call(Raid.class, new Raid(-1, context.getWorld(), pos), "method_16521", "(Lnet/minecraft/class_2338;)V", new Class[] { BlockPos.class }, pos);
            check(player.heard(SoundEvents.EVENT_RAID_HORN, SoundCategory.HOSTILE), "raid horn has the wrong category");
            player.leave();
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 200)
    public void mc263999(TestContext context) {
        BlockPos door = new BlockPos(4, 2, 4);
        context.setBlockState(door.down(), Blocks.STONE);
        context.setBlockState(door, Blocks.OAK_DOOR);
        int doorState = Block.getRawIdFromState(context.getBlockState(door));
        TestPlayer player = TestPlayer.join(context, 2.5, 2, 2.5, GameMode.SPECTATOR);
        ZombieEntity zombie = context.spawnMob(EntityType.ZOMBIE, new BlockPos(5, 2, 5));
        context.waitAndRun(20, () -> {
            player.clearPackets();
            DoorBreaker goal = new DoorBreaker(zombie, context.getAbsolutePos(door));
            for (int i = 0; i < 240; i++) goal.tick();
            context.expectBlock(Blocks.AIR, door);
            check(player.received(WorldEventS2CPacket.class).anyMatch(packet -> packet.getEventId() == WorldEvents.BLOCK_BROKEN && packet.getData() == doorState), "break particles don't use the door's state");
            zombie.discard();
            player.leave();
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc264979(TestContext context) {
        List<String> errors = new ArrayList<>();
        AbstractAppender appender = new AbstractAppender("DebugifyTest", null, null, true, Property.EMPTY_ARRAY) {
            @Override
            public void append(LogEvent event) {
                if (event.getLevel().isMoreSpecificThan(Level.ERROR)) {
                    errors.add(event.getMessage().getFormattedMessage());
                }
            }
        };
        appender.start();
        Logger root = (Logger) LogManager.getRootLogger();
        root.addAppender(appender);
        try {
            check(AbstractPropertiesHandler.loadProperties(Path.of("this-file-does-not-exist.properties")).isEmpty(), "properties aren't empty");
        } finally {
            root.removeAppender(appender);
        }
        check(errors.stream().noneMatch(error -> error.contains("this-file-does-not-exist")), "missing file was logged as an error");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = LAST_BATCH, tickLimit = 1200)
    public void mc267125(TestContext context) {
        TestPlayer player = TestPlayer.join(context, 4.5, 2, 4.5, GameMode.SPECTATOR);
        context.waitAndRun(5, () -> {
            player.clearPackets();
            MinecraftServer server = context.getWorld().getServer();
            server.reloadResources(server.getDataPackManager().getEnabledNames()).thenRun(() -> {
                check(player.received(CommandTreeS2CPacket.class).count() > 0, "commands weren't sent after reloading");
                player.leave();
                context.complete();
            }).exceptionally(throwable -> {
                context.addInstantFinalTask(() -> check(false, throwable.toString()));
                return null;
            });
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc268617(TestContext context) {
        for (String allowed : List.of("com.example", "com", "structure", "common", "lpt", "a/com.example/b")) {
            check(FileNameUtil.isAllowedName(Path.of(allowed)), allowed + " isn't allowed");
        }
        for (String reserved : List.of("con", "CON.txt", "nul", "com1", "COM9.nbt", "lpt0", "clock$", "conin$", "trailing.", "a/aux/b")) {
            check(!FileNameUtil.isAllowedName(Path.of(reserved)), reserved + " is allowed");
        }
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc271899(TestContext context) {
        setBlock(context, new BlockPos(1, 2, 1), Blocks.STONE.getDefaultState());
        StructureTemplate template = new StructureTemplate();
        template.saveFromWorld(context.getWorld(), context.getAbsolutePos(new BlockPos(1, 2, 1)), new Vec3i(1, 1, 1), false, null);
        List<StructureTemplate.PalettedBlockInfoList> palettes = Reflect.get(StructureTemplate.class, template, "field_15586", "Ljava/util/List;");
        Map<?, ?> cache = Reflect.get(StructureTemplate.PalettedBlockInfoList.class, palettes.get(0), "field_23914", "Ljava/util/Map;");
        // C2ME replaces it with a synchronized map
        check(cache.getClass() != HashMap.class, "cache isn't thread safe");
        check(palettes.get(0).getAllOf(Blocks.STONE).size() == 1, "palette is broken");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mc272431(TestContext context) {
        EnderDragonEntity dragon = EntityType.ENDER_DRAGON.create(context.getWorld());
        dragon.setPosition(context.getAbsolute(new Vec3d(4, 60, 4)));
        dragon.getPhaseManager().setPhase(PhaseType.CHARGING_PLAYER);
        dragon.getPhaseManager().create(PhaseType.CHARGING_PLAYER).setPathTarget(dragon.getPos().add(20, 20, 0));
        dragon.tickMovement();
        check(dragon.getVelocity().y > 0.05, "vertical velocity is only " + dragon.getVelocity().y);
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void modsCanDisableFixes(TestContext context) {
        Debugify.CONFIG.getBugFixes().keySet().forEach(fix -> {
            if (fix.bugId().equals("MC-14923")) check(fix.getActiveConflicts().contains("debugify-test"), "fix isn't disabled by the test mod");
            if (fix.bugId().equals("MC-7569")) check(fix.getActiveConflicts().isEmpty(), "fix is disabled by a mod that isn't installed");
            check(fix.description() != null, fix.bugId() + " has no description");
        });
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void mixinErrorsAreRecoveredAndReported(TestContext context) {
        String mixin = "dev.isxander.debugify.mixins.basic.mc2025.EntityMixin";
        IMixinInfo info = (IMixinInfo) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[] { IMixinInfo.class }, (proxy, method, args) -> switch (method.getName()) {
            case "getClassName", "getName", "toString" -> mixin;
            case "hashCode" -> 0;
            case "equals" -> proxy == args[0];
            default -> null;
        });
        IMixinErrorHandler.ErrorAction action = new DebugifyErrorHandler().onApplyError("Entity", new RuntimeException("simulated error"), info, IMixinErrorHandler.ErrorAction.ERROR);
        check(action == IMixinErrorHandler.ErrorAction.WARN, "error wasn't recovered from");
        String report = CrashReport.create(new RuntimeException("test"), "test").asString();
        check(report.contains("MC-2025 fix failed to fully apply") && report.contains("simulated error"), "error isn't in the crash report");
        check(report.contains("-- System Details --"), "crash report has no system details");
        context.complete();
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new GameTestException(message);
        }
    }

    private static void setBlock(TestContext context, BlockPos pos, BlockState state) {
        context.getWorld().setBlockState(context.getAbsolutePos(pos), state, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
    }

    private static void fill(TestContext context, BlockPos from, BlockPos to, Block block) {
        BlockPos.iterate(from, to).forEach(pos -> setBlock(context, pos, block.getDefaultState()));
    }

    private static <T extends GameRules.Rule<T>> void withGameRule(TestContext context, GameRules.Key<GameRules.BooleanRule> key, boolean value, Runnable runnable) {
        GameRules.BooleanRule rule = context.getWorld().getGameRules().get(key);
        boolean previous = rule.get();
        rule.set(value, context.getWorld().getServer());
        try {
            runnable.run();
        } finally {
            rule.set(previous, context.getWorld().getServer());
        }
    }

    private static boolean receivedPosition(TestPlayer player, Entity entity) {
        return player.received(EntityPositionS2CPacket.class).anyMatch(packet -> packet.getId() == entity.getId())
                || player.received(EntityS2CPacket.class).anyMatch(packet -> packet.isPositionChanged() && packet.getEntity(entity.world) == entity);
    }

    private static boolean isConnected(TestContext context, BlockPos pos) {
        BlockState state = context.getBlockState(pos);
        BlockState other = context.getBlockState(pos.offset(ChestBlock.getFacing(state)));
        return other.isOf(Blocks.CHEST) && other.get(ChestBlock.FACING) == state.get(ChestBlock.FACING)
                && other.get(ChestBlock.CHEST_TYPE) == state.get(ChestBlock.CHEST_TYPE).getOpposite();
    }

    private static boolean isBanned(PlayerManager playerManager, SocketAddress address, GameProfile profile) {
        Text reason = playerManager.checkCanJoin(address, profile);
        return reason != null && reason.getContent() instanceof TranslatableTextContent content && content.getKey().startsWith("multiplayer.disconnect.banned");
    }

    private static double riptideSpeed(TestContext context, TestPlayer player) {
        player.setPosition(context.getAbsolute(new Vec3d(3.5, 2.5, 3.5)));
        player.useRiptide(20);
        player.setVelocity(0.5, 0, 0);
        player.travel(Vec3d.ZERO);
        return player.getVelocity().x;
    }

    private static void interactWith(TestContext context, TestPlayer player, BlockPos pos) {
        BlockPos absolutePos = context.getAbsolutePos(pos);
        BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(absolutePos), Direction.UP, absolutePos, false);
        player.interactionManager.interactBlock(player, context.getWorld(), player.getMainHandStack(), Hand.MAIN_HAND, hit);
    }

    private static void killFox(TestContext context, BlockPos pos, boolean doMobLoot) {
        FoxEntity fox = context.spawnMob(EntityType.FOX, pos);
        fox.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.EMERALD));
        withGameRule(context, GameRules.DO_MOB_LOOT, doMobLoot, () -> fox.damage(DamageSource.OUT_OF_WORLD, 1000));
        fox.discard();
    }

    private static void tickWithEndCrystals(EnderDragonEntity dragon) {
        Reflect.call(EnderDragonEntity.class, dragon, "method_6830", "()V", new Class[0]);
    }

    private static class DoorBreaker extends BreakDoorGoal {
        private DoorBreaker(MobEntity mob, BlockPos doorPos) {
            super(mob, difficulty -> true);
            this.doorPos = doorPos;
        }
    }
}
