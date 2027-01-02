"""비와 눈의 그림. 푸른 바닐라 빗줄기 대신 옅은 먹빛 줄기를 쓴다."""
import os, random
from PIL import Image
from pix import ASSETS
D=os.path.join(os.path.dirname(ASSETS),'minecraft/textures/environment'); os.makedirs(D,exist_ok=True); r=random.Random(5)
im=Image.new('RGBA',(64,256)); p=im.load()
for k in range(46):
    x,y,L,a=(k*23+7)%64,(k*97)%256,r.choice((14,20,28,36)),r.choice((70,100,130))
    for j in range(L): p[x,(y+j)%256]=(206,220,230,int(a*min(1,(j+2)/L*1.3)))
im.save(D+'/rain.png'); im=Image.new('RGBA',(64,256)); p=im.load()
for k in range(58):
    x,y,s=(k*37+3)%63,(k*89)%255,2 if k%3 else 3
    for i in range(s):
        for j in range(s):
            if s==2 or i==1 or j==1: p[(x+i)%64,(y+j)%256]=(246,250,252,(150,200,240)[k%3])
im.save(D+'/snow.png')
