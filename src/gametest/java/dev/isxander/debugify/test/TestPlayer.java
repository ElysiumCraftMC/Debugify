package dev.isxander.debugify.test;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.encryption.SignatureVerifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.test.TestContext;
import net.minecraft.util.ApiServices;
import net.minecraft.util.UserCache;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

/**
 * A player that is fully connected to the server, whose
 * connection records every packet instead of sending it.
 */
public class TestPlayer extends ServerPlayerEntity {
    private static final AtomicInteger COUNTER = new AtomicInteger();

    private final List<Packet<?>> packets = new CopyOnWriteArrayList<>();

    private TestPlayer(ServerWorld world, GameProfile profile) {
        super(world.getServer(), world, profile, null);
    }

    public static TestPlayer join(TestContext context, double x, double y, double z, GameMode gameMode) {
        ServerWorld world = context.getWorld();
        provideUserCache(world.getServer());
        world.getServer().setPvpEnabled(true);
        TestPlayer player = new TestPlayer(world, new GameProfile(UUID.randomUUID(), "TestPlayer" + COUNTER.incrementAndGet()));

        ClientConnection connection = new ClientConnection(NetworkSide.SERVERBOUND) {
            @Override
            public void send(Packet<?> packet, @Nullable PacketCallbacks callbacks) {
                player.packets.add(packet);
            }
        };
        new EmbeddedChannel(connection);

        world.getServer().getPlayerManager().onPlayerConnect(connection, player);
        Vec3d pos = context.getAbsolute(new Vec3d(x, y, z));
        player.teleport(world, pos.x, pos.y, pos.z, 0, 0);
        player.changeGameMode(gameMode);
        // the connection isn't ticked by the server, which usually does this
        context.runAtEveryTick(() -> {
            if (!player.isRemoved()) {
                player.playerTick();
            }
        });
        return player;
    }

    /**
     * The game test server doesn't have a user cache, but joining players requires one.
     */
    private static void provideUserCache(MinecraftServer server) {
        if (server.getUserCache() == null) {
            UserCache userCache = new UserCache(null, new File("usercache.json"));
            Reflect.set(MinecraftServer.class, server, "field_39440", "Lnet/minecraft/class_7497;", new ApiServices(null, SignatureVerifier.NOOP, null, userCache));
        }
    }

    public void leave() {
        server.getPlayerManager().remove(this);
    }

    public void clearPackets() {
        packets.clear();
    }

    public <T extends Packet<?>> Stream<T> received(Class<T> type) {
        return packets.stream().filter(type::isInstance).map(type::cast);
    }

    public boolean heard(SoundEvent sound) {
        return received(PlaySoundS2CPacket.class).anyMatch(packet -> packet.getSound() == sound);
    }

    public boolean heard(SoundEvent sound, SoundCategory category) {
        return received(PlaySoundS2CPacket.class).anyMatch(packet -> packet.getSound() == sound && packet.getCategory() == category);
    }
}
