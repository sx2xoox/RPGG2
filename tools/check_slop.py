#!/usr/bin/env python3
"""발주서의 금지 사항을 소스에서 찾는다: 번역투·중2병 문장, 상자 화면, 기본 몹 재사용, 보라·형광 색."""
import re, sys, glob, os, colorsys
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
SAY = r'운명|각성|선택받은|어둠의 힘|진정한 힘|그대여|후후|크크|훗|것이었다|하였다|당신의 여정|모험가|용사여|에게 있어|에 의해|로부터의|나의 이름은|새로운 모험|여정이 시작|환영합니다'
CODE = {'상자 화면': r'\b(ChestMenu|MenuType|AbstractContainerMenu|AbstractContainerScreen|MenuProvider|openMenu)\b',
        '기본 몹 재사용': r'extends\s+(Zombie|Skeleton|Husk|Stray|Spider|Creeper|Pillager|Vindicator|Villager|Wolf|Ravager|IronGolem|Monster)\b|EntityTypes?\.(ZOMBIE|SKELETON|SPIDER|VILLAGER|HUSK|CREEPER|WOLF|RAVAGER|PILLAGER)\b',
        '장식용 표시 엔티티': r'\b(ItemDisplay|BlockDisplay|ArmorStand|TextDisplay)\b'}
bad, says, colors = [], 0, 0
files = glob.glob(ROOT + '/mod/src/main/java/**/*.java', recursive=True) + glob.glob(ROOT + '/mod/src/client/java/**/*.java', recursive=True) + glob.glob(ROOT + '/launcher/**/*.*', recursive=True) + glob.glob(ROOT + '/server/*')
for f in files:
    if not f.endswith(('.java', '.go', '.js', '.html', '.css', '.bat', '.sh', '.properties')): continue
    src = open(f, encoding='utf-8').read(); name = os.path.relpath(f, ROOT)
    for m in re.finditer(r'"((?:[^"\\]|\\.)*[가-힣](?:[^"\\]|\\.)*)"|>([^<>]*[가-힣][^<>]*)<', src):
        says += 1; t = m[1] or m[2]; h = re.search(SAY, t)
        if h: bad.append(f'문장({h[0]}) {name}: {t[:70]}')
    if f.endswith('.java'):
        for k, r in CODE.items():
            for m in re.finditer(r, re.sub(r'//.*|/\*.*?\*/', '', src)): bad.append(f'{k} {name}: {m[0]}')
    if '/client/' in f or f.endswith('.css'):
        for m in re.finditer(r'0x(?:[0-9a-fA-F]{2})?([0-9a-fA-F]{6})\b|#([0-9a-fA-F]{6})\b', src):
            colors += 1; c = m[1] or m[2]; h, s, v = colorsys.rgb_to_hsv(*(int(c[i:i + 2], 16) / 255 for i in (0, 2, 4)))
            if .70 < h < .90 and s > .4 and v > .4: bad.append(f'보라 {name}: {c}')
            if s > .92 and v > .92: bad.append(f'형광 {name}: {c}')
print(f'파일 {len(files)} 문장 {says} 색 {colors}'); print('\n'.join(bad) or '걸린 것 없음'); sys.exit(bool(bad))
