package guivnf.losttrinkets.handler;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import guivnf.losttrinkets.LostTrinkets;
import guivnf.losttrinkets.api.LostTrinketsAPI;
import guivnf.losttrinkets.api.player.PlayerData;
import guivnf.losttrinkets.api.trinket.Trinket;
import guivnf.losttrinkets.api.trinket.Trinkets;
import guivnf.losttrinkets.config.Configs;
import guivnf.losttrinkets.item.trinkets.RubyHeartTrinket;
import guivnf.losttrinkets.network.packet.SyncDataPacket;

public class DataManager {

    public static void clone(Player oldPlayer, Player newPlayer, boolean wasDeath) {
        PlayerData oldData = LostTrinketsAPI.getData(oldPlayer);
        PlayerData newData = LostTrinketsAPI.getData(newPlayer);
        newData.deserializeNBT(oldData.serializeNBT());

        Trinkets trinkets = LostTrinketsAPI.getTrinkets(newPlayer);
        trinkets.getActiveTrinkets().forEach(trinket -> {
            if (trinket instanceof Trinket) {
                ((Trinket<?>) trinket).applyAttributes(newPlayer);
            }
        });

        if (!wasDeath) {
            newPlayer.setHealth(oldPlayer.getHealth());
        }

        // send immediately PLAYER_RESPAWN may fire before PLAYER_CLONE on some Fabric
        // versions
        // setSync(true) ensures tracking players get updated next tick
        sync(newPlayer);
        newData.setSync(true);
    }

    public static void update(ServerPlayer player) {
        PlayerData data = LostTrinketsAPI.getData(player);
        if (data.isSync()) {
            LostTrinkets.NET.toTrackingAndSelf(new SyncDataPacket(player), player);
            data.setSync(false);
        }
    }

    public static void loggedIn(Player player) {
        PlayerData data = LostTrinketsAPI.getData(player);
        // force MagicalFeathersTrinket to resend SyncFlyPacket on first tick after
        // login
        data.allowFlying = false;
        Trinkets trinkets = LostTrinketsAPI.getTrinkets(player);
        trinkets.initSlots(Configs.GENERAL.startSlots);
        trinkets.removeDisabled(player);
        sync(player);
    }

    public static void loggedOut(Player player) {
        PlayerData data = LostTrinketsAPI.getData(player);
        data.wasFlying = player.getAbilities().flying;
        // reset so SyncFlyPacket is resent on next login
        data.allowFlying = false;
        RubyHeartTrinket.clearPlayer(player.getUUID());
    }

    public static void respawn(Player player) {
        LostTrinketsAPI.getData(player).allowFlying = false;
        sync(player);
    }

    public static void changedDimension(Player player) {
        LostTrinketsAPI.getData(player).allowFlying = false;
        sync(player);
    }

    public static void trackPlayer(ServerPlayer trackedPlayer, Player tracker) {
        LostTrinkets.NET.toClient(new SyncDataPacket(trackedPlayer), tracker);
    }

    static void sync(Player player) {
        if (player instanceof ServerPlayer) {
            LostTrinkets.NET.toClient(new SyncDataPacket(player), player);
        }
    }
}
