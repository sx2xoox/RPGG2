"""깎인 면으로 빚는 골격. 상자를 돌려 붙이고, 고리를 이어 둥근 몸통을 만들고, 오려 낸 판으로 불꽃·깃·찢긴 옷자락을 만든다.
면마다 꼭짓점과 그림을 구워 두므로 게임에서는 뼈만 움직인다. 엔티티는 몹 하나에 하나뿐이다."""
from rig import *
V=lambda *a:np.array(a[0] if len(a)==1 else a,float)
def rotm(r):
    """게임 쪽 뼈 회전과 같은 순서."""
    x,y,z=[math.radians(v) for v in r]; cx,sx,cy,sy,cz,sz=math.cos(x),math.sin(x),math.cos(y),math.sin(y),math.cos(z),math.sin(z); F=np.diag([1,-1,1])
    return F@np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])@F
def tidy(im):
    """홀로 튀는 점을 가장 비슷한 이웃 색으로 메운다. 이어진 금과 무늬는 그대로 둔다."""
    w,h=im.size
    if w<3 or h<3: return im
    im=im.convert('RGBA'); p=im.load()
    for _ in range(2):
        hit=[]
        for y in range(h):
            for x in range(w):
                c=p[x,y]
                if not c[3]: continue
                N=[p[x+a,y+b] for a in(-1,0,1) for b in(-1,0,1) if (a or b) and 0<=x+a<w and 0<=y+b<h and p[x+a,y+b][3]]
                if N and c not in N: hit.append((x,y,min(N,key=lambda q:(sum((q[i]-c[i])**2 for i in range(3)),q))))
        if not hit: break
        for x,y,c in hit: p[x,y]=c
    return im
def shown(b,st):
    """뼈 이름 끝의 @a-b를 보고 이 단계에 보이는지 가린다."""
    if '@' not in b: return True
    a,_,z=b.split('@')[1].partition('-'); return int(a)<=st<=int(z or 99)
def unit(v): n=np.linalg.norm(v); return v/n if n>1e-9 else v
class Form(Rig):
    def __init__(s,name,scale=1.0): super().__init__(name,scale); s.q=[]; s.root()
    def root(s): s.bone('root',None,(0,0,0)); return s
    def tone(s,mat,f,w,h,n,seed,front=None):
        """면 그림 한 장. 기운 각도에 따라 전체를 한 단계 밝히거나 누른다."""
        im=mat.face(f,w,h,seed)
        return im
    def facet(s,b,P,n,mat,glow=False,face=None):
        """평평한 다각형 하나. P는 꼭짓점들, n은 바깥쪽."""
        P=[V(p) for p in P]; n=unit(V(n)); dn=V(0,-1,0); dn=dn-n*(dn@n)
        if np.linalg.norm(dn)<.35: dn=V(0,0,-1 if n[1]>0 else 1); dn=dn-n*(dn@n)
        ey=unit(dn); 
        # 가장 긴 모서리에 눈금을 맞춘다
        ex=np.cross(ey,n); best=0
        for i in range(len(P)):
            e=P[(i+1)%len(P)]-P[i]; L=np.linalg.norm(e)
            if L>best+.01:
                u=e/L; c=abs(u@ex); k=abs(u@ey)
                if c>.8: best=L; ex=u if u@ex>0 else -u; ey=np.cross(n,ex)
                elif k>.8: best=L; ey=u if u@ey>0 else -u; ex=np.cross(ey,n)
        U=[p@ex for p in P]; W=[p@ey for p in P]; u0,v0=min(U),min(W); fw,fh=max(U)-u0,max(W)-v0
        if fw<.05 or fh<.05: return s
        w,h=max(1,math.ceil(fw-.02)),max(1,math.ceil(fh-.02))
        if face is None: face='up' if n[1]>.8 else 'down' if n[1]<-.8 else 'north' if n[2]<-.7 else 'south' if n[2]>.7 else 'east' if n[0]>0 else 'west'
        im=(mat.face(face,w,h,hash_(s.name)+len(s.q)*13) if isinstance(mat,Mat) else mat(w,h)).copy()
        if n[1]<.8 and n[1]>-.8 and isinstance(mat,Mat): k=1+.13*n[1]; im=im.convert('RGBA'); im=Image.merge('RGBA',[c.point(lambda v:min(255,int(v*k))) for c in im.split()[:3]]+[im.split()[3]])
        if len(P)!=4 or abs((U[1]-U[0]))>.01 and abs((W[1]-W[0]))>.01 or any(min(abs(a-u0),abs(a-u0-fw))>.05 for a in U) or any(min(abs(a-v0),abs(a-v0-fh))>.05 for a in W):
            K=4; m=Image.new('L',(w*K,h*K),0); ImageDraw.Draw(m).polygon([((a-u0)*K,(c-v0)*K) for a,c in zip(U,W)],fill=255); m=m.resize((w,h),Image.BOX).point(lambda v:255 if v>105 else 0); a=im.split()[3]; im.putalpha(Image.composite(a,Image.new('L',(w,h),0),m))
        o=ex*u0+ey*v0+n*(P[0]@n); im=tidy(im); s.q.append((b,o,o+ex*w,o+ey*h,im,glow)); return s
    def box(s,b,c,size,mat,rot=(0,0,0),piv=None,inf=0,glow=False,skip=''):
        mat=mat if isinstance(mat,(Mat,)) or callable(mat) else Mat(mat); R=rotm(rot); c=V(c); p=V(piv) if piv is not None else c; w,h,d=[v/2+inf for v in size]
        for f,n,q in (('north',(0,0,-1),((-1,1,-1),(1,1,-1),(1,-1,-1),(-1,-1,-1))),('south',(0,0,1),((1,1,1),(-1,1,1),(-1,-1,1),(1,-1,1))),('west',(-1,0,0),((-1,1,1),(-1,1,-1),(-1,-1,-1),(-1,-1,1))),('east',(1,0,0),((1,1,-1),(1,1,1),(1,-1,1),(1,-1,-1))),('up',(0,1,0),((-1,1,1),(1,1,1),(1,1,-1),(-1,1,-1))),('down',(0,-1,0),((-1,-1,-1),(1,-1,-1),(1,-1,1),(-1,-1,1)))):
            if f[0] in skip: continue
            q=[p+R@(c-p+V(a[0]*w,a[1]*h,a[2]*d)) for a in q]; o=q[0]; W=int(round(np.linalg.norm(q[1]-q[0])-2*inf)) or 1; H=int(round(np.linalg.norm(q[3]-q[0])-2*inf)) or 1
            im=mat.face(f,W,H,hash_(s.name)+len(s.q)*13) if isinstance(mat,Mat) else mat(W,H); im=im if isinstance(mat,Mat) and mat.front and f=='north' else tidy(im); s.q.append((b,o,q[1],q[3],im,glow))
        return s
    def cube(s,b,at,size,mat,inf=0,glow=False): size=tuple(max(1,int(v)) for v in size); return s.box(b,[at[i]+size[i]/2 for i in range(3)],size,mat if isinstance(mat,Mat) else Mat(mat),inf=inf,glow=glow)
    def loft(s,b,rings,mat,axis='y',o=(0,0,0),rot=(0,0,0),glow=False,caps=True,seg=None):
        """고리(자리, 가운데 어긋남, 너비, 두께, 모서리 깎기)를 이어 만든 몸. axis: y는 세로, z는 앞뒤."""
        R=rotm(rot); o=V(o); L=[]
        for r in rings:
            t,k,w,d=r[:4]; c=r[4] if len(r)>4 else min(w,d)*.27; w/=2; d/=2; c=min(c,w,d); xs=[(-w+c,-d),(w-c,-d),(w,-d+c),(w,d-c),(w-c,d),(-w+c,d),(-w,d-c),(-w,-d+c)]
            L.append([o+R@(V(x,t,k+y) if axis=='y' else V(x,k-y,t)) for x,y in xs])
        def mt(i,k): return mat(i,k) if callable(mat) and not isinstance(mat,Mat) else mat
        ctr=[sum(p)/8 for p in L]
        for i in range(len(L)-1):
            for k in range(8):
                a,b1,c,d=L[i][k],L[i][(k+1)%8],L[i+1][(k+1)%8],L[i+1][k]; Q=[a]
                for p in (b1,c,d):
                    if np.linalg.norm(p-Q[-1])>.02 and np.linalg.norm(p-Q[0])>.02: Q.append(p)
                if len(Q)<3: continue
                n=np.cross(Q[1]-Q[0],Q[2]-Q[0]); mid=sum(Q)/len(Q); 
                if np.linalg.norm(n)<1e-4: continue
                n=unit(n); n=n if n@(mid-(ctr[i]+ctr[i+1])/2)>0 else -n; m=mt(i,k)
                if isinstance(m,Mat) and m.kind in('fur','cloth','paper','hair','feather','wood','bark','bone','stone'): m.soft=True
                s.facet(b,Q,n,m,glow)
        if caps:
            for i,j in((0,1),(-1,-2)):
                Q=[]
                for p in L[i]:
                    if all(np.linalg.norm(p-q)>.02 for q in Q): Q.append(p)
                if len(Q)>2 and max(np.linalg.norm(p-Q[0]) for p in Q)>1: n=unit(np.cross(Q[1]-Q[0],Q[2]-Q[0])); n=n if n@(ctr[i]-ctr[j])>0 else -n; s.facet(b,Q,n,mt(0 if i==0 else len(L)-2,8 if i==0 else 9),glow)
        return s
    def rod(s,b,p0,p1,w,mat,d=None,w2=None,roll=0,glow=False,c=0):
        """두 점을 잇는 막대. w2를 주면 끝으로 갈수록 가늘어진다."""
        p0,p1=V(p0),V(p1); L=np.linalg.norm(p1-p0); y=unit(p1-p0); d=d or w; w2=w if w2 is None else w2; rf=V(0,0,1) if abs(y[2])<.9 else V(0,1,0); x=unit(np.cross(y,rf)); z=np.cross(x,y); a=math.radians(roll); x,z=x*math.cos(a)+z*math.sin(a),z*math.cos(a)-x*math.sin(a); d2=d*w2/w
        P=lambda t,q,k,W,D:p0+y*t+x*q*W/2+z*k*D/2
        if c:
            s_=[(-1+c,-1),(1-c,-1),(1,-1+c),(1,1-c),(1-c,1),(-1+c,1),(-1,1-c),(-1,-1+c)]
        else: s_=[(-1,-1),(1,-1),(1,1),(-1,1)]
        n=len(s_)
        for i in range(n):
            q0,q1=s_[i],s_[(i+1)%n]; Q=[P(0,*q0,w,d),P(0,*q1,w,d),P(L,*q1,w2,d2),P(L,*q0,w2,d2)]
            if w2<.05: Q=Q[:3]
            m=x*(q0[0]+q1[0])*d+z*(q0[1]+q1[1])*w; nn=np.cross(Q[1]-Q[0],Q[2]-Q[0]); nn=nn if nn@m>0 else -nn; s.facet(b,Q,nn,mat,glow)
        s.facet(b,[P(0,*q,w,d) for q in s_],-y,mat,glow)
        if w2>=.05: s.facet(b,[P(L,*q,w2,d2) for q in s_],y,mat,glow)
        return s
    def chain(s,b,pts,ws,mat,**k):
        for i in range(len(pts)-1): s.rod(b,pts[i],pts[i+1],ws[i],mat(i) if callable(mat) and not isinstance(mat,Mat) else mat,w2=ws[i+1],**k)
        return s
    def plate(s,b,c,size,art,rot=(0,0,0),piv=None,glow=False,two=0):
        """오려 낸 판. 앞(-z)을 본다."""
        w,h=size; R=rotm(rot); c=V(c); p=V(piv) if piv is not None else c; f=lambda x,y:p+R@(c-p+V(x*w/2,y*h/2,0)); im=art(int(w),int(h)) if callable(art) else art; s.q.append((b,f(-1,1),f(1,1),f(-1,-1),im,glow)); return s
    def cone(s,b,apex,R,H,mat,n=8,glow=False,thick=1.2,under=None):
        """삿갓 같은 원뿔 지붕. 속은 어두운 면으로 막는다."""
        x,y,z=apex; k=.586*R; s.loft(b,[(y-H,z,2*R,2*R,k),(y-H*.42,z,1.02*R,1.02*R,k*.51),(y,z,R*.22,R*.22,k*.11)],mat,glow=glow); 
        if thick: s.loft(b,[(y-H-thick,z,2*R*.98,2*R*.98,k*.98),(y-H,z,2*R,2*R,k)],under or mat,o=(x,0,0),caps=True)
        return s
    def save(s):
        uniq={}; 
        for i,q in enumerate(s.q): uniq.setdefault((q[4].size,q[4].tobytes()),[]).append(i)
        items=sorted(uniq.values(),key=lambda v:(-s.q[v[0]][4].size[1],-s.q[v[0]][4].size[0]))
        for W,H in ((64,64),(128,64),(128,128),(256,128),(256,256),(512,256),(512,512),(1024,512),(1024,1024)):
            x=y=row=0; pos={}; ok=True
            for v in items:
                w,h=s.q[v[0]][4].size
                if x+w>W: x=0; y+=row; row=0
                if y+h>H or w>W: ok=False; break
                pos[v[0]]=(x,y); x+=w; row=max(row,h)
            if ok: break
        assert ok,s.name
        im=Image.new('RGBA',(W,H),(0,0,0,0)); gl=Image.new('RGBA',(W,H),(0,0,0,0)); anyg=False; uv={}
        for v in items:
            p=pos[v[0]]; im.paste(s.q[v[0]][4],p)
            for i in v: uv[i]=p
        for v in items:       # 빛나는 면이 하나라도 같은 그림을 쓰면 따로 둔 빛 그림에 찍는다
            if any(s.q[i][5] for i in v): gl.paste(s.q[v[0]][4],pos[v[0]]); anyg=True
        for g in s.glow:
            a=np.array(im).astype(int); m=(a[...,3]>0)&(np.abs(a[...,:3]-np.array(hx(g)[:3])).max(-1)<14); G=np.array(gl); G[m]=np.array(im)[m]; gl=Image.fromarray(G); anyg=anyg or bool(m.any())
        s.im=im; s.uv=uv; p=os.path.join(ASSETS,'textures/entity',s.name+'.png'); os.makedirs(os.path.dirname(p),exist_ok=True); im.save(p)
        if anyg: gl.save(p.replace('.png','_glow.png'))
        elif os.path.exists(p.replace('.png','_glow.png')): os.remove(p.replace('.png','_glow.png'))
        B=[]; N={}
        for i,q in enumerate(s.q): N.setdefault(q[0],[]).append([*[round(float(v),2) for c in q[1:4] for v in c],*uv[i],*q[4].size])
        for n,b in s.bones.items(): B.append(dict(n=n,p=b['p'],piv=[round(float(v),2) for v in b['piv']],rot=b['rot'],c=[],q=N.pop(n,[])))
        assert not N,(s.name,list(N)); d=os.path.join(ROOT,RIGDIR); os.makedirs(d,exist_ok=True); json.dump(dict(w=W,h=H,scale=s.scale,glow=anyg,bones=B,anims=s.anims),open(os.path.join(d,s.name+'.json'),'w'),separators=(',',':')); return s
    def pose_at(s,anim,t):
        o={}
        for b,k in s.anims[anim]['b'].items():
            if b not in s.bones: continue
            for i in range(len(k)):
                if i==len(k)-1 or t<k[i+1][0]:
                    A=(list(k[i])+[0]*6)[:7]; B=(list(k[min(i+1,len(k)-1)])+[0]*6)[:7]; q=0 if B[0]<=A[0] else max(0,(t-A[0])/(B[0]-A[0])); o[b]=[A[j]+(B[j]-A[j])*q for j in range(1,7)]; break
        return o
    def view(s,size=260,yaw=28,pitch=12,pose=None,unit=None,bg=(242,238,228),stage=1):
        M={}
        def mat(n):
            if n in M: return M[n]
            b=s.bones[n]; q=V(b['rot']); mv=np.zeros(3)
            if pose and n in pose: k=pose[n]; q=q+V(k[:3]); mv=V(k[3:6]) if len(k)>5 else mv
            r=rotm(q); piv=V(b['piv']); loc=(r,piv+mv-r@piv)
            if b['p']: pr,pt=mat(b['p']); loc=(pr@loc[0],pr@loc[1]+pt)
            M[n]=loc; return loc
        a=math.radians(yaw+180); e=math.radians(pitch); C=np.array([[1,0,0],[0,math.cos(e),-math.sin(e)],[0,math.sin(e),math.cos(e)]])@np.array([[math.cos(a),0,math.sin(a)],[0,1,0],[-math.sin(a),0,math.cos(a)]]); quads=[]
        def vis(n): return shown(n,stage) and (not s.bones[n]['p'] or vis(s.bones[n]['p']))
        for i,q in enumerate(s.q):
            if not vis(q[0]): continue
            r,t=mat(q[0]); quads.append((*[C@(r@q[j]+t) for j in(1,2,3)],q[4],q[5]))
        A=np.array([q[0] for q in quads]+[q[1] for q in quads]+[q[2] for q in quads]); lo,hi=A.min(0),A.max(0); k=unit or size*.92/max(hi[0]-lo[0],hi[1]-lo[1]); cx=(lo[0]+hi[0])/2; cy=(lo[1]+hi[1])/2; out=np.zeros((size,size,3))+bg; zb=np.full((size,size),-1e9)
        for tl,tr,bl,im,g in quads:
            ex,ey=tr-tl,bl-tl; nz=ex[0]*ey[1]-ex[1]*ey[0]
            if abs(nz)<1e-6: continue
            T=np.array(im); w,h=im.size; pts=np.array([tl,tr,bl,tr+bl-tl]); sx=(pts[:,0]-cx)*k+size/2; sy=size/2-(pts[:,1]-cy)*k; xa,xb=max(0,int(sx.min())),min(size-1,int(sx.max())+1); ya,yb=max(0,int(sy.min())),min(size-1,int(sy.max())+1)
            if xa>xb or ya>yb: continue
            X,Y=np.meshgrid(np.arange(xa,xb+1)+.5,np.arange(ya,yb+1)+.5); wx=(X-size/2)/k+cx-tl[0]; wy=(size/2-Y)/k+cy-tl[1]; aa=(wx*ey[1]-wy*ey[0])/nz; bb=(ex[0]*wy-ex[1]*wx)/nz; m=(aa>=0)&(aa<1)&(bb>=0)&(bb<1); z=tl[2]+aa*ex[2]+bb*ey[2]
            c=T[np.clip((bb*h).astype(int),0,h-1),np.clip((aa*w).astype(int),0,w-1)]; m&=(c[...,3]>100)&(z>zb[ya:yb+1,xa:xb+1]); N=np.cross(ex,ey); N=N/np.linalg.norm(N); L=1 if g else .8+.2*max(0,(N if N[2]>0 else -N)@V(.3,.8,.52)); sub=out[ya:yb+1,xa:xb+1]; sub[m]=c[...,:3][m]*L; zb[ya:yb+1,xa:xb+1][m]=z[m]
        return Image.fromarray(out.clip(0,255).astype('uint8'))
