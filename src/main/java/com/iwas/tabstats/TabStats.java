package com.iwas.tabstats;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@Mod(TabStats.MOD_ID)
public final class TabStats {
    public static final String MOD_ID = "tabstats";
    private static final int REFRESH_INTERVAL_TICKS = 20;
    private final Map<UUID, String> lastLine = new ConcurrentHashMap<>();

    public TabStats() {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onTabListNameFormat(PlayerEvent.TabListNameFormat event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        String line = buildLine(player);
        lastLine.put(player.getUUID(), line);
        event.setDisplayName(Component.literal(line));
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.connection == null) {
            return;
        }
        if (player.tickCount % REFRESH_INTERVAL_TICKS != 0) {
            return;
        }
        String line = buildLine(player);
        if (!line.equals(lastLine.get(player.getUUID()))) {
            player.refreshTabListName();
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        lastLine.remove(event.getEntity().getUUID());
    }

    private static String buildLine(ServerPlayer player) {
        int health = Mth.ceil(player.getHealth());
        int maxHealth = Mth.ceil(player.getMaxHealth());
        int playTicks = player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
        return player.getGameProfile().getName()
                + " | " + health + "/" + maxHealth
                + " | " + formatPlaytime(playTicks);
    }

    static String formatPlaytime(long ticks) {
        long totalMinutes = (ticks / 20L) / 60L;
        long hours = totalMinutes / 60L;
        long minutes = totalMinutes % 60L;
        return hours > 0 ? hours + "h " + minutes + "m" : minutes + "m";
    }
}
