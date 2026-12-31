"""미리보기: python3 sheet.py 이름… [-y 각도] [-a 동작 시각]"""
import sys, importlib, time
import bestiary as B
from form import *
def main():
    a=sys.argv[1:]; yaw=28; anim=None; out='/tmp/claude-0/s/927748019075/scratchpad/shots/b.jpg'; S=300
    if '-y' in a: i=a.index('-y'); yaw=float(a[i+1]); a=a[:i]+a[i+2:]
    if '-a' in a: i=a.index('-a'); anim=(a[i+1],float(a[i+2])); a=a[:i]+a[i+3:]
    if '-o' in a: i=a.index('-o'); out=a[i+1]; a=a[:i]+a[i+2:]
    L=list(B.RIGS); n=[]
    for x in a: n+=L[int(x[1:])*8-8:int(x[1:])*8] if x[0]=='#' else [x]
    W=4; sh=Image.new('RGB',(W*S,(len(n)+W-1)//W*S),(242,238,228)); d=ImageDraw.Draw(sh)
    for i,k in enumerate(n):
        r=B.RIGS[k]; an,t=anim or ('idle',0); sh.paste(r.view(S,yaw=yaw,pitch=16,pose=r.pose_at(an,t) if an in r.anims else None),(i%W*S,i//W*S)); d.text((i%W*S+6,i//W*S+4),f'{k} {len(r.q)}',fill=(60,40,30))
    sh.save(out,quality=90)
main()
