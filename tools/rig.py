"""캐릭터 골격 도구. 1블록 = 32칸(게임에서 절반으로 줄여 그린다). y는 위로, 앞은 -z."""
import json, math, random
from pix import *
import numpy as np
RIGDIR='mod/src/main/resources/assets/guryong/rigs'
def shade(im,seed,amt=.05,grad=.16,edge=.82,side=1.0):
    r=random.Random(seed); w,h=im.size; p=im.load()
    for y in range(h):
        g=(1+grad/2-grad*y/max(1,h-1))*side
        for x in range(w):
            c=p[x,y]
            if not c[3]: continue
            f=g*(1+r.uniform(-amt,amt))
            if w>3 and x in(0,w-1) or h>3 and y==h-1: f*=edge
            p[x,y]=mul(c,f)
    return im
class Mat:
    """면을 칠하는 재질. kind별로 결을 다르게 그린다."""
    def __init__(s,c,kind='cloth',c2=None,hem=None,front=None,back=None,top=None,sides=None,deco=None): s.c,s.kind,s.c2,s.hem,s.front,s.back,s.top,s.sides,s.deco=c,kind,c2 or mul(c,.72),hem,front,back,top,sides,deco
    def face(s,f,w,h,seed):
        im=Image.new('RGBA',(max(1,w),max(1,h)),hx(s.c)); p=im.load(); r=random.Random(seed*31+hash_(f)); k=s.kind
        if k=='cloth':
            for i in range(max(1,w//5)):
                x=r.randrange(w); q=.86 if i%2 else 1.1
                for y in range(r.randrange(max(1,h//2)),h):
                    xx=x+int(1.2*math.sin(y/4+i)); 
                    if 0<=xx<w: p[xx,y]=mul(p[xx,y],q)
        elif k=='fur':
            for _ in range(w*h//5):
                x,y=r.randrange(w),r.randrange(h); c=mix(s.c,s.c2,r.random()); 
                for d in range(3):
                    if y+d<h: p[x,y+d]=mul(c,1.08-.08*d)
        elif k=='hair':
            for x in range(w):
                q=r.uniform(.78,1.2)
                for y in range(h): p[x,y]=mul(s.c,q*(1.05 if (x+y//5)%7==0 else 1))
        elif k=='metal':
            for y in range(h):
                for x in range(w): p[x,y]=mul(s.c,1.22-.5*abs((x+.5)/w-.38)-.12*((y//6)%2))
            for _ in range(w*h//40): x,y=r.randrange(w),r.randrange(h); p[x,y]=mul(s.c,.62)
        elif k=='wood':
            for x in range(w):
                q=r.uniform(.84,1.1)
                for y in range(h): p[x,y]=mul(s.c,q*(1 if r.random()>.05 else .74))
        elif k=='stone':
            for _ in range(w*h//9):
                x,y=r.randrange(w),r.randrange(h); q=r.choice((.8,1.14,.9))
                for dx,dy in((0,0),(1,0),(0,1)):
                    if x+dx<w and y+dy<h: p[x+dx,y+dy]=mul(s.c,q)
            x,y=r.randrange(w),0
            while y<h: p[x%w,y]=mul(s.c,.58); y+=1; x+=r.choice((-1,0,0,1))
            for _ in range(w*h//26): p[r.randrange(w),r.randrange(h)]=hx(s.c2)
        elif k=='scale':
            for y in range(h):
                for x in range(w):
                    o=(y//4%2)*3; cx=(x+o)%6; cy=y%4; p[x,y]=mul(mix(s.c,s.c2,.35 if (x+o)//6%3==0 else 0),1.22 if cy==0 and 1<=cx<=4 else .66 if cx==0 or cy==3 and cx in(1,5) else 1)
        elif k=='paper':
            for _ in range(w*h//16): x,y=r.randrange(w),r.randrange(h); p[x,y]=mul(s.c,r.choice((.93,1.05)))
        elif k=='lava':
            for y in range(h):
                for x in range(w): p[x,y]=mul(s.c,r.uniform(.8,1.15))
            for _ in range(max(1,w*h//60)):
                x,y=r.randrange(w),r.randrange(h)
                for _ in range(9): p[x%w,y%h]=hx(r.choice(('#ff9a3a','#f0602a','#ffc862'))); x+=r.choice((-1,0,1)); y+=r.choice((0,1))
        if s.hem and f not in('up','down') and h>5:
            t=max(1,h//9)
            for y in range(h-t,h):
                for x in range(w): p[x,y]=hx(s.hem)
        im=shade(im,seed,side={'up':1.12,'down':.62,'north':1,'south':.92,'east':.86,'west':.86}[f]) if k!='lava' else im
        fn={'north':s.front,'south':s.back,'up':s.top,'east':s.sides,'west':s.sides}.get(f)
        if fn: d=ImageDraw.Draw(im); fn(im,d,w,h)
        if s.deco: s.deco(im,ImageDraw.Draw(im),w,h,f)
        return im
def hash_(s): return sum(ord(c)*(i+7) for i,c in enumerate(s))
class Rig:
    def __init__(s,name,scale=1.0): s.name,s.scale,s.bones,s.anims,s.glow=name,scale,{},{},[]
    def bone(s,n,parent,piv,rot=(0,0,0)): s.bones[n]=dict(p=parent,piv=piv,rot=rot,cubes=[]); return s
    def cube(s,b,at,size,mat,inf=0,glow=False): s.bones[b]['cubes'].append([tuple(at),tuple(int(v) for v in size),mat if isinstance(mat,Mat) else Mat(mat),inf,glow]); return s
    def save(s):
        items=[(b,i,c) for b,v in s.bones.items() for i,c in enumerate(v['cubes'])]; items.sort(key=lambda t:-(t[2][1][1]+t[2][1][2]))
        for W,H in ((128,128),(256,128),(256,256),(512,256),(512,512)):
            x=y=row=0; pos={}; ok=True
            for b,i,c in items:
                w,h,d=c[1]; bw,bh=2*(w+d),h+d
                if x+bw>W: x=0; y+=row; row=0
                if y+bh>H or bw>W: ok=False; break
                pos[b,i]=(x,y); x+=bw; row=max(row,bh)
            if ok: break
        assert ok,s.name
        im=Image.new('RGBA',(W,H),(0,0,0,0)); gl=Image.new('RGBA',(W,H),(0,0,0,0)); anyg=False; out={}
        for n,(b,i,c) in enumerate(items):
            u,v=pos[b,i]; w,h,d=c[1]; sd=hash_(s.name)+n*13
            F={'up':(u+d,v,w,d),'down':(u+d+w,v,w,d),'west':(u,v+d,d,h),'north':(u+d,v+d,w,h),'east':(u+d+w,v+d,d,h),'south':(u+2*d+w,v+d,w,h)}
            for f,(a,bb,ww,hh) in F.items():
                if ww<1 or hh<1: continue
                t=c[2].face(f,ww,hh,sd); im.paste(t,(a,bb))
                if c[4]: gl.paste(t,(a,bb)); anyg=True
            c.append((u,v))
        for g in s.glow:   # 빛나는 픽셀 색
            q=im.load(); z=gl.load()
            for y in range(H):
                for x in range(W):
                    if q[x,y][3] and all(abs(q[x,y][k]-hx(g)[k])<26 for k in range(3)): z[x,y]=q[x,y]; anyg=True
        s.im=im; p=os.path.join(ASSETS,'textures/entity',s.name+'.png'); os.makedirs(os.path.dirname(p),exist_ok=True); im.save(p)
        if anyg: gl.save(p.replace('.png','_glow.png'))
        B=[]
        for n,b in s.bones.items(): B.append(dict(n=n,p=b['p'],piv=b['piv'],rot=b['rot'],c=[[*c[0],*c[1],*c[5],c[3]] for c in b['cubes']]))
        d=os.path.join(ROOT,RIGDIR); os.makedirs(d,exist_ok=True); json.dump(dict(w=W,h=H,scale=s.scale,glow=anyg,bones=B,anims=s.anims),open(os.path.join(d,s.name+'.json'),'w'),separators=(',',':')); return s
    # ── 미리보기: 작은 z버퍼 렌더
    def view(s,size=260,yaw=28,pitch=12,pose=None,unit=None):
        def R(r):
            x,y,z=[math.radians(v) for v in r]; cx,sx,cy,sy,cz,sz=math.cos(x),math.sin(x),math.cos(y),math.sin(y),math.cos(z),math.sin(z)
            return np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
        F=np.diag([1,-1,1]); M={}
        def mat(n):
            if n in M: return M[n]
            b=s.bones[n]; q=np.array(b['rot'],float); mv=np.zeros(3)
            if pose and n in pose: k=pose[n]; q=q+np.array(k[:3]); mv=np.array(k[3:6]) if len(k)>5 else mv
            r=F@R(q)@F; piv=np.array(b['piv'],float); loc=(r,piv+mv-r@piv)
            if b['p']: pr,pt=mat(b['p']); loc=(pr@loc[0],pr@loc[1]+pt)
            M[n]=loc; return loc
        quads=[]; a=math.radians(yaw+180); e=math.radians(pitch); V=np.array([[math.cos(a),0,math.sin(a)],[0,1,0],[-math.sin(a),0,math.cos(a)]]); V=np.array([[1,0,0],[0,math.cos(e),-math.sin(e)],[0,math.sin(e),math.cos(e)]])@V
        for n,b in s.bones.items():
            r,t=mat(n)
            for at,(w,h,d),m,inf,g,(u,v) in b['cubes']:
                x0,y0,z0=[q-inf for q in at]; x1,y1,z1=x0+w+2*inf,y0+h+2*inf,z0+d+2*inf
                P=lambda x,y,z:V@(r@np.array([x,y,z],float)+t)
                for f,(tl,tr,bl),(uu,vv,ww,hh) in (('n',((x0,y1,z0),(x1,y1,z0),(x0,y0,z0)),(u+d,v+d,w,h)),('s',((x1,y1,z1),(x0,y1,z1),(x1,y0,z1)),(u+2*d+w,v+d,w,h)),('w',((x0,y1,z1),(x0,y1,z0),(x0,y0,z1)),(u,v+d,d,h)),('e',((x1,y1,z0),(x1,y1,z1),(x1,y0,z0)),(u+d+w,v+d,d,h)),('u',((x0,y1,z1),(x1,y1,z1),(x0,y1,z0)),(u+d,v,w,d)),('d',((x0,y0,z0),(x1,y0,z0),(x0,y0,z1)),(u+d+w,v,w,d))):
                    if ww and hh: quads.append((P(*tl),P(*tr),P(*bl),uu,vv,ww,hh))
        A=np.array([[*q[0]] for q in quads]+[[*q[1]] for q in quads]+[[*q[2]] for q in quads]); lo,hi=A.min(0),A.max(0); k=unit or size*.92/max(hi[0]-lo[0],hi[1]-lo[1]); cx=(lo[0]+hi[0])/2; cy=(lo[1]+hi[1])/2; out=np.zeros((size,size,3))+[216,207,186]; zb=np.full((size,size),-1e9); T=np.array(s.im)
        for tl,tr,bl,u,v,w,h in quads:
            o=tl; ex,ey=tr-tl,bl-tl; nz=ex[0]*ey[1]-ex[1]*ey[0]
            if abs(nz)<1e-6: continue
            pts=np.array([tl,tr,bl,tr+bl-tl]); sx=(pts[:,0]-cx)*k+size/2; sy=size/2-(pts[:,1]-cy)*k; xa,xb=max(0,int(sx.min())),min(size-1,int(sx.max())+1); ya,yb=max(0,int(sy.min())),min(size-1,int(sy.max())+1)
            if xa>xb or ya>yb: continue
            X,Y=np.meshgrid(np.arange(xa,xb+1)+.5,np.arange(ya,yb+1)+.5); wx=(X-size/2)/k+cx-o[0]; wy=(size/2-Y)/k+cy-o[1]; aa=(wx*ey[1]-wy*ey[0])/nz; bb=(ex[0]*wy-ex[1]*wx)/nz; m=(aa>=0)&(aa<1)&(bb>=0)&(bb<1); z=o[2]+aa*ex[2]+bb*ey[2]
            tx=np.clip((u+aa*w).astype(int),0,T.shape[1]-1); ty=np.clip((v+bb*h).astype(int),0,T.shape[0]-1); c=T[ty,tx]; m&=(c[...,3]>100)&(z>zb[ya:yb+1,xa:xb+1]); N=np.cross(ex,ey); N=N/np.linalg.norm(N); L=.78+.22*abs(N@np.array([.3,.8,.52])); sub=out[ya:yb+1,xa:xb+1]; sub[m]=c[...,:3][m]*L; zb[ya:yb+1,xa:xb+1][m]=z[m]
        return Image.fromarray(out.clip(0,255).astype('uint8'))
def K(*k): return [list(x) for x in k]
