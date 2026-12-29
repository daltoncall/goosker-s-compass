import com.goosker.compass.network.GraveSyncServer;
import com.goosker.compass.network.GraveRecord;
import com.mojang.authlib.GameProfile;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.UUID;
import java.nio.file.Files;
import java.nio.file.Path;

public final class GraveFixture implements ModInitializer {
    static PlayerEntity fake(ServerWorld world, GameProfile profile, BlockPos pos) {
        return new PlayerEntity(world,pos,0f,profile) {
            public boolean isSpectator() { return false; }
            public boolean isCreative() { return false; }
        };
    }
    static void check(boolean b,String m) { if (!b) throw new AssertionError(m); }
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            try {
                var ow = server.getOverworld();
                var nether = server.getWorld(World.NETHER);
                var gameProfile = new GameProfile(UUID.randomUUID(),"CompassFixture");
                var other = UUID.randomUUID();
                var pos = new BlockPos(0,80,0);
                var p1 = fake(ow,gameProfile,pos);
                var p2 = fake(nether,gameProfile,pos);
                var place=Class.forName("me.mgin.graves.block.utility.PlaceGrave").getMethod("spawnGrave",World.class,BlockPos.class,PlayerEntity.class);
                var retrieve=Class.forName("me.mgin.graves.block.utility.RetrieveGrave").getMethod("retrieveWithInteract",PlayerEntity.class,World.class,BlockPos.class);
                p1.getInventory().setStack(0,new ItemStack(Items.DIRT,3));
                place.invoke(null,ow,pos,p1);
                p2.getInventory().setStack(0,new ItemStack(Items.COBBLESTONE,5));
                place.invoke(null,nether,pos,p2);
                var active=GraveSyncServer.readActiveGraves(server,gameProfile.getId());
                check(active.size()==2,"Expected actual graves in two dimensions: "+active);
                check(active.stream().anyMatch(g->g.dimension().equals("minecraft:the_nether")),"Nether grave missing");
                check(GraveSyncServer.readActiveGraves(server,other).isEmpty(),"Other player's grave leaked");
                check((Boolean)retrieve.invoke(null,p2,nether,pos),"Actual Nether grave retrieval failed");
                check(GraveSyncServer.readActiveGraves(server,gameProfile.getId()).size()==1,"Nether retrieval not reflected");
                check(GraveSyncServer.readActiveGraves(server,gameProfile.getId()).get(0).dimension().equals("minecraft:overworld"),"wrong grave retained");
                check((Boolean)retrieve.invoke(null,p1,ow,pos),"Actual Overworld grave retrieval failed");
                check(GraveSyncServer.readActiveGraves(server,gameProfile.getId()).isEmpty(),"Recovered graves remained in snapshot");
                Files.writeString(Path.of("TEST_PASS"),"PASS: actual Forgotten Graves spawn/retrieve in Overworld and Nether; owner isolation; exact snapshot clearing.");
                System.out.println("COMPASS LIVE TEST PASS");
            } catch(Throwable t){t.printStackTrace();} finally {server.stop(false);}
        });
    }
}
