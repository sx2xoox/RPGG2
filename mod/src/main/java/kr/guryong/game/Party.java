package kr.guryong.game;

import java.util.*;

/** 일행. 최대 다섯. 경험치와 의뢰 처치 수를 함께 센다. */
public final class Party {
    public static final int MAX = 5; public final List<Fighter> who = new ArrayList<>(); static final Map<UUID, UUID> INVITE = new HashMap<>();
    public List<Fighter> near(Fighter f, double r) { List<Fighter> l = new ArrayList<>(); for (Fighter x : who) if (x != f && x.p.level() == f.p.level() && x.p.distanceTo(f.p) < r) l.add(x); return l; }
    public static void invite(Fighter a, String name) { for (Fighter b : Game.all()) if (b != a && b.d.name.equals(name)) { if (b.party != null) { Game.toast(a.p, name + "은(는) 이미 일행이 있다"); return; } if (a.party != null && a.party.who.size() >= MAX) { Game.toast(a.p, "일행은 다섯까지다"); return; } INVITE.put(b.p.getUUID(), a.p.getUUID()); Game.toast(a.p, name + "에게 청했다"); kr.guryong.net.Net.msg(b.p, "ask", kr.guryong.net.Net.o("op", "party.yes", "text", a.d.name + "이(가) 같이 다니자고 한다.", "yes", "함께 간다", "no", "괜찮다")); return; } }
    public static void accept(Fighter b) { UUID u = INVITE.remove(b.p.getUUID()); if (u == null || b.party != null) return; for (Fighter a : Game.all()) if (a.p.getUUID().equals(u)) { if (a.party == null) { a.party = new Party(); a.party.who.add(a); } if (a.party.who.size() >= MAX) return; a.party.who.add(b); b.party = a.party; for (Fighter x : a.party.who) { Game.toast(x.p, b.d.name + "이(가) 일행이 되었다"); x.dirty = true; } } }
    public static void leave(Fighter f) { Party p = f.party; if (p == null) return; p.who.remove(f); f.party = null; f.dirty = true; for (Fighter x : p.who) { Game.toast(x.p, f.d.name + "이(가) 일행에서 나갔다"); x.dirty = true; } if (p.who.size() == 1) { p.who.getFirst().party = null; p.who.clear(); } }
}
