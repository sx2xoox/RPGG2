"""텍스처 검사: 점박이가 섞였는지, 색이 너무 많은지 본다. 하나라도 걸리면 실패."""
import glob,os,sys
from PIL import Image
from pix import ASSETS
def lonely(im):
    """이웃 여덟 칸 가운데 같은 색이 하나도 없는 점의 비율."""
    w,h=im.size; p=im.load(); n=t=0
    for y in range(h):
        for x in range(w):
            if not p[x,y][3]: continue
            t+=1; n+=not any(p[x+a,y+b]==p[x,y] for a in(-1,0,1) for b in(-1,0,1) if (a or b) and 0<=x+a<w and 0<=y+b<h)
    return n/max(1,t)
bad=0; worst=[]
for d,colors,lim in (('guryong/textures/block',20,.05),('minecraft/textures/block',20,.05),('guryong/textures/entity',None,.045)):
    for f in sorted(glob.glob(os.path.join(os.path.dirname(ASSETS),d,'*.png'))):
        if f.endswith('_glow.png'): continue
        im=Image.open(f).convert('RGBA'); q=lonely(im); c=len(im.getcolors(1<<20)); worst.append((round(q,3),c,os.path.basename(f)))
        if q>lim or colors and c>colors: bad+=1; print('걸림',os.path.basename(f),'외톨이 점 %.1f%%'%(q*100),'색',c)
worst.sort(reverse=True); print('가장 높은 것:',worst[:5]); print('텍스처 %d장,'%len(worst),'통과' if not bad else '%d장 실패'%bad); sys.exit(bool(bad))
