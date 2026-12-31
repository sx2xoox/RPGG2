package kr.guryong.core;

import static kr.guryong.core.Skill.Shape.*;
import java.util.*;

/**
 * 무공 목록. eff 뜻: burn(초당 배율, 4초) slow(초) root(초) stun(초) heal(최대 생명 비율) shield(최대 생명 비율, 6초)
 * guard(초, 막으면 되받아치기) counter(배율) hide(초) mark(다음 타격 치명) atkup(비율) hasteup(비율) buff(초) field(초마다 heal) party(반경)
 */
public final class Skills {
    public static final Map<String, Skill> ALL = new LinkedHashMap<>(); static final Map<Sect, Skill[][]> BY = new EnumMap<>(Sect.class);
    static Skill add(Sect s, int slot, String id, String ko, String d) { Skill k = new Skill(s, slot, s.key() + "_" + id, ko, d); ALL.put(k.id, k); return k; }
    public static Skill of(String id) { return ALL.get(id); }
    public static Skill at(Sect s, int slot, int step) { Skill[] a = BY.get(s)[slot]; return a[Math.floorMod(step, a.length)]; }
    static {
        Sect s = Sect.CHEONGSONG;
        add(s, 0, "b1", "청송삼검 첫째", "비스듬히 내려 벤다.").use(0, 0, 9, "slash1", "slash").hit(3, ARC, 3.6, 120, .84, .15, 4).move(.18, 0);
        add(s, 0, "b2", "청송삼검 둘째", "되돌려 올려 벤다.").use(0, 0, 9, "slash2", "slash_r").hit(3, ARC, 3.6, 120, .89, .15, 4).move(.18, 0).step(1);
        add(s, 0, "b3", "청송삼검 셋째", "한 발 내디디며 찌른다.").use(0, 0, 13, "thrust", "thrust").hit(5, LINE, 4.6, 1.6, 1.32, .5, 8).move(.42, 0).step(2);
        add(s, 1, "songpung", "송풍", "바람 한 줄기처럼 파고들며 찌른다. 지나간 자리의 적이 모두 맞는다.").use(14, 5, 12, "thrust", "dash_cut").hit(5, LINE, 6.5, 2.0, 2.15, .35, 8).move(1.25, .05);
        add(s, 2, "nakyeop", "낙엽쓸기", "몸을 한 바퀴 돌려 둘레를 쓸어 낸다.").use(18, 8, 15, "spin", "spin").hit(5, CIRCLE, 3.9, 0, 1.35, .1, 6).hit(9, CIRCLE, 4.2, 0, 1.55, .7, 10).lv(3);
        add(s, 3, "banwol", "반월참", "반달 모양 검기를 날린다. 여럿을 꿰뚫는다.").use(20, 9, 14, "slash2", "crescent").hit(6, SHOT, 16, 2.4, 2.75, .35, 8).lv(7);
        add(s, 4, "songrim", "송림검진", "제자리에서 다섯 번 연달아 벤다. 마지막 칼이 가장 무겁다.").use(28, 15, 24, "flurry", "flurry").many(4, 4, 4, ARC, 4.0, 130, .82, .02, 5).hit(21, ARC, 4.6, 140, 1.7, .8, 12).lv(12);
        add(s, 5, "mansong", "만송귀일", "소나무 검기 여덟 자루를 불러 내리꽂고, 한칼로 거둔다.").use(0, 1, 44, "ult_sword", "ult_pine").many(10, 3, 8, TARGET, 6, 5.0, .95, 0, 6).hit(38, CIRCLE, 7, 0, 4.6, 1.2, 24).lv(16);
        add(s, 6, "dash", "청송보", "짧게 미끄러져 피한다.").use(0, 1.2, 7, "dash", "dash").move(1.15, .08).eff("evade", .42);

        s = Sect.HEUKCHEOL;
        add(s, 0, "b1", "쇠메질 하나", "어깨로 끌어 내리친다.").use(0, 0, 15, "heavy1", "slash_big").hit(7, ARC, 4.0, 130, 1.40, .35, 9).move(.2, 0);
        add(s, 0, "b2", "쇠메질 둘", "되돌려 크게 휘두른다.").use(0, 0, 15, "heavy2", "slash_big_r").hit(7, ARC, 4.2, 150, 1.45, .45, 9).move(.2, 0).step(1);
        add(s, 0, "b3", "쇠메질 셋", "온몸을 실어 땅을 찍는다.").use(0, 0, 20, "slam", "slam").hit(10, CIRCLE, 3.8, 1.5, 2.25, .8, 16).move(.3, .1).step(2);
        add(s, 1, "soemilgi", "쇠밀기", "칼등을 앞세워 들이받는다. 걸린 적은 잠깐 넋이 나간다.").use(15, 7, 14, "charge", "charge").hit(5, LINE, 6, 2.4, 1.85, 1.1, 18).move(1.3, .02).eff("stun", .8);
        add(s, 2, "beotigi", "버티기", "잠깐 칼을 세우고 버틴다. 그사이 맞으면 덜 아프고, 그대로 되갚는다.").use(12, 9, 30, "guard", "guard").eff("guard", 1.5).eff("counter", 2.5).lv(3);
        add(s, 3, "ttanggareugi", "땅가르기", "땅을 찍어 앞으로 길게 갈라 놓는다. 위로 떠오른 적은 피하지 못한다.").use(22, 10, 20, "slam", "fissure").hit(10, LINE, 10, 3.0, 2.95, .2, 18).lift(.55).lv(7);
        add(s, 4, "bulssi", "불씨털기", "달군 칼을 휘둘러 불씨를 뿌린다. 옮겨붙은 불은 한동안 꺼지지 않는다.").use(24, 14, 20, "heavy2", "ember").hit(8, CIRCLE, 5.0, 0, 2.2, .4, 10).eff("burn", .42).lv(12);
        add(s, 5, "nakhwa", "흑철낙화", "높이 뛰어올라 떨어지며 내리친다.").use(0, 1, 40, "ult_blade", "ult_iron").hit(24, CIRCLE, 7.5, 0, 9.2, 1.4, 34).lift(.6).move(.9, 1.0).eff("burn", .4).lv(16);
        add(s, 6, "dash", "철보", "어깨를 낮추고 밀고 나간다.").use(0, 2.0, 8, "dash", "dash").move(1.0, .04).eff("evade", .3);

        s = Sect.BAEKRYEON;
        add(s, 0, "b1", "연화권 일식", "가볍게 지른다.").use(0, 0, 8, "punch1", "palm").hit(3, ARC, 3.0, 100, .72, .15, 5).move(.2, 0);
        add(s, 0, "b2", "연화권 이식", "반대 손으로 잇는다.").use(0, 0, 8, "punch2", "palm_r").hit(3, ARC, 3.0, 100, .74, .15, 5).move(.2, 0).step(1);
        add(s, 0, "b3", "연화권 삼식", "발을 구르며 손바닥으로 밀어 낸다.").use(0, 0, 13, "palm", "lotus_small").hit(5, ARC, 3.6, 120, 1.22, .8, 9).move(.35, 0).step(2);
        add(s, 1, "yeonkkotjang", "연꽃장", "손바닥에서 연꽃 기운이 터진다. 때린 만큼 몸을 두르는 기운이 남는다.").use(15, 6, 12, "palm", "lotus").hit(5, ARC, 4.6, 130, 2.0, .9, 12).move(.5, 0).eff("shield", .07);
        add(s, 2, "jeongsim", "정심", "숨을 고르고 둘레의 동행까지 상처를 돌본다.").use(26, 12, 16, "pray", "heal").hit(8, CIRCLE, 6, 0, 1.0, .2, 4).eff("heal", .16).eff("party", 9).lv(3);
        add(s, 3, "baekbo", "백보권", "멀리 있는 적까지 주먹 바람이 닿는다.").use(18, 9, 13, "punch2", "fist").hit(6, SHOT, 15, 1.8, 2.85, .9, 14).lv(7);
        add(s, 4, "yeonhwajin", "연화진", "발밑에 연꽃 자리를 편다. 그 안에서는 덜 다치고 조금씩 낫는다.").use(28, 18, 16, "pray", "lotus_field").many(10, 20, 6, CIRCLE, 5.5, 0, .52, .02, 3).eff("field", .023).eff("armor", .22).eff("buff", 6).eff("party", 6).lv(12);
        add(s, 5, "cheonsu", "천수연화", "수십 개의 손바닥이 쏟아진다. 동행 모두에게 두터운 기운을 둘러 준다.").use(0, 1, 42, "ult_palm", "ult_lotus").many(8, 3, 9, ARC, 6.5, 150, .72, .05, 6).hit(37, CIRCLE, 7, 0, 3.4, 1.3, 26).eff("shield", .22).eff("party", 14).lv(16);
        add(s, 6, "dash", "연화보", "물 위를 딛듯 미끄러진다.").use(0, 1.8, 7, "dash", "dash").move(1.1, .06).eff("evade", .3);

        s = Sect.BIYEON;
        add(s, 0, "b1", "제비부리 하나", "빠르게 긋는다.").use(0, 0, 6, "dual1", "claw").hit(2, ARC, 2.9, 110, .56, .05, 3).move(.22, 0);
        add(s, 0, "b2", "제비부리 둘", "반대쪽에서 또 긋는다.").use(0, 0, 6, "dual2", "claw_r").hit(2, ARC, 2.9, 110, .58, .05, 3).move(.22, 0).step(1);
        add(s, 0, "b3", "제비부리 셋", "두 자루를 엇갈려 벤다.").use(0, 0, 9, "cross", "cross").hit(3, ARC, 3.2, 120, .52, .05, 4).hit(5, ARC, 3.2, 120, .56, .25, 5).move(.36, 0).step(2);
        add(s, 1, "jebi", "제비걸음", "적을 스치며 등 뒤로 빠져나간다.").use(12, 5, 9, "dash_cut", "dash_cut").hit(3, LINE, 7, 2.0, 1.75, .05, 8).move(1.75, .05).eff("evade", .35);
        add(s, 2, "bido", "비도 세 자루", "부채꼴로 비도를 던진다. 가까우면 세 자루가 다 박힌다.").use(16, 7, 10, "throw", "knives").many(4, 0, 3, SHOT, 14, .7, .86, .1, 4).eff("fan", 9).lv(3);
        add(s, 3, "geurimja", "그림자숨기", "모습을 감춘다. 나오면서 치는 첫 칼은 반드시 급소에 꽂힌다.").use(18, 13, 6, "vanish", "smoke").eff("hide", 3).eff("mark", 1).lv(7);
        add(s, 4, "nanmu", "낙화난무", "눈앞의 적을 여섯 번 베고 뒤로 물러선다.").use(26, 13, 21, "flurry", "flurry_claw").many(3, 3, 6, ARC, 3.6, 130, .66, .02, 4).lv(12);
        add(s, 5, "ilseom", "일섬비연", "하늘로 솟았다가 제비 떼처럼 내리꽂힌다.").use(0, 1, 38, "ult_dagger", "ult_swallow").many(9, 2, 10, TARGET, 8, 3.4, .74, 0, 5).hit(33, TARGET, 8, 3.6, 3.8, .4, 22).eff("evade", 1.6).lv(16);
        add(s, 6, "dash", "비연보", "제비처럼 낮게 난다. 두 번까지 이어 쓴다.").use(0, 1.2, 6, "dash", "dash").move(1.4, .1).eff("evade", .32).eff("charges", 2);

        s = Sect.HYEONEUM;
        add(s, 0, "b1", "튕김음 하나", "줄을 튕겨 소리를 쏜다.").use(0, 0, 10, "pluck1", "note").hit(3, SHOT, 13, 1.7, .85, .1, 5);
        add(s, 0, "b2", "튕김음 둘", "낮은 음을 잇는다.").use(0, 0, 10, "pluck2", "note").hit(3, SHOT, 13, 1.7, .87, .1, 5).step(1);
        add(s, 0, "b3", "튕김음 셋", "세 줄을 한꺼번에 뜯는다.").use(0, 0, 14, "strum", "note_wave").hit(5, SHOT, 13, 2.6, 1.18, .35, 9).step(2);
        add(s, 1, "paeum", "파음", "앞쪽으로 거친 소리를 터뜨린다. 밀려난 적은 발이 무거워진다.").use(15, 6, 13, "strum", "sonic").hit(5, ARC, 6.0, 90, 2.1, 1.0, 10).eff("slow", 3);
        add(s, 2, "gyeoreum", "결음", "겨눈 곳에 음을 엮어 발을 묶는다.").use(20, 11, 15, "strum", "bind").hit(8, TARGET, 12, 3.6, 1.95, 0, 8).eff("root", 2).lv(3);
        add(s, 3, "sanjo", "산조", "몰아치는 가락. 소리 다섯 가닥이 잇달아 날아간다.").use(24, 10, 26, "flurry_pluck", "note_rush").many(4, 4, 5, SHOT, 15, 2.0, .80, .05, 4).lv(7);
        add(s, 4, "heungchwi", "흥취", "흥을 돋운다. 곁의 동행이 더 빠르고 매섭게 친다.").use(26, 20, 14, "strum", "cheer").eff("atkup", .14).eff("hasteup", .08).eff("buff", 9).eff("party", 14).lv(12);
        add(s, 5, "nagan", "천음낙안", "하늘에서 소리가 쏟아진다. 닿은 적은 제대로 걷지 못한다.").use(0, 1, 46, "ult_music", "ult_sound").many(10, 4, 8, TARGET, 13, 6.5, .84, 0, 6).hit(43, TARGET, 13, 7, 2.9, .8, 20).eff("slow", 4).lv(16);
        add(s, 6, "dash", "현음보", "소리를 딛고 뒤로 물러난다.").use(0, 1.3, 7, "dash", "dash").move(1.15, .1).eff("evade", .45);

        for (Sect x : Sect.values()) { Skill[][] a = new Skill[7][]; for (int i = 0; i < 7; i++) { int q = i; a[i] = ALL.values().stream().filter(k -> k.sect == x && k.slot == q).sorted(Comparator.comparingInt(k -> k.step)).toArray(Skill[]::new); } BY.put(x, a); }
    }
}
