"""몬스터 몸 만드는 연장: 재질, 오려 낸 그림, 사람·네발짐승·새·벌레·떠도는 것의 뼈대."""
from form import *
from moves import PLAY
SKIN='#d9a67c'
class Mat2(Mat):
    """갑옷 찰, 볏짚, 깃, 얼음처럼 몬스터에만 쓰는 재질. cut은 아랫단이 찢긴 길이."""
    def __init__(s,c,kind='cloth',c2=None,cut=0,line=None,**k): super().__init__(c,kind,c2,**k); s.cut,s.line=cut,line
    def tones(s,f,w,h,seed):
        k=s.kind; flat=f in('up','down')
        if k not in('lamel','thatch','feather','ice','leather','bone','plate','bark','ring','straw'): return super().tones(f,w,h,seed)
        I=[[2]*h for _ in range(w)]
        for x in range(w):
            for y in range(h):
                if k=='lamel':
                    o=(y//5%2)*2; cx=(x+o)%4; cy=y%5; I[x][y]=0 if cx==3 or cy==4 else 3 if cy==0 else 1 if cx==2 else 2
                elif k=='thatch':
                    q=(x*5+seed)%7; I[x][y]=(2,3,1,2,2,0,3)[q] if (y+q*3)%11>1 else 1
                elif k=='straw': I[x][y]=(2,2,3,3,2,2,1,1)[(x+(y//9)*2+seed)%8]
                elif k=='feather':
                    I[x][y]=3 if w>2 and x==w//2 else 1 if x in(0,w-1) and w>2 else 2
                    if h>6 and y%5==4 and x!=w//2: I[x][y]=1
                elif k=='ice':
                    q=(x*2+y+seed%5)%13; I[x][y]=3 if q<3 or y==0 else 1 if q>9 else 2
                elif k=='leather': I[x][y]=1 if y==h-2 and x%3 and h>6 else 2
                elif k=='bone': I[x][y]=1 if x==w-1 or y>h*.8 else 3 if x==0 or y==0 else 2
                elif k=='plate':
                    I[x][y]=3 if y==0 or x==0 else 0 if y==h-1 or x==w-1 else 3 if w>6 and abs(x-y//2-w*.2)<1 else 2
                elif k=='bark': I[x][y]=(2,1,2,3,2,2,1)[(x+(y//6)%2+seed)%7] if y%9 else 1
                elif k=='ring': I[x][y]=0 if y%7==6 else 3 if y%7==0 else 1 if x>w*.72 else 2
        if not flat and h>5 and k not in('plate','lamel') and not s.soft:
            for x in range(w): I[x][h-1]=max(0,I[x][h-1]-1); I[x][0]=min(3,I[x][0]+1)
        return I
    def face(s,f,w,h,seed):
        im=super().face(f,w,h,seed)
        if s.line and f not in('up','down') and w>4 and h>4: d=ImageDraw.Draw(im); L=ramp(s.line); d.rectangle((0,0,w-1,h-1),outline=L[2]); d.line((0,h-1,w-1,h-1),fill=L[1]); d.line((0,0,w-1,0),fill=L[3])
        if s.cut:
            p=im.load(); Z=(.3,.9,.55,0,.7,1,.2,.6,0,.8,.45)
            if f=='down': return Image.new('RGBA',im.size,(0,0,0,0))
            if f!='up':
                for x in range(w):
                    for y in range(max(0,h-round(s.cut*Z[(x//2+seed)%11]) ),h): p[x,y]=(0,0,0,0)
        return im
def C(c,k='paper',c2=None,**o): return Mat2(c,k,c2,**o)
def patch(c,n=1.0,big=3):
    """이끼·녹·얼룩: 둥근 덩이 몇 개. 덩이마다 윗줄은 밝고 아랫줄은 어둡다."""
    R=ramp(c)
    def f(im,d,w,h,face):
        r=random.Random(w*31+h*7+len(face)); 
        for _ in range(int(w*h/110*n+r.random()*.8*n)):
            x,y=r.randrange(w),r.randrange(h); a,b=r.randint(2,big+1),r.randint(1,big)
            for j in range(b+1):
                q=a-(j==0)-(j==b)
                for i in range(-(q//2),q-q//2):
                    if 0<=x+i<w and 0<=y+j<h and im.getpixel((x+i,y+j))[3]: im.putpixel((x+i,y+j),R[3 if j==0 else 1 if j==b else 2])
    return f
def cracks(c,n=1,wide=0):
    """이어진 금. 빛나는 색을 주면 용암이나 금빛이 샌다."""
    def f(im,d,w,h,face):
        if w<4 or h<5: return
        r=random.Random(w*17+h*5+len(face)*3)
        for _ in range(max(1,int(w*h/150*n))):
            x=r.randrange(1,w); y=r.randrange(0,max(1,h//3))
            while y<h and r.random()<.93:
                for q in range(1+wide*(r.random()<.5)):
                    if 0<=x+q<w: im.putpixel((x+q,y),hx(c))
                m=r.random(); x+=(m<.33)-(m>.67); y+=m>.2
                x=min(w-1,max(0,x))
    return f
def both(*fs): return lambda im,d,w,h,face:[f(im,d,w,h,face) for f in fs]
def bands(c,step=6,thick=2):
    def f(im,d,w,h,face):
        for x in range(1,w,step):
            for y in range(h):
                q=x+(1 if y%7>3 else 0)
                for a in range(thick if y<h*.6 else max(1,thick-1)):
                    if q+a<w and y<h*.85: im.putpixel((q+a,y),hx(c))
    return f
def hoops(c,step=6):
    def f(im,d,w,h,face):
        for y in range(2,h,step): d.line((0,y,w,y),fill=hx(c))
    return f
# ───────── 오려 낸 그림
FIRE=('#a8331c','#e2662a','#f8b13e','#fff0b0'); BLUE=('#1f6f8e','#3fb4c8','#8fe6e4','#e8fffa'); GREEN=('#2f7a5e','#54c49a','#a4f0cc','#effff4'); RED=('#6e1414','#c02a20','#f06a4a','#ffd8b8'); ASH=('#3a3636','#6a6260','#8f8680','#b4aaa0')
def flame(pal,ph=0):
    def f(w,h):
        im=Image.new('RGBA',(w,h),(0,0,0,0))
        for x in range(w):
            for y in range(h):
                t=1-(y+.5)/h; k=min(1,(t*3.4+.25))**.6*(1-t)**.62; off=.34*math.sin(t*5.2+ph)*t; q=abs((x+.5)/w*2-1-off)/max(.05,k)
                if q<1: im.putpixel((x,y),hx(pal[3] if q<.3 and t<.3 else pal[2] if q<.58 and t<.55 else pal[1] if q<.82 and t<.78 else pal[0]))
        return im
    return f
def charm(paper='#e0b65a',ink='#9a2a1c',torn=0):
    def f(w,h):
        im=Image.new('RGBA',(w,h),hx(paper)); p=im.load(); R=ramp(paper)
        for x in range(w): p[x,0]=R[3]; p[x,h-1]=R[1]
        for y in range(h): p[w-1,y]=R[1]
        c=hx(ink); m=w//2; pat=((1,1,1),(0,1,0),(1,1,1),(1,0,1),(1,1,1),(0,1,0),(1,1,0),(0,1,1),(0,1,0),(1,1,1),(1,0,1))
        for y in range(2,h-2):
            row=pat[(y-2)%11]
            for i,v in enumerate(row):
                q=max(1,(w-2)//3)
                if v:
                    for a in range(q):
                        x=1+i*q+a+(w-2-3*q)//2
                        if x<w-1: p[x,y]=c
        for x in range(w):
            for y in range(h-(torn*(x*5%3)//2),h): p[x,y]=(0,0,0,0)
        return im
    return f
def maple(w,h,c='#d8662a',c2='#f0a040'):
    im=Image.new('RGBA',(w,h),(0,0,0,0)); d=ImageDraw.Draw(im); R=ramp(c); P=[(.5,0),(.58,.2),(.72,.1),(.7,.3),(1,.28),(.86,.45),(.95,.58),(.7,.62),(.62,.74),(.53,.72),(.53,1),(.47,1),(.47,.72),(.38,.74),(.3,.62),(.05,.58),(.14,.45),(0,.28),(.3,.3),(.28,.1),(.42,.2)]
    d.polygon([(x*(w-1),y*(h-1)) for x,y in P],fill=R[2])
    for a,b in((.5,.05),(.95,.3),(.05,.3),(.85,.55),(.15,.55)): d.line((w*.5,h*.72,a*w,b*h),fill=hx(c2))
    p=im.load()
    for x in range(w):
        for y in range(h):
            if p[x,y][3] and (y+1>=h or not p[x,y+1][3]): p[x,y]=R[1]
    return im
def wingfly(c,vein):
    def f(w,h):
        im=Image.new('RGBA',(w,h),(0,0,0,0)); R=ramp(c)
        for x in range(w):
            for y in range(h):
                t=(y+.5)/h; k=math.sin(min(1,(1-t)*1.25+.08)*math.pi*.92)**.6 if t<.98 else 0; q=abs((x+.5)/w*2-1)
                if q<k: im.putpixel((x,y),hx(vein) if q>k-.28 or x==w//2 or (x+y*2)%9==0 else R[3 if t<.4 else 2])
        return im
    return f
def batwing(c,bone):
    def f(w,h):
        im=Image.new('RGBA',(w,h),(0,0,0,0)); d=ImageDraw.Draw(im); R=ramp(c); d.polygon([(0,h*.35),(w*.42,0),(w-1,h*.12),(w*.9,h*.62),(w*.74,h*.5),(w*.6,h*.9),(w*.45,h*.66),(w*.28,h-1),(w*.17,h*.72),(0,h*.8)],fill=R[2])
        for a,b in((w-1,h*.12),(w*.9,h*.62),(w*.6,h*.9),(w*.28,h-1)): d.line((w*.42,1,a,b),fill=hx(bone),width=2)
        d.line((0,h*.35,w*.42,1),fill=hx(bone),width=3)
        for x,y in((.5,.45),(.24,.6)): d.rectangle((w*x,h*y,w*x+2,h*y+1),fill=(0,0,0,0))
        return im
    return f
def eyeart(eye,dark='#17120f',flip=0):
    def f(im,d,w,h): d.rectangle((0,0,w,h),fill=hx(dark)); d.rectangle((0 if flip else w-2,h-2 if h>2 else 0,1 if flip else w-1,h-1),fill=hx(eye))
    return f
def fire(r,b,x,y,z,w,h,pal=FIRE,ph=0): 
    for i,a in enumerate((35,-55)): r.plate(b,(x,y+h/2,z),(w,h),flame(pal,ph+i),rot=(0,a,0),glow=True)
    return r
# ───────── 판 조각
def slab(r,b,poly,x,th,mat,rim=None,rot=(0,0,0),piv=(0,0,0),glow=False,plane='yz'):
    """옆모습 다각형((z,y) 점들)을 얇게 뽑아낸 날·뿔·지느러미."""
    R=rotm(rot); p=V(piv); g=(lambda s,a,c:p+R@(V(s,c,a)-p)) if plane=='yz' else (lambda s,a,c:p+R@(V(a,c,s)-p)); nx=V(1,0,0) if plane=='yz' else V(0,0,1); ar=sum(poly[i][0]*poly[(i+1)%len(poly)][1]-poly[(i+1)%len(poly)][0]*poly[i][1] for i in range(len(poly)))
    for s in(-1,1): r.facet(b,[g(x+s*th/2,*q) for q in poly],R@(nx*s),mat,glow)
    for i in range(len(poly)):
        a,c=poly[i],poly[(i+1)%len(poly)]; e=V(c[0]-a[0],c[1]-a[1]); 
        if np.linalg.norm(e)<.3: continue
        n=V(e[1],-e[0])*(1 if ar>0 else -1); n3=V(0,n[1],n[0]) if plane=='yz' else V(n[0],n[1],0); r.facet(b,[g(x-th/2,*a),g(x+th/2,*a),g(x+th/2,*c),g(x-th/2,*c)],R@n3,rim or mat,glow)
    return r
# ───────── 사람 동작 묶음
from gen_human import HUM, A, face, lapel
def pin(**arms):
    """팔을 정한 자세로 두고 서고 걷는다."""
    i={**HUM['idle']['b']}; w={**HUM['walk']['b']}
    for b,v in arms.items(): v=list(v)+[0]*(3-len(v)); i[b]=K((0,*v),(32,v[0]-3,v[1],v[2]),(64,*v)); w[b]=K((0,v[0]+3,v[1],v[2]),(11,v[0]-3,v[1],v[2]),(22,v[0]+3,v[1],v[2]))
    return i,w
HOLD=dict(low={},cup=dict(armR=(-20,0,30),foreR=(-60,0,0),armL=(-20,0,-30),foreL=(-60,0,0),weapon=(80,0,0),weaponL=(80,0,0)),shoulder=dict(armR=(-36,0,10),foreR=(-118,0,0)),upright=dict(armR=(-30,0,12),foreR=(-48,0,0),weapon=(-10,0,0)),ready=dict(armR=(-34,-20,6),foreR=(-44,0,0),armL=(-50,30,-4),foreL=(-46,0,0),weapon=(20,24,0)),bow=dict(armL=(-74,-14,0),foreL=(-6,0,0),armR=(-66,-44,0),foreR=(-70,0,0),chest=(2,20,0),head=(0,-18,0)),zombie=dict(armR=(-86,4,0),foreR=(0,0,0),armL=(-86,-4,0),foreL=(0,0,0)),claw=dict(armR=(-34,0,24),foreR=(-52,0,0),armL=(-34,0,-24),foreL=(-52,0,0),chest=(14,0,0),head=(-10,0,0)),lamp=dict(armL=(-34,0,-14),foreL=(-46,0,0),weaponL=(80,0,0)),dual=dict(armR=(-24,0,16),foreR=(-50,0,0),armL=(-24,0,-16),foreL=(-50,0,0),chest=(12,0,0)),sit=dict(armR=(-30,-30,0),foreR=(-62,0,0),armL=(-30,30,0),foreL=(-62,0,0)),cross=dict(armR=(-46,-24,4),foreR=(-40,0,0),armL=(-46,24,-4),foreL=(-40,0,0)))
BASE={**HUM,'thrust':PLAY['thrust'],'slash':PLAY['slash1'],'slash2':PLAY['slash2'],'overhead':PLAY['slam'],'throw':PLAY['throw'],'dual':PLAY['dual1'],'dual2':PLAY['dual2'],'cross':PLAY['cross'],'flurry':PLAY['flurry'],'dash':PLAY['dash_cut'],'strike':PLAY['palm'],
 'blow':A(0,2,chest=[(0,2,0,0),(1,-16,0,0),(1.6,-20,0,0),(2,2,0,0)],head=[(0,0,0,0),(1,-22,0,0),(1.7,-24,0,0),(2,0,0,0)],armL=[(0,-4,0,-5),(1,-120,40,0),(1.7,-122,40,0),(2,-4,0,-5)],foreL=[(0,-14,0,0),(1,-70,0,0),(1.7,-70,0,0),(2,-14,0,0)]),
 'dig':PLAY['charge']}
def manim(hold='low',hover=0,**more):
    h={}
    for k in hold.split('+'): h.update(HOLD[k])
    i,w=pin(**h); d={**BASE,'idle':dict(loop=1,len=64,b=i),'walk':dict(loop=1,len=22,b=w)}
    if hover:
        i['hip']=K((0,0,0,0,0,hover,0),(32,0,0,0,0,hover+3,0),(64,0,0,0,0,hover,0)); w['hip']=K((0,12,0,0,0,hover,0),(11,14,0,0,0,hover+2,0),(22,12,0,0,0,hover,0)); 
        for b in('legR','legL','shinR','shinL'): w[b]=K((0,10 if 'leg' in b else 14,0,0),(11,16,0,0),(22,10 if 'leg' in b else 14,0,0))
    if hold.split('+')[0]=='zombie': d['walk']=HUM['hop']
    return {**d,**more}
def lift(r,dy,skip=('idle','walk','down','death')):
    """떠 있는 몸은 공격 동작에서도 같은 높이에 머문다."""
    for k,a in r.anims.items():
        if k in skip: continue
        h=a['b'].get('hip'); a=r.anims[k]={**a,'b':dict(a['b'])}; a['b']['hip']=[[*q[:4],*( [q[4],q[5]+dy,q[6]] if len(q)>4 else [0,dy,0])] for q in h] if h else [[0,0,0,0,0,dy,0]]
# ───────── 사람 몸
def man(n,skin=SKIN,robe='#6b5a41',trim='#3c3226',sash='#7a3b22',pants='#4b4334',boots='#33271d',hair='#2a1d14',under='#cdbb96',style='short',eyes='open',beard=None,glow=None,mask=None,scar=False,age=0,sleeve='long',bracer=None,skirt=12,flare=2.5,rag=0,armor=None,ak='lamel',edge=None,pads=0,pad=None,tasset=0,helm=None,hat=None,hatc='#c9a45c',band=None,cape=None,hold='low',scale=1.0,W=17,D=10,big=0,foot='boot',legs=True,head=True,extra=None,anims=None,hover=0,deco=None,spike=None,hands=None,reg=None,**anim):
    r=Form(n,scale); rb=lambda **k:C(robe,'cloth',deco=deco,**k); hr=C(hair,'hair',cut=3); pt=C(pants,'cloth'); sk=C(skin,'paper'); W+=big; D+=big*.5; ed=edge or trim; am=C(armor or robe,ak,line=ed) if armor else None; ap=C(pad or armor or robe,'plate' if ak!='lamel' else 'lamel',line=ed)
    r.bone('hip','root',(0,24,0)).bone('chest','hip',(0,27,0)).bone('head','chest',(0,46,0)); r.bones['head']['rot']=(0,0,0)
    tf=C(armor,ak,deco=None) if armor else rb(front=lapel(trim,under)); tb=C(armor,ak) if armor else rb()
    r.loft('chest',[(26,0,W-2,D-.6,2),(38,0,W+.6,D+.8,2.4),(44.4,0,W+1.6,D+.6,2.8)],(lambda i,k:(tf if k==0 and (i==1 or armor) else tb)) if False else (lambda i,k:tb),caps=False)
    r.loft('chest',[(44.4,0,W+1.6,D+.6,2.8),(47,0,W-5,D-2.5,2)],rb() if not armor else C(armor,'plate'))
    if not armor:                                             # 여민 깃: 앞판에 덧댄 두 줄
        for s in(-1,1): r.box('chest',(s*2.6,39.4,-D/2-.5),(3,14,1),C(trim,'paper'),rot=(-1,0,s*24))
        r.box('chest',(0,44.4,-D/2-.05),(5,4,1),C(under,'paper'))
    else:
        r.box('chest',(0,45.6,-D/2-.4),(9,2.6,1.4),C(ed,'metal'))
        if ak=='plate': r.box('chest',(0,38,-D/2-.9),(W-4,10,1.6),C(armor,'plate',line=ed))
    r.loft('hip',[(20,0,W-1,D+.4,2),(26,0,W-1.4,D,2)],rb() if not armor else C(robe,'cloth')); r.loft('chest',[(25,0,W+.6,D+1.4,2.6),(29,0,W+.4,D+1.2,2.6)],C(sash,'cloth')); r.box('chest',(1.5,27,-D/2-1.2),(4,4,2),C(mul(sash,1.12),'cloth')); r.box('hip',(-1.2,19.6,-D/2-1),(2.6,11,1),C(sash,'cloth',cut=2),rot=(-8,0,6)); r.box('hip',(3.4,20.6,-D/2-1),(2.4,9,1),C(sash,'cloth',cut=2),rot=(-8,0,-8))
    hd=15
    if head:
        hf=C(skin,'paper',front=face(skin,mul(hair,.8),age=age,beard=beard,scar=scar,mask=mask,eyes='open' if eyes=='angry' else eyes,glow=glow)); r.box('head',(0,53.5,-.3),(15,15,14),hf)
        if eyes in('open','angry','narrow') and not mask: [r.box('head',(s*3.6,56.4,-7.7),(4.6,1.4,1),C(mul(hair,.75)),rot=(0,0,s*-14)) for s in(-1,1)]
        r.box('head',(0,52.2,-7.9),(2.4,3,1.4),C(mul(skin,.95)))
        if style!='bald':
            r.box('head',(0,61.4,0),(16.4,3,15.6),C(hair,'hair')); r.box('head',(0,54.6,6.6),(16.6,12,3),hr); [r.box('head',(s*7.7,55.6,1.4),(1.8,10,8),hr) for s in(-1,1)]; r.box('head',(0,59.8,-7.7),(16.2,3.4,1.2),hr)
        if style=='short':
            for x,y,z,a,c in((-5,63,-4,-14,8),(4,63.2,-5,12,-10),(0,63.4,2,4,14),(6,62.6,4,20,10),(-6,62.8,5,-18,-8)): r.box('head',(x,y,z),(6,3,7),C(hair,'hair'),rot=(c,x*3,a))
        if style=='topknot': r.box('head',(0,64.6,1),(6,4,6),C(hair,'hair'),rot=(0,20,0)); r.box('head',(0,63,1),(6.6,1.2,6.6),C(sash,'cloth'),rot=(0,20,0))
        if style=='long': r.box('head',(0,44,7.4),(14,20,2.4),C(hair,'hair',cut=6),rot=(5,0,0)); [r.box('head',(s*8.1,46,-2),(1.6,18,5),C(hair,'hair',cut=6),rot=(0,0,s*-3)) for s in(-1,1)]
        if style=='tail': r.box('head',(0,60,9.4),(4,4,4),C(hair,'hair'),rot=(20,0,0)); r.box('head',(0,51,11),(3.6,17,3),C(hair,'hair',cut=4),rot=(-12,0,0))
        if beard: r.box('head',(0,46.6,-6.6),(9,5,4),C(beard,'hair',cut=3),rot=(6,0,0))
        if band: r.box('head',(0,57.6,-.2),(16.2,3.2,15.2),C(band,'cloth')); r.box('head',(6.5,55,8.6),(6,2.6,1),C(band,'cloth',cut=1),rot=(0,24,34)); r.box('head',(7.5,51.6,8.8),(2.6,8,1),C(band,'cloth',cut=2),rot=(12,0,-24))
    if hat=='satgat': r.cone('head',(0,72,0),17.5,13,C(hatc,'thatch'),under=C(mul(hatc,.55),'thatch')); r.box('head',(0,72.2,0),(3,2,3),C(mul(hatc,.8)))
    if hat=='wide': r.cone('head',(0,69,0),19,10,C(hatc,'thatch'),under=C(mul(hatc,.55),'thatch'))
    if hat=='gat': r.loft('head',[(60,0,31,31,9),(61.6,0,30,30,9)],C(hatc,'cloth')); r.loft('head',[(61.6,0,14.5,14.5,3.6),(72,0,12,12,3)],C(mul(hatc,1.15),'cloth')); r.loft('head',[(61.4,0,15.2,15.2,3.8),(63.4,0,15,15,3.8)],C(band or '#2a2226','cloth'))
    if hat=='hood':
        h=C(hatc,'cloth'); r.loft('head',[(45,1,19,17,4),(54,.6,18.6,18,4),(61,1.4,17,17.4,5),(65,3.4,10,11,3)],lambda i,k:C('#0f0d10') if k==0 and i<1 else h); r.box('head',(0,60.4,-8.2),(15,4,2),h,rot=(-14,0,0)); [r.box('head',(s*8.2,53,-7.4),(3,14,3),h,rot=(0,0,s*4)) for s in(-1,1)]; r.loft('chest',[(41,0,W+5,D+6,4),(48,0,13,11,3)],h)
    if helm:
        hm=C(helm,'metal'); hp=C(helm,'plate',line=ed); r.loft('head',[(56.4,0,17.6,17,3.4),(61.5,0,17,16.4,4),(65.4,.4,12,12,3.4),(67.4,.4,4,4,1)],hm); r.loft('head',[(55.6,-.2,18.6,18,3.6),(58.4,-.2,18.4,17.8,3.6)],C(ed,'metal')); r.box('head',(0,60.6,-8.4),(3,8,1.6),C(ed,'metal')); [r.box('head',(s*8.6,51,1.4),(1.8,9,12),hp,rot=(0,0,s*-14)) for s in(-1,1)]; r.box('head',(0,51,8.6),(16,9,1.8),hp,rot=(-16,0,0))
    if cape: r.bone('cape','chest',(0,45,D/2+.8),(7,0,0)); r.box('cape',(0,28,D/2+1.6),(W+5,36,1.4),C(cape,'cloth',cut=5)); r.box('chest',(0,45,0),(W+4,3.4,D+3.4),C(cape,'cloth'))
    for x,a,f,l,sn in((-1,'armR','foreR','legR','shinR'),(1,'armL','foreL','legL','shinL')):
        cx=x*(W/2+3.4); g=big*.5; r.bone(a,'chest',(x*(W/2+1.6),43,0)).bone(f,a,(cx,33,0)); U=rb() if not armor else C(robe,'cloth')
        if sleeve=='bare': r.loft(a,[(32.4,0,6.6+g,6.8+g),(44.6,0,7.6+g,8+g),(46,0,5,5.4)],sk,o=(cx,0,0)); r.loft(f,[(23,0,5.4+g,5.4+g),(31,0,7+g,7+g),(34,0,6.6+g,6.6+g)],sk,o=(cx,0,0))
        else:
            r.loft(a,[(32,0,7.6+g,8+g),(44.6,0,8+g,8.6+g),(46.4,0,5,5.6)],U,o=(cx,0,0))
            if sleeve=='short': r.loft(a,[(35,0,9.6+g,10+g),(41,0,8.6+g,9+g)],C(robe,'cloth',cut=4),o=(cx,0,0),caps=False); r.loft(f,[(23,0,5.4+g,5.4+g),(33.6,0,6.6+g,6.8+g)],sk,o=(cx,0,0))
            else: r.loft(f,[(24.4,0,6.2+g+flare*.8,6.4+g+flare,1.6),(33.6,0,7+g,7.4+g,1.6)],C(robe,'cloth',hem=trim) if not rag else C(robe,'cloth',cut=rag),o=(cx,0,0))
        r.box(f,(cx,22.6,0),(5.4+g,5,5.6+g),C(hands or skin)); r.box(f,(cx-x*2.4,23,-3),(1.8,3.4,2),C(hands or skin))
        if bracer: r.loft(f,[(24.6,0,7.2+g,7.4+g),(31,0,8+g,8.2+g)],C(bracer,'plate' if armor else 'leather',line=ed if armor else None),o=(cx,0,0))
        for i in range(pads): r.box(a,(cx+x*(1.2+i*.9),46-3.8*i,0),(10.4+g-i*.5,3.6,12+g-i*.6),ap,rot=(0,0,x*(16+13*i)))
        if spike and pads: [r.rod(a,(cx+x*(2+q*2),46.6-q*1.6,z),(cx+x*(5+q*3),52-q*2.2,z*1.2),2.4,C(spike,'metal'),w2=.3) for q,z in((0,-3),(0,3),(1.2,0))]
        lx=x*(4.4+big*.25); r.bone(l,'hip',(lx,23,0)).bone(sn,l,(lx,12.4,0))
        if legs:
            r.loft(l,[(11,0,7.4+g,8+g),(24,0,8.2+g,9.4+g)],pt,o=(lx,0,0)); r.loft(sn,[(3,.2,6+g,6.6+g),(12.6,0,7.2+g,7.8+g)],C(boots if foot=='tall' else pants if foot!='wrap' else '#cdbf9e','cloth' if foot!='tall' else 'leather'),o=(lx,0,0))
            if foot=='bare': r.box(sn,(lx,1.7,-1.6),(6.6+g,3.4,10+g),sk); r.box(sn,(lx,3.6,0),(7,2,7.4),C(pants,'cloth',cut=1))
            elif foot=='sandal': r.box(sn,(lx,.8,-1.4),(7.4,1.6,11),C('#a67c48','wood')); r.box(sn,(lx,2.6,-1),(6,2.4,9.4),sk); r.box(sn,(lx,3.4,-2),(6.6,1.4,2.4),C('#7a5a34')); r.loft(sn,[(5,0,7,7.6),(11,0,7.6,8.2)],C('#cdb98e','cloth'),o=(lx,0,0))
            else: r.box(sn,(lx,2,-1.4),(7.4+g,4,10.6+g),C(boots,'leather')); r.box(sn,(lx,.6,-1.6),(8+g,1.2,11.4+g),C(mul(boots,.6))); r.loft(sn,[(3.6,0,7.4+g,7.8+g),(9,0,8+g,8.4+g)],C(boots,'leather'),o=(lx,0,0))
            if armor and tasset: r.box(sn,(lx,9,-4.6-g*.5),(6.4+g,9,1.6),C(armor,'plate',line=ed),rot=(3,0,0)); r.box(sn,(lx,14,-5-g*.5),(6.8+g,4,2),C(ed,'metal'))
            if skirt: r.loft(l,[(24-skirt,0,W/2+flare,D+flare*1.6,2),(24.6,0,W/2+.8,D+.9,2)],C(robe,'cloth',cut=rag,hem=None if rag else trim,deco=deco),o=(x*(W/4+.2),0,0),caps=False)
            if tasset:
                t=C(armor,ak,line=ed); r.box(l,(x*(W/4+.6),24-tasset/2,-D/2-1.9),(W/2-.6,tasset,1.6),t,rot=(-9,0,0)); r.box(l,(x*(W/2+2.4),24-tasset/2,0),(1.6,tasset,D+1),t,rot=(0,0,x*-10)); r.box(l,(x*(W/4+.6),24-tasset/2,D/2+1.9),(W/2-.6,tasset,1.6),t,rot=(9,0,0))
    if not legs: r.loft('hip',[(4-hover*.3,3.4,W*.62,D*.8,2),(12,1.4,W*.9,D+1,3),(24.6,0,W,D+.8,2.6)],C(robe,'cloth',cut=9,deco=deco),caps=False)
    wx=-(W/2+3.4); r.wx=wx; r.wl=-wx; r.bone('weapon','foreR',(wx,22.6,0)).bone('weaponL','foreL',(-wx,22.6,0)); r.W,r.D,r.big=W,D,big
    if extra: extra(r)
    r.anims=anims or manim(hold,hover,**anim)
    if hover: lift(r,hover)
    (reg if reg is not None else RIGS)[n]=r; return r
RIGS={}
# ───────── 무기. 손에서 앞(-z)으로 뻗는다. s=-1 오른손, 1 왼손
WOOD=lambda c='#6e4a2c':C(c,'wood'); IRON=lambda c='#a9b0b4',**k:C(c,'plate',**k)
def hand(r,s=-1): return ('weapon' if s<0 else 'weaponL'),(r.wx if s<0 else r.wl),22.6
def saber(r,s=-1,L=26,h=5,c='#9aa0a4',rust=None,grip='#4a3324',gold='#6a6660',curve=2.5,tip=5):
    b,x,y=hand(r,s); r.rod(b,(x,y,6),(x,y,-5),2.4,C(grip,'leather')); r.box(b,(x,y,-5.6),(4,5.4,1.4),C(gold,'metal')); z=-6; m=IRON(c,deco=patch(rust,1.2,2) if rust else None); slab(r,b,[(z,y+h*.45),(z-L*.55,y+h*.5+curve*.3),(z-L,y+h*.5+curve),(z-L-tip*.5,y+h*.5+curve+1),(z-L+tip*.3,y-h*.25+curve*.6),(z-L*.6,y-h*.55),(z,y-h*.5)],x,1.2,m)
def jian(r,s=-1,L=30,h=3.2,c='#c6ccd0',gold='#c49a48',grip='#33261e',curve=1.6): 
    b,x,y=hand(r,s); r.rod(b,(x,y,7),(x,y,-5),2.2,C(grip,'cloth')); r.box(b,(x,y,-5.6),(4.6,4.6,1.4),C(gold,'metal')); r.box(b,(x,y,7.4),(2.8,2.8,1.6),C(gold,'metal')); z=-6; slab(r,b,[(z,y+h*.5),(z-L*.6,y+h*.5+curve*.4),(z-L,y+h*.4+curve),(z-L-2,y+h*.2+curve*1.2),(z-L*.6,y-h*.5+curve*.2),(z,y-h*.5)],x,1,IRON(c))
def pole(r,s=-1,z0=20,z1=-44,c='#6e4a2c',w=2.2): b,x,y=hand(r,s); r.rod(b,(x,y,z0),(x,y,z1),w,WOOD(c),c=.3); return b,x,y,z1
def spearhead(r,b,x,y,z,L=12,h=6,c='#b4bbbf',tassel='#8e2f23',ck='plate'):
    slab(r,b,[(z,y+1.2),(z-L*.3,y+h/2),(z-L,y),(z-L*.3,y-h/2),(z,y-1.2)],x,1.4,C(c,ck))
    if tassel: r.box(b,(x,y,z+2),(3.6,3.6,2.4),C(tassel,'cloth')); r.box(b,(x,y-3.6,z+3),(2,6,2),C(tassel,'hair',cut=3),rot=(20,0,0))
def axehead(r,b,x,y,z,w=12,h=16,c='#a3a9ad',back=5): slab(r,b,[(z+2.5,y+1),(z+w*.42,y+h*.72),(z-w*.1,y+h*.86),(z-w*.6,y+h*.74),(z-2.5,y+1)],x,1.6,IRON(c)); slab(r,b,[(z+2.5,y-1),(z+2.5,y-back),(z-2.5,y-back),(z-2.5,y-1)],x,2.4,IRON(mul(c,.8))); r.box(b,(x,y,z),(3.4,4.4,6),C(mul(c,.7),'metal'))
def quiver(r,c='#7a5230',fl='#e6dcc4'): r.box('chest',(5,40,r.D/2+4),(6,18,5),C(c,'leather'),rot=(0,0,24)); [r.rod('chest',(9+i*1.6,47,r.D/2+3+i%2*2),(11+i*1.8,54,r.D/2+3+i%2*2),1,WOOD('#a5824e')) or r.box('chest',(11+i*1.8,53,r.D/2+3+i%2*2),(2.4,4,1),C(fl)) for i in range(3)]; r.box('chest',(0,37,0),(2.4,26,r.D+2.6),C(c,'leather'),rot=(0,0,32))
def bow(r,c='#7a4f2c',c2=None,tip='#c2c8cc',ck='wood',L=26,shaft='#8a6238'):
    r.bone('bow','foreL',(r.wl,22.6,0)); x,y=r.wl,20.6; m=C(c,ck); P=[(0,0),(-9,1.4),(-18,7),(-23,14),(-27,13)]
    for s in(-1,1): r.chain('bow',[(x,y+b*L/26,a*s*L/26) for a,b in P],[2.8,2.8,2.4,1.8,1.4],m,d=None)
    r.box('bow',(x,y,0),(3.2,3.2,7),C(c2 or mul(c,.7),'leather')); [r.rod('bow',(x,y+13*L/26,s*27*L/26),(x,y+18,0),.6,C('#dcd2b8')) for s in(-1,1)]
    r.rod('bow',(x,y+18,0),(x,y-10,0),1.1,WOOD(shaft)); r.rod('bow',(x,y-10,0),(x,y-15,0),3.4,C(tip,'plate'),w2=.3); [r.box('bow',(x,y+16,z),(1,4,1.6),C('#e6dcc4')) for z in(-1.4,1.4)]
def lampart(r,b,x,y,z,s=1.0,frame='#5a4028',lit='#ffd982',bot=1):
    """들고 다니는 등: (x,y,z)가 고리 자리, 아래로 매달린다."""
    r.rod(b,(x,y,z),(x,y-3*s,z),1,C(frame,'metal')); r.loft(b,[(y-6*s,z,9*s,9*s),(y-3*s,z,3*s,3*s)],C(frame,'metal'),o=(x,0,0)); r.box(b,(x,y-10.5*s,z),(6.4*s,9*s,6.4*s),C(lit),glow=True); [r.box(b,(x+i*3.4*s,y-10.5*s,z+k*3.4*s),(1.2,9*s,1.2),C(frame,'wood')) for i in(-1,1) for k in(-1,1)]; r.box(b,(x,y-15.6*s,z),(9*s,1.6,9*s),C(frame,'metal'))
# ───────── 네발짐승
from gen_human import beast_anims
def fang(r,b,x,y,z,h=3,c='#f0e6cf',w=1.4,dz=0): r.rod(b,(x,y,z),(x,y-h,z+dz),w,C(c),w2=.3)
def maw(r,y,z,w,h,l,c,teeth=2,tongue=True,inner='#7c2f2c'):
    """아래턱. 입안과 이를 함께 만든다."""
    r.loft('jaw',[(z-l,y,w*.72,h*.8),(z-l*.3,y,w*.95,h),(z+2,y,w*.9,h)],C(c[0],c[1]),axis='z'); r.box('jaw',(0,y+h/2,z-l*.45),(w*.62,.8,l*.95),C(inner)); 
    if tongue: r.box('jaw',(0,y+h/2+.7,z-l*.5),(w*.34,.9,l*.8),C('#c4605a'))
    for i in range(teeth):
        for s in(-1,1): r.rod('jaw',(s*w*.36,y+h*.3,z-l+1.6+i*l*.8/max(1,teeth)),(s*w*.36,y+h*.3+2.6,z-l+1.4+i*l*.8/max(1,teeth)),1.3,C('#f0e6cf'),w2=.3)
def quad(n,fur='#7c7466',belly=None,dark=None,scale=1.0,L=34,H=17,W=14,B=15,hip=(.86,.88),hump=0,sag=0,neck=(4,5),head=(12,11,11),snout=(6,6,8,0),ears=('point',4,8),eye='#e6b23c',legw=5.2,sock=None,claw='#2a2420',tail=None,tails=1,mane=None,deco=None,kind='fur',extra=None,teeth=2,gape=6,pose=0,fr=1.0,anims=None,snoutc=None,toes=True,**an):
    r=Form(n,scale); dark=dark or mul(fur,.62); belly=belly or mix(fur,'#e8dcc6',.45); m=C(fur,kind,deco=deco); bm=C(belly,kind); cy=H+B/2
    r.bone('hip','root',(0,cy,L*.3)).bone('chest','hip',(0,cy,0))
    pick=lambda i,k:bm if k in(4,) else m
    r.loft('chest',[(-L/2-1,cy+1,W*.62,B*.66),(-L/2+5,cy+hump*.6,W,B+hump*.8),(-L*.12,cy+hump*.5-sag,W*.97,B+hump*.6),(2,cy-sag*.5,W*.92,B*.95),(L*.13,cy-sag*.4,W*.84,B*.84),(L*.27,cy,W*.6,B*.6)],m,axis='z'); r.loft('hip',[(-L*.26,cy+hump*.3-sag*.6,W*.62,B*.62),(-L*.12,cy+hump*.2-sag*.6,W*.82,B*.82),(0,cy-sag*.5,W*.9,B*.93),(L*.3,cy,W*hip[0],B*hip[1]),(L/2-1,cy+.6,W*hip[0]*.9,B*hip[1]*.86),(L/2+1.6,cy+1,W*.5,B*.5)],m,axis='z')
    r.box('chest',(0,H+.4-sag,-L*.18),(W*.62,1.6,L*.56),bm); r.box('hip',(0,H+1,L*.2),(W*.5,1.4,L*.3),bm)
    hx0,hy,hz=0,cy+B*.3+hump*.5+neck[1],-L/2-neck[0]; hw,hh,hd=head; r.bone('head','chest',(0,hy-2,hz+3)); r.rod('chest',(0,cy+B*.12,-L/2+4),(0,hy-1,hz+1),max(6,W*.62),m,w2=hw*.78,c=.45)
    r.loft('head',[(hz-hd+2,hy-.6,hw*.74,hh*.74),(hz-hd*.6,hy,hw,hh),(hz,hy,hw*.98,hh*.98),(hz+2.6,hy-.4,hw*.7,hh*.7)],m,axis='z'); sw,sh,sl,dr=snout; z0=hz-hd+3; sm=C(snoutc or mix(fur,belly,.5),kind); up=sh*.66
    r.loft('head',[(z0-sl,hy-hh*.16-dr+.4,sw*.74,up*.84),(z0-sl*.35,hy-hh*.12-dr*.5,sw*.94,up*1.02),(z0,hy-hh*.06,sw*1.1,up*1.2)],sm,axis='z'); r.box('head',(0,hy-hh*.16-dr+up*.34,z0-sl-.4),(sw*.5,2.2,1.8),C('#1e1714')); jy=hy-hh*.16-dr*.8-up*.5-sh*.12; r.bone('jaw','head',(0,jy+.6,z0-.6)); r.bones['jaw']['rot']=(gape,0,0)
    maw(r,jy,z0,sw*.9,sh*.36,sl*.92,(mul(snoutc or mix(fur,belly,.6),.95),kind),teeth); [fang(r,'head',s*sw*.34,jy+1.4,z0-sl+1.6,2.8) for s in(-1,1)]
    for s in(-1,1):
        r.box('head',(s*hw*.4,hy+hh*.12,hz-hd*.66),(2.4,2.6,3.6),C('#17120f')); r.box('head',(s*hw*.42,hy+hh*.1,hz-hd*.72),(2.2,1.7,2),C(eye),glow=True); r.box('head',(s*hw*.36,hy+hh*.29,hz-hd*.72),(4,1.3,4),C(dark),rot=(10,0,s*-16))
        k,ew,eh=ears[:3]; ex=s*hw*.34; ez=hz-hd*.12
        if k=='point': r.loft('head',[(0,0,ew,2.4,.6),(eh*.5,0,ew*.8,2,.5),(eh,0,.6,.6,.2)],C(dark if len(ears)<4 else ears[3],'hair'),o=(ex,hy+hh*.42,ez),rot=(-6,s*-14,s*14)); r.box('head',(ex+s*.6,hy+hh*.42+eh*.36,ez-1.3),(ew*.45,eh*.5,.8),C('#c99a86'),rot=(-6,s*-14,s*14))
        if k=='round': r.loft('head',[(0,0,ew*.8,2.2),(eh*.6,0,ew,2.2),(eh,0,ew*.6,1.6)],C(dark if len(ears)<4 else ears[3],kind),o=(ex,hy+hh*.42,ez),rot=(0,s*-10,s*16)); r.box('head',(ex+s*.6,hy+hh*.42+eh*.5,ez-1.3),(ew*.5,eh*.5,.8),C('#b98a7a'),rot=(0,s*-10,s*16))
        if k=='side': r.loft('head',[(0,0,ew*.6,2.2),(eh*.5,0,ew,2),(eh,0,1.4,1)],C(dark if len(ears)<4 else ears[3],kind),o=(s*hw*.46,hy+hh*.3,ez),rot=(0,0,s*(78)))
    lw=legw
    for nn,x,z in(('legFR',-1,-1),('legFL',1,-1),('legBR',-1,1),('legBL',1,1)):
        f=z<0; px=x*(W/2-lw*.42); pz=-L/2+lw*.7+3 if f else L/2-lw*.6-1.6; par='chest' if f else 'hip'; k=1.0 if f else 1.25; r.bone(nn,par,(px,H+3,pz)).bone(nn+'2',nn,(px,H*.5,pz+(0 if f else 1.4))); q=C(sock or mul(fur,.86),kind); lm=C(fur,kind,deco=deco)
        r.loft(nn,[(H*.44,(0 if f else 1.6),lw*fr,lw*fr*1.1),(H*.8,0,lw*1.15,lw*1.35*k),(H+B*.42,(-.6 if f else .4),lw*1.05,lw*1.7*k),(H+B*.6,0,lw*.6,lw)],lm,o=(px,0,pz)); r.loft(nn+'2',[(1.6,(-.2 if f else .4),lw*.86*fr,lw*.9*fr),(H*.5,(0 if f else 1.4),lw*fr,lw*1.06*fr)],q,o=(px,0,pz)); r.box(nn+'2',(px,1.5,pz-1.5),(lw*1.14*fr,3,lw*1.5*fr),q)
        if toes: [r.box(nn+'2',(px+i*lw*.34*fr,.8,pz-1.5-lw*.8*fr),(1.3,1.6,1.8),C(claw)) for i in(-1,0,1)]
    g=dict(cy=cy,hy=hy,hz=hz,hh=hh,hw=hw,hd=hd,L=L,H=H,W=W,B=B,sl=sl,z0=z0,jy=jy,sw=sw,m=m,bm=bm,ty=cy+B*.3,tz=L/2)
    if tail: tail(r,g)
    if mane: mane(r,g)
    if extra: extra(r,g)
    a=beast_anims(tails)
    if pose: a['idle']={**a['idle'],'b':{**a['idle']['b'],'head':K((0,pose,0,0),(20,pose+4,8,0),(40,pose,0,0))}}
    r.anims={**a,**an} if not anims else {**a,**anims}; r.g=g; RIGS[n]=r; return r
def tailfn(ws,ls,c,rot=(-26,-18),tip=None,kind='fur',deco=None,fan=1,spread=26,glow=False):
    """마디 둘짜리 꼬리. fan이 여럿이면 부채처럼 편다."""
    def f(r,g):
        for i in range(fan):
            a=(i-(fan-1)/2)*spread; t=f'tail{i or ""}'; y,z=g['ty'],g['tz']; r.bone(t,'hip',(0,y,z),(rot[0]+abs(a)*.12,a,0)).bone(t+'b',t,(0,y,z+ls[0]),(rot[1],0,0)); w0,w1,w2,w3=ws; m0,m1=C(c,kind,deco=deco),C(tip or c,kind,deco=deco)
            r.loft(t,[(z-1.5,y,w0,w0),(z+ls[0]*.55,y,(w0+w1)*.55,(w0+w1)*.55),(z+ls[0]+.5,y,w1,w1)],m0,axis='z'); r.loft(t+'b',[(z+ls[0]-.5,y,w1,w1),(z+ls[0]+ls[1]*.45,y,w2,w2),(z+ls[0]+ls[1],y,w3,w3)],m1,axis='z',glow=glow)
    return f
def ruff(cols,n=18,size=(4.5,8,1.6),back=2):
    """목둘레와 어깨에 겹겹이 선 털이나 잎."""
    def f(r,g):
        for j in range(back):
            for i in range(n//back):
                a=(i/(n//back-1)-.5)*250; R=g['W']*.5+1; x=math.sin(math.radians(a))*R; y=g['cy']+math.cos(math.radians(a))*g['B']*.5; r.box('chest',(x,y,-g['L']/2+3.5+j*6),size,C(cols[(i+j)%len(cols)],'hair',cut=3) if len(size)<4 else C(cols[(i+j)%len(cols)],'hair'),rot=(-52,0,a))
    return f
def spine(c,n=8,h=6,z0=None,b='chest',kind='hair',w=2,glow=False,taper=1):
    def f(r,g):
        for i in range(n):
            t=i/(n-1); z=-g['L']/2+2+t*(g['L']-4); bb='chest' if z<1 else 'hip'; q=h*(1-.5*abs(t*2-1)*taper); r.rod(bb,(0,g['cy']+g['B']*.44,z),(0,g['cy']+g['B']*.44+q,z+q*.55),w*1.5,C(c,kind),d=w*2.2,w2=.5,glow=glow)
    return f
def all_(*fs): return lambda r,g:[f(r,g) for f in fs]
# ───────── 새
def bird(n,body='#1d222c',belly='#e8e6e0',wing=('#1d222c','#e6e4de'),beak='#2a2a2e',eye='#f0f0f0',leg='#3a3230',tailc=None,scale=1.0,hover=30,span=1.0,tail=16,hook=0,ruffc=None,extra=None,headc=None,feat=7,bw=11,tip=None,glowe=True,**an):
    r=Form(n,scale); y=hover; bm=C(body,'feather'); hc=C(headc or body,'feather'); r.bone('hip','root',(0,y,0)).bone('chest','hip',(0,y,0))
    r.loft('chest',[(-10,y+3.4,bw*.6,bw*.66),(-5,y+1.4,bw*.95,bw*1.05),(3,y,bw,bw*.98),(10,y,bw*.62,bw*.6),(14,y+.6,bw*.36,bw*.3)],lambda i,k:C(belly,'feather') if k in(3,4,5) and i<3 or k==8 else bm,axis='z')
    r.bone('head','chest',(0,y+5,-8)); r.loft('head',[(-17.5,y+7.6,5.6,5.4),(-14.5,y+8.4,8.4,8.2),(-10,y+8,8.6,8.4),(-6.6,y+5.6,6.6,6.6)],hc,axis='z'); bk=C(beak,'metal'); r.bone('jaw','head',(0,y+6,-16.6)); slab(r,'head',[(-16.6,y+9.4),(-21.5,y+8.8),(-25.5,y+6.6-hook),(-24,y+6.8-hook*.4),(-16.6,y+6.4)],0,3,bk); slab(r,'jaw',[(-16.6,y+6.2),(-23.4,y+6),(-16.6,y+4.8)],0,2.4,C(mul(beak,.8),'metal')); r.bones['jaw']['rot']=(8,0,0)
    for s in(-1,1): r.box('head',(s*3.9,y+9.2,-14.6),(1.6,2.2,2.4),C(eye),glow=glowe); r.box('head',(s*3.7,y+10.8,-14.4),(2.6,1.2,4.4),C(mul(headc or body,.6)),rot=(14,0,s*-12))
    if ruffc: [r.box('chest',(math.sin(a)*5,y+3+math.cos(a)*5,-7.4),(3.4,6,1.4),C(ruffc,'feather',cut=2),rot=(-66,0,math.degrees(a))) for a in [i*math.tau/9 for i in range(9)]]
    c1,c2=wing
    for s,S in((-1,'R'),(1,'L')):
        w,w2='wing'+S,'wing'+S+'2'; j=13*span; r.bone(w,'chest',(s*bw*.4,y+4,-4),(0,0,s*-30)).bone(w2,w,(s*(bw*.4+j),y+4,-5),(0,0,s*-14)); x0=s*bw*.4; r.rod(w,(x0,y+4,-4),(x0+s*j,y+4,-5),4.2,bm,w2=3.4); r.rod(w2,(x0+s*j,y+4,-5),(x0+s*(j+11*span),y+4,-2),3.2,bm,w2=1.6)
        for i in range(4): x=x0+s*(1.6+i*j/3.6); r.box(w,(x,y+3.6,3.6),(4.2,1,15),C(c1 if i%2 else mul(c1,1.12),'feather'),rot=(0,s*(4+i*4),0),piv=(x,y+3.6,-3.6)); r.box(w,(x,y+4.7,-.2),(4.2,1,8),C(c2 if i%3 else mix(c1,c2,.5),'feather'),rot=(0,s*(6+i*4),0),piv=(x,y+4.7,-3.6))
        for i in range(feat): t=i/(feat-1); x=x0+s*(j+1+t*9*span); l=(17+9*math.sin(t*2.4))*span; r.box(w2,(x,y+3.4+i*.08,-4+t*2+l/2),(3.4,1,l),C(c1 if not tip or i%2 else tip,'feather'),rot=(0,s*(16+t*62),0),piv=(x,y+3.4,-4+t*2)); r.box(w2,(x,y+4.5+i*.08,-4+t*2+l*.26),(3.2,1,l*.52),C(c2,'feather'),rot=(0,s*(16+t*62),0),piv=(x,y+4.5,-4+t*2))
        g='leg'+S; r.bone(g,'chest',(s*2.8,y-3.6,4),(0,0,0)); r.rod(g,(s*2.8,y-3,3),(s*3,y-8,4),4.2,bm,w2=2.4); r.rod(g,(s*3,y-8,4),(s*3,y-12,3),1.6,C(leg)); [r.rod(g,(s*3,y-12,3),(s*3+a*3,y-13.4,3+b*4),1.3,C(leg),w2=.5) for a,b in((-.8,-1),(0,-1.2),(.8,-1),(0,.9))]
    r.bone('tail','chest',(0,y+.6,13)); [r.box('tail',(0,y+.6+abs(a)*.02,13+tail/2),(3.6,1,tail),C((tailc or c1) if i%2 else mul(tailc or c1,1.14),'feather'),rot=(8,a,0),piv=(0,y+.6,13)) for i,a in enumerate((-26,-15,-5,5,15,26))]
    if extra: extra(r,y)
    r.anims=bird_anims(**an); RIGS[n]=r; return r
def flap(a,b,n=1,ln=12,s=-1,t0=0): return [(t0+ln*i/(2*n),0,0,s*(a if i%2==0 else b)) for i in range(2*n+1)]
def bird_anims(**an):
    W=lambda a,b,n,ln:dict(wingR=flap(a,b,n,ln,1),wingL=flap(a,b,n,ln,-1),wingR2=flap(-a*.5,b*-.9,n,ln,1),wingL2=flap(-a*.5,b*-.9,n,ln,-1))
    P=lambda k:dict(wingR=[(t,x,y,-z) for t,x,y,z in k],wingL=[(t,x,-y,z) for t,x,y,z in k])
    return {**dict(idle=A(1,24,hip=[(0,-24,0,0,0,0,0),(6,-24,0,0,0,2.4,0),(12,-24,0,0,0,0,0),(18,-24,0,0,0,2.4,0),(24,-24,0,0,0,0,0)],head=[(0,20,0,0),(12,24,12,0),(24,20,0,0)],legR=[(0,20,0,0),(24,20,0,0)],legL=[(0,20,0,0),(24,20,0,0)],tail=[(0,-10,0,0),(12,-16,0,0),(24,-10,0,0)],**W(-24,34,2,24)),
     walk=A(1,22,hip=[(0,-4,0,-5,0,0,0),(11,-4,0,5,0,3,0),(22,-4,0,-5,0,0,0)],legR=[(0,64,0,0),(22,64,0,0)],legL=[(0,64,0,0),(22,64,0,0)],**W(-18,30,2,22)),
     bite=A(0,2,hip=[(0,-24,0,0,0,0,0),(.8,-50,0,0,0,7,8),(1,-46,0,0,0,7,9),(1.14,34,0,0,0,-8,-16),(1.5,10,0,0,0,-6,-10),(2,-24,0,0,0,0,0)],jaw=[(0,0,0,0),(1,34,0,0),(1.16,0,0,0),(2,0,0,0)],**P([(0,0,0,0),(1,0,0,46),(1.15,0,-24,-40),(2,0,0,0)])),
     swoop=A(0,2,hip=[(0,-24,0,0,0,0,0),(.9,-40,0,0,0,18,8),(1,-10,0,0,0,18,6),(1.15,30,0,0,0,-12,-6),(1.5,0,0,0,0,-10,0),(2,-24,0,0,0,0,0)],legR=[(0,20,0,0),(1,70,0,0),(1.12,-50,0,0),(1.5,-30,0,0),(2,20,0,0)],legL=[(0,20,0,0),(1,70,0,0),(1.12,-50,0,0),(1.5,-30,0,0),(2,20,0,0)],**P([(0,0,0,0),(1,0,0,58),(1.12,0,-52,20),(1.45,0,-40,24),(2,0,0,0)])),
     feathers=A(0,2,hip=[(0,-24,0,0,0,0,0),(1,-60,0,0,0,6,4),(1.1,-14,0,0,0,2,-4),(1.6,-20,0,0,0,2,-2),(2,-24,0,0,0,0,0)],**P([(0,0,0,0),(1,0,24,52),(1.1,0,-36,-34),(1.35,0,20,40),(1.5,0,-36,-30),(2,0,0,0)])),
     screech=A(0,2,hip=[(0,-24,0,0,0,0,0),(1,-46,0,0,0,5,3),(1.7,-44,0,0,0,5,3),(2,-24,0,0,0,0,0)],head=[(0,20,0,0),(1,50,0,0),(1.1,-10,0,0),(1.7,-14,0,0),(2,20,0,0)],jaw=[(0,0,0,0),(1,0,0,0),(1.1,46,0,0),(1.7,44,0,0),(2,0,0,0)],**P([(0,0,0,0),(1,0,0,40),(1.7,0,0,44),(2,0,0,0)])),
     stagger=A(0,10,hip=[(0,-24,0,0),(2,-60,20,24),(10,-24,0,0)],**P([(0,0,0,0),(2,0,0,-40),(10,0,0,0)])),down=A(1,40,hip=[(0,0,0,18,0,-19,0),(20,0,0,22,0,-19,0),(40,0,0,18,0,-19,0)],**P([(0,0,0,-34),(20,0,0,-24),(40,0,0,-34)])),
     death=A(0,20,hip=[(0,-24,0,0,0,0,0),(6,-60,40,30,0,3,0),(16,20,160,150,0,-20,0),(20,0,170,176,0,-20,0)],**P([(0,0,0,0),(6,0,0,40),(16,0,0,-50),(20,0,0,-40)]))),**an}
# ───────── 여러 몹이 함께 쓰는 조각
def strip(r,c='#cdb98e'):
    for f in('foreR','foreL'): x=r.wx if f=='foreR' else r.wl; r.loft(f,[(24.5,0,7,7.2),(31,0,7.8,8)],C(c,'cloth',deco=hoops(mul(c,.72),3)),o=(x,0,0))
def mask_cloth(c): return lambda r:(r.box('head',(0,48.6,-1),(16.2,7,15),C(c,'cloth',cut=1)),r.box('head',(0,44.4,-5),(12,6,7),C(c,'cloth',cut=3),rot=(10,0,0)))
def club(r): b,x,y=hand(r); r.rod(b,(x,y,8),(x,y,-10),2.6,WOOD('#7a5232'),c=.3); r.loft(b,[(-34,y,8,8),(-31,y,9,9),(-18,y,6.4,6.4),(-8,y,3,3)],C('#8a5c34','wood'),axis='z',o=(x,0,0)); r.box(b,(x,y,8.4),(4,4,2),WOOD('#5a3a22'))
def horn(r,b,s,p,steps,ws,c='#d9cba8',tip='#5a4a3a'):
    P=[V(p)]; 
    for d in steps: P.append(P[-1]+V(s*d[0],d[1],d[2]))
    for i in range(len(P)-1): r.rod(b,P[i],P[i+1],ws[i],C(c if i<len(P)-2 else mix(c,tip,.45),'bone'),w2=ws[i+1],c=.4)
def rope(r,g):
    t=C('#c9a866','thatch'); z=g['z0']-3; r.loft('head',[(z-1.4,g['hy']-2.6,12.6,11.4),(z+.6,g['hy']-2.4,13,11.8)],t,axis='z',caps=False); r.loft('chest',[(-g['L']/2-1.4,g['cy']+2,15.6,16),(-g['L']/2+1,g['cy']+2,17.4,18)],t,axis='z',caps=False); [r.rod('head',(s*6.4,g['hy']-2,z),(s*7.4,g['hy']+5,g['hz']-2),1.6,t) for s in(-1,1)]; r.rod('head',(5,g['hy']-7,z),(9,g['hy']-15,z+4),1.6,t)
# ───────── 뱀·지네·거머리: 마디가 이어진 몸. 앞을 치켜든 자세는 gen_human의 뱀 동작을 쓴다
from gen_human import serpent_anims
def worm(n,c,c2,belly,scale=1.0,N=13,w=14,L=11,kind='scale',head=None,seg=None,taper=.62,deco=None,prof=None,lift=None,**an):
    r=Form(n,scale); y=w/2; m=C(c,kind,c2,deco=deco); bm=C(belly,kind,mul(belly,.86))
    for i in range(N):
        k=(1-max(0,i-N*.45)/(N*taper)) if not prof else prof(i); k2=(1-max(0,i+1-N*.45)/(N*taper)) if not prof else prof(i+1); q,q2=max(2,w*k),max(1.6,w*k2); z=i*L-L*2; b=f's{i}'; r.bone(b,f's{i-1}' if i else 'root',(0,y,z)); r.loft(b,[(z-1,y,q*.96,q*.96),(z+L*.5,y,(q+q2)*.5*1.04,(q+q2)*.5*1.04),(z+L+1,y,q2*.96,q2*.96)],lambda a,k_:bm if k_ in(4,) else m,axis='z'); r.box(b,(0,y-(q+q2)/4-.3,z+L/2),(max(1,int((q+q2)*.32)),1,L+1),bm)
        if seg: seg(r,b,i,z,q,y,k)
    r.bone('head','s0',(0,y,-L*2)).bone('jaw','head',(0,y-2,-L*2-3)); head(r,y,-L*2); r.anims={**serpent_anims(N,L),**an}; RIGS[n]=r; return r
def viper(c,c2,belly,eye='#e8a020',big=1.0,horns=None,hood=0,glow=False):
    def f(r,y,z):
        g=big; m=C(c,'scale',c2); r.loft('head',[(z-20*g,y+1*g,6*g,5*g),(z-14*g,y+2*g,11*g,8*g),(z-5*g,y+3*g,16*g,10*g),(z+2,y,11*g,10*g)],m,axis='z'); r.loft('jaw',[(z-18*g,y-3.4*g,5*g,2.4*g),(z-6*g,y-3*g,12*g,3.4*g),(z+1,y-2*g,10*g,4*g)],C(belly,'scale'),axis='z'); r.box('jaw',(0,y-1.2*g,z-10*g),(7*g,.8,14*g),C('#a8484a')); r.bones['jaw']['rot']=(26,0,0)
        for s in(-1,1): fang(r,'head',s*2.6*g,y-.4*g,z-17*g,5*g,dz=1); r.box('head',(s*6.3*g,y+5*g,z-9*g),(2,3*g,4*g),C('#17120f')); r.box('head',(s*6.8*g,y+4.8*g,z-9.6*g),(1.8,2.2*g,2),C(eye),glow=True); r.box('head',(s*5.6*g,y+7.4*g,z-8.6*g),(4*g,1.6*g,7*g),C(mul(c,.7),'scale'),rot=(10,0,s*-14)); r.rod('jaw',(s*.4,y-.6*g,z-14*g),(s*2.4,y-2.4*g,z-25*g),1,C('#c23a3a'))
        if horns: horns(r,y,z)
    return f
# ───────── 떠도는 것
def drift(hover=26,amp=3,**an):
    """둥실 떠서 흔들리는 동작. 공격은 hip을 움직여 만든다."""
    H=lambda *k:[(t,a,b,c,x,hover+y,z) for t,a,b,c,x,y,z in k]
    return {**dict(idle=A(1,48,hip=H((0,0,0,0,0,0,0),(24,3,0,2,0,amp,0),(48,0,0,0,0,0,0))),walk=A(1,30,hip=H((0,12,0,-4,0,0,0),(15,16,0,4,0,amp,0),(30,12,0,-4,0,0,0))),
     spit=A(0,2,hip=H((0,0,0,0,0,0,0),(1,-26,0,0,0,4,7),(1.12,20,0,0,0,-1,-9),(1.6,14,0,0,0,0,-6),(2,0,0,0,0,0,0))),cast=A(0,2,hip=H((0,0,0,0,0,0,0),(1,-14,-180,0,0,8,0),(1.15,8,-360,0,0,-2,0),(1.6,6,-360,0,0,0,0),(2,0,-360,0,0,0,0))),
     bite=A(0,2,hip=H((0,0,0,0,0,0,0),(1,-24,0,0,0,6,10),(1.14,28,0,0,0,-8,-16),(2,0,0,0,0,0,0))),ring=A(0,2,hip=H((0,0,0,0,0,0,0),(.8,0,0,-26,0,6,0),(1,0,0,-30,0,7,0),(1.12,0,0,26,0,0,0),(1.4,0,0,-16,0,0,0),(1.7,0,0,8,0,0,0),(2,0,0,0,0,0,0))),
     stagger=A(0,10,hip=H((0,0,0,0,0,0,0),(2,-24,40,18,0,0,0),(10,0,0,0,0,0,0))),down=A(1,40,hip=[(0,0,0,24,0,3,0),(20,0,0,27,0,3,0),(40,0,0,24,0,3,0)]),death=A(0,20,hip=H((0,0,0,0,0,0,0),(8,0,200,20,0,6,0),(20,0,500,84,0,-hover+2,0)))),**an}
def ghost(r,b,y0,y1,w,d,c,cut=9,glow=False,deco=None,z=0): r.loft(b,[(y0,z+4,w*.45,d*.45),(y0+(y1-y0)*.45,z+1.4,w*.86,d*.86),(y1,z,w,d)],C(c,'cloth',cut=cut,deco=deco),caps=False,glow=glow)
def orbit(r,b0,n,R,y,art,size,glow=True,tilt=0,name='o',parent='hip',yv=0,spin=60):
    """몸 둘레를 도는 부적·조각."""
    r.bone(name,parent,(0,y,0))
    for i in range(n):
        a=i*360/n; q=math.radians(a); x,z=math.sin(q)*R,-math.cos(q)*R; yy=y+(yv*((i%2)*2-1)); 
        if callable(art) and art.__code__.co_argcount==2: r.plate(name,(x,yy,z),size,art,rot=(tilt*(1 if i%2 else -1),-a,0),glow=glow)
        else: art(r,name,x,yy,z,a,i)
    return {name:[(0,0,0,0),(spin,0,360,0)]}
# ───────── 다리 여럿
def crawl(r,n,h,reach,knee,mat,x0=6,z0=-10,dz=8,par='hip',w=3.4,w2=1.4,splay=14,foot=None,rows=None):
    """양쪽 n쌍 다리. 무릎이 솟았다가 땅을 짚는다. 걷는 동작 조각을 돌려준다."""
    wk={}; 
    for i in range(n):
        for s,S in((-1,'R'),(1,'L')):
            b=f'leg{S}{i}'; z=z0+i*dz; a=math.radians((i-(n-1)/2)*splay); kx,kz=s*(x0+reach*.45*math.cos(a)),z+reach*.45*math.sin(a); fx,fz=s*(x0+reach*math.cos(a)),z+reach*math.sin(a); r.bone(b,par,(s*x0,h,z)).bone(b+'2',b,(kx,knee,kz)); m=mat(i) if callable(mat) and not isinstance(mat,Mat) else mat
            r.rod(b,(s*x0,h,z),(kx,knee,kz),w,m,w2=w*.86,c=.35); r.box(b+'2',(kx,knee,kz),(w*1.15,w*1.15,w*1.15),m); mx,my,mz=kx+(fx-kx)*.72,knee*.42,kz+(fz-kz)*.72; r.rod(b+'2',(kx,knee,kz),(mx,my,mz),w*.86,m,w2=w*.62,c=.35); r.rod(b+'2',(mx,my,mz),(fx,.2,fz),w*.62,foot or m,w2=w2*.4)
            p=1 if (i+(s>0))%2 else -1; wk[b]=[(0,0,p*16,0),(4,0,0,s*-13 if p>0 else 0),(8,0,-p*16,0),(12,0,0,s*-13 if p<0 else 0),(16,0,p*16,0)]
    return wk
def bug_anims(wk,hip=None,**an):
    return {**dict(idle=A(1,40,hip=[(0,0,0,0,0,0,0),(20,0,0,0,0,1.2,0),(40,0,0,0,0,0,0)],head=[(0,0,0,0),(12,4,8,0),(28,-3,-6,0),(40,0,0,0)]),walk=A(1,16,**wk),
     bite=A(0,2,hip=[(0,0,0,0,0,0,0),(1,-16,0,0,0,3,8),(1.14,12,0,0,0,-2,-14),(2,0,0,0,0,0,0)],head=[(0,0,0,0),(1,-20,0,0),(1.14,14,0,0),(2,0,0,0)],jaw=[(0,0,0,0),(1,36,0,0),(1.15,0,0,0),(2,0,0,0)]),
     spit=A(0,2,hip=[(0,0,0,0,0,0,0),(1,22,0,0,0,2,3),(1.12,-14,0,0,0,0,-4),(2,0,0,0,0,0,0)],head=[(0,0,0,0),(1,-20,0,0),(1.12,10,0,0),(2,0,0,0)],jaw=[(0,0,0,0),(1.1,40,0,0),(2,0,0,0)]),
     pounce=A(0,2,root=[(0,0,0,0,0,0,0),(.6,0,0,0,0,-3,4),(.95,-16,0,0,0,9,0),(1.12,10,0,0,0,0,-3),(2,0,0,0,0,0,0)]),slam=A(0,2,hip=[(0,0,0,0,0,0,0),(1,-30,0,0,0,10,0),(1.12,6,0,0,0,-3,0),(2,0,0,0,0,0,0)]),
     roar=A(0,2,hip=[(0,0,0,0,0,0,0),(1,-20,0,0,0,4,0),(1.3,-22,5,0,0,4,0),(1.6,-20,-5,0,0,4,0),(2,0,0,0,0,0,0)],jaw=[(0,0,0,0),(1,46,0,0),(1.7,44,0,0),(2,0,0,0)]),
     stagger=A(0,10,hip=[(0,0,0,0),(2,-10,14,10),(10,0,0,0)]),down=A(1,40,root=[(0,0,0,14,0,-3,0),(20,0,0,17,0,-3,0),(40,0,0,14,0,-3,0)]),death=A(0,20,root=[(0,0,0,0,0,0,0),(8,-10,0,90,0,16,0),(20,0,0,180,0,20,0)])),**an}
# ───────── 등딱지
def turtle(n,skin,shell,rim,scale=1.0,claw='#4a4a44',eye='#1a1a18',top=None,kind='stone',sk='stone',deco=None,plates=None,**an):
    r=Form(n,scale); m=C(skin,sk,deco=deco); sh=C(shell,kind,deco=deco,line=rim if kind=='plate' else None); r.bone('hip','root',(0,14,8)).bone('chest','hip',(0,14,0)).bone('head','chest',(0,15,-16)).bone('jaw','head',(0,13,-24))
    r.loft('chest',[(7,0,28,34,8),(11,0,32,38,9)],C(mix(skin,'#c8a878',.4),sk)); r.loft('chest',[(10.6,0,40,46,12),(13.4,0,41,47,12)],C(rim,kind)); r.loft('chest',[(13.4,0,38,44,11),(19,0,33,38,10),(24.4,0,22,26,7),(27,0,12,14,4)],lambda i,k:sh)
    for i in range(8):                                        # 등딱지 골
        a=i*45+22.5; q=math.radians(a); P=[(19.6,22.4,13.6),(17.2,19.6,19.4),(11.6,13.6,24.8),(6.4,7.4,27.2)]
        for (x0,z0,y0),(x1,z1,y1) in zip(P,P[1:]): r.rod('chest',(math.sin(q)*x0,y0,-math.cos(q)*z0),(math.sin(q)*x1,y1,-math.cos(q)*z1),1.6,C(rim,kind))
    if plates: plates(r)
    r.rod('chest',(0,14,-15),(0,16,-22),9,m,w2=8,c=.4); r.loft('head',[(-33,16.6,8,8),(-28,17.6,11,11),(-21,17,10,10)],m,axis='z'); r.loft('jaw',[(-32,12.2,7,2.4),(-22,12.4,9,3)],C(mul(skin,.85),sk),axis='z'); r.box('jaw',(0,14,-27),(7,.8,9),C('#5a3a34'))
    for s in(-1,1): r.box('head',(s*5.2,19,-28.6),(1.8,3,3),C('#17140f')); r.box('head',(s*5.5,19,-29.2),(1.6,1.8,1.4),C(eye),glow=eye!='#1a1a18'); r.box('head',(s*4.8,21.2,-28.4),(2.6,1.2,4.6),C(mul(skin,.7),sk),rot=(8,0,s*-12))
    for nn,x,z in(('legFR',-1,-1),('legFL',1,-1),('legBR',-1,1),('legBL',1,1)): px,pz=x*17,z*17; r.bone(nn,'chest' if z<0 else 'hip',(x*14,12,z*14)).bone(nn+'2',nn,(px,6,pz)); r.rod(nn,(x*12,13,z*12),(px,5.6,pz),9,m,w2=8.4,c=.4); r.loft(nn+'2',[(0,0,9.4,10),(3,0,8.6,9),(7,0,8,8.4)],m,o=(px,0,pz)); [r.box(nn+'2',(px+i*2.8,1,pz-5.4),(2,2,2.6),C(claw)) for i in(-1,0,1)]
    r.bone('tail','hip',(0,12,20)); r.rod('tail',(0,12,20),(0,9,31),5,m,w2=1)
    if top: top(r)
    G=beast_anims(); hide=lambda t:dict(head=[(0,0,0,0,0,0,0),(t,0,0,0,0,0,12),(1.6,0,0,0,0,0,12),(2,0,0,0,0,0,0)]); lo=[(0,0,0,0,0,0,0),(.6,0,0,0,0,-6,0),(1.7,0,0,0,0,-6,0),(2,0,0,0,0,0,0)]
    w=G['walk']; wk={k:[[t*2,a*.55,*q] for t,a,*q in v] for k,v in w['b'].items() if k[:3]=='leg'}
    r.anims={**G,'walk':dict(loop=1,len=28,b={**wk,'chest':K((0,0,0,-2),(14,0,0,2),(28,0,0,-2))}),'shell':A(0,2,hip=lo,**hide(.6)),'slam':A(0,2,root=[(0,0,0,0,0,0,0),(1,-24,0,0,0,10,3),(1.12,4,0,0,0,-2,0),(2,0,0,0,0,0,0)]),'down':A(1,40,root=[(0,0,0,166,0,28,0),(20,0,0,172,0,28,0),(40,0,0,166,0,28,0)]),'death':A(0,22,root=[(0,0,0,0,0,0,0),(10,0,0,90,0,24,0),(22,0,0,180,0,28,0)]),**an}; RIGS[n]=r; return r
# ───────── 바위 거인
def golem(n,c,scale=1.0,c2=None,deco=None,kind='stone',head=None,W=26,D=16,arm=11,fist=13,leg=11,band=None,belt=None,chest=None,extra=None,joint=None,hold='claw',eye='#ffc84a',tone=None,**an):
    r=Form(n,scale); m=C(c,kind,c2,deco=deco); jm=C(joint or mul(c,.7),kind); r.bone('hip','root',(0,22,0)).bone('chest','hip',(0,25,0)).bone('head','chest',(0,52,-2)); r.W,r.D=W,D
    r.loft('hip',[(16,0,W*.5,D*.7),(20,0,W*.7,D*.86),(26,0,W*.62,D*.8)],C(belt or c,kind,deco=deco)); r.loft('chest',[(25,0,W*.62,D*.78),(31,0,W*.74,D*.92),(39,-.6,W*1.02,D*1.14),(48,0,W*1.06,D*1.1),(53,.6,W*.62,D*.8)],m)
    for s in(-1,1): r.box('chest',(s*W*.24,43,-D*.5),(W*.44,9,4),m,rot=(-6,0,s*-5)); r.box('chest',(s*W*.15,33.4,-D*.42),(W*.26,5,2.4),m); r.box('chest',(s*W*.15,28.2,-D*.38),(W*.24,4,2.2),m)
    if chest: chest(r)
    (head or gh(c,kind,deco,eye))(r)
    for x,a,f,l,sn in((-1,'armR','foreR','legR','shinR'),(1,'armL','foreL','legL','shinL')):
        cx=x*(W*.5+arm*.62); r.bone(a,'chest',(x*W*.5,48,0)).bone(f,a,(cx+x*1.6,31,0)); r.loft(a,[(-6.4,0,arm*1.1,arm*1.2),(-3,0,arm*1.36,arm*1.52),(3,0,arm*1.36,arm*1.52),(6.6,0,arm*.9,arm*1.0)],m,o=(cx,47,0),rot=(0,0,x*12)); r.loft(a,[(30,0,arm*.8,arm*.84),(42,0,arm*.92,arm*.98)],jm,o=(cx+x,0,0)); fx=cx+x*1.6
        r.loft(f,[(15,0,fist*.86,fist*.9),(20,0,fist*.98,fist*1.02),(29,0,arm*.98,arm*1.02),(32,0,arm*.78,arm*.8)],m,o=(fx,0,0)); r.box(f,(fx,11,0),(fist*.9,7,fist*.9),m); [r.box(f,(fx-x*fist*.1,8.6-i*0,-fist*.32+i*fist*.32),(fist*.8,4.4,fist*.28),m,rot=(0,0,x*14)) for i in range(3)]; r.box(f,(fx-x*fist*.44,11.6,-fist*.34),(3.4,6,3.6),m)
        if band: r.loft(f,[(23,0,arm*1.24,arm*1.28),(27,0,arm*1.24,arm*1.28)],C(band,'metal'),o=(fx,0,0))
        lx=x*W*.24; r.bone(l,'hip',(lx,20,0)).bone(sn,l,(lx,11,0)); r.loft(l,[(10,0,leg*.86,leg*.9),(21,0,leg*.96,leg*1.04)],jm,o=(lx+x,0,0)); r.loft(sn,[(3,0,leg*1.06,leg*1.12),(11.6,0,leg*.98,leg*1.04)],m,o=(lx+x,0,0)); r.box(sn,(lx+x,2.2,-1.6),(leg*1.2,4.4,leg*1.44),m); r.box(sn,(lx+x,11.4,-leg*.5),(leg*.74,5,2.4),m)
    r.wx=-(W*.5+arm*.62+1.6); r.wl=-r.wx; r.bone('weapon','foreR',(r.wx,11,0)).bone('weaponL','foreL',(r.wl,11,0))
    if extra: extra(r)
    h=dict(HOLD[hold]); h.pop('head',0)
    if hold=='claw': h=dict(armR=(-8,0,12),foreR=(-22,0,0),armL=(-8,0,-12),foreL=(-22,0,0),chest=(8,0,0))
    i,w=pin(**h); w.update(legR=K((0,-24,0,0),(18,22,0,0),(36,-24,0,0)),legL=K((0,22,0,0),(18,-24,0,0),(36,22,0,0)),shinR=K((0,4,0,0),(24,30,0,0),(36,4,0,0)),shinL=K((0,24,0,0),(6,30,0,0),(18,4,0,0),(36,24,0,0)),hip=K((0,0,0,-4,0,0,0),(9,0,0,0,0,2,0),(18,0,0,4,0,0,0),(27,0,0,0,0,2,0),(36,0,0,-4,0,0,0)))
    if hold=='claw': w['armR']=K((0,16,0,10),(18,-26,0,10),(36,16,0,10)); w['armL']=K((0,-26,0,-10),(18,16,0,-10),(36,-26,0,-10))
    for k in w:
        if w[k][-1][0]==22: w[k]=[[t*36/22,*q] for t,*q in w[k]]
    G={**BASE,'idle':dict(loop=1,len=64,b=i),'walk':dict(loop=1,len=36,b=w),'punch':A(0,2,chest=[(0,8,0,0),(1,-4,46,0),(1.12,18,-40,0),(1.5,16,-38,0),(2,8,0,0)],armR=[(0,-8,0,12),(1,-20,0,60),(1.12,-92,0,4),(1.5,-88,0,4),(2,-8,0,12)],foreR=[(0,-22,0,0),(1,-90,0,0),(1.12,0,0,0),(2,-22,0,0)],armL=[(0,-8,0,-12),(1,-50,0,-10),(1.12,20,0,-30),(2,-8,0,-12)],legL=[(0,0,0,0),(1.12,-34,0,0),(1.5,-32,0,0),(2,0,0,0)],shinL=[(0,0,0,0),(1.12,34,0,0),(2,0,0,0)])}
    r.anims={**G,**an}; RIGS[n]=r; return r
def gh(c,kind,deco,eye,w=14,h=15,d=13,brow=None):
    def f(r):
        m=C(c,kind,deco=deco); r.loft('head',[(47,-6,w*.8,d*.8),(50,-6,w,d),(58,-5.6,w*1.02,d*1.02),(61.6,-5,w*.8,d*.8)],m); z=-6-d*.5; r.box('head',(0,57.6,z-.6),(w*.96,3,2.6),C(brow or mul(c,1.12),kind),rot=(12,0,0)); r.box('head',(0,53,z-.8),(3,5,2.4),m); r.box('head',(0,49,z-.4),(w*.62,1.4,1),C(mul(c,.4))); r.box('head',(0,47.4,z+.2),(w*.66,3,3),m)
        for s in(-1,1): r.box('head',(s*w*.27,55,z-.2),(3.4,1.8,1),C(eye),glow=True)
    return f
