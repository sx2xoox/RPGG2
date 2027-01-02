"""무공 연출에 쓰는 그림. 흰색으로 그려 두고 색은 게임에서 입힌다. 농담은 네 단계로만 끊는다."""
import os, math, random, numpy as np
from PIL import Image, ImageDraw, ImageFilter
O=os.path.dirname(os.path.abspath(__file__))+'/../mod/src/main/resources/assets/guryong/textures/fx/'; os.makedirs(O,exist_ok=True)
def step(a,n=4): return np.ceil(np.clip(a,0,1)*n-.08).clip(0,n)/n
def save(a,name,shade=None):
    im=np.zeros(a.shape+(4,),'uint8'); s=np.ones_like(a) if shade is None else shade; im[...,:3]=(np.clip(s,0,1)*255)[...,None]; im[...,3]=np.clip(a,0,1)*255; Image.fromarray(im).save(O+name+'.png')
def grid(w,h): y,x=np.mgrid[0:h,0:w]; return (x+.5)/w,(y+.5)/h
def wave(n,seed,k=((1,1),(3,.5),(7,.3))): r=random.Random(seed); t=np.arange(n)/n*6.283; return sum(a*np.sin(f*t+r.random()*6.28) for f,a in k)/sum(a for _,a in k)
def poly(n,ps,name,blur=0):
    im=Image.new('L',(n*4,n*4),0); D=ImageDraw.Draw(im)
    for p,v in ps: D.polygon([(x*n*4,y*n*4) for x,y in p],fill=int(v*255))
    a=np.asarray(im.resize((n,n),Image.BOX))/255.; save((a>.25)*1.,name,step(np.where(a>.01,a,1),4))
def main():
    # 베기 띠: u는 휘두른 방향(0 꼬리, 1 칼끝), v는 0 바깥 날, 1 안쪽
    u,v=grid(128,48); st=np.zeros((48,128)); r=random.Random(4)
    for i in range(15): y=r.randrange(4,46); s0=r.random()*.5; st[y:y+1+r.randrange(2)]+=(u[0]<s0+.18)*1.
    a=(1-v)**1.15*np.clip(u*1.7,0,1)**.8; a=np.where(v<.12,np.clip(u*2.2,0,1),a); a=a*(1-np.clip(st,0,1)*.8); save(step(a),'slash'); save(step(np.clip(1.25-abs(v-.42)*3,0,1)*np.clip(u*1.5,0,1)*(1-np.clip(st,0,1))),'ink')
    u,v=grid(128,32); e=.62+.2*wave(128,7)[None]*(1-u)*1.2; save(step(np.clip((e*u**.5-abs(v-.5)*2)*3,0,1)),'streak')
    u,v=grid(128,128); x,y=u*2-1,v*2-1; q=np.hypot(x,y); t=np.arctan2(y,x); w=wave(720,3)[((t/6.2832+.5)*719).astype(int)]
    save(step(np.clip(1-abs(q-.86-.03*w)*(9+4*w),0,1)),'ring'); save(step(np.clip(1-q,0,1)**1.3),'glow'); save((q<.97)*(.45+.55*step(np.clip((q-.55)*2.2,0,1),3)),'disc'); save((q<.98)*(q>.93)*1.,'rim')
    save(step(np.clip(1-abs(q-.8)*4,0,1)*(np.abs(((t/6.2832*24)%1)-.5)<.36)),'burst')
    for i in range(4):
        w=wave(720,20+i,((2,.8),(5,1),(9,.7),(14,.5)))[((t/6.2832+.5)*719).astype(int)]; a=(q<.52+.34*w).astype(float); rr=random.Random(i)
        for k in range(9): an=rr.random()*6.28; d=.66+rr.random()*.26; s=.03+rr.random()*.06; a=np.maximum(a,np.hypot(x-d*math.cos(an),y-d*math.sin(an))<s)
        save(a*1.,f'ink{i}')
        c=np.zeros_like(x)
        for k in range(7): an=k*.9+i; d=.12+i*.12; c=np.maximum(c,1-np.hypot(x-d*math.cos(an),y-d*math.sin(an))/(.5-.05*i))
        save(step(np.clip(c*1.7,0,1),3)*(1-i*.16),f'smoke{i}',.72+.28*step(np.clip(.5-y*.7,0,1),3))
        k=(-.09,.05,.1,-.04)[i]; m=(.07,-.06,.02,.09)[i]; F=lambda q,b:[(.5+k*q,b-.92*q),(.5+.16*q+m,b-.52*q),(.5+.36*q,b-.62*q),(.5+.38*q,b-.2*q),(.5+.2*q,b),(.5-.2*q,b),(.5-.38*q,b-.22*q),(.5-.3*q,b-.5*q),(.5-.14*q,b-.44*q)]; poly(48,[(F(1,.98),.45),(F(.72,.96),.72),(F(.42,.94),1)],f'flame{i}')
    P=lambda n:[(.5+.5*math.cos(a)*.0,0) for a in()]
    poly(32,[([(.5,.02),(.82,.36),(.66,.92),(.5,.99),(.3,.8),(.2,.36)],1),([(.5,.02),(.82,.36),(.66,.92),(.55,.5)],.75)],'petal')
    poly(32,[([(.46,.0),(.54,.0),(.56,.98),(.44,.98)],1)],'needle'); poly(32,[([(.5,0),(.72,.22),(.66,.7),(.53,1),(.36,.7),(.3,.22)],1),([(.5,0),(.52,1),(.36,.7),(.3,.22)],.7)],'feather')
    poly(48,[([(.5,0),(.57,.5),(1,.5),(.57,.57),(.5,1),(.43,.57),(0,.5),(.43,.43)],1),([(.5,0),(.57,.43),(1,.5),(.57,.57),(.5,1),(.43,.57),(0,.5),(.43,.43)],1)],'spark')
    poly(64,[([(.5,.0),(.57,.12),(.56,.66),(.44,.66),(.43,.12)],1),([(.5,0),(.57,.12),(.56,.66),(.5,.66)],.78),([(.3,.66),(.7,.66),(.7,.72),(.3,.72)],.55),([(.46,.72),(.54,.72),(.54,.95),(.46,.95)],.45)],'sword')
    poly(48,[([(.5,.0),(.62,.3),(.56,.6),(.44,.6),(.38,.3)],1),([(.5,0),(.62,.3),(.56,.6),(.5,.6)],.75),([(.46,.6),(.54,.6),(.54,.86),(.46,.86)],.5),([(.4,.86),(.6,.86),(.6,1),(.4,1)],.7)],'knife')
    poly(64,[([(1,.5),(.68,.44),(.5,.42),(.36,.05),(.32,.42),(.04,.3),(.22,.5),(.04,.7),(.32,.58),(.36,.95),(.5,.58),(.68,.56)],1),([(1,.5),(.22,.5),(.04,.7),(.32,.58),(.36,.95),(.5,.58),(.68,.56)],.72)],'swallow')
    poly(48,[([(.2,.62),(.5,.6),(.5,.92),(.2,.95),(.12,.8)],1),([(.44,.06),(.54,.06),(.54,.8),(.44,.8)],1),([(.54,.06),(.92,.3),(.88,.5),(.54,.3)],.8)],'note')
    pets=lambda n,r0,wd,v,o=0:[([(.5+.5*r0*k*math.cos(a+s*wd),.5+.5*r0*k*math.sin(a+s*wd)) for k,s in((.12,0),(.55,-1),(.86,-.55),(1,0),(.86,.55),(.55,1))],v) for a in[(i+o)*6.2832/n for i in range(n)]]
    poly(96,pets(8,.98,.36,.55,.5)+pets(8,.84,.3,.8)+pets(8,.5,.34,1,.5),'lotus')
    H=[([(x0,.52),(x0,y0),(x0+.03,y0-.04),(x0+.1,y0-.04),(x0+.13,y0),(x0+.13,.52)],1) for x0,y0 in((.2,.2),(.35,.09),(.5,.12),(.65,.24))]+[([(.2,.46),(.78,.46),(.98,.36),(1,.46),(.8,.7),(.7,.94),(.32,.94),(.2,.74)],1),([(.24,.62),(.72,.58),(.72,.63),(.24,.67)],.6),([(.3,.78),(.6,.7),(.62,.74),(.32,.83)],.6)]
    poly(64,H,'hand')
    # 땅 갈라짐
    im=Image.new('L',(256,64),0); D=ImageDraw.Draw(im); r=random.Random(8); x=0; y=32; pts=[]
    while x<256: pts.append((x,y)); x+=14+r.randrange(12); y=32+r.randrange(-11,12)
    pts.append((256,32)); D.line(pts,fill=255,width=13); D.line(pts,fill=120,width=5)
    for px,py in pts[1:-1]:
        for sg in(-1,1): D.line([(px,py),(px+r.randrange(6,16),py+sg*r.randrange(12,26))],fill=255,width=4)
    a=np.asarray(im)/255.; save((a>.1)*1.,'crack',np.where(a>.6,.25,1)); u,v=grid(64,32); save(step(np.clip(1.15-abs(v-.5)*2.4,0,1)),'beam'); u,v=grid(128,64); x=u; 
    q=np.hypot((u-.1)*1.1,(v-.5)*1.05); q2=np.hypot((u+.18)*1.0,(v-.5)*1.05); save(step(np.clip((.56-np.hypot((u-.36),(v-.5)*1.0))*9,0,1)*np.clip((np.hypot(u-.12,(v-.5)*1.02)-.42)*9,0,1)),'crescent')
    u,v=grid(192,192); du=np.minimum(u,1-u)*192; dv=np.minimum(v,1-v)*192   # 화면 둘레로 번지는 먹. 안쪽으로 갈수록 묽다
    d=np.hypot(np.maximum(54-du,0),np.maximum(54-dv,0))+3*np.sin(u*19)*np.sin(v*23); save(np.clip(d/62,0,1)**2.4,'frame'); save(np.ones((8,8)),'white')
main()
