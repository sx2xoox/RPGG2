package kr.guryong.core;

import kr.guryong.core.Mobs.*;
import static kr.guryong.core.Mobs.k;
import static kr.guryong.core.Skill.Shape.*;
import java.util.*;

/** 열두 고을의 적 아흔여섯. 고을마다 여덟이고, 뒤쪽 한둘은 정예다. */
public final class Foes {
    public static final Map<String, List<String>> HOME = new LinkedHashMap<>(); static List<String> here;
    static void land(String region) { HOME.put(region, here = new ArrayList<>()); }

    // ── 몸의 갈래: 맞는 소리, 우는 소리, 떨구는 것 ──
    static Def d(String id, String ko, String kind) {
        Def x = Mobs.d(id, ko); here.add(id); switch (kind) {
            case "man" -> x.sound("body").voice("man").drop("cheol", .25, 1, 2).drop("jumeok", .08, 1, 1);
            case "beast" -> x.sound("beast").voice("beast").drop("gajuk", .45, 1, 2).drop("songgot", .14, 1, 1);
            case "small" -> x.sound("beast").voice("beast_small").drop("gajuk", .35, 1, 1);
            case "snake" -> x.sound("beast").voice("beast_small").drop("dok", .35, 1, 1).drop("gajuk", .2, 1, 1);
            case "paper" -> x.sound("paper").voice("ghost").drop("jongi", .4, 1, 1);
            case "lamp" -> x.sound("paper").voice("ghost").drop("honbul", .25, 1, 1).drop("jongi", .2, 1, 1);
            case "dead" -> x.sound("body").voice("ghost").drop("jongi", .45, 1, 2).drop("eunpyeon", .08, 1, 1);
            case "stone" -> x.sound("stone").voice("stone").drop("dolgaru", .5, 1, 2).drop("cheongdong", .2, 1, 2);
            case "metal" -> x.sound("metal").voice("stone").drop("cheongdong", .5, 1, 2);
            case "wood" -> x.sound("wood").voice("ghost").drop("daenamu", .45, 1, 2);
            case "bug" -> x.sound("shell").voice("bug").drop("dok", .3, 1, 1);
            default -> x.sound("wet").voice("wet").drop("dok", .3, 1, 1).drop("eunoe", .15, 1, 1);
        } return x; }

    // ── 자주 쓰는 공격 꼴 ──
    static Atk cut(String an, int w, double r, double deg, double m) { return k(an, an, w, w + 14).hit(0, ARC, r, deg, m, .3).at(0, r - .3, 1.8); }
    static Atk stab(String an, int w, double r, double m) { return k(an, an, w, w + 13).hit(0, LINE, r, 1.4, m, .25).at(0, r - .3, 2); }
    static Atk slam(String an, int w, double r, double m) { return k(an, an, w, w + 16).hit(0, CIRCLE, r, 0, m, .7).at(0, r - .4, 3.4); }
    static Atk rush(String an, int w, double r, double m, double v) { return k(an, an, w, w + 15).hit(4, LINE, r, 2, m, .8).at(3.5, r + 1, 5).eff("charge", v); }
    static Atk jump(String an, int w, double r, double rad, double m) { return k(an, an, w, w + 15).hit(4, TARGET, r, rad, m, .5).at(3.5, r, 5.5).eff("leap", 1); }
    static Atk shot(String look, String an, int w, int n, int gap, double m) { return k(an, an, w, w + 12 + n * gap).many(0, gap, n, SHOT, 18, .7, m, .15).at(3.5, 16, 2.6).look(look).eff("keep", 8); }
    static Atk spread(String look, String an, int w, int n, double deg, double m) { return k(an, an, w, w + 14).many(0, 0, n, SHOT, 16, .7, m, .15).at(3, 14, 4).look(look).eff("fan", deg); }
    static Atk rain(String an, int w, int n, double rad, double m) { return k(an, an, w, w + 16 + n * 4).many(0, 4, n, TARGET, 16, rad, m, .1).at(2, 15, 6); }
    static Atk ring(String an, int w, double r, double in, double m) { return k(an, an, w, w + 16).hit(0, CIRCLE, r, in, m, .7).at(0, r - .5, 6).eff("ring", 1); }
    static Atk cast(String id, String an, int w, int len) { return k(id, an, w, len); }

    static void load() {
        land("CHEONGHA");
        d("sandojeok", "산도적", "man").stat(1, 1, 1, .27, 22).drop("gajuk", .25, 1, 1).a(k("smash", "overhead", 16, 30).hit(0, ARC, 3.2, 80, 1.1, .5).at(0, 3, 2.2)).a(cut("slash", 11, 3.2, 130, .8));
        d("mangnani", "초보 망나니", "man").stat(.9, 1.05, .8, .25, 16).a(k("wild", "spin", 18, 40).many(0, 7, 3, ARC, 3.2, 150, .5, .2).at(0, 3, 3)).a(cut("overhead", 20, 3.4, 70, 1.3));
        d("deuljwi", "들쥐", "small").stat(.5, .7, .5, .34, 8).size(.6, .7).pack(3).a(cut("bite", 8, 2.3, 70, .7)).a(rush("pounce", 13, 5, .8, .9));
        d("nonkkachi", "논까치", "small").stat(.55, .75, .5, .32, 10).size(.8, 1.4).fly().a(rain("feathers", 18, 1, 1.8, 1).look("stone")).a(rush("swoop", 15, 7, .9, 1.2));
        d("jijeonnabi", "지전나비", "paper").stat(.6, .7, .5, .3, 12).size(1.1, 1.6).fly().a(k("swarm", "swarm", 14, 26).many(0, 4, 3, CIRCLE, 2.6, 0, .3, .05).at(0, 2.6, 2));
        d("heosuabi", "짚허수아비", "wood").stat(1.1, .95, .7, .2, 20).drop("dangui", .3, 1, 2).a(cut("slash2", 15, 3.8, 160, 1)).a(stab("thrust", 18, 4.6, 1.15).at(2, 4.4, 4));
        d("hwangso", "고삐 풀린 황소", "beast").stat(1.7, 1.15, 1, .26, 44).size(1.4, 1.9).a(rush("pounce", 24, 11, 1.5, 1.7)).a(cut("claw", 15, 3.6, 80, .9));
        d("jeongchalbyeong", "산채 정찰병", "man").elite().stat(.85, 1, 1, .31, 26).a(cut("dual", 10, 3, 120, .8)).a(rush("dash", 14, 6, 1.1, 1.2)).a(cast("call", "cast", 24, 36).at(0, 18, 24).summon("sandojeok", 2).say("여기다! 한 놈이다!"));

        land("DEULPAN");
        d("gungsu", "도적 궁수", "man").stat(.75, .95, .8, .26, 16).drop("daenamu", .4, 1, 2).a(shot("arrow", "shoot", 20, 1, 0, 1).at(4, 18, 2.4)).a(cut("strike", 9, 2.6, 80, .5).at(0, 2.6, 4));
        d("deulneukdae", "들판 늑대", "beast").stat(.85, 1, .8, .34, 18).size(1, 1.3).pack(3).a(cut("bite", 9, 2.8, 70, .85)).a(rush("pounce", 16, 7, 1.15, 1.2));
        d("galdaesalmusa", "갈대 살무사", "snake").stat(.7, .95, .7, .27, 14).size(.9, .6).a(stab("bite", 11, 4, .8).eff("venom", .14)).a(shot("spit", "spit", 20, 1, 0, .6).eff("venom", .12).eff("keep", 0).at(3.6, 13, 5).w(24));
        d("barammae", "바람 매", "small").stat(.7, 1, .7, .36, 14).size(1, 1.5).fly().a(rush("swoop", 14, 10, 1.2, 1.8).at(4, 12, 4)).a(cut("bite", 10, 2.7, 80, .7));
        d("metdwaeji", "누런 멧돼지", "beast").stat(1.4, 1.1, 1.1, .28, 36).size(1.1, 1.3).a(rush("pounce", 20, 9, 1.35, 1.6)).a(cut("claw", 12, 3, 90, .8));
        d("dobusu", "떠돌이 도부수", "man").stat(1.3, 1.25, 1, .22, 32).a(slam("overhead", 24, 3.8, 1.5)).a(cut("slash", 17, 3.9, 140, 1.1));
        d("majeok", "마적 기수", "man").elite().stat(1.1, 1.1, 1, .36, 40).size(1.3, 2.7).drop("gajuk", .6, 1, 3).a(rush("pounce", 18, 13, 1.4, 2.1)).a(cut("slash", 13, 4, 140, .9)).a(shot("arrow", "shoot", 20, 2, 7, .7).eff("keep", 0).at(5, 18, 6).w(24));
        d("galdaedokkaebi", "갈대 도깨비", "wood").elite().stat(1, 1.05, .9, .26, 32).a(cut("strike", 12, 3.4, 110, .9)).a(rain("cast", 24, 4, 2.4, .8).eff("slow", 1.6)).a(jump("leap", 16, 9, 2.8, 1.2));

        land("JUKRIM");
        d("jukyeoprang", "죽엽랑", "beast").stat(.95, 1, .9, .33, 20).size(1.1, 1.3).drop("daenamu", .25, 1, 2).pack(3).a(cut("bite", 9, 2.8, 70, .85)).a(rush("pounce", 17, 7, 1.25, 1.15));
        d("deungronggwi", "등롱귀", "lamp").stat(.85, 1, .8, .24, 18).size(.9, 2).fly().a(shot("fire", "spit", 20, 1, 0, .9).eff("burn", .16).eff("keep", 6)).a(cut("bite", 11, 2.8, 90, .8));
        d("jukchangsanjeok", "죽창 산적", "man").stat(1, 1.05, .9, .27, 22).drop("daenamu", .4, 1, 2).a(stab("thrust", 14, 5.2, 1.05)).a(cut("slash2", 13, 4.2, 150, .75));
        d("cheongsamagwi", "청죽 사마귀", "bug").stat(1, 1.15, .9, .3, 24).size(1.2, 2).a(k("twin", "slash", 13, 34).hit(0, ARC, 3.8, 110, .8, .2).hit(9, ARC, 3.8, 110, .95, .4).at(0, 3.6, 2.4)).a(rush("pounce", 18, 8, 1.2, 1.4));
        d("bandit", "안개 반딧불이", "bug").stat(.5, .8, .5, .29, 10).size(.9, 1.6).fly().pack(3).a(slam("burst", 26, 3.6, 1.5).eff("suicide", 1).eff("blind", 2).at(0, 3, 1)).a(cut("bite", 10, 2.3, 80, .5));
        d("daenamugungsu", "대나무 궁수", "man").stat(.8, .95, .8, .26, 18).drop("daenamu", .5, 1, 3).a(shot("arrow", "shoot", 21, 1, 0, .85).eff("venom", .16).at(4, 18, 2.6)).a(rush("leap", 10, 2.6, .5, -1.1).at(0, 3, 6));
        d("ikkiwonsungi", "청이끼 원숭이", "small").stat(.8, .95, .8, .33, 16).size(.8, 1.7).a(shot("stone", "throw", 15, 2, 7, .6).eff("keep", 6)).a(rush("hop", 9, 2.6, .5, -1.3).at(0, 3, 4)).a(cut("flurry", 11, 2.8, 100, .7));
        d("sumokryeong", "죽림 수호목령", "wood").elite().stat(1.6, 1.15, 1.6, .18, 80).size(1.5, 2.7).drop("daenamu", 1, 3, 6).a(slam("punch", 22, 4.4, 1.3)).a(rain("cast", 26, 5, 2.2, .85)).a(cut("slash", 18, 4.4, 150, 1));

        land("TAPGOL");
        d("seokjangseung", "석장승", "stone").stat(1.9, 1.35, 1.7, .19, 60).size(1.3, 2.8).a(slam("overhead", 24, 4.2, 1.3)).a(k("crack", "strike", 28, 44).hit(0, LINE, 9, 2.2, 1.2, .3).at(4, 9, 6));
        d("wadanggwi", "무너진 와당귀", "stone").stat(1, 1.05, 1.3, .22, 28).size(1.2, 2).fly().a(shot("tile", "throw", 20, 2, 9, .75)).a(slam("bite", 16, 3, .9));
        d("seokdeungbyeong", "석등 파수병", "stone").stat(1.35, 1.1, 1.4, .23, 40).size(.9, 2.4).drop("honbul", .2, 1, 1).a(stab("thrust", 16, 5.2, 1.1)).a(cut("slash", 16, 4.2, 140, .9)).a(rain("cast", 24, 2, 2.4, .7).eff("burn", .16));
        d("biseokkkamagwi", "비석 까마귀", "small").stat(.75, 1, .8, .33, 16).size(.9, 1.5).fly().a(k("caw", "screech", 20, 34).hit(0, ARC, 7, 70, .8, .5).at(1, 7, 5).eff("slow", 1.4)).a(rush("swoop", 15, 8, 1, 1.4));
        d("ikkigeobuk", "이끼 거북", "stone").stat(1.7, .95, 2, .17, 60).size(1.3, 1.4).a(cut("bite", 14, 3, 80, .9)).a(slam("slam", 20, 3.6, 1.1)).a(cast("shell", "shell", 14, 62).at(0, 6, 9).eff("guard", 2.2).eff("taunt", 2));
        d("jongryeong", "부서진 종령", "metal").stat(1.1, 1.05, 1.2, .2, 32).size(1, 2.1).fly().a(ring("ring", 24, 8, 2.6, 1)).a(cut("bite", 14, 3, 100, .9));
        d("dogulkkun", "황혼의 도굴꾼", "man").stat(.95, 1.05, .9, .3, 22).drop("eunpyeon", .12, 1, 1).a(cut("dig", 15, 3.2, 90, 1.1)).a(shot("sand", "throw", 14, 1, 0, .4).eff("blind", 1.6).eff("keep", 0).at(3, 9, 7));
        d("cheungtapseokin", "오층탑 석인", "stone").elite().stat(1.7, 1.2, 1.7, .17, 90).size(1.7, 3.4).a(slam("overhead", 26, 5, 1.5)).a(k("drop", "blow", 24, 48).hit(0, CIRCLE, 4, 0, 1, .5).hit(10, CIRCLE, 8, 4, 1, .5).at(0, 8, 8).eff("ring", 1).say("한 층씩 바깥으로 무너진다.")).a(cut("slash", 20, 4.8, 140, 1.1));

        land("GWIHYEOL");
        d("gangsi", "강시", "dead").stat(1.25, 1.1, 1.1, .25, 36).a(k("grab", "thrust", 14, 28).hit(0, LINE, 3.6, 1.4, 1, .1).at(0, 3.3, 2).eff("slow", 1)).a(jump("leap", 18, 8, 2.6, 1.2));
        d("bakjwi", "동굴 박쥐귀", "small").stat(.65, .95, .6, .34, 12).size(1.2, 1.8).fly().pack(3).a(rush("swoop", 14, 8, .9, 1.5).eff("leech", .12)).a(k("scream", "screech", 20, 34).hit(0, ARC, 6, 80, .6, .3).at(1, 6, 7).eff("slow", 1.2));
        d("baekgolchangbyeong", "백골 창병", "dead").stat(.95, 1.1, .8, .26, 22).a(stab("thrust", 14, 5.4, 1.1)).a(k("triple", "flurry", 18, 44).many(0, 6, 3, LINE, 4.8, 1.3, .55, .1).at(0, 4.6, 5));
        d("hyeolgeomi", "혈거미", "bug").stat(1, 1.05, 1, .28, 24).size(1.4, 1).a(cut("bite", 11, 3, 80, .9).eff("venom", .12)).a(shot("web", "web", 20, 1, 0, .4).eff("root", 1.3).eff("keep", 0).at(4, 14, 7)).a(jump("pounce", 16, 8, 2.2, 1.1));
        d("dokkaebibul", "청화 도깨비불", "lamp").stat(.6, .95, .5, .28, 12).size(.9, 1.7).fly().a(shot("ghostfire", "spit", 18, 3, 6, .5).eff("burn", .1)).a(slam("ring", 18, 3, .7));
        d("mudeomjine", "무덤 지네", "bug").stat(1.2, 1.05, 1.2, .3, 30).size(1.3, .8).drop("gapgak", .06, 1, 1).a(stab("bite", 13, 4.4, 1).eff("venom", .18)).a(cut("sweep", 18, 4.6, 180, .9)).a(rain("spit", 22, 2, 2.2, .5).eff("pool", 3).eff("venom", .1));
        d("myojigi", "흑의 묘지기", "man").elite().stat(1.1, 1.15, 1.1, .25, 40).drop("honbul", .5, 1, 2).a(cut("dig", 14, 3.8, 110, 1.1)).a(cast("wake", "cast", 28, 40).at(0, 18, 22).summon("gangsi", 2).say("다들 일어나. 손님 왔다.")).a(rush("dash", 16, 7, 1.2, 1.3));
        d("ssangbugangsi", "봉인 깨진 쌍부 강시", "dead").elite().stat(1.35, 1.15, 1.1, .27, 60).size(1, 2.5).rage("부적이 떨어졌다").a(k("twin", "dual", 15, 40).hit(0, ARC, 3.8, 120, .8, .3).hit(9, ARC, 3.8, 120, .8, .3).at(0, 3.6, 2.4)).a(jump("leap", 20, 10, 3.2, 1.4)).a(k("mad", "spin", 16, 50).many(0, 6, 5, CIRCLE, 3.8, 0, .55, .3).at(0, 4, 6).phase(3).w(18));

        land("UNMONG");
        d("neupagwi", "늪아귀", "wet").stat(1.35, 1.1, 1, .24, 32).size(1.6, 1.5).a(cut("bite", 16, 3.6, 80, 1.25)).a(k("slime", "roar", 20, 34).hit(0, TARGET, 12, 2.6, .5, 0).at(4, 12, 7).eff("pool", 4).eff("slow", 2));
        d("mulandokkaebi", "물안개 도깨비", "wet").stat(.9, 1, .9, .28, 20).a(cut("strike", 12, 3.2, 110, .9)).a(rain("cast", 20, 1, 3.4, .35).eff("blind", 2.6).at(2, 13, 8)).a(rush("dash", 14, 7, 1.1, 1.3).eff("blink", 1).at(5, 14, 9));
        d("jinheukdukkeobi", "진흙 두꺼비", "wet").stat(1.2, 1, 1.1, .22, 32).size(1.3, 1.2).a(jump("pounce", 20, 10, 2.8, 1.2)).a(shot("spit", "spit", 19, 1, 0, .6).eff("venom", .16).eff("keep", 0).at(4, 13, 4)).a(cut("bite", 13, 2.9, 80, .8));
        d("sucho", "갈대 수초령", "wood").stat(1, 1, .9, .22, 24).size(.9, 2.6).a(k("reel", "throw", 18, 32).hit(0, LINE, 10, 1.4, .5, 0).at(3.5, 10, 6).eff("pull", 1)).a(cut("slash2", 13, 3.4, 140, .9)).a(rain("cast", 20, 2, 2, .5).eff("root", 1));
        d("yeonkkotge", "연꽃 게", "bug").stat(1.8, 1.05, 2, .2, 56).size(1.7, 1.1).drop("gapgak", .05, 1, 1).a(cut("slash", 15, 3.4, 110, 1)).a(slam("slam", 20, 3.8, 1.1)).a(cast("shell", "shell", 12, 60).at(0, 6, 10).eff("guard", 2.4).eff("heal", .06));
        d("pigeomeori", "피거머리", "wet").stat(.8, .95, .7, .24, 16).size(1, .8).pack(2).a(stab("bite", 12, 4, .8).eff("leech", .15)).a(cut("sweep", 16, 4, 170, .7));
        d("sagong", "안개 사공", "dead").stat(1.05, 1.05, 1, .24, 26).drop("eunoe", .4, 1, 2).a(cut("slash2", 15, 4.6, 150, .9)).a(shot("water", "overhead", 20, 1, 0, .9).wide(1.8).eff("slow", 1).eff("keep", 6));
        d("akeogwi", "수렁 악어귀", "wet").elite().stat(1.5, 1.2, 1.5, .24, 80).size(1.5, 1.1).drop("gajuk", 1, 2, 4).drop("songgot", .6, 1, 3).a(cut("bite", 15, 4, 80, 1.2)).a(k("roll", "roll", 20, 54).many(0, 7, 4, CIRCLE, 3.6, 0, .55, .1).at(0, 3.6, 8).eff("root", .6)).a(rush("pounce", 20, 9, 1.4, 1.7));

        land("NAKAN");
        d("heukgeon", "흑건무사", "man").stat(1.1, 1.15, 1.1, .3, 28).drop("eunpyeon", .16, 1, 1).drop("cheolsim", .06, 1, 1).a(k("combo", "slash", 10, 34).hit(0, ARC, 3.3, 110, .7, .2).hit(9, ARC, 3.3, 120, .7, .2).hit(18, LINE, 4.6, 1.6, 1, .6).at(0, 3.2, 3)).a(rush("thrust", 16, 7, 1.3, 1.2));
        d("seongmunmangnani", "성문 망나니", "man").stat(1.45, 1.3, 1, .22, 38).size(1, 2.3).a(k("behead", "overhead", 26, 42).hit(0, LINE, 4.8, 2, 1.8, .5).at(0, 4.4, 3.6)).a(cut("slash", 17, 4.2, 160, 1));
        d("bisukkun", "뒷골목 비수꾼", "man").stat(.75, 1.05, .7, .35, 16).a(cut("dual", 8, 2.7, 90, .7).eff("venom", .16)).a(spread("knife", "throw", 14, 3, 14, .5).at(3.4, 12, 5).w(24)).a(rush("dash", 12, 6, 1, 1.4));
        d("yasun", "야간 파수병", "man").stat(1.1, 1.05, 1.2, .26, 28).a(stab("thrust", 14, 5.2, 1)).a(cut("slash2", 15, 4.4, 160, .85)).a(cast("whistle", "cast", 22, 34).at(3, 18, 26).w(24).summon("heukgeon", 1).say("순라다! 이쪽이다!"));
        d("sulgaek", "떠돌이 술객", "man").stat(.8, 1.15, .7, .24, 18).drop("jongi", .5, 1, 2).a(shot("fire", "cast", 20, 1, 0, 1).wide(1.2).eff("burn", .16)).a(rain("talk", 24, 3, 2.3, .75).eff("burn", .12)).a(rush("hop", 9, 2.5, .4, -1.2).at(0, 3, 7));
        d("heukuigungsu", "고용 흑의 궁수", "man").stat(.8, 1, .8, .28, 18).a(shot("arrow", "shoot", 18, 3, 6, .5).at(4, 18, 3.4)).a(spread("arrow", "shoot", 24, 5, 11, .6).at(3, 14, 7)).a(cut("strike", 9, 2.6, 80, .5).at(0, 2.6, 4));
        d("gyeongbidaejang", "철퇴 경비대장", "man").elite().stat(1.6, 1.2, 1.7, .22, 90).size(1.1, 2.5).drop("cheolsim", .3, 1, 1).a(slam("overhead", 22, 4.4, 1.4)).a(k("whirl", "spin", 20, 48).many(0, 8, 3, CIRCLE, 4.4, 0, .7, .5).at(0, 4.4, 7)).a(cast("wall", "talk", 14, 50).at(0, 8, 12).eff("guard", 2.4).say("성문은 못 지나간다."));
        d("eunmyeonjagaek", "은면 자객", "man").elite().stat(.85, 1.25, .9, .36, 36).drop("eunpyeon", .6, 1, 2).a(k("behind", "strike", 13, 26).hit(0, ARC, 3.2, 90, 1.4, .3).at(3, 16, 5).eff("blink", 1)).a(k("flurry", "flurry", 10, 36).many(0, 5, 4, ARC, 3, 100, .4, .1).at(0, 2.9, 3)).a(spread("knife", "throw", 14, 5, 12, .5).at(5, 15, 6));

        land("HONGYEOP");
        d("hongyeopho", "홍엽여우", "small").stat(.85, 1.05, .8, .36, 18).size(1, 1.3).drop("teol", .28, 1, 1).pack(2).a(cut("bite", 8, 2.7, 70, .8)).a(shot("fire", "roar", 20, 3, 5, .5).eff("burn", .12).eff("keep", 0).at(4, 13, 5));
        d("danpunghyeopgaek", "단풍 협객", "man").stat(1.05, 1.15, 1, .3, 28).a(cut("slash", 11, 3.4, 120, .9)).a(shot("wave", "slash2", 17, 1, 0, 1).wide(1.9).eff("keep", 0).at(4, 14, 4)).a(cast("return", "talk", 14, 46).at(0, 6, 12).eff("taunt", 1.6).say("먼저 오시오."));
        d("bulgeundoksuri", "붉은 독수리", "small").stat(.9, 1.1, .8, .35, 20).size(1.4, 1.7).fly().a(spread("feather", "feathers", 18, 7, 13, .5)).a(rush("swoop", 16, 11, 1.3, 1.9));
        d("danpungwonryeong", "단풍잎 원령", "paper").stat(.75, 1.05, .6, .27, 16).size(1, 1.8).fly().a(k("whirl", "ring", 20, 48).many(0, 6, 4, TARGET, 12, 2.6, .4, 0).at(0, 11, 6).eff("pull", .5)).a(shot("leaf", "spit", 16, 2, 6, .55));
        d("jangyobyeong", "절벽 잔교병", "man").stat(1.25, 1.1, 1.2, .24, 34).drop("cheol", .4, 1, 2).a(k("push", "thrust", 16, 30).hit(0, LINE, 5, 1.8, .9, 2.2).at(0, 4.8, 3)).a(cut("slash2", 16, 4.4, 160, .9));
        d("dorongnyong", "주홍 도롱뇽", "wet").stat(1.05, 1.1, .9, .27, 26).size(1.1, 1).drop("honbul", .15, 1, 1).a(k("breath", "roar", 20, 44).many(0, 5, 4, ARC, 6, 55, .4, .1).at(0, 6, 5).eff("burn", .12)).a(cut("bite", 12, 3, 80, .9));
        d("sammihongho", "삼미 홍호", "small").elite().stat(1, 1.2, 1, .34, 40).size(1.2, 1.7).drop("teol", 1, 1, 3).a(spread("fire", "roar", 22, 3, 20, .8).wide(1.3).eff("burn", .14).at(3, 15, 5)).a(rush("pounce", 16, 9, 1.2, 1.7)).a(cut("claw", 11, 3.2, 110, .9)).a(rain("roar", 24, 6, 2.2, .7).eff("burn", .12).at(3, 16, 11));
        d("sangunsu", "적운령 산군수", "beast").elite().stat(1.5, 1.25, 1.2, .28, 76).size(1.3, 2.6).drop("songgot", 1, 1, 3).a(cut("cross", 14, 4, 130, 1.1)).a(jump("leap", 18, 12, 3.4, 1.4)).a(k("roar", "blow", 24, 40).hit(0, CIRCLE, 8, 3.4, .9, 1).at(0, 7.5, 10).eff("ring", 1).eff("slow", 2));

        land("MUYEONG");
        d("samiseung", "타락 사미승", "man").stat(1, 1.05, .9, .29, 22).drop("jongi", .3, 1, 1).a(cut("strike", 11, 3.6, 120, .85)).a(k("poke", "flurry", 14, 38).many(0, 6, 3, LINE, 4.6, 1.3, .5, .1).at(0, 4.4, 4));
        d("moktakgwi", "부유 목탁귀", "wood").stat(.85, 1, 1, .22, 24).size(1.1, 1.9).fly().drop("honbul", .2, 1, 1).a(shot("sonic", "cast", 18, 3, 8, .5).wide(1.2)).a(ring("ring", 22, 7, 2.4, .85));
        d("hwangnohwaryeong", "향로 화령", "metal").stat(1.15, 1.15, 1, .21, 32).size(1.2, 2.8).drop("honbul", .4, 1, 1).a(shot("fire", "punch", 22, 1, 0, 1.1).wide(1.4).eff("burn", .18)).a(slam("blow", 20, 3.8, .9).eff("pool", 3).eff("burn", .12));
        d("nahansang", "무너진 나한상", "stone").stat(1.8, 1.3, 1.7, .19, 60).size(1.4, 2.4).a(slam("overhead", 24, 4.2, 1.3)).a(k("palm", "punch", 20, 34).hit(0, LINE, 6, 2.4, 1.1, 1).at(0, 5.6, 4));
        d("geomiseung", "묵주 거미승", "bug").stat(1.05, 1.1, 1, .27, 28).size(1.3, 2).drop("jongi", .3, 1, 1).a(shot("bead", "cast", 20, 1, 0, .5).eff("root", 1.4).eff("keep", 5).at(4, 14, 6)).a(k("legs", "dual2", 13, 36).many(0, 7, 3, ARC, 3.6, 120, .5, .1).at(0, 3.4, 3));
        d("jongpasu", "청동 종파수", "metal").stat(1.5, 1.15, 1.6, .2, 48).size(1.1, 2.3).a(k("strike", "overhead", 22, 40).hit(0, CIRCLE, 3.6, 0, 1.1, .5).hit(8, CIRCLE, 7, 3.6, .8, .5).at(0, 6.5, 5).eff("ring", 1)).a(cut("slash", 16, 4, 130, 1));
        d("punggyeongryeong", "회색 풍경령", "paper").stat(.7, 1, .6, .27, 16).size(1, 2).fly().a(k("chime", "ring", 22, 38).hit(0, CIRCLE, 6, 0, .5, .1).at(0, 5.5, 7).eff("slow", 2).eff("blind", 2)).a(shot("sonic", "spit", 17, 2, 6, .6));
        d("jeokbugoseung", "적색 부적 고승", "man").elite().stat(1.1, 1.2, 1.1, .22, 48).drop("jongi", 1, 2, 5).drop("eunpyeon", .4, 1, 2).a(spread("talisman", "cast", 18, 5, 14, .6)).a(rain("talk", 26, 6, 2.5, .85).eff("burn", .12)).a(ring("cast", 26, 9, 3.6, 1.2).say("진 안으로 들어오면 산다.")).a(rush("hop", 9, 2.6, .5, -1.3).at(0, 3.2, 6));

        land("BUKSEOL");
        d("seolho", "설원 백호", "beast").stat(1.5, 1.25, 1.2, .34, 40).size(1.4, 1.7).drop("hanok", .1, 1, 1).drop("songgot", .3, 1, 2).a(cut("claw", 13, 3.6, 120, 1)).a(rush("pounce", 18, 9, 1.4, 1.4)).a(slam("roar", 22, 5.5, .5).eff("slow", 2.5).at(0, 5, 9));
        d("bingbyeokyacha", "빙벽 야차", "beast").stat(1.45, 1.25, 1.2, .27, 44).size(1.1, 2.7).drop("hanok", .12, 1, 1).a(k("claws", "cross", 14, 36).hit(0, ARC, 3.9, 120, .8, .3).hit(9, ARC, 3.9, 120, .9, .3).at(0, 3.7, 2.6)).a(jump("leap", 19, 11, 3, 1.3).eff("slow", 1.4));
        d("nunyeou", "설산 눈여우", "small").stat(.85, 1.1, .8, .36, 18).size(1, 1.3).drop("teol", .2, 1, 1).pack(2).a(shot("ice", "roar", 18, 3, 6, .5).eff("slow", 1.2).eff("keep", 6)).a(cut("bite", 9, 2.7, 70, .85));
        d("dongsanggangsi", "동상 강시", "dead").stat(2.1, 1.15, 1.3, .16, 60).size(.9, 2.4).drop("hanok", .06, 1, 1).a(stab("thrust", 18, 3.8, 1.1).eff("slow", 2)).a(slam("overhead", 24, 3.8, 1.3).eff("slow", 1.5));
        d("seorikkamagwi", "서리 까마귀", "small").stat(.75, 1.05, .7, .34, 16).size(.9, 1.5).fly().pack(2).a(spread("ice", "feathers", 17, 3, 16, .6).eff("slow", 1)).a(rush("swoop", 15, 9, 1.1, 1.6));
        d("binggyeolgeobuk", "빙결 거북", "stone").stat(1.9, 1.05, 2.1, .16, 64).size(1.3, 1.1).drop("hanok", .15, 1, 1).a(cut("bite", 14, 3, 80, .95)).a(slam("slam", 21, 4, 1).eff("slow", 2)).a(cast("shell", "shell", 14, 62).at(0, 6, 9).eff("guard", 2.2).eff("taunt", 2));
        d("seolwonsanyangkkun", "설원 사냥꾼", "man").elite().stat(.95, 1.2, .9, .29, 36).drop("gajuk", 1, 1, 3).drop("hanok", .3, 1, 1).a(shot("icearrow", "shoot", 18, 2, 8, .85).eff("slow", 1.4).at(4, 18, 3)).a(spread("icearrow", "shoot", 24, 5, 12, .6).at(3, 15, 8)).a(rush("leap", 9, 2.8, .5, -1.5).at(0, 3.4, 5));
        d("mannyeonseolgom", "만년설 곰", "beast").elite().stat(1.8, 1.3, 1.4, .24, 90).size(1.8, 2.5).drop("gajuk", 1, 2, 5).drop("hanok", .4, 1, 2).a(cut("claw", 16, 4.4, 140, 1.1)).a(slam("roar", 26, 6.5, 1.3).eff("slow", 2)).a(rush("pounce", 22, 10, 1.5, 1.6));

        land("HEUKRYONG");
        d("cheolgapchung", "철갑충", "bug").stat(1.8, 1.2, 2, .22, 55).size(1.7, 1.4).drop("gapgak", .45, 1, 2).drop("hyeoncheol", .3, 1, 2).a(rush("gore", 20, 9, 1.4, 1.2)).a(slam("slam", 16, 3.6, 1));
        d("heugyoseok", "흑요석 도마뱀", "beast").stat(1.15, 1.2, 1.4, .3, 30).size(1.1, 1.1).drop("hyeoncheol", .25, 1, 2).a(cut("bite", 11, 3, 80, 1)).a(k("shards", "roar", 18, 34).many(0, 0, 5, SHOT, 9, .7, .5, .1).at(1, 9, 6).look("shard").eff("fan", 24)).a(rush("pounce", 16, 7, 1.2, 1.4));
        d("jaeuimangnyeong", "재의 망령", "dead").stat(.85, 1.15, .7, .25, 18).size(1, 2).drop("honbul", .35, 1, 1).a(shot("ash", "cast", 19, 2, 9, .7).eff("burn", .12)).a(rain("throw", 22, 1, 3, .5).eff("pool", 4).at(3, 14, 7));
        d("hwayeomseoksu", "화염 석수", "stone").stat(1.9, 1.3, 1.6, .19, 64).size(1.6, 2.7).drop("hyeoncheol", .35, 1, 2).a(slam("overhead", 24, 4.6, 1.3).eff("burn", .14)).a(k("lava", "strike", 26, 44).hit(0, LINE, 10, 2.2, 1, .2).at(3, 10, 6).eff("pool", 3).eff("burn", .12));
        d("heukcheolchang", "흑철창 위병", "man").stat(1.3, 1.2, 1.5, .26, 36).drop("hyeoncheol", .35, 1, 2).a(stab("thrust", 14, 5.4, 1.1)).a(k("turn", "slash2", 16, 38).hit(0, CIRCLE, 4.4, 0, .8, .4).hit(10, LINE, 6, 1.6, 1, .5).at(0, 4.4, 5));
        d("yuhwangpokchung", "유황 폭충", "bug").stat(.7, 1.1, .8, .31, 16).size(1.2, 1.2).pack(3).a(slam("burst", 24, 4.2, 1.8).eff("suicide", 1).eff("burn", .16).at(0, 3, 1)).a(rush("pounce", 15, 6, .7, 1.2));
        d("geomeunbineulbaem", "검은 비늘 뱀", "snake").stat(1.3, 1.2, 1.2, .27, 34).size(1.2, 1.1).a(stab("bite", 13, 5.2, 1.1).eff("venom", .18)).a(cut("sweep", 18, 5, 200, 1)).a(rain("spit", 20, 3, 2.2, .5).eff("pool", 3).eff("venom", .1));
        d("yongamgapju", "용암 갑주 무인", "metal").elite().stat(1.7, 1.3, 1.7, .24, 96).size(1.3, 2.8).drop("hyeoncheol", 1, 2, 4).drop("cheolsim", .3, 1, 1).rage("갑옷이 달아오른다").a(k("combo", "slash", 15, 46).hit(0, ARC, 4.4, 130, .8, .3).hit(10, ARC, 4.4, 130, .8, .3).hit(20, CIRCLE, 4.4, 0, 1.2, .8).at(0, 4.2, 4)).a(rush("dash", 18, 10, 1.4, 1.8)).a(k("erupt", "overhead", 26, 54).hit(0, LINE, 12, 2.4, 1.2, .3).hit(8, CIRCLE, 5, 0, .8, .6).at(2, 11, 8).eff("burn", .16)).a(rain("cast", 24, 6, 2.4, .8).phase(3).eff("burn", .12));

        land("GWIMUN");
        d("gwimunsaseul", "귀문 쇠사슬병", "dead").stat(1.2, 1.15, 1.1, .24, 34).drop("cheol", .4, 1, 3).a(k("chain", "throw", 18, 32).hit(0, LINE, 11, 1.4, .6, 0).at(3.5, 11, 5).eff("pull", 1)).a(cut("slash", 14, 4, 150, 1));
        d("baekjigamyeon", "백지 가면귀", "paper").stat(.8, 1.2, .8, .32, 20).drop("eunpyeon", .15, 1, 1).a(k("behind", "slash", 13, 26).hit(0, ARC, 3.4, 110, 1.2, .2).at(3, 15, 4.5).eff("blink", 1)).a(cut("slash2", 11, 3.2, 120, .85));
        d("deungbuljigi", "붉은 등불지기", "lamp").stat(.95, 1.1, .9, .23, 24).size(.8, 2.2).a(rain("cast", 22, 2, 3, .5).eff("pool", 5).eff("slow", 1).eff("keep", 7)).a(cut("strike", 13, 3.2, 110, .9)).a(shot("fire", "throw", 18, 1, 0, .8).eff("burn", .14));
        d("bujeokryeong", "찢어진 부적령", "paper").stat(.75, 1.1, .6, .29, 16).size(1, 1.9).fly().pack(2).a(shot("wave", "cast", 17, 2, 8, .65).wide(1.6)).a(cut("bite", 11, 2.9, 110, .85));
        d("gangsidaejang", "심층 강시 대장", "dead").stat(1.7, 1.25, 1.4, .24, 60).size(1.1, 2.6).drop("eunpyeon", .3, 1, 2).a(rush("dash", 20, 11, 1.4, 1.9)).a(cut("overhead", 18, 4.2, 90, 1.3)).a(jump("leap", 20, 10, 3, 1.2));
        d("golsugeomi", "골수 거미귀", "bug").stat(1.1, 1.15, 1, .3, 28).size(1.4, 1.8).a(k("legs", "dual", 12, 32).many(0, 6, 3, ARC, 3.7, 110, .5, .1).at(0, 3.5, 3).eff("venom", .14)).a(shot("spit", "blow", 19, 1, 0, .6).eff("venom", .18).eff("keep", 0).at(4, 13, 5)).a(jump("leap", 16, 9, 2.4, 1.1));
        d("myeongbuseogigwan", "명부 서기관", "dead").elite().stat(1, 1.25, 1, .22, 44).drop("gwihwa", .5, 1, 1).drop("jongi", 1, 2, 4).a(k("stroke", "slash2", 20, 34).hit(0, LINE, 14, 2, 1.1, .2).at(2, 14, 4).look("ink")).a(rain("cast", 24, 5, 2.4, .75).eff("slow", 1.4).eff("blind", 1.4).say("이름이 여기 있군.")).a(shot("ink", "throw", 16, 3, 7, .55)).a(rush("hop", 9, 2.6, .5, -1.3).at(0, 3.2, 7));
        d("munjigihowi", "문지기 호위병", "metal").elite().stat(2, 1.35, 1.8, .23, 130).size(1.6, 3.1).drop("gwihwa", .6, 1, 2).drop("hanok", .4, 1, 2).drop("cheolsim", .4, 1, 1).rage("투구 속 불이 커진다").a(k("reap", "slash", 17, 46).hit(0, ARC, 5.6, 140, 1, .4).hit(12, ARC, 5.6, 140, 1, .4).at(0, 5.4, 3)).a(k("slam", "overhead", 25, 44).hit(0, LINE, 11, 3, 1.5, .6).at(0, 10.5, 5)).a(ring("cast", 28, 10, 3.6, 1.3).w(8)).a(rush("dash", 20, 12, 1.4, 2)).a(k("spin", "spin", 18, 52).many(0, 7, 4, CIRCLE, 5.2, 0, .7, .4).at(0, 5.2, 7).phase(3).w(16));
    }
}
