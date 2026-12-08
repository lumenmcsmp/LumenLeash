package dev.lumenmc.leash.gametest;

import com.mojang.authlib.GameProfile;
import dev.lumenmc.leash.Config;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.LeadItem;

import java.util.UUID;

/** Headless server test (./gradlew runServerTest): real server, real entity ticks, fake player. */
public class ServerTest implements ModInitializer {
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;
    private int ticks;
    private boolean failed;
    private boolean phase2Started;
    private int phase2Tick;
    private ServerPlayer player;
    private Mob farVillager;

    @Override
    public void onInitialize() {
        if (!Boolean.getBoolean("lumenleash.servertest")) return;
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    private void check(boolean ok, String what) {
        System.out.println("[ServerTest] " + (ok ? "PASS " : "FAIL ") + what);
        if (!ok) failed = true;
    }

    private void finish(MinecraftServer server) {
        System.out.println("[ServerTest] " + (failed ? "FAILED" : "ALL OK"));
        server.halt(false);
        Runtime.getRuntime().halt(failed ? 1 : 0);
    }

    private void tick(MinecraftServer server) {
        if (++ticks == 2) server.overworld().setChunkForced(0, 0, true);
        if (ticks < 40) return;
        try {
            if (!phase2Started) {
                phase2Started = true;
                phase1(server);
            } else if (++phase2Tick >= 10) {
                phase2(server);
                finish(server);
            }
        } catch (Throwable t) {
            t.printStackTrace();
            failed = true;
            finish(server);
        }
    }

    private static final Vec3 AT = new Vec3(0.5, -60, 0.5);

    private <T extends Mob> T spawn(ServerLevel level, EntityType<T> type, double dx) {
        T m = type.create(level, EntitySpawnReason.COMMAND);
        m.setPos(AT.x + dx, AT.y, AT.z);
        m.setPersistenceRequired();
        level.addFreshEntity(m);
        return m;
    }

    private void give(ItemStack s) {
        player.setItemInHand(HAND, s);
    }

    private int leads(ServerLevel level) {
        int n = 0;
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(-300, -100, -300, 300, 100, 300)))
            if (e.getItem().is(Items.LEAD)) n += e.getItem().getCount();
        return n;
    }

    private void clearItems(ServerLevel level) {
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(-300, -100, -300, 300, 100, 300))) e.discard();
    }

    private InteractionResult use(Mob m) {
        return m.interact(player, HAND, Vec3.ZERO);
    }

    private void phase1(MinecraftServer server) {
        ServerLevel level = server.overworld();
        Config cfg = Config.get();
        check(cfg.villagers && cfg.wanderingTrader, "default config enables both");
        player = FakePlayer.get(level, new GameProfile(UUID.randomUUID(), "Tester"));
        player.setPos(AT.x, AT.y, AT.z + 2);

        // control: a cow behaves like vanilla
        Mob cow = spawn(level, EntityTypes.COW, -2);
        give(new ItemStack(Items.LEAD, 3));
        check(use(cow).consumesAction() && cow.getLeashHolder() == player, "cow: lead in hand leashes it");
        check(player.getItemInHand(HAND).getCount() == 2, "cow: exactly one lead consumed");
        give(ItemStack.EMPTY);
        use(cow);
        check(!cow.isLeashed() && leads(level) == 1, "cow: click unleashes, lead drops exactly once (" + leads(level) + ")");
        clearItems(level);

        for (EntityType<? extends Mob> type : java.util.List.of(EntityTypes.VILLAGER, EntityTypes.WANDERING_TRADER)) {
            String n = type == EntityTypes.VILLAGER ? "villager" : "trader";
            Mob m = spawn(level, type, 0);
            clearItems(level);

            // leash to player with a lead in hand; no trading screen
            give(new ItemStack(Items.LEAD, 2));
            InteractionResult r = use(m);
            check(r.consumesAction() && m.getLeashHolder() == player, n + ": lead in hand leashes it to the player");
            check(player.getItemInHand(HAND).getCount() == 1, n + ": exactly one lead consumed");
            check(!isTrading(m), n + ": leashing did not open trading");

            // to a fence and back
            BlockPos fence = BlockPos.containing(AT.x + 2, AT.y, AT.z);
            level.setBlock(fence, Blocks.OAK_FENCE.defaultBlockState(), 3);
            give(ItemStack.EMPTY);
            check(LeadItem.bindPlayerMobs(player, level, fence).consumesAction(), n + ": fence click ties it");
            check(m.getLeashHolder() instanceof LeashFenceKnotEntity, n + ": holder is the fence knot");
            LeashFenceKnotEntity knot = (LeashFenceKnotEntity) m.getLeashHolder();
            knot.interact(player, HAND, Vec3.ZERO);
            check(m.getLeashHolder() == player, n + ": clicking the knot hands the lead back to the player");
            use(m);
            check(!m.isLeashed(), n + ": clicking it releases the lead");
            check(leads(level) == 1, n + ": the lead drops exactly once (" + leads(level) + ")");
            clearItems(level);
            level.setBlock(fence, Blocks.AIR.defaultBlockState(), 3);

            // trading still works without a lead
            give(ItemStack.EMPTY);
            if (!m.getType().equals(EntityTypes.VILLAGER)) {
                InteractionResult t = use(m);
                check(t.consumesAction() && isTrading(m), n + ": trading opens without a lead");
            } else {
                net.minecraft.world.entity.npc.villager.Villager v = (net.minecraft.world.entity.npc.villager.Villager) m;
                v.setVillagerData(v.getVillagerData().withProfession(level.registryAccess(), net.minecraft.world.entity.npc.villager.VillagerProfession.LIBRARIAN).withLevel(1));
                InteractionResult t = use(m);
                check(t.consumesAction() && (isTrading(m) || v.getOffers().isEmpty()), n + ": plain click still talks/trades");
                check(isTrading(m), n + ": trading opens without a lead (librarian)");
            }
            if (m instanceof net.minecraft.world.entity.npc.villager.AbstractVillager av) av.setTradingPlayer(null);

            // config off = vanilla
            give(new ItemStack(Items.LEAD, 2));
            if (type == EntityTypes.VILLAGER) cfg.villagers = false; else cfg.wanderingTrader = false;
            InteractionResult off = use(m);
            check(!m.isLeashed() && player.getItemInHand(HAND).getCount() == 2, n + ": config off, not leashable and lead kept (" + off + ")");
            if (type == EntityTypes.VILLAGER) cfg.villagers = true; else cfg.wanderingTrader = true;
            m.discard();
        }
        // one switch does not affect the other mob
        cfg.villagers = false;
        Mob t2 = spawn(level, EntityTypes.WANDERING_TRADER, 0);
        give(new ItemStack(Items.LEAD, 1));
        check(use(t2).consumesAction() && t2.isLeashed(), "villagers=false does not change the wandering trader");
        cfg.villagers = true;
        t2.discard();
        clearItems(level);

        // distance break (checked in phase2 after real ticks)
        farVillager = spawn(level, EntityTypes.VILLAGER, 0);
        player.setPos(AT.x, AT.y, AT.z + 2);
        give(new ItemStack(Items.LEAD, 1));
        use(farVillager);
        check(farVillager.getLeashHolder() == player, "far test: leashed before walking away");
        player.setPos(AT.x, AT.y, AT.z + 60);
    }

    private static boolean isTrading(Mob m) {
        return m instanceof net.minecraft.world.entity.npc.villager.AbstractVillager av && av.isTrading();
    }

    private void phase2(MinecraftServer server) {
        ServerLevel level = server.overworld();
        check(!farVillager.isLeashed(), "walking away snaps the leash");
        check(leads(level) == 1, "snapped lead drops as exactly one item (" + leads(level) + ")");
    }
}
