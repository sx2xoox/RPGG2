"""시안 옆에 모델을 세워 본다: python3 boss_view.py 이름… [-s 단계] [-a 동작 시각] [-n]"""
import sys,os,re
import bosses as B
from form import *
S='/tmp/claude-0/s/927748019075/scratchpad'
a=sys.argv[1:]; st=1; an=('idle',0); N=380
if '-s' in a: i=a.index('-s'); st=int(a[i+1]); del a[i:i+2]
if '-a' in a: i=a.index('-a'); an=(a[i+1],float(a[i+2])); del a[i:i+3]
B.build(a); sh=Image.new('RGB',(N*3+30,(N+0)*len(a)),(242,238,228))
for i,n in enumerate(a):
    r=B.RIGS[n]; p=r.pose_at(*(an if an[0] in r.anims else ('roar' if 'roar' in r.anims else 'cast',an[1])))
    if f's{st}' in r.anims:
        for b,k in r.pose_at(f's{st}',0).items(): p[b]=[x+y for x,y in zip(p.get(b,[0]*6),k)]
    for j,y in enumerate((0,90 if '-n' not in a else 28,160)): sh.paste(r.view(N,yaw=(12,78,192)[j],pitch=8,pose=p,stage=st).transpose(Image.FLIP_LEFT_RIGHT),(j*(N+10),i*N))
    ImageDraw.Draw(sh).text((6,i*N+4),f'{n} 면{len(r.q)}',fill=(60,40,30))
sh.save(S+'/shots/bb.jpg',quality=90)
