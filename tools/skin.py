"""블록 겉그림(32칸). 먼저 밝기를 면으로 그리고, 재질마다 네 단계와 금 한 단계로 끊은 뒤 외톨이 점을 곁의 덩어리에 합친다.
LINE 금, SHADE 그늘, DIM 어둠, BASE 바탕, LIGHT 밝음."""
import math, random, os
import numpy as np
from PIL import Image, ImageDraw
from pix import ASSETS, hx, mul, mix, ramp
N=32; LINE,SHADE,DIM,BASE,LIGHT=range(5)
OWN=os.path.join(ASSETS,'textures/block'); VAN=os.path.join(os.path.dirname(ASSETS),'minecraft/textures/block')
def pal(c,s=1.): return [mix(mul(c,1-.60*s),(30,30,52),.16*s)]+ramp(c,s)
def grid(v=BASE,w=N,h=N): return np.full((h,w),v,int)
YY,XX=np.mgrid[0:N,0:N]
def tidy(a,n=3,wrap=True,skip=None):
    """이웃 넷에 같은 값이 없는 점을 가장 흔한 이웃으로 바꾼다."""
    for _ in range(n):
        q=[np.roll(a,s,x) for s,x in((1,0),(-1,0),(1,1),(-1,1))]
        if not wrap: q[0][0]=q[1][-1]=-1; q[2][:,0]=q[3][:,-1]=-1
        lone=~np.any([k==a for k in q],0)
        if skip is not None: lone&=~skip
        if not lone.any(): break
        for y,x in zip(*np.nonzero(lone)): v=[int(k[y,x]) for k in q if k[y,x]>=0]; a[y,x]=max(sorted(set(v)),key=v.count) if v else -1
    return a
def put(name,a,P,van=False,keep=False):
    """번호 그림을 팔레트로 칠해 저장한다. -1은 빈 곳."""
    h,w=a.shape; L=np.array([hx(c) for c in P]+[(0,0,0,0)],'uint8'); im=Image.fromarray(L[np.where(a<0,len(P),a)]); 
    if not keep: d=VAN if van else OWN; os.makedirs(d,exist_ok=True); im.save(os.path.join(d,name+'.png'))
    return im
# ── 덩어리
def points(nx,ny,seed,var=0,jit=.34,brick=False):
    """고르게 흩은 점. 가장자리 것은 벌마다 같아서 어느 벌끼리 맞대도 이어진다."""
    a,b=random.Random(seed),random.Random(seed*97+var); P=[]
    for j in range(ny):
        for i in range(nx):
            u,v=a.uniform(-jit,jit),a.uniform(-jit,jit); p,q=b.uniform(-jit,jit),b.uniform(-jit,jit)
            if var and 0<i<nx-1 and 0<j<ny-1: u,v=p,q
            P.append(((i+.5+(j%2*.5 if brick else 0)+u)*N/nx%N,(j+.5+v)*N/ny))
    return P
def voro(P,ax=1.,ay=1.):
    """(덩이 번호, 테두리까지 거리, 가운데에서 본 방향 x y)"""
    D=[]
    for x,y in P: dx=(XX+.5-x+N/2)%N-N/2; dy=(YY+.5-y+N/2)%N-N/2; D.append((dx*ax,dy*ay))
    d=np.array([np.hypot(*q) for q in D]); o=np.argsort(d,0); n=o[0]; d1=np.take_along_axis(d,o[:1],0)[0]; d2=np.take_along_axis(d,o[1:2],0)[0]
    dx=np.take_along_axis(np.array([q[0] for q in D]),o[:1],0)[0]; dy=np.take_along_axis(np.array([q[1] for q in D]),o[:1],0)[0]; r=np.hypot(dx,dy)+1e-6
    return n,(d2-d1)/2,dx/r,dy/r
def stones(P,ax=1.,ay=1.,gap=.9,bevel=1.7,deep=LINE,seed=0,dull=3,lx=-.55,ly=-.84):
    """맞물린 돌: 틈은 어둡고, 볕 쪽 모서리는 밝고 반대쪽은 그늘진다. dull번째마다 한 단계 어두운 돌."""
    n,e,dx,dy=voro(P,ax,ay); a=grid(); t=(n*7+seed)%max(1,dull)==0; lit=dx*lx+dy*ly
    a[t]=DIM; b=e<gap+bevel; up=b&(lit>.25); dn=b&(lit<-.25); a[up]=np.where(t,BASE,LIGHT)[up]; a[dn]=np.where(t,SHADE,DIM)[dn]; a[b&(lit<-.8)]=SHADE; a[e<gap]=deep
    return a,n,e
def dab(a,x,y,pts,v):
    for i,j in pts: a[int(y+j)%a.shape[0],int(x+i)%a.shape[1]]=v
def blob(a,x,y,rx,ry,lo=SHADE,mid=DIM,hi=LIGHT,body=None):
    """바닥에 박힌 덩이 하나."""
    h,w=a.shape
    for j in range(-int(ry)-2,int(ry)+3):
        for i in range(-int(rx)-2,int(rx)+3):
            d=math.hypot(i/rx,j/ry); s=math.hypot((i-1)/rx,(j-1)/ry); Y,X=int(y+j)%h,int(x+i)%w
            if d<=1: a[Y,X]=hi if (i/rx)+(j/ry)*1.3<-.55 else mid if (i/rx)+(j/ry)*1.2>.75 else (a[Y,X] if body is None else body)
            elif s<=1: a[Y,X]=lo
def streak(a,x,y,l,v,slope=0.,w=1,vert=False,wob=0.):
    h,W=a.shape
    for i in range(l):
        k=round(slope*i+wob*math.sin(i*.55+x))
        for b in range(w):
            if vert: a[(y+i)%h,(x+k+b)%W]=v
            else: a[(y+k+b)%h,(x+i)%W]=v
def scatter(n,seed,sep,w=N,h=N):
    """서로 sep 이상 떨어진 자리 n곳."""
    r=random.Random(seed); P=[]
    for _ in range(4000):
        if len(P)>=n: break
        x,y=r.random()*w,r.random()*h
        if all(math.hypot((x-a+w/2)%w-w/2,(y-b+h/2)%h-h/2)>=sep for a,b in P): P.append((x,y))
    return P
MOSS=pal('#6b7c40',.8); MO=5
def mossy(a,n,seed,at=None):
    """이끼. 틈을 따라 번지고 위쪽 가장자리만 밝다. 팔레트 뒤에 이끼 다섯 색을 덧댄다."""
    f=np.zeros(a.shape); r=random.Random(seed)
    for x,y in scatter(n,seed,9): k=r.uniform(3.2,5.6); f=np.maximum(f,1-np.hypot(((XX-x+N/2)%N-N/2)/k,((YY-y+N/2)%N-N/2)/(k*.72)))
    if at is None:       # 줄눈까지 몇 칸인가
        line=a==LINE; at=np.full(a.shape,9.); near=line
        for k in range(1,6): at[near&(at>8)]=k-1; near=near|np.roll(near,1,0)|np.roll(near,-1,0)|np.roll(near,1,1)|np.roll(near,-1,1)
    f=f+np.where((at<1.2)&(f>.02),.3,0)-np.clip(at-2,0,4)*.22
    m=f>.12; up=m&~np.roll(m,1,0); dn=m&~np.roll(m,-1,0); b=a.copy(); b[m]=MO+BASE; b[m&(f>.55)]=MO+DIM; b[dn]=MO+SHADE; b[up]=MO+LIGHT; return b
# ── 땅
def dirt(name,c,seed,clods=9,var=0,peb=None,van=True,soft=.6,keep=False,big=3.4):
    a=grid(); r=random.Random(seed+var*31); B=pal(peb,.8) if peb else []
    for k,(x,y) in enumerate(scatter(clods,seed+var*13,7.2)):
        q=r.uniform(1.5,big); b0=a.copy(); blob(a,x,y,q*1.25,q*.85,lo=SHADE,mid=DIM,hi=LIGHT,body=BASE)
        if peb and k%2==0: m=(a!=b0)&(a!=SHADE)|((np.hypot((((XX-int(x))+N/2)%N-N/2)/(q*1.25),(((YY-int(y))+N/2)%N-N/2)/(q*.85))<=1)); a[m]+=5
    for x,y in scatter(6,seed+5+var,9): streak(a,int(x),int(y),r.randrange(4,8),DIM,slope=r.choice((-.25,0,.25)))
    a=tidy(a); return (a,pal(c,soft)+B) if keep else put(name,a,pal(c,soft)+B,van)
def edge(top,c,name,body='#85603f',over=None,long=False,seed=1):
    """흙 위로 윗겹이 늘어진 옆면."""
    a,P=dirt('',body,4,9,keep=True); r=random.Random(seed); d=[6+2.4*math.sin(x/N*2*math.pi*2+.6)+1.6*math.sin(x/N*2*math.pi*5) for x in range(N)]; o=grid(-1); base=len(P)
    for x in range(N):
        k=int(d[x]+(2 if x%4 in(1,2) else -1)); 
        for y in range(k): o[y,x]=LIGHT if y<2 else BASE if y<k*.55 else DIM if y<k-1 else SHADE
        a[k:k+2,x]=np.minimum(a[k:k+2,x],SHADE) if k<N-2 else a[k:k+2,x]
    o=tidy(o); put(name,np.where(o>=0,o+base,a),P+pal(c,.6),True)
    if over: put(over,o,pal('#b4b4b4',.6),True)
def turf(name,seed,c='#b4b4b4',soft=.26,n=11):
    """위에서 본 풀밭. 고른 바탕에 포기 몇 개만 눕혀 그린다. 포기마다 볕 받는 잎과 그늘진 밑동이 한 덩어리다."""
    a=grid(); r=random.Random(seed)
    for k,(x,y) in enumerate(scatter(n,seed,8.2)):
        f=r.choice((-1,1)); x,y=int(x),int(y); h=(5,4,6)[k%3]
        for i,(dx,l,t) in enumerate(((0,h,0),(2,h-1,1),(4,h-2,1),(-2,h-2,-1))): 
            for q in range(l): b=x+f*(dx+round(t*q*.45)); v=LIGHT if q>=l*.45 else DIM; a[(y-q)%N,b%N]=v; a[(y-q)%N,(b+1)%N]=BASE if q>=l*.45 else DIM
        for dx in range(-3,6): a[(y+1)%N,(x+f*dx)%N]=DIM
    put(name,tidy(a),pal(c,soft),True)
def cushion(name,c,seed,van=True):
    a=grid(DIM)
    for x,y in sorted(scatter(20,seed,5.4),key=lambda p:p[1]): q=3+(int(x*7)%3)*.6; blob(a,x,y,q*1.2,q,lo=SHADE,mid=DIM,hi=LIGHT,body=BASE)
    put(name,tidy(a),pal(c,.75),van)
def ripple(name,c,soft=.4,seed=2,rows=5,van=True):
    """바람이 쓸고 간 모래와 눈."""
    f=np.sin((YY+2.2*np.sin(XX/N*2*math.pi+seed)+1.1*np.sin(XX/N*4*math.pi))/N*2*math.pi*rows); a=grid(); a[f>.82]=LIGHT; a[f<-.9]=DIM; cut=np.sin(XX/N*2*math.pi*2+YY/N*2*math.pi+seed)>.45; a[cut&(a!=BASE)]=BASE; put(name,tidy(a),pal(c,soft),van)
# ── 바위
def rock(name,c,seed=0,soft=.7,var=0,van=True,nx=3,ny=5,keep=False):
    """켜켜이 갈라진 바위 면."""
    a,n,e=stones(points(nx,ny,seed+11,var,.36,True),.62,1.25,gap=.42,bevel=1.25,deep=SHADE,seed=seed,dull=3); r=random.Random(seed+var*7+3)
    for x,y in scatter(5,seed+var*5,9): streak(a,int(x),int(y),r.randrange(3,7),DIM,slope=r.choice((-.5,.5,-.3))); 
    for x,y in scatter(3,seed+50+var*5,12): dab(a,x,y,((0,0),(1,0),(1,1),(2,1),(2,2),(3,2)),SHADE)
    a=tidy(a); return a if keep else put(name,a,pal(c,soft),van)
def cobble(name,c,nx,ny,seed,var=0,moss=0,van=True,gap=.62,soft=.8):
    a,n,e=stones(points(nx,ny,seed,var,.3,True),gap=gap,bevel=1.5,deep=LINE if nx<5 else SHADE,seed=seed,dull=3); a=tidy(a); P=pal(c,soft)
    if moss: a=mossy(a,moss,seed+var,e); P=P+MOSS
    put(name,tidy(a),P,van)
def column(name,c,seed,nx=4,gap=.6):
    a,_,_=stones(points(nx,2,seed,0,.3,True),1.,.30,gap=gap,bevel=1.3,seed=seed); put(name,tidy(a),pal(c,.62),True)
# ── 나무
def bark(name,c,seed,ring,birch=False):
    if birch:
        a=grid(); r=random.Random(seed)
        for x in (0,1,2): a[:,x]=DIM
        a[:,9:13]=LIGHT; a[:,28:]=DIM; a[:,31]=SHADE
        for x,y in scatter(8,seed,7.5): l=r.randrange(4,10); streak(a,int(x),int(y),l,LINE); streak(a,int(x)+1,int(y)+1,max(2,l-3),SHADE)
    else:
        a,n,e=stones(points(5,3,seed,0,.32,True),1.25,.34,gap=.45,bevel=1.2,seed=seed,lx=-.9,ly=-.35)
        r=random.Random(seed)
        for x,y in scatter(9,seed+2,6): streak(a,int(x),int(y),r.randrange(4,8),DIM,vert=True,wob=.5)
    put(name+'_log',tidy(a),pal(c,.78),True)
    P=pal(ring,.75)+pal(c,.95); x,y=XX-15.5,YY-15.5; th=np.arctan2(y,x); d=(np.abs(x)**3.2+np.abs(y)**3.2)**(1/3.2)+.55*np.sin(th*3+1)+.35*np.sin(th*7); a=grid()
    k=d%3.1; a[k<.9]=DIM; a[(d%6.2)<.9]=SHADE; a[d<1.7]=SHADE; a[(np.abs(th-.75)<.07)&(d>3)]=LINE; a[(d>12.4)&(d<13.6)]=LIGHT; m=d>13.5; a[m]=5+DIM; a[d>15.2]=5+SHADE; a[(d>13.5)&(d<14.2)]=5+LINE
    put(name+'_log_top',tidy(a),P,True)
def planks(name,c,n=4,seed=1,vert=False,nail=True):
    """널. 널마다 제 결이 흐르고 옹이 둘레로 결이 휜다."""
    a=grid(); s=N//n; r=random.Random(seed*13)
    for i in range(n):
        y0=i*s; off=5 if (i+seed)%3==0 else 0; kx=r.randrange(N); ky=s*.5+r.uniform(-1,1); knot=s>=8 and i%2==seed%2; j=(seed*7+i*13)%N
        for y in range(s):
            for x in range(N):
                dx=(x-kx+N/2)%N-N/2; bend=3.2*math.exp(-(dx/5)**2)*(1 if y>ky else -1) if knot else 0; q=(y-bend*max(0,1-abs(y-ky)/5))+.7*math.sin(x/N*2*math.pi+i*2); g=q%3.1; run=math.sin(x/N*2*math.pi*2+i*1.9+math.floor(q/3.1)*2.3)
                v=DIM if g<1 and run>-.15 else BASE
                if knot and math.hypot(dx/1.7,y-ky)<1.5: v=SHADE if math.hypot(dx/1.7,y-ky)>.7 else LINE
                a[y0+y,x]=LIGHT if y==0 else LINE if y==s-1 else SHADE if y==s-2 and s>4 else v
        if n>1:
            for y in range(s-1): a[y0+y,j]=LINE; a[y0+y,(j+1)%N]=LIGHT if y<s-2 else BASE
            if nail and s>=8:
                for y in (2,s-4): dab(a,(j+3),y0+y,((0,0),(1,0)),LINE); dab(a,(j+3),y0+y+1,((0,0),(1,0)),LIGHT)
    a=tidy(a); put(name,a.T if vert else a,pal(c,.85))
def post(name,c,old=False,shine=False):
    """둥근 기둥. 옻칠한 것은 밝은 줄이 또렷하고 삭은 것은 세로로 튼다."""
    col=[LINE,SHADE,SHADE,SHADE,DIM,DIM,DIM,DIM,BASE,BASE,BASE,LIGHT,LIGHT,LIGHT,BASE,BASE,BASE,BASE,BASE,BASE,BASE,DIM,DIM,DIM,DIM,DIM,SHADE,SHADE,SHADE,SHADE,SHADE,LINE]; a=np.tile(col,(N,1)); r=random.Random(len(name))
    for k,x in enumerate((6,9,17,20,24)): y=r.randrange(N); streak(a,x,y,r.randrange(9,16),max(SHADE,col[x]-1),vert=True)
    if old:
        for x,y,l in ((8,2,15),(15,14,13),(21,4,10),(12,24,7)): streak(a,x,y,l,LINE,vert=True,wob=.6); streak(a,x+1,y+1,l-2,LIGHT,vert=True,wob=.6)
    put(name,tidy(a),pal(c))
# ── 지붕
def tiles(name,c,moss=0,seed=0):
    """암키와 골 위에 둥근 수키와. 아래 켜가 위 켜 밑으로 둥글게 물린다."""
    up=[SHADE,DIM,BASE,BASE,LIGHT,LIGHT,BASE,BASE,DIM,SHADE]; val=[LINE,LINE,SHADE,SHADE,LINE,LINE]; col=val[3:]+up+val[:3]; a=grid()
    for x in range(N):
        q=x%16; bow=round(2.2*(1-((q-7.5)/5)**2)) if 3<=q<13 else -1
        for y in range(N):
            k=(y-bow+(8 if 0 else 0))%16; v=col[q]
            if k==15: v=LINE
            elif k==14: v=max(LINE,v-2)
            elif k==13: v=max(LINE,v-1)
            elif k in(0,1) and 3<=q<13: v=min(LIGHT,v+1)
            a[y,x]=v
    P=pal(c); a=tidy(a)
    if moss: a=mossy(a,moss,seed); P=P+pal("#4f5d3a",.6)
    put(name,a,P)
    x,y=XX-15.5,YY-15.5; d=np.hypot(x,y); th=np.arctan2(y,x); a=grid(SHADE); a[d<15.8]=BASE; a[(d<15.8)&(x+y*1.2<-12)]=LIGHT; a[(d>12)&(d<13.2)]=LINE; f=d<12; a[f]=SHADE     # 수막새: 연꽃 여덟 잎
    p=(th*8/(2*math.pi))%1; pe=np.abs(p-.5); a[f&(d>4.6)&(d<10.8)&(pe<.40-.16*np.abs(d-7.6)/3.2)]=BASE; a[f&(d>7.4)&(d<10)&(pe<.16)]=LIGHT; a[f&(d>4.6)&(d<10.8)&(pe>.44)]=LINE; a[d<4.2]=DIM; a[d<3.2]=LIGHT; a[d<1.3]=SHADE
    put(name+'_mak',tidy(a),pal(c))
def thatch(name,c,end=False):
    a=grid(); r=random.Random(5); st=[]
    while len(st)<N: st+=[r.choice((DIM,BASE,BASE,LIGHT,BASE,SHADE))]*r.choice((1,2,2))
    st=st[:N]; cut=[r.randrange(4) for _ in range(N//2+1)]
    for x in range(N):
        for y in range(N):
            L,q=divmod(y,16); k=st[(x+L*11)%N]; c0=15-cut[(x+L*5)%N//2]; a[y,x]=LINE if q>=c0 else max(SHADE,k-1) if q>=c0-3 else min(LIGHT,k+1) if q<2 else k
    if end:
        for y,v in((6,LIGHT),(7,BASE),(8,SHADE),(9,LINE)): a[y]=v
        for x in range(0,N,4): a[6:9,x]=SHADE
    put(name,tidy(a),pal(c,.9))
def dancheong(name,base,g,r,y):
    """부재 끝을 두르는 단청: 위아래 초록 띠, 가운데는 둥근 연꽃과 그 사이 마름모."""
    B,G,R,Y=pal(base),pal(g),pal(r),pal(y); P=B+G+R+Y; b,gg,rr,yy=0,5,10,15; a=grid(b+DIM)
    for k,v in((0,gg+LIGHT),(1,gg+BASE),(2,gg+BASE),(3,gg+SHADE),(4,yy+BASE),(5,b+LINE),(26,b+LINE),(27,yy+BASE),(28,gg+LIGHT),(29,gg+BASE),(30,gg+DIM),(31,gg+LINE)): a[k]=v
    for cx in (8,24):
        x,yv=(XX-cx+.5+N/2)%N-N/2,YY-15.5; d=np.hypot(x,yv); th=np.arctan2(yv,x); pe=np.abs((th*8/(2*math.pi))%1-.5); rim=8.3+.9*np.cos(th*8+math.pi)
        a[d<rim+.6]=yy+BASE; a[d<rim-.7]=gg+DIM; a[d<rim-1.7]=rr+BASE; a[(d<rim-1.7)&(pe>.38)]=rr+SHADE; a[(d<6)&(d>3.4)&(pe<.2)]=rr+LIGHT; a[d<3.2]=yy+BASE; a[d<2]=gg+DIM
    for cx in (0,16):
        d=np.abs((XX-cx+.5+N/2)%N-N/2)+np.abs(np.abs(YY-15.5)-8)*.8; m=(d<2.6)&(YY>5)&(YY<26)&(a==b+DIM); a[m]=gg+BASE; a[m&(d<1.3)]=yy+BASE
    put(name,tidy(a),P)
# ── 다듬은 돌
ASH=(((0,0,20,16),(20,0,12,16),(0,16,10,16),(10,16,22,16)),((0,0,12,16),(12,0,20,16),(0,16,18,16),(18,16,14,16)),((0,0,16,16),(16,0,16,16),(0,16,24,16),(24,16,8,16)))
PAV=(((0,0,14,10),(14,0,18,14),(0,10,14,12),(14,14,10,18),(24,14,8,18),(0,22,14,10)),((0,0,10,16),(10,0,12,9),(22,0,10,20),(10,9,12,11),(0,16,10,16),(10,20,22,12)),((0,0,18,12),(18,0,14,8),(18,8,14,13),(0,12,8,20),(8,12,10,10),(8,22,24,10),(18,21,14,1)))
def dressed(name,c,lay,seed=1,moss=0,van=False,tool=True,soft=.8):
    """네모로 다듬은 돌. 모를 죽이고, 정 자국은 한쪽 구석에만 모아 낸다."""
    a=grid(); r=random.Random(seed)
    for k,(x,y,w,h) in enumerate(lay):
        if h<2: continue
        b=DIM if (k*5+seed)%4==0 else BASE; a[y:y+h,x:x+w]=b; a[y:y+2,x:x+w-1]=min(LIGHT,b+1); a[y:y+h-1,x:x+1]=min(LIGHT,b+1); a[y+h-2,x+1:x+w]=b-1; a[y:y+h-1,x+w-2]=b-1; a[y+h-1,x:x+w]=LINE; a[y:y+h,x+w-1]=LINE
        q=r.randrange(4); cx,cy=(x+w-4,y+h-4) if q==0 else (x+1,y+1) if q==1 else (x+w-4,y+1) if q==2 else (x+1,y+h-4)     # 이 빠진 모서리
        if w>9 and h>9: dab(a,cx,cy,((0,1),(1,1),(1,0),(2,0)) if q in(1,) else ((1,2),(2,2),(2,1)),b-1)
        if tool and w>8 and h>8 and k==seed%len(lay):
            sx,sy=x+4+r.randrange(max(1,w-11)),y+4+r.randrange(max(1,h-10))
            for i in range(3): streak(a,sx+i*2,sy+i%2,3,b-1,vert=True)
    a=tidy(a); P=pal(c,soft)
    if moss: a=mossy(a,moss,seed); P=P+MOSS
    put(name,tidy(a),P,van)
def slab(name,c,seed,moss=0):
    """한 장짜리 너른 판석: 테를 두르고 결이 한 번 지나간다."""
    a=grid(); a[:2]=LIGHT; a[:,0]=LIGHT; a[-2]=DIM; a[:,-2]=DIM; a[-1]=LINE; a[:,-1]=LINE; r=random.Random(seed)
    for x0,y0,l,s in ((4+seed%5,5,13,.55),(14+seed%4,14,12,.8)): streak(a,x0,y0,l,DIM,vert=True,slope=s); streak(a,x0+1,y0,l-3,LIGHT,vert=True,slope=s)     # 돌결 두 줄
    for x,y in scatter(3,seed,10): dab(a,3+x*.75,4+y*.7,((0,0),(1,0),(2,0),(1,1),(2,1)),DIM); dab(a,3+x*.75,3+y*.7,((0,0),(1,0),(2,0)),LIGHT)
    a=tidy(a); P=pal(c,.7)
    if moss: a=mossy(a,moss,seed); P=P+MOSS
    put(name,a,P)
def plaster(name,c,old=(),straw=False,seed=1):
    """회벽: 흙손이 지나간 넓은 호. 낡은 것은 금이 가고 떨어진 데로 흙벽이 보인다."""
    a=grid(); P=pal(c,.34)+pal('#a98a60',.7)
    for k,(x,y,l) in enumerate(((2,4,13),(18,9,11),(6,15,10),(21,21,9),(9,26,12))):
        for i in range(l): a[int(y+1.6*math.sin(i/l*math.pi)),(x+i)%N]=LIGHT if k%2 else DIM
    if straw:
        for x,y in scatter(9,seed,8): s=random.Random(int(x*99)).choice((-.5,.5,0)); streak(a,int(x),int(y),6,LIGHT,slope=s); streak(a,int(x),int(y)+1,6,SHADE,slope=s)
    if 'crack' in old:
        x=22
        for y in range(0,19): x+=(0,-1,0,0,1,-1,0,-1)[y%8]; a[y,x]=5+LINE; a[y,x+1]=LIGHT
        for k,x in enumerate(range(17,27)): a[10+k//2,x]=5+SHADE
    if 'hole' in old:
        f=np.hypot((XX-3)/12,(YY-33)/11)+.09*np.sin(XX*1.1)+.07*np.sin(YY*1.4); m=f<1; a[m]=5+BASE; a[m&(f>.86)]=5+SHADE; a[(f>=1)&(f<1.1)]=LIGHT
        for x,y in((2,26),(6,29),(1,30)): streak(a,x,y,4,5+DIM,slope=.3)
    put(name,tidy(a),P)
def paper(name,c,seed=3):
    a=grid(); r=random.Random(seed)
    for x,y in scatter(7,seed,8): streak(a,int(x),int(y),r.randrange(6,11),r.choice((DIM,LIGHT)),slope=r.choice((-.35,.2,.4)))
    put(name,tidy(a),pal(c,.24))
def glowpaper(name):
    d=np.hypot(XX-15.5,YY-15.5); a=grid(0)
    for k,q in enumerate((17,13,9,5)): a[d<q]=k+1
    put(name,a,['#dfa94f','#e8b965','#efc674','#f5d68e','#fbe7b4'])
# ── 천·쇠·그릇
def silk(name,c,trim):
    """등롱 비단: 대오리 사이마다 부푼다. 위아래로 금빛 번개무늬 띠."""
    P=pal(c)+pal(trim); col=[SHADE,DIM,BASE,LIGHT,LIGHT,BASE,DIM,LINE]; a=np.tile([col[x%8] for x in range(N)],(N,1))
    for y0 in (0,N-6):
        a[y0:y0+6]=5+BASE; a[y0]=5+LIGHT; a[y0+5]=5+SHADE
        for x in range(0,N,8): a[y0+1,x:x+5]=5+SHADE; a[y0+1:y0+5,x]=5+SHADE; a[y0+4,x:x+7]=5+SHADE; a[y0+2:y0+4,x+6]=5+SHADE
    a[6]=LINE; a[N-7]=SHADE; put(name,tidy(a),P)
def metal(name,c,seed=1):
    """두드려 편 쇠: 비스듬한 윤기 한 줄과 못대가리."""
    a=grid(); k=(XX+YY*.6+seed*7)%N; a[(k>6)&(k<11)]=LIGHT; a[(k>20)&(k<26)]=DIM; a[:1]=LIGHT; a[-2]=SHADE; a[-1]=LINE
    for x in(4,26): blob(a,x,5,1.6,1.6,lo=SHADE,mid=DIM,hi=LIGHT,body=BASE)
    put(name,tidy(a),pal(c))
def onggi(name,c):
    col=[LINE,SHADE,SHADE,DIM,DIM,DIM,BASE,BASE,BASE,LIGHT,LIGHT,BASE,BASE,BASE,BASE,BASE,BASE,BASE,BASE,DIM,DIM,DIM,DIM,DIM,DIM,SHADE,SHADE,SHADE,SHADE,SHADE,SHADE,LINE]; a=np.tile(col,(N,1))
    for x in range(N):       # 잿물 위에 손가락으로 그은 물결
        for y0 in (11,14): a[int(y0+1.6*math.sin(x/N*4*math.pi)),x]=max(LINE,col[x]-1)
        for y0 in (4,26): a[y0,x]=max(LINE,col[x]-1); a[y0+1,x]=min(LIGHT,col[x]+1)
    put(name,tidy(a),pal(c))
def cords(name,c): put(name,np.tile([[SHADE,BASE,LIGHT,DIM,LINE,DIM,LIGHT,BASE][x%8] for x in range(N)],(N,1)),pal(c))
def cloth(name,c,soft=.6):
    f=np.sin(XX/N*4*math.pi+.35*np.sin(YY/N*2*math.pi)); a=grid(); a[f>.72]=LIGHT; a[f<-.35]=DIM; a[f<-.86]=SHADE; a[-4]=SHADE; a[-3]=LIGHT; a[-1]=LINE; put(name,tidy(a),pal(c,soft))
def ember(name,c,seed,n,hot):
    """불씨가 비치는 덩어리. 틈은 가운데가 가장 뜨겁다."""
    P=points(n,n,seed,0,.34); k,e,dx,dy=voro(P); a=grid(DIM); a[(k*7)%3==0]=SHADE; lit=(e<3)&(dx+dy<-.4); a[lit]=BASE; a[e<1.6]=5; a[e<1.05]=6; cool=(k*5+seed)%4==0; a[(e<.5)&~cool]=7; put(name,tidy(a),pal(c)+[hot[2],hot[1],hot[0]])
def bamboo(name,c):
    col=[LINE,SHADE,SHADE,DIM,DIM,DIM,BASE,BASE,BASE,LIGHT,LIGHT,LIGHT]+[BASE]*9+[DIM]*6+[SHADE]*4+[LINE]; a=np.tile(col,(N,1)); P=pal(c)+['#c3d296','#a9bd7c']
    a[5]=5; a[6]=6; a[7]=LINE; a[8]=np.maximum(0,np.array(col)-1); a[4]=np.maximum(0,np.array(col)-1)
    for x,y,l in((14,11,12),(18,15,13),(22,10,9)): streak(a,x,y,l,DIM if x<20 else SHADE,vert=True)
    put(name,tidy(a),P)
# ── 잎
def canvas(n): return np.full((n,n),-1,int)
def plot(a,f,cx,cy,ang,r,wrap):
    """모양 함수 f(u,v)->값 또는 -1. u는 끝 쪽, v는 옆."""
    h=a.shape[0]; c,s=math.cos(ang),math.sin(ang); k=int(r)+2
    for j in range(-k,k+1):
        for i in range(-k,k+1):
            v=f((i*c+j*s)/r,(-i*s+j*c)/r)
            if v>=0:
                X,Y=int(cx)+i,int(cy)+j
                if wrap: a[Y%h,X%h]=v
                elif 0<=X<h and 0<=Y<h: a[Y,X]=v
def leafshape(kind,lv):
    hi,md,lo=min(5,lv+1),lv,max(0,lv-1)
    if kind=='zelk': return lambda u,v: -1 if abs(u)>1 or abs(v)>.56*(1-u*u)**.8 else lo if abs(v)<.09 and u<.7 else hi if v<0 else md
    if kind=='maple':
        def f(u,v):
            d=math.hypot(u,v); t=math.atan2(v,u); lim=.48+.52*abs(math.cos(t*2.5))**2.2
            return -1 if d>lim or abs(t)>2.75 and d>.35 else hi if v<-.02 and d>.2 else lo if abs(v)<.08 else md
        return f
    if kind=='needle': return lambda u,v: -1 if u<-.35 or u>1 or abs(v)>.75*max(u+.35,0) else hi if abs((math.atan2(v,u+.35)*5)%1-.5)<.20 and u>.15 else md if abs((math.atan2(v,u+.35)*5)%1-.5)<.36 else -1
    if kind=='bamboo': return lambda u,v: -1 if abs(u)>1 or abs(v)>.21*(1-abs(u)**2.2) else hi if v<0 else md
    if kind=='willow': return lambda u,v: -1 if abs(u)>1 or abs(v)>.24*(1-u*u)**.6 else hi if v<0 else md
    def plum(u,v):
        d=math.hypot(u,v); t=math.atan2(v,u); return -1 if d>.72+.26*math.cos(t*5) else 6 if d<.24 else lo if abs((t*5/(2*math.pi))%1-.5)>.43 and d<.7 else hi if v<.15 else md
    return plum
SIZE={'zelk':3.7,'maple':4.3,'needle':5.0,'bamboo':6.0,'willow':5.0,'plum':3.7}
def leafpal(cols):
    c0,c1,c2=map(hx,cols); return [mix(mul(c0,.84),(30,36,60),.12),c0,mix(c0,c1,.55),c1,mix(c1,c2,.55),c2,hx('#d8a83e')]
def foliage(name,cols,seed,kind):
    """덩어리 면(32칸)과 겉에 돋는 다발(48칸). 뒤는 어둡고 앞은 밝게 한 장씩 겹친다."""
    P=leafpal(cols); r=random.Random(seed*31+5); z=SIZE[kind]
    def ang(x,y): return {'willow':math.pi/2+r.uniform(-.3,.3),'bamboo':math.pi/2*r.choice((.45,1.55))+r.uniform(-.3,.3),'needle':-math.pi/2+r.uniform(-1.1,1.1)}.get(kind,r.uniform(0,6.28))
    a=np.zeros((N,N),int)
    for lv,n in((1,26),(2,20),(3,11)):
        for x,y in scatter(n,seed*7+lv,z*(.72 if lv<3 else 1.1)): plot(a,leafshape(kind,lv),x,y,ang(x,y),z*r.uniform(.85,1.1),True)
    put(name,tidy(a),P)
    Q=list(P); Q[1]=mix(hx(cols[0]),hx(cols[1]),.30); a=canvas(64); dn=1.22 if kind=='willow' else 1
    for lv,n,rad in((1,46,19.5),(2,40,17),(3,30,13.5),(4,15,10)):
        for q in range(n):
            t=q*2.39996+lv; d=rad*math.sqrt((q+.6)/n); x=23.5+math.cos(t)*d-(lv-2)*1.4; y=23.5+math.sin(t)*d*dn-(lv-2)*2.6; plot(a,leafshape(kind,lv),x,y,ang(x,y) if kind in('willow','bamboo','needle') else t+r.uniform(-.8,.8),z*r.uniform(.9,1.15),False)
    a[48:]=-1; a[:,48:]=-1; put(name+'_tuft',tidy(a,wrap=False),Q)
# ── 풀과 꽃
def stalk(a,x,h,lean,w,v0=0,curl=1.6,top=None):
    """밑동에서 끝으로 휘는 줄기 하나. 끝으로 갈수록 가늘고 밝다."""
    px=x
    for y in range(h):
        q=y/h; px=x+lean*q**curl; ww=w if q<.6 else max(1,w-1); v=SHADE if q<.14 else DIM if q<.4 else BASE if q<.8 else LIGHT
        for b in range(ww):
            X=int(px)+b
            if 0<=X<N: a[N-1-y,X]=v0+(max(SHADE,v-1) if b==ww-1 and ww>1 else v)
    return int(px),N-h
def grass(name,cols,xs,van=False,head=None,hc=None,soft=.9):
    P=[]; [P.extend(pal(c,soft)) for c in cols]; k=len(P); a=canvas(N)
    if hc: P+=pal(hc)
    for i,(x,h,l,w) in enumerate(xs):
        tx,ty=stalk(a,x,h,l,w,5*(i%len(cols)))
        if head and i%2==0: head(a,tx,ty,k,1 if l>=0 else -1)
    put(name,tidy(a,wrap=False),P,van)
def ell(a,cx,cy,rx,ry,k,rot=0.):
    c,s=math.cos(rot),math.sin(rot)
    for y in range(N):
        for x in range(N):
            i,j=x-cx,y-cy; u,v=(i*c+j*s)/rx,(-i*s+j*c)/ry
            if u*u+v*v<=1: a[y,x]=k+(LIGHT if i*.6+j<-.45*ry else SHADE if i*.5+j>.62*ry else BASE)
def plume(a,x,y,k,s):
    for i in range(5): ell(a,x+s*i*1.3,y+1+i*.9,3.1,1.5,k,s*(.5+.16*i))
def cattail(a,x,y,k,s): ell(a,x+.5,y+4,1.7,4.6,k); a[max(0,y-3):y,x]=k+DIM
def rice(a,x,y,k,s):
    for i in range(5): ell(a,x+s*(i*.9),y+i*2,1.3,1.1,k)
def herb(name,c,top,kind):
    """약초: 곧은 줄기에 마주난 잎 세 쌍, 꼭대기에 꽃이나 열매."""
    a=canvas(N); P=pal(c)+pal(top)+['#e6c64c']; stalk(a,15,20,0,2)
    for y,l in((28,8),(23,7),(18,5)):
        for s in(-1,1): ell(a,15.5+s*(l*.62+1),y-1.5,l*.62,1.9,0,-s*.38); streak(a,int(15.5+(1 if s>0 else -l)),y-(1 if 0 else 1),max(2,l-2),DIM,slope=-.18*s if s>0 else .18)
    if kind=='umbel':
        for x,y in((9,9),(13,6),(18,6),(22,9),(15,10)): ell(a,x,y,2.9,2.3,5)
    elif kind=='star':
        for k in range(6): t=k*math.pi/3-math.pi/2; ell(a,15.5+4*math.cos(t),8+4*math.sin(t),3.4,1.5,5,t)
        ell(a,15.5,8,1.4,1.4,5); a[7:9,15:17]=10
    elif kind=='berry':
        for x,y in((12,9),(16,6),(20,9),(16,11),(13,5)): ell(a,x,y,2.5,2.4,5)
    else:
        ell(a,15.5,8,8.5,4.6,5); a[11:13,8:24]=np.where(a[11:13,8:24]>=0,5+SHADE,-1)
    put(name,tidy(a,wrap=False),P)
def fern(name):
    a=canvas(N); stalk(a,15,30,0,2)
    for k,(y,l) in enumerate(((27,8),(23,11),(18,12),(13,10),(9,7),(5,4))):
        for s in(-1,1): ell(a,15.5+s*l*.58,y-l*.22,l*.60,1.7,0,-s*.42)
    put(name,tidy(a,wrap=False),pal('#a0a0a0',.8),True)
def hang(name,c,long,seed):
    a=canvas(N); r=random.Random(seed)
    for x in range(0,N,2):
        l=r.randrange(18,32) if long else r.randrange(7,24)
        for y in range(l): v=LIGHT if y<l*.25 else BASE if y<l*.7 else DIM; a[y,x]=v; a[y,x+1]=max(SHADE,v-1) if y<l-3 else -1
    put(name,tidy(a,wrap=False),pal(c,.7),True)
def pad(name,c):
    x,y=XX-15.5,YY-15.5; d=np.hypot(x,y); t=np.arctan2(y,x); a=canvas(N); rim=15.3+.5*np.sin(t*9); m=(d<rim)&~((np.abs(t)<.2)&(d>1.5)); a[m]=BASE; vein=np.abs(((t*9/(2*math.pi))%1)-.5)*d<.62; a[m&vein&(d<12.5)]=LIGHT; a[m&(d>12)&~vein]=DIM; a[m&(d>rim-1.3)]=SHADE; a[m&(d<2.4)]=LIGHT; put(name,tidy(a,wrap=False),pal(c,.9))
# ── 경계에서 넘어오는 결. 그림 위쪽(y=0)이 이웃 쪽이다
def fringe(name,c,seed,kind,soft=.5):
    """곧은 변 두 벌과 안쪽 모서리 하나. 변의 양 끝 깊이가 같아 서로 이어진다."""
    for v in range(3):
        r=random.Random(seed*10+v); a=canvas(N); prof=[]
        for x in range(N):
            w=math.sin(math.pi*x/(N-1))**.6; prof.append(6.2+w*(2.4*math.sin(x/N*2*math.pi*(1+v)+v*2)+1.5*math.sin(x/N*2*math.pi*(3+v)+1)))
        if v<2:
            for x in range(N):
                k=int(prof[x]+((2.2 if (x//2)%3==0 else -1 if (x//2)%3==1 else .6) if kind=='blade' else 0))
                for y in range(k): a[y,x]=BASE if y<k-3 else DIM if y<k-1 else SHADE
                if kind=='blade' and (x//2)%3==0: a[1:max(2,k-1),x]=LIGHT
        else:
            d=np.hypot(XX,YY)+1.3*np.sin(np.arctan2(YY,XX+.01)*(9 if kind=='blade' else 5)); a[d<7.4]=SHADE; a[d<6]=DIM; a[d<4]=BASE
        if kind=='crumb':       # 부스러져 흩어진 알갱이
            for x,y in scatter(4,seed+v,8):
                y=8+y/N*6
                if v<2 or math.hypot(x,y)<13: ell(a,x if v<2 else x*.3+2,y,1.6,1.2,0)
        put(f'{name}_{v}',tidy(a,wrap=False),pal(c,soft))

def lava(name,w,flow,time):
    """느리게 뒤엉키는 쇳물. 굳어 가는 데는 검붉고 갈라진 데는 노랗다."""
    import json
    y,x=np.mgrid[0:w,0:w]/w*2*math.pi; F=[]; C=np.array([hx(c) for c in('#7e2413','#b83a18','#dd5a20','#f58a34','#ffc864')],'uint8')
    for k in range(16):
        t=k/16*2*math.pi; yy=y-t if flow else y; f=np.sin(x+1.3*np.sin(yy+(0 if flow else t))+.5)+.8*np.sin(2*yy+1.1*np.sin(x*2-(0 if flow else t)))+.55*np.sin(x*3+yy*2+1.4*np.sin(yy*2+(0 if flow else t)))
        g=np.abs(f); F.append(C[tidy(np.where(g<.10,4,np.where(g<.26,3,np.where(f>1.25,0,np.where(f>.35,1,2)))))])
    Image.fromarray(np.concatenate(F)).save(os.path.join(VAN,name+'.png')); json.dump({'animation':{'frametime':time}},open(os.path.join(VAN,name+'.png.mcmeta'),'w'))
def own():
    """우리 블록."""
    planks('maru','#8a5f3c',4,1); planks('maru_old','#6d5a47',4,2); planks('panja','#5d3b26',4,3,True); planks('panja_red','#7a3326',4,4,True); planks('seokkarae','#6b4429',2,5); planks('bo','#4e3221',1,8); planks('sal','#5a3a26',1,11)
    tiles('giwa','#4b5058'); tiles('giwa_moss','#4a4e4c',4,5); tiles('cheonggiwa','#2f6d68',0,9); thatch('choga','#b2935a'); thatch('choga_mak','#a5874f',True)
    post('gidung_red','#8e2f23'); post('gidung_brown','#5b3a26'); post('gidung_old','#6e6052',True)
    dancheong('dancheong','#7d2c22','#2f7a66','#c4553a','#d9c48a'); dancheong('dancheong_old','#5d4038','#50685c','#7c5444','#948868')
    for v in range(3):
        s='' if v==0 else f'_{v}'
        dressed('gidan'+s,'#a9a49a',ASH[v],1+v); dressed('gidan_moss'+s,'#918f84',ASH[v],4+v,4); dressed('bakseok'+s,'#9b958b',PAV[v],7+v); dressed('bakseok_moss'+s,'#86857b',PAV[v],10+v,4); slab('panseok'+s,'#b1aca1',3+v); slab('panseok_moss'+s,'#97958a',6+v,3)
    plaster('hoe','#e6ddc9'); plaster('hoe_old','#c4b9a2',('crack','hole')); plaster('hoe_old_1','#c4b9a2'); plaster('hoe_old_2','#c4b9a2',('crack',)); plaster('hwangto','#b98d5c',straw=True); paper('hanji','#e9dfc6'); glowpaper('hanji_lit')
    silk('deung_red','#c8372a','#c79a45'); silk('deung_blue','#33607a','#c79a45'); silk('deung_old','#8b6a52','#6b5a44'); metal('hwangdong','#c79a45'); metal('mussoe','#4a4843',3); onggi('onggi','#6e4026'); cords('susil','#b8322a')
    cloth('cheon_indigo','#33475f'); cloth('cheon_red','#9c3328'); cloth('cheon_hemp','#c9b48a'); cloth('cheon_jade','#4d8a78')
    ember('sutbul','#3a2418',2,4,('#ffc862','#f0803a','#c8481f')); ember('yongam','#2a2426',5,4,('#ffb04a','#f0702e','#c8411c')); bamboo('wangdae','#6c9a48')
    grass('eoksae',('#b9a26a','#a18a52'),((6,17,-3,2),(9,10,2,2),(14,21,1,2),(17,11,-3,2),(21,17,3,2),(24,9,2,2),(3,8,-2,2)),head=plume,hc='#c2a98a'); grass('galdae',('#7d8a4a','#94934f'),((4,22,-2,2),(9,17,-1,2),(14,25,0,2),(19,20,2,2),(25,26,1,2),(28,15,2,2)),head=cattail,hc='#8b5e3a'); grass('byeo',('#7f9a3f','#93a94a'),((2,18,-1,2),(6,23,2,2),(10,19,-3,2),(14,24,2,2),(18,19,-2,2),(22,23,3,2),(26,20,2,2),(29,17,-1,2)),head=rice,hc='#c9b04e')
    a=canvas(N); P=pal('#b53d22')+pal('#d08328')+pal('#d6b23c')
    for k,(x,y,t) in enumerate(((4,28,.4),(11,29,2.4),(18,28,1.2),(25,29,.1),(29,27,2.9),(8,26,4.1),(22,26,3.5))):
        f=leafshape('maple',3); plot(a,lambda u,v,k=k:(lambda q:-1 if q<0 else 5*(k%3)+(LIGHT if q==4 else BASE if q==3 else SHADE))(f(u,v)),x,y,t,3.6,False)
    put('nakyeop',tidy(a,wrap=False),P)
    for n,c,t,k in(('dangui','#60853f','#efe9d4','umbel'),('seolcho','#7a9d92','#d8eef0','star'),('hongsam','#567f3a','#c8372a','berry'),('yeongji','#6b7a3e','#a5482e','cap'),('gwihwa','#46555f','#7fd6c2','star')): herb('yakcho_'+n,c,t,k)
    put('ore_rock',rock('','#77746e',4,keep=True),pal('#77746e',.85))
    for n,c in(('cheol','#a8785a'),('cheongdong','#4f8f7a'),('hanok','#a9d6cf'),('heuk','#3a3548')):       # 결정: 비스듬히 깎인 면과 날 선 모서리
        k=(XX*2+YY)%48; a=grid(); a[k<7]=LIGHT; a[(k>=7)&(k<9)]=LINE; a[(k>=9)&(k<20)]=BASE; a[(k>=20)&(k<33)]=DIM; a[(k>=33)&(k<42)]=SHADE; a[(k>=42)&(k<44)]=LIGHT; put('gwang_'+n,a,pal(c))
    pad('yeonip','#4f7d4a'); a=grid(); a[:7]=SHADE; a[7:14]=DIM; a[14:23]=BASE; a[23:]=LIGHT
    for x in range(3,N,5): a[4:27,x]=np.maximum(a[4:27,x]-1,SHADE)
    put('yeonkkot',a,['#b85a70','#d9788c','#e79dab','#f0c4c8','#f8e8e4'])
    for n,c,k,b in(('pul','#b4b4b4','blade',.55),('ikki','#64783a','lump',.7),('huin','#8e958a','lump',.6),('sol','#6b4c2e','crumb',.7),('heuk','#85603f','crumb',.6),('jagal','#7b5a3e','crumb',.7),('morae','#dcc99a','lump',.35),('nun','#eef2f5','lump',.3),('gil','#a88a5c','crumb',.55)): fringe('ieum_'+n,c,len(n)+ord(n[0])%7,k,b)
def land():
    """기본 게임의 땅을 덮어쓴다. 뒤에 _1 _2가 붙은 것은 섞어 쓰는 벌이다."""
    for v in range(3):
        s='' if v==0 else f'_{v}'
        dirt('dirt'+s,'#85603f',4,9,v); dirt('coarse_dirt'+s,'#7b5a3e',9,11,v,peb='#9a8a76'); rock('stone'+s,'#858582',1,.5,v); rock('andesite'+s,'#8b8d8b',5,.5,v); rock('tuff'+s,'#6c6e67',9,.55,v); rock('granite'+s,'#9a6b57',13,.5,v); rock('diorite'+s,'#bcbcb8',17,.4,v); rock('blackstone'+s,'#332d33',21,.8,v)
        cobble('cobblestone'+s,'#8a8883',4,4,5,v); cobble('mossy_cobblestone'+s,'#83827a',4,4,5,v,4); cobble('gravel'+s,'#8d8880',6,6,3,v,gap=.4); turf('grass_block_top'+s,3+v); dirt('packed_mud'+s,'#8a6a50',21,5,v,soft=.5); dirt('dirt_path_top'+s,'#a88a5c',33,6,v,soft=.5,big=2.6,peb='#b9a684'); cushion('moss_block'+s,'#64783a',2+v)
    rock('blackstone_top','#332d33',21,.8); edge('', '#6f8f45','grass_block_side',over='grass_block_side_overlay'); edge('','#eef2f4','grass_block_snow'); edge('','#6b4c2e','podzol_side'); edge('','#a88a5c','dirt_path_side')
    dirt('podzol_top','#6b4c2e',44,8,peb='#9a6a34',soft=.75); ripple('sand','#dcc99a',.4); ripple('snow','#eef2f5',.26,5,3); ripple('clay','#9aa2ab',.45,8,3); dirt('mud','#4b4340',51,6,soft=.6); cushion('pale_moss_block','#8e958a',8)
    column('basalt_side','#55555b',8); cobble('basalt_top','#5c5c62',4,4,8); column('deepslate','#54545a',14,3); cobble('deepslate_top','#54545a',3,3,2)
    for n,c in(('terracotta','#985e43'),('red_terracotta','#8f3d2e'),('orange_terracotta','#a15325'),('yellow_terracotta','#ba8523'),('brown_terracotta','#4d3323'),('white_terracotta','#d1b1a1'),('light_gray_terracotta','#876a61')): rock(n,c,len(n),.42,nx=2,ny=4)
    for q,c in(('red_sandstone','#b8642a'),('sandstone','#d8c596')):
        f=np.sin((YY+1.4*np.sin(XX/N*2*math.pi))/N*2*math.pi*4)+.5*np.sin(YY/N*2*math.pi*7); a=grid(); a[f>.95]=LIGHT; a[f<-.55]=DIM; a[f<-1.15]=SHADE; put(q,tidy(a),pal(c,.6),True); rock(q+'_top',c,3,.35); rock(q+'_bottom',c,6,.35)
    for n,b,w in(('oak','#6b5236','#b08e58'),('dark_oak','#57432f','#6b4a2c'),('spruce','#754e38','#8a6840'),('pale_oak','#6f6660','#d8cbbd')): bark(n,b,len(n)*3,w)
    bark('birch','#cfc9ba',7,'#c9b27c',True)
    grass('short_grass',('#bcbcbc','#a8a8a8'),((3,12,-3,2),(7,20,-2,2),(12,15,-3,2),(15,23,1,2),(19,16,2,2),(23,20,3,2),(27,11,3,2)),True); fern('fern')
    a=canvas(N); P=pal('#8a6438')
    for x,h,l in((14,22,-9),(15,25,1),(16,20,8),(13,12,-10),(17,13,11)): stalk(a,x,h,l,2)
    put('dead_bush',tidy(a,wrap=False),P,True); a=canvas(N); P=pal('#5f8a3c')+pal('#e6c23c'); stalk(a,15,17,1,2)
    for s in(-1,1): ell(a,15.5+s*6,28.5,6,1.9,0,-s*.25)
    for k in range(8): ell(a,16.5+3*math.cos(k*.785),12+2.6*math.sin(k*.785),2.6,1.5,5,k*.785)
    ell(a,16.5,12,2,1.6,5); put('dandelion',tidy(a,wrap=False),P,True); hang('pale_hanging_moss','#8e958a',True,3); hang('pale_hanging_moss_tip','#8e958a',False,4)
    for n,s in(('a',5),('b',9)):
        a=canvas(N); r=random.Random(s); x=r.randrange(2)
        while x<N-1: stalk(a,x,r.randrange(6,15),r.choice((-2,-1,1,2)),1 if r.random()<.45 else 2); x+=r.choice((2,3,3,4))
        put('pulip_'+n,np.where(a<0,-1,np.where(a>=BASE,1,0)),['#a0a0a0','#c8c8c8'],True)
