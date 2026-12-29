package com.goosker.compass.client.hud;

import com.goosker.compass.network.LocatorDot;
import java.util.List;

public final class LocatorRegressionTest {
    private static void check(boolean result, String msg) { if (!result) throw new AssertionError(msg); }
    public static void main(String[] args) {
        check(LocatorDot.visible(false,true,true,false,false,false,false,false), "ordinary player hidden");
        check(!LocatorDot.visible(true,true,true,false,false,false,false,false), "self shown");
        check(!LocatorDot.visible(false,false,true,false,false,false,false,false), "other dimension shown");
        check(!LocatorDot.visible(false,true,false,false,false,false,false,false), "dead player shown");
        check(!LocatorDot.visible(false,true,true,false,false,true,false,false), "crouched player shown");
        check(!LocatorDot.visible(false,true,true,false,false,false,true,false), "invisible player shown");
        check(!LocatorDot.visible(false,true,true,false,false,false,false,true), "disguised player shown");
        check(!LocatorDot.visible(false,true,true,true,false,false,false,false), "spectator shown to survival");
        check(LocatorDot.visible(false,true,true,true,true,false,false,false), "spectator hidden from spectator");
        check(LocatorDot.fromOffset(0,0,100).yaw()==0, "south bearing");
        check(LocatorDot.fromOffset(100,0,0).yaw()==-90, "east bearing");
        check(LocatorDot.fromOffset(-100,0,0).yaw()==90, "west bearing");
        check(Math.abs(LocatorDot.fromOffset(0,0,-100).yaw())==180, "north bearing");
        check(LocatorDot.fromOffset(0,100,0).pitch()==-90, "above");
        check(LocatorDot.fromOffset(0,-100,0).pitch()==90, "below");
        check(LocatorDot.fromOffset(0,0,127).size()==5, "near size");
        check(LocatorDot.fromOffset(0,0,200).size()==4, "mid-near size");
        check(LocatorDot.fromOffset(0,0,250).size()==3, "mid-far size");
        check(LocatorDot.fromOffset(0,0,332).size()==2, "far size");
        check(LocatorDot.fromOffset(0,0,50000).size()==2, "long-range dot");
        check(LocatorState.relativeYaw(-179,179)==2, "yaw wrap");
        check(LocatorState.relativeYaw(179,-179)==-2, "reverse yaw wrap");
        for (int width=120;width<=600;width++) for (int size=2;size<=5;size++) {
            int center=400, left=center-width/2, right=left+width;
            int a=LocatorState.dotX(-60,center,width,60,size);
            int b=LocatorState.dotX(60,center,width,60,size);
            check(a-size/2-1>=left && b-size/2+size+1<=right,"dot overhang");
        }
        check(LocatorState.verticalDirection(-60,0,70)==-1, "above-screen arrow");
        check(LocatorState.verticalDirection(60,0,70)==1, "below-screen arrow");
        check(LocatorState.verticalDirection(-60,-50,70)==0, "camera pitch ignored");
        var dots=List.of(new LocatorDot(0,0,5));
        LocatorState.replace("minecraft:overworld",dots);
        check(LocatorState.dots("minecraft:the_nether").isEmpty(),"dimension leak");
        check(LocatorState.dots("minecraft:overworld").equals(dots),"valid snapshot missing");
        LocatorState.replace("minecraft:overworld",List.of());
        check(LocatorState.dots("minecraft:overworld").isEmpty(),"empty snapshot did not clear");
        LocatorState.replace("minecraft:overworld",dots);
        LocatorState.clear();
        check(LocatorState.dots("minecraft:overworld").isEmpty(),"disconnect leaked");
        System.out.println("PASS: locator eligibility, compass bearings, distance tiers, pitch arrows, bounds, dimension and disconnect");
    }
}
