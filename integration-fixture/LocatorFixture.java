import com.goosker.compass.network.LocatorSyncServer;
import com.mojang.authlib.GameProfile;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import java.util.*;
import java.nio.file.*;

public final class LocatorFixture implements ModInitializer {
    static class Player extends ServerPlayerEntity {
        boolean spectator;
        Player(MinecraftServer server, ServerWorld world, String name) {
            super(server, world, new GameProfile(UUID.randomUUID(),name));
        }
        @Override public boolean isSpectator() { return spectator; }
    }
    static void check(boolean b,String m) { if (!b) throw new AssertionError(m); }
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            try {
                ServerWorld ow=server.getOverworld(), nether=server.getWorld(World.NETHER);
                var viewer=new Player(server,ow,"LocatorViewer");
                var target=new Player(server,ow,"LocatorTarget");
                var otherDimension=new Player(server,nether,"LocatorOther");
                viewer.setPosition(0,80,0); target.setPosition(50000,80,0); otherDimension.setPosition(100,80,0);
                var players=List.<ServerPlayerEntity>of(viewer,target,otherDimension);
                var result=LocatorSyncServer.snapshot(viewer,players);
                check(result.dots().size()==1 && result.dots().get(0).yaw()==-90 && result.dots().get(0).size()==2,
                    "long range or dimension: "+result);
                target.setSneaking(true);
                check(LocatorSyncServer.snapshot(viewer,players).dots().isEmpty(),"sneak");
                target.setSneaking(false);
                target.setInvisible(true);
                check(LocatorSyncServer.snapshot(viewer,players).dots().isEmpty(),"invisibility");
                target.setInvisible(false);
                for (var item : List.of(Items.CARVED_PUMPKIN,Items.PLAYER_HEAD,Items.ZOMBIE_HEAD,Items.DRAGON_HEAD,Items.PIGLIN_HEAD,Items.CREEPER_HEAD,Items.SKELETON_SKULL,Items.WITHER_SKELETON_SKULL)) {
                    target.equipStack(EquipmentSlot.HEAD,new ItemStack(item));
                    check(LocatorSyncServer.snapshot(viewer,players).dots().isEmpty(),"disguise: "+item);
                }
                target.equipStack(EquipmentSlot.HEAD,ItemStack.EMPTY);
                target.spectator=true;
                check(LocatorSyncServer.snapshot(viewer,players).dots().isEmpty(),"spectator target");
                viewer.spectator=true;
                check(LocatorSyncServer.snapshot(viewer,players).dots().size()==1,"spectator receiver");
                target.spectator=false; viewer.spectator=false;
                ow.getGameRules().get(LocatorSyncServer.LOCATOR_RULE).set(false,server);
                check(LocatorSyncServer.snapshot(viewer,players).dots().isEmpty(),"gamerule disabled");
                ow.getGameRules().get(LocatorSyncServer.LOCATOR_RULE).set(true,server);
                check(LocatorSyncServer.snapshot(viewer,players).dots().size()==1,"gamerule reenabled");
                Files.writeString(Path.of("LOCATOR_PASS"),"PASS: server rule, 50k distance, dimensions, crouch, invisibility, eight disguises, spectator eligibility.");
                System.out.println("LOCATOR LIVE TEST PASS");
            } catch(Throwable t){t.printStackTrace();} finally {server.stop(false);}
        });
    }
}
