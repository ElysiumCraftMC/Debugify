package dev.isxander.debugify.test.client;

import com.mojang.authlib.minecraft.TelemetrySession;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import dev.isxander.debugify.Debugify;
import dev.isxander.debugify.client.fixes.mc118740.VisualAttackCooldown;
import dev.isxander.debugify.client.fixes.mc197260.DebugifyLightProvider;
import dev.isxander.debugify.error.DebugifyErrorHandler;
import dev.isxander.debugify.test.Reflect;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.block.Blocks;
import net.minecraft.block.CakeBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.AddServerScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DirectConnectScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.screen.ingame.BookScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.world.WorldListWidget;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.sound.GuardianAttackSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundInstanceListener;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.tutorial.TutorialStep;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.client.util.telemetry.TelemetrySender;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.resource.DataPackSettings;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Drives a real client when started with <code>-Ddebugify.clientTest=true</code>, and closes it with a non-zero
 * exit code if any test fails. Fixes that only affect rendering are saved as screenshots instead.
 */
public class ClientTestRunner implements ClientModInitializer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String WORLD_NAME = "debugify-test";

    private final MinecraftClient client = MinecraftClient.getInstance();
    private final List<SoundInstance> sounds = new CopyOnWriteArrayList<>();
    private final List<String> failures = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        if (Boolean.getBoolean("debugify.clientTest")) {
            Thread thread = new Thread(this::run, "Debugify Client Test");
            thread.setDaemon(true);
            thread.start();
        }
    }

    private void run() {
        try {
            waitUntil("the title screen", () -> client.getOverlay() == null && client.currentScreen != null);
            sleep(1000);
            runTitleScreenTests();
            joinNewWorld();
            runWorldTests();
            takeScreenshots();
            leaveWorld();
            test("mc251068", this::mc251068);
            String server = System.getProperty("debugify.clientTest.server");
            if (server != null) {
                test("multiplayer", () -> multiplayer(server));
            }
        } catch (Throwable t) {
            LOGGER.error("Client test crashed", t);
            failures.add("crash: " + t);
        }
        LOGGER.info("CLIENT TEST FINISHED, {} failures: {}", failures.size(), failures);
        Runtime.getRuntime().halt(failures.isEmpty() ? 0 : 1);
    }

    private void runTitleScreenTests() {
        test("everyMixinApplies", () -> {
            MixinEnvironment.getCurrentEnvironment().audit();
            check(DebugifyErrorHandler.getErroredFixes().isEmpty(), "errored fixes: " + DebugifyErrorHandler.getErroredFixes());
        });
        test("mc237493", () -> {
            AtomicBoolean created = new AtomicBoolean();
            UserApiService service = (UserApiService) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[] { UserApiService.class }, (proxy, method, args) -> {
                created.set(true);
                return method.getReturnType() == TelemetrySession.class ? TelemetrySession.DISABLED : null;
            });
            onClient(() -> {
                try {
                    return new TelemetrySender(client, service, Optional.empty(), Optional.empty(), UUID.randomUUID());
                } catch (NullPointerException e) {
                    // the disabled session has no properties
                    return null;
                }
            });
            check(!created.get(), "a telemetry session was created");
        });
        test("mc242809", () -> {
            ServerInfo info = new ServerInfo("test", "", false);
            onClient(() -> {
                client.setScreen(new DirectConnectScreen(client.currentScreen, accepted -> {}, info));
                textFields().get(0).setText("  localhost ");
                buttons().get(0).onPress();
            });
            check(info.address.equals("localhost"), "direct connect address is '" + info.address + "'");
            onClient(() -> {
                client.setScreen(new AddServerScreen(client.currentScreen, accepted -> {}, info));
                textFields().get(0).setText(" name ");
                textFields().get(1).setText(" example.com  ");
                buttons().stream().filter(button -> button.y == client.currentScreen.height / 4 + 96 + 18).findFirst().orElseThrow().onPress();
            });
            check(info.address.equals("example.com"), "added address is '" + info.address + "'");
            check(info.name.equals(" name "), "server name was changed to '" + info.name + "'");
            onClient(() -> client.setScreen(new TitleScreen()));
        });
        test("mc298225", () -> {
            int viewDistance = client.options.getViewDistance().getValue();
            onClient(() -> client.options.getViewDistance().setValue(2));
            Reflect.set(net.minecraft.client.render.GameRenderer.class, client.gameRenderer, "field_4025", "F", 32.0F);
            check(client.gameRenderer.method_32796() >= 174, "far plane is at " + client.gameRenderer.method_32796());
            onClient(() -> client.options.getViewDistance().setValue(viewDistance));
        });
    }

    private void runWorldTests() {
        client.getSoundManager().registerListener((sound, set) -> sounds.add(sound));

        test("gameplayFixesInSingleplayer", () -> check(Debugify.isGameplayFixesEnabled(), "gameplay fixes are disabled in singleplayer"));
        test("mc12829", () -> {
            command("setblock 0 -60 1 stone");
            command("setblock 0 -60 0 ladder[facing=north]");
            command("tp @a 0.5 -60 0.5");
            sleep(1000);
            onClient(() -> {
                player().getAbilities().flying = false;
                check(player().isClimbing(), "player isn't in the ladder");
                player().getAbilities().flying = true;
                check(!player().isClimbing(), "flying player is climbing");
            });
        });
        command("fill 0 -60 0 0 -60 1 air");
        // the tutorial is cancelled on the next tick in creative mode
        test("mc35361", () -> onClient(() -> {
            client.getTutorialManager().setStep(TutorialStep.OPEN_INVENTORY);
            player().inNetherPortal = true;
            pressInventoryKey();
            check(client.options.tutorialStep == TutorialStep.OPEN_INVENTORY, "tutorial was completed in a nether portal");
            player().inNetherPortal = false;
            pressInventoryKey();
            check(client.options.tutorialStep != TutorialStep.OPEN_INVENTORY, "tutorial wasn't completed outside of a portal");
        }));
        test("mc46737", () -> {
            CreeperEntity creeper = create(EntityType.CREEPER);
            onClient(() -> client.options.setPerspective(Perspective.THIRD_PERSON_BACK));
            onClient(() -> client.gameRenderer.onCameraEntitySet(creeper));
            check(client.gameRenderer.getShader() == null, "shader is used in third person");
            onClient(() -> client.options.setPerspective(Perspective.FIRST_PERSON));
            onClient(() -> client.gameRenderer.onCameraEntitySet(creeper));
            check(client.gameRenderer.getShader() != null, "shader isn't used in first person");
        });
        test("mc143474", () -> {
            onClient(() -> player().getInventory().selectedSlot = 5);
            sleep(500);
            dieAndRespawn();
            check(player().getInventory().selectedSlot == 5, "selected slot is " + player().getInventory().selectedSlot);
        });
        test("mc46503", () -> {
            onClient(() -> client.gameRenderer.onCameraEntitySet(create(EntityType.CREEPER)));
            dieAndRespawn();
            check(client.gameRenderer.getShader() == null, "shader is still used after respawning");
        });
        test("mc57057", () -> {
            GuardianEntity guardian = create(EntityType.GUARDIAN);
            check(new GuardianAttackSoundInstance(guardian).getAttenuationType() == SoundInstance.AttenuationType.LINEAR, "sound isn't attenuated");
        });
        test("mc118740", () -> onClient(() -> {
            check(player().getAttackCooldownProgress(0) == 1, "player is already in cooldown");
            VisualAttackCooldown cooldown = (VisualAttackCooldown) player();
            check(cooldown.debugify$getVisualAttackCooldownProgress(0) == 1, "indicator is already in cooldown");
            player().swingHand(Hand.MAIN_HAND);
            check(cooldown.debugify$getVisualAttackCooldownProgress(0) == 0, "indicator isn't reset by swinging");
        }));
        test("mc268420", () -> {
            command("attribute @p minecraft:generic.attack_speed base set 1000");
            sleep(1000);
            onClient(() -> {
                NativeImage ready = renderFrame();
                player().resetLastAttackedTicks();
                NativeImage reset = renderFrame();
                double scale = client.getWindow().getScaleFactor();
                int x = (int) ((client.getWindow().getScaledWidth() / 2 - 8) * scale);
                int y = (int) ((client.getWindow().getScaledHeight() / 2 + 9) * scale);
                for (int i = 0; i < 16 * scale; i++) {
                    check(ready.getColor(x + i, y + 1) == reset.getColor(x + i, y + 1), "indicator is visible");
                }
            });
            command("attribute @p minecraft:generic.attack_speed base set 4");
        });
        test("mc188359", () -> {
            for (ItemStack drink : List.of(new ItemStack(Items.POTION), new ItemStack(Items.MILK_BUCKET))) {
                check(countBurps(() -> drink.copy().finishUsing(player().world, player())) == 1, "wrong burps after " + drink);
            }
            onClient(() -> player().getAbilities().invulnerable = false);
            onClient(() -> player().getHungerManager().setFoodLevel(20));
            check(countBurps(this::eatCake) == 0, "burped without eating cake");
            onClient(() -> player().getHungerManager().setFoodLevel(10));
            check(countBurps(this::eatCake) == 1, "wrong burps after eating cake");
            onClient(() -> player().getAbilities().invulnerable = true);
        });
        test("mc206540", () -> onClient(() -> {
            ridePig();
            player().changeLookDirection(200, 0);
            check(player().getHeadYaw() == player().getYaw(), "head yaw is " + player().getHeadYaw() + " instead of " + player().getYaw());
            check(player().bodyYaw == 45, "body yaw is " + player().bodyYaw);
        }));
        test("mc259512", () -> onClient(() -> {
            ridePig();
            player().setHeadYaw(player().getYaw() + 90);
            check(player().getYaw(1.0F) == player().getYaw(), "camera yaw follows the head");
        }));
        test("mc197260", () -> onClient(() -> {
            ArmorStandEntity stand = create(EntityType.ARMOR_STAND);
            BlockPos pos = player().getBlockPos();
            stand.setPosition(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            @SuppressWarnings("unchecked")
            DebugifyLightProvider<ArmorStandEntity> renderer = (DebugifyLightProvider<ArmorStandEntity>) client.getEntityRenderDispatcher().getRenderer(stand);
            int dark = LightmapTextureManager.pack(0, 0);
            int lit = LightmapTextureManager.pack(3, 15);
            int surroundings = player().world.getLightLevel(LightType.SKY, pos);
            check(surroundings > 0, "there is no light around the player");
            check(LightmapTextureManager.getSkyLightCoordinates(renderer.modifyProvidedLightLevel(dark, stand, 0, 0, null, null)) == surroundings, "armor stand is dark");
            check(renderer.modifyProvidedLightLevel(lit, stand, 0, 0, null, null) == lit, "light of a lit armor stand was changed");
        }));
        test("mc210318", () -> {
            onClient(() -> {
                client.setScreen(new BookEditScreen(player(), new ItemStack(Items.WRITABLE_BOOK), Hand.MAIN_HAND));
                buttons().get(0).onPress();
                for (int i = 0; i < 30; i++) client.currentScreen.charTyped('a', 0);
            });
            String title = Reflect.get(BookEditScreen.class, client.currentScreen, "field_2847", "Ljava/lang/String;");
            check(title.length() == 16, "title has " + title.length() + " characters");
            onClient(() -> client.setScreen(null));
        });
        test("mc61489", () -> {
            onClient(() -> client.setScreen(new BookScreen(new BookScreen.WrittenBookContents(writtenBook()))));
            int offset = (client.currentScreen.height - 192) / 3;
            check(offset > 0 && buttons().get(0).y == 196 + offset, "done button is at " + buttons().get(0).y);
            screenshot("mc61489-view");
            onClient(() -> client.setScreen(new BookEditScreen(player(), writtenBook(), Hand.MAIN_HAND)));
            check(buttons().stream().allMatch(button -> button.y == 196 + offset || button.y == 159 + offset), "edit buttons aren't centered");
            onClient(() -> client.currentScreen.mouseClicked(client.currentScreen.width / 2.0 - 30, 32 + offset + 4, 0));
            screenshot("mc61489-edit");
            onClient(() -> buttons().get(0).onPress());
            screenshot("mc61489-sign");
            onClient(() -> client.setScreen(null));
        });
        test("mc577", () -> {
            command("gamemode survival @a");
            command("clear @a");
            command("give @p minecraft:diamond 5");
            sleep(1000);
            onClient(() -> {
                client.options.dropKey.setBoundKey(InputUtil.Type.MOUSE.createFromCode(GLFW.GLFW_MOUSE_BUTTON_4));
                KeyBinding.updateKeysByCode();
                InventoryScreen screen = new InventoryScreen(player());
                client.setScreen(screen);
                check(client.currentScreen == screen, "the survival inventory wasn't opened");
                screen.mouseClicked(1, 1, GLFW.GLFW_MOUSE_BUTTON_4);
                check(countDiamonds() == 5, "diamonds were thrown by clicking outside of a slot");
                Slot slot = screen.getScreenHandler().slots.stream().filter(s -> s.getStack().isOf(Items.DIAMOND)).findFirst().orElseThrow();
                screen.mouseClicked((screen.width - 176) / 2.0 + slot.x + 8, (screen.height - 166) / 2.0 + slot.y + 8, GLFW.GLFW_MOUSE_BUTTON_4);
            });
            sleep(1000);
            int diamonds = countDiamonds();
            onClient(() -> {
                client.options.dropKey.setBoundKey(client.options.dropKey.getDefaultKey());
                KeyBinding.updateKeysByCode();
            });
            command("gamemode creative @a");
            check(diamonds == 4, "there are " + diamonds + " diamonds left instead of 4");
        });
        test("mc201723", () -> {
            onClient(() -> client.setScreen(new StatsScreen(null, player().getStatHandler())));
            waitUntil("the statistics", () -> buttons().size() >= 4);
            onClient(() -> buttons().stream().filter(button -> button.x == client.currentScreen.width / 2 - 40).findFirst().orElseThrow().onPress());
            AlwaysSelectedEntryListWidget<?> list = (AlwaysSelectedEntryListWidget<?>) client.currentScreen.children().stream()
                    .filter(element -> element.getClass() == itemStatsListClass()).findFirst().orElseThrow();
            int x = client.currentScreen.width / 2 - 375 / 2 + 2 + 115 - 18;
            onClient(() -> client.currentScreen.mouseClicked(x, 32 + 4 + 5, 0));
            sleep(500);
            check(pressedHeader(list) != -1, "header isn't pressed anymore while holding the mouse");
            onClient(() -> client.currentScreen.mouseReleased(x, 32 + 4 + 5, 0));
            check(pressedHeader(list) == -1, "header is still pressed after releasing the mouse");
            onClient(() -> client.setScreen(null));
        });
        test("mc221257", () -> onClient(() -> {
            ShulkerBulletEntity bullet = create(EntityType.SHULKER_BULLET);
            BlockPos water = player().getBlockPos().up(3);
            for (BlockPos pos : BlockPos.iterate(water.add(-1, -1, -1), water.add(1, 1, 1))) {
                player().world.setBlockState(pos, Blocks.WATER.getDefaultState());
            }
            for (int i = 0; i < 20; i++) client.particleManager.tick();
            int before = Integer.parseInt(client.particleManager.getDebugString());
            for (int i = 0; i < 5; i++) {
                bullet.setPosition(water.getX() + 0.5, water.getY() + 0.3, water.getZ() + 0.5);
                bullet.tick();
            }
            client.particleManager.tick();
            int added = Integer.parseInt(client.particleManager.getDebugString()) - before;
            for (BlockPos pos : BlockPos.iterate(water.add(-1, -1, -1), water.add(1, 1, 1))) {
                player().world.setBlockState(pos, Blocks.AIR.getDefaultState());
            }
            check(added >= 20, "only " + added + " particles were added");
        }));
        test("mc263865", () -> {
            boolean fullscreen = client.options.getFullscreen().getValue();
            pressFullscreenKey();
            check(client.options.getFullscreen().getValue() != fullscreen, "fullscreen wasn't toggled");
            Path options = client.runDirectory.toPath().resolve("options.txt");
            try {
                check(Files.readString(options).contains("fullscreen:" + !fullscreen), "options weren't saved");
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            } finally {
                pressFullscreenKey();
            }
        });
    }

    private void takeScreenshots() {
        command("time set noon");
        command("gamerule doDaylightCycle false");
        command("weather clear");
        onClient(() -> client.options.hudHidden = true);
        command("tp @a 0.5 -60 0.5 0 0");
        command("summon squid 2.5 -59 4.5 {NoAI:1b,NoGravity:1b,Silent:1b,CustomName:'\"Dinnerbone\"'}");
        command("summon squid -1.5 -59 4.5 {NoAI:1b,NoGravity:1b,Silent:1b}");
        sleep(2000);
        screenshot("mc115092");
        command("kill @e[type=squid]");
        command("summon dolphin 0.5 -59.2 2.8 {NoAI:1b,NoGravity:1b,Silent:1b,Rotation:[90f,0f],HandItems:[{id:\"minecraft:oak_sapling\",Count:1b},{}]}");
        sleep(2000);
        screenshot("mc280220");
        command("kill @e[type=dolphin]");
        command("fill -1 -61 -1 1 -61 1 iron_block");
        command("setblock 0 -60 0 beacon");
        sleep(6000);
        command("gamemode spectator @a");
        command("tp @a 0.5 -55 0.5 0 0");
        sleep(1500);
        screenshot("mc165306");
        command("setblock 0 -60 0 air");
        command("gamemode creative @a");
        command("tp @a 0.5 -60 0.5 180 10");
        onClient(() -> client.options.setPerspective(Perspective.THIRD_PERSON_BACK));
        command("item replace entity @p weapon.mainhand with fishing_rod");
        sleep(1000);
        onClient(() -> client.interactionManager.interactItem(player(), Hand.MAIN_HAND));
        waitUntil("the fishing bobber", () -> player().fishHook != null);
        sleep(1500);
        screenshot("mc211561-before");
        onClient(() -> {
            // the bobber is removed on the next tick
            player().getInventory().selectedSlot = (player().getInventory().selectedSlot + 1) % 9;
            try {
                renderFrame().writeTo(client.runDirectory.toPath().resolve("screenshots/mc211561.png"));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        onClient(() -> client.options.setPerspective(Perspective.FIRST_PERSON));
        onClient(() -> client.options.hudHidden = false);
    }

    private void mc251068() {
        onClient(() -> client.setScreen(new SelectWorldScreen(new TitleScreen())));
        waitUntil("the world list", () -> worldEntry() != null);
        onClient(() -> worldEntry().deleteIfConfirmed());
        check(client.currentScreen instanceof ConfirmScreen, "no confirmation was shown");
        onClient(() -> buttons().get(1).onPress());
        check(client.currentScreen instanceof SelectWorldScreen, "cancelling opened " + client.currentScreen);
        waitUntil("the world list", () -> worldEntry() != null);
        onClient(() -> ((WorldListWidget) worldList()).setSelected(worldEntry()));
        screenshot("mc267469");

        onClient(() -> worldEntry().deleteIfConfirmed());
        waitUntil("the confirm button", () -> buttons().get(0).active);
        onClient(() -> buttons().get(0).onPress());
        check(client.currentScreen instanceof CreateWorldScreen, "deleting the last world opened " + client.currentScreen);
        onClient(() -> client.currentScreen.keyPressed(GLFW.GLFW_KEY_ESCAPE, 0, 0));
        check(client.currentScreen instanceof TitleScreen, "cancelling the creation opened " + client.currentScreen);
    }

    private void multiplayer(String address) {
        onClient(() -> ConnectScreen.connect(new TitleScreen(), client, ServerAddress.parse(address), new ServerInfo("test", address, false)));
        waitUntil("the server", () -> client.player != null && client.world != null && client.currentScreen == null);
        sleep(3000);
        check(!Debugify.isGameplayFixesEnabled(), "gameplay fixes are enabled in multiplayer");
        check(client.getNetworkHandler() != null && client.getNetworkHandler().getConnection().isOpen(), "disconnected");
        screenshot("multiplayer");
        leaveWorld();
    }

    private void joinNewWorld() {
        onClient(() -> {
            GameRules rules = new GameRules();
            rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
            LevelInfo info = new LevelInfo(WORLD_NAME, GameMode.CREATIVE, false, Difficulty.NORMAL, true, rules, DataPackSettings.SAFE_MODE);
            DynamicRegistryManager.Immutable registries = DynamicRegistryManager.createAndLoad().toImmutable();
            client.createIntegratedServerLoader().createAndStart(WORLD_NAME, info, registries,
                    registries.get(Registry.WORLD_PRESET_KEY).entryOf(WorldPresets.FLAT).value().createGeneratorOptions(0, false, false));
        });
        waitUntil("the world", () -> client.player != null && client.currentScreen == null);
        sleep(3000);
    }

    private void leaveWorld() {
        onClient(() -> {
            client.world.disconnect();
            client.disconnect();
            client.setScreen(new TitleScreen());
        });
        sleep(1000);
    }

    private void test(String name, Runnable test) {
        try {
            test.run();
            LOGGER.info("CLIENT TEST PASS {}", name);
        } catch (Throwable t) {
            Throwable cause = t.getCause() == null ? t : t.getCause();
            LOGGER.error("CLIENT TEST FAIL {} - {}", name, cause.toString(), cause);
            failures.add(name + ": " + cause.getMessage());
        }
        if (client.player != null) {
            onClient(this::resetState);
        }
    }

    private void resetState() {
        client.setScreen(null);
        client.options.setPerspective(Perspective.FIRST_PERSON);
        client.gameRenderer.disableShader();
        player().stopRiding();
        player().getAbilities().invulnerable = true;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private void onClient(Runnable runnable) {
        client.submit(runnable).join();
    }

    private <T> T onClient(Supplier<T> supplier) {
        return client.submit(supplier).join();
    }

    private void command(String command) {
        IntegratedServer server = client.getServer();
        server.submit(() -> server.getCommandManager().executeWithPrefix(server.getCommandSource(), command)).join();
        sleep(200);
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    private void waitUntil(String description, BooleanSupplier condition) {
        long end = System.currentTimeMillis() + 180_000;
        while (!onClient(condition::getAsBoolean)) {
            check(System.currentTimeMillis() < end, "timed out waiting for " + description);
            sleep(100);
        }
    }

    private ClientPlayerEntity player() {
        return client.player;
    }

    private <T extends net.minecraft.entity.Entity> T create(EntityType<T> type) {
        return type.create((World) client.world);
    }

    private List<ButtonWidget> buttons() {
        return elements(ButtonWidget.class);
    }

    private List<TextFieldWidget> textFields() {
        return elements(TextFieldWidget.class);
    }

    private <T extends Element> List<T> elements(Class<T> type) {
        return client.currentScreen.children().stream().filter(type::isInstance).<T>map(type::cast).toList();
    }

    private Object worldList() {
        return elements(WorldListWidget.class).get(0);
    }

    private WorldListWidget.WorldEntry worldEntry() {
        return client.currentScreen instanceof SelectWorldScreen && ((WorldListWidget) worldList()).children().stream().findFirst().orElse(null) instanceof WorldListWidget.WorldEntry entry ? entry : null;
    }

    private int countDiamonds() {
        return player().getInventory().count(Items.DIAMOND);
    }

    private void dieAndRespawn() {
        ClientPlayerEntity previous = player();
        command("kill @a");
        waitUntil("the death", () -> player().isDead());
        onClient(() -> player().requestRespawn());
        waitUntil("the respawn", () -> player() != previous && !player().isDead());
    }

    private void ridePig() {
        PigEntity pig = create(EntityType.PIG);
        pig.setPosition(player().getPos());
        pig.setYaw(45);
        player().startRiding(pig, true);
    }

    private void pressInventoryKey() {
        KeyBinding.onKeyPressed(InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_E));
        Reflect.call(MinecraftClient.class, client, "method_1508", "()V", new Class[0]);
    }

    private void pressFullscreenKey() {
        onClient(() -> client.keyboard.onKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_F11, 0, GLFW.GLFW_PRESS, 0));
        sleep(1000);
    }

    private long countBurps(Runnable action) {
        sounds.clear();
        onClient(action);
        sleep(200);
        return sounds.stream().filter(sound -> sound.getId().equals(SoundEvents.ENTITY_PLAYER_BURP.getId())).count();
    }

    private void eatCake() {
        BlockPos pos = player().getBlockPos().up(5);
        player().world.setBlockState(pos, Blocks.CAKE.getDefaultState());
        ActionResult result = Reflect.call(CakeBlock.class, null, "method_9719", "(Lnet/minecraft/class_1936;Lnet/minecraft/class_2338;Lnet/minecraft/class_2680;Lnet/minecraft/class_1657;)Lnet/minecraft/class_1269;",
                new Class[] { net.minecraft.world.WorldAccess.class, BlockPos.class, net.minecraft.block.BlockState.class, net.minecraft.entity.player.PlayerEntity.class },
                player().world, pos, Blocks.CAKE.getDefaultState(), player());
        LOGGER.info("Eating cake returned {}", result);
        player().world.setBlockState(pos, Blocks.AIR.getDefaultState());
    }

    private static ItemStack writtenBook() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        NbtList pages = new NbtList();
        pages.add(NbtString.of("{\"text\":\"The quick brown fox jumps over the lazy dog\"}"));
        pages.add(NbtString.of("{\"text\":\"Second page\"}"));
        book.setSubNbt("pages", pages);
        book.setSubNbt("title", NbtString.of("Test"));
        book.setSubNbt("author", NbtString.of("Test"));
        return book;
    }

    private static Class<?> itemStatsListClass() {
        for (Class<?> type : StatsScreen.class.getDeclaredClasses()) {
            for (var field : type.getDeclaredFields()) {
                if (field.getType() == int[].class) return type;
            }
        }
        throw new IllegalStateException();
    }

    private static int pressedHeader(Object list) {
        return Reflect.<Integer>get(itemStatsListClass(), list, "field_18756", "I");
    }

    private NativeImage renderFrame() {
        RenderSystem.getModelViewStack().push();
        client.getFramebuffer().beginWrite(true);
        client.gameRenderer.render(0, System.nanoTime(), true);
        client.getFramebuffer().endWrite();
        RenderSystem.getModelViewStack().pop();
        RenderSystem.applyModelViewMatrix();
        return ScreenshotRecorder.takeScreenshot(client.getFramebuffer());
    }

    private void screenshot(String name) {
        sleep(700);
        onClient(() -> ScreenshotRecorder.saveScreenshot(client.runDirectory, name + ".png", client.getFramebuffer(), text -> {}));
        sleep(700);
    }
}
