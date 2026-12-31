package kr.guryong.game;

import java.util.*;
import kr.guryong.core.*;
import kr.guryong.entity.GMob;
import kr.guryong.net.Net;

/** 전리품은 사람마다 따로 떨어진다. 서로 다툴 일이 없다. */
public final class Loot {
    static final Random R = new Random();
    public static long price(Gear g) { return Math.round((4 + g.ilvl * 1.6) * (1 + g.grade.ordinal() * g.grade.ordinal() * .9)); }
    public static void item(Fighter f, String id, int n) { if (n <= 0 || Items.of(id) == null) return; if (f.d.inRift) f.d.riftItems.merge(id, n, Integer::sum); else f.d.add(id, n); f.dirty = true; Net.msg(f.p, "loot", Net.o("id", id, "n", n, "rift", f.d.inRift)); Quests.check(f); }
    public static Gear gear(Fighter f, int lv, double luck, int min) {
        Gear.Grade g = Gear.rollGrade(R, luck); if (g.ordinal() < min) g = Gear.Grade.values()[min]; Gear.Slot s = Gear.Slot.values()[R.nextInt(5)]; Sect sc = R.nextDouble() < .65 && f.d.sect != null ? f.d.sect : Sect.values()[R.nextInt(5)]; Gear x = Gear.roll(R, s, sc, Math.max(1, Math.min(62, lv + R.nextInt(3) - 1)), g); give(f, x); return x;
    }
    public static void give(Fighter f, Gear g) { List<Gear> b = f.d.inRift ? f.d.riftBag : f.d.bag; if (b.size() >= PlayerData.BAG) { f.d.won += price(g); Game.toast(f.p, "행낭이 차서 " + g.name + "을(를) 팔아 넘겼다"); return; } b.add(g); f.dirty = true; Net.msg(f.p, "loot", Net.o("gear", g, "rift", f.d.inRift)); }
    public static void drop(Fighter f, GMob m) {
        double luck = f.st.luck + (m.elite() ? .8 : 0); for (Mobs.Drop d : m.def.drops) if (R.nextDouble() < d.p() * (1 + f.st.luck * .5)) item(f, d.item(), d.min() + R.nextInt(d.max() - d.min() + 1)); f.d.won += Math.max(1, Math.round((1 + m.lv() * .5) * (m.def.boss ? 24 : m.elite() ? 4 : 1) * (.7 + R.nextDouble() * .6)));
        if (m.def.boss) { gear(f, m.lv() + 1, 1.8 + f.st.luck, 1); gear(f, m.lv() + 1, 1.2 + f.st.luck, 1); if (R.nextDouble() < .35) gear(f, m.lv() + 2, 3.5 + f.st.luck, 2); } else if (m.elite()) gear(f, m.lv() + 1, 1 + luck, 1); else if (R.nextDouble() < .065 * (f.d.inRift ? 1.8 : 1)) gear(f, m.lv(), luck, 0);
    }
}
