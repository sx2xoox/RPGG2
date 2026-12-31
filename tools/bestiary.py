"""열두 고을의 적 아흔여섯. 시안의 실루엣과 색을 그대로 옮긴다."""
from kit import *
def hornblow(r):
    saber(r,L=18,h=4.4,c='#a8aeb2'); b,x,y=hand(r,1); P=[(x,y+3,4),(x,y+1,-3),(x,y+3,-10),(x,y+9,-15)]; [r.rod(b,P[i],P[i+1],(2.4,3.8,5.6)[i],C(('#5a3c26','#c9ab6a','#dcc488')[i],'bone'),w2=(3.8,5.6,9.4)[i],c=.4) for i in range(3)]; r.box(b,(x,y+9.6,-15.4),(6,1,6),C('#3a2818'),rot=(-50,0,0)); r.box('chest',(0,37,0),(2.4,26,r.D+2.8),C('#5e3f28','leather'),rot=(0,0,-32)); r.box('chest',(7,28,-r.D/2-1.6),(5,5,3),C('#6e4a2c','leather'))
# ───────── 1 청하진
man('sandojeok',robe='#7c5238',trim='#5a3a28',under='#c9b48c',sash='#a5895c',pants='#54422f',foot='sandal',hair='#33231a',band='#c6b188',skirt=11,rag=4,sleeve='short',eyes='angry',W=16,extra=lambda r:(saber(r,rust='#9a5a34',c='#8f9498',L=22,h=5.4),mask_cloth('#cbb68c')(r),strip(r)))
man('mangnani',robe='#3b3330',trim='#2a2422',under='#c9b896',sash='#6a5238',pants='#5e4c38',boots='#5a3c26',hair='#4a3020',sleeve='bare',skirt=3,flare=1,eyes='angry',W=16,hold='shoulder',anims=None,extra=lambda r:(club(r),strip(r,'#8a6a48'),[r.box('legR' if s<0 else 'legL',(s*4.4+1,15,-4.7),(3,3,1),C('#a98a5c'),rot=(0,0,8)) for s in(-1,1)],r.box('chest',(0,37,-6),(6,16,1),C('#cbbb98','cloth'))))
quad('deuljwi','#6f6154','#c4a48c',scale=.62,L=30,H=9,W=17,B=17,hip=(1.06,1.08),neck=(1,-1),head=(13,12,12),snout=(8,8,11,1),ears=('round',8,8,'#7a6458'),eye='#241a16',legw=5,sock='#d49a8c',claw='#e8d8c8',teeth=0,gape=16,tail=tailfn((4,3,2.6,1.4),(20,26),'#cf8f84',rot=(26,40),kind='ring'),mane=spine('#544a40',9,5,w=2.4),extra=lambda r,g:([r.box('head',(s*1.4,g['jy']+1.2,g['z0']-g['sl']-.2),(2.2,4.4,1.2),C('#f2e6c2')) for s in(-1,1)],[r.rod('head',(s*3,g['hy']-2,g['z0']-g['sl']+2),(s*13,g['hy']-2+q*3,g['z0']-g['sl']+1),.6,C('#d8ccc0')) for s in(-1,1) for q in(-1,0,1)]))
bird('nonkkachi','#1b2230','#eceae4',('#1e2a3e','#dfe2e4'),tailc='#24503f',tail=20,scale=.95)
quad('hwangso','#a5602c','#c08a54',dark='#6e3a1a',scale=1.35,L=46,H=18,W=23,B=22,hump=3,sag=1,neck=(3,-3),head=(14,15,13),snout=(11,10,8,1.6),snoutc='#c8987c',ears=('side',6,9,'#8a4c22'),eye='#241612',legw=6.4,sock='#7a431e',teeth=0,gape=3,toes=False,tail=tailfn((3,2.4,5,2),(20,12),'#9a5828',rot=(-56,-14),tip='#3a2416',kind='hair'),mane=lambda r,g:[r.box('chest',(x,g['cy']+g['B']*.5+1,-g['L']/2+z),(7,6,6),C('#8a4c20' if (x+z)%2 else '#b46a30','hair',cut=2),rot=(20,x*4,x*3)) for x in(-6,0,6) for z in(1,7,13)],
 extra=lambda r,g:([horn(r,'head',s,(s*6,g['hy']+6,g['hz']-6),[(6,1,0),(5,6,-3),(1,7,-3)],[4.4,3.8,2.6,.5]) for s in(-1,1)],rope(r,g),[r.box(b+'2',(r.bones[b]['piv'][0],1.6,r.bones[b]['piv'][2]-1.4),(8,3.4,9),C('#2c2420')) for b in('legFR','legFL','legBR','legBL')],[r.box('head',(x,g['hy']+g['hh']*.52,g['hz']-6),(5,3,8),C('#b46a30','hair',cut=1),rot=(12,x*4,x*3)) for x in(-3,2)]))
def scare():
    r=man('heosuabi',robe='#c9a24a',trim='#8a6a2c',sash='#8a6a34',pants='#c09a44',hair='#a8822f',head=False,legs=False,sleeve='none',W=14,skirt=0,extra=None); r.q=[]; T=C('#cfa850','thatch',cut=4); T2=C('#c29a42','thatch'); w=WOOD('#6a4a2c')
    r.rod('hip',(0,0,0),(0,26,0),4,w,c=.3); r.loft('hip',[(8,0,18,14),(16,0,15,11),(25,0,9,8)],T); r.loft('chest',[(24,0,13,10),(34,0,16,12),(44,0,14,10),(47,0,6,6)],T2); r.loft('chest',[(26,0,14,11),(28.4,0,14,11)],C('#6e5228')); r.loft('chest',[(37,0,22,18),(46,0,8,8)],T,caps=False)
    r.loft('head',[(46,0,9,9),(49,0,14,13),(57,0,15,14),(61,0,12,12)],C('#d8b565','thatch')); [r.box('head',(s*3.5,54.6,-7),(3.4,2.6,1),C('#ffe27a'),glow=True) for s in(-1,1)]; [r.box('head',(x,50.6+(x%2)*.8,-6.8),(1.4,1.6,1),C('#4a3418')) for x in(-4,-2,0,2,4)]; r.box('head',(0,51,-6.7),(9,.8,1),C('#4a3418'))
    r.loft('head',[(59,0,34,34,10),(61,0,24,24,7),(62,0,16,16,4.6)],C('#c79f48','thatch',cut=2)); r.loft('head',[(61.4,0,15,15,4.4),(68,0,12,12,3.4)],C('#d2ab52','thatch')); r.loft('head',[(61.8,0,15.8,15.8,4.6),(64,0,15.4,15.4,4.4)],C('#6e5228'))
    for x,a,f in((-1,'armR','foreR'),(1,'armL','foreL')):
        r.rod(a,(x*6,43,0),(x*10,33,0),7,T2,c=.4); r.rod(f,(x*10,33,0),(x*10.4,24,0),7.4,T,w2=8.6,c=.4); [r.rod(f,(x*10.4,25,0),(x*10.4+i*2.4,17,j*2.4),1.6,C('#d8b565'),w2=.4) for i,j in((-1,-1),(1,-1),(-1,1),(1,1),(0,0))]
    b,x,y=hand(r); r.rod(b,(x,y,8),(x,y,-16),2.2,w); slab(r,b,[(-14,y+1),(-22,y+9),(-19,y+20),(-9,y+25),(0,y+22),(-9,y+21),(-15,y+17),(-16,y+9),(-12,y-1)],x,1.4,IRON('#8d9297'),rot=(0,0,0)); wob=[(0,0,-14,-9),(9,0,0,0,0,3,0),(18,0,14,9),(27,0,0,0,0,3,0),(36,0,-14,-9)]
    r.anims=manim('low',idle=A(1,60,hip=[(0,0,0,-3),(30,0,0,3),(60,0,0,-3)],armR=[(0,-30,0,46),(60,-30,0,46)],foreR=[(0,-20,0,0),(60,-20,0,0)],armL=[(0,0,0,-76),(30,0,0,-70),(60,0,0,-76)],head=[(0,0,-8,5),(30,0,8,-5),(60,0,-8,5)]),walk=A(1,36,hip=wob,armR=[(0,-30,0,50),(18,-40,0,30),(36,-30,0,50)],armL=[(0,0,0,-60),(18,0,0,-84),(36,0,0,-60)]))
scare()
man('jeongchalbyeong',robe='#6f6a45',trim='#4c4a30',under='#c4b28a',sash='#b03524',pants='#4a4632',boots='#5a3f2a',foot='wrap',hair='#3a281c',band='#7a5c40',skirt=9,sleeve='long',bracer='#6a4a30',eyes='angry',W=17,hold='low',extra=hornblow)
# ───────── 2 너른 들
man('gungsu',robe='#6d6b47',trim='#4a4832',under='#a89a70',sash='#6e4a30',pants='#4e4032',foot='wrap',boots='#6a4a30',hair='#33251b',beard='#4a3526',hat='satgat',skirt=13,rag=5,bracer='#6e4c34',eyes='narrow',W=16,hold='bow',extra=lambda r:(bow(r),quiver(r),r.loft('chest',[(41,0,24,16,4),(47,0,13,10,3)],C('#5f5d3e','cloth',cut=4))))
def shag(c,c2): return ruff((c,c2,mul(c,.86)),20,(5,8,1.6),2)
quad('deulneukdae','#85694a','#c8aa82',dark='#4a3626',L=36,H=18,W=14,B=15,neck=(4,6),head=(13,12,11),snout=(7,7,9,.6),ears=('point',5,8),eye='#e8b030',legw=5.2,sock='#c4a27a',tail=tailfn((5,7,7,2),(14,14),'#7a5d40',tip='#d8bf98',kind='hair',rot=(-34,14)),mane=shag('#6b5038','#8f7048'),deco=patch('#5f4732',.8,3))
worm('galdaesalmusa','#b0913a','#6e5422','#dccb82',scale=.85,N=11,w=13,L=11,head=viper('#b0913a','#6e5422','#dccb82','#e88a1a',1.0))
bird('barammae','#c98a3c','#ecd3a2',('#c07f34','#e6c080'),beak='#3a3838',hook=2.4,eye='#ffd23c',leg='#e0a040',scale=1.1,span=1.18,tail=15,ruffc='#e0b878',headc='#d59a4a',tip='#8a5422')
def tusks(c='#ece0c2',L=9):
    def f(r,g): [r.chain('head',[(s*g['sw']*.42,g['jy']+1,g['z0']-g['sl']*.7),(s*(g['sw']*.42+3),g['jy']+2,g['z0']-g['sl']*.9),(s*(g['sw']*.42+3.6),g['jy']+L,g['z0']-g['sl']*1.02)],[2.8,2.4,.5],C(c,'bone')) for s in(-1,1)]
    return f
quad('metdwaeji','#7a5140','#9a705a',dark='#3a2418',scale=1.12,L=36,H=13,W=18,B=19,hip=(.86,.84),hump=3,neck=(1,-2),head=(13,14,12),snout=(8,8,10,1.4),snoutc='#c08a78',ears=('point',6,7),eye='#1c1210',legw=5,sock='#5a3a2c',teeth=0,gape=2,toes=False,tail=tailfn((2.4,1.6,3,1),(7,6),'#6a4536',rot=(-30,-30),kind='hair'),mane=lambda r,g:[r.box('chest' if z<0 else 'hip',(x,g['cy']+g['B']*.5+4-abs(z+10)*.06,z),(3,8,5),C(('#3e271a','#553726')[(i+j)%2],'hair',cut=3),rot=(24,0,x*4)) for i,z in enumerate(range(-20,8,4)) for j,x in enumerate((-2,2))],extra=lambda r,g:(tusks(L=11)(r,g),r.box('head',(0,g['hy']-g['hh']*.16-1,g['z0']-g['sl']-1),(8,7,1.6),C('#c98f7c')),[r.box('head',(s*1.8,g['hy']-g['hh']*.16-1,g['z0']-g['sl']-2),(1.6,2.2,.8),C('#4a2620')) for s in(-1,1)]))
GR='#77797a'
def battleaxe(r): b,x,y,z=pole(r,z0=24,z1=-26); axehead(r,b,x,y,z+3,w=13,h=17,back=10); r.box(b,(x,y,24),(4,4,4),IRON('#6e7274'))
man('dobusu',robe='#5c4634',trim='#8a6a48',under='#5c4634',sash='#6a4a30',pants='#4a3a2e',boots='#6b4430',hair='#4a3424',beard='#5a4230',eyes='angry',scale=1.14,big=3,W=18,armor='#7c7e80',ak='lamel',edge='#6b4a32',pads=3,helm='#84888a',skirt=14,tasset=14,bracer='#85888a',hold='ready',extra=battleaxe)
def rider(n,horse,mane,robe,**k):
    """말 탄 마적: 말의 등에 사람 윗몸을 앉힌다."""
    g=quad(n,horse,'#d8b088',dark=mul(horse,.6),scale=1.12,L=38,H=23,W=14,B=15,neck=(8,13),head=(10,11,10),snout=(7,8,10,3),ears=('point',3,6),eye='#1c1210',legw=4.8,sock='#e0d0b8',teeth=0,gape=2,toes=False,tail=tailfn((3,6,6,2),(12,18),mane,rot=(-24,-40),kind='hair'),mane=lambda r,g:[r.box('chest' if i<4 else 'head',(0,g['cy']+g['B']*.5+1+i*3.4-(i>3)*2,-g['L']/2+4-i*2.4),(4,8,6),C(mane if i%2 else mul(mane,1.2),'hair',cut=2),rot=(30,0,0)) for i in range(7)],extra=lambda r,g:[r.box(b+'2',(r.bones[b]['piv'][0],1.6,r.bones[b]['piv'][2]-1),(6.4,3.4,7.4),C('#33251c')) for b in('legFR','legFL','legBR','legBL')])
    T={}; h=man('_r',robe=robe,W=15,legs=False,skirt=0,reg=T,**k); dy=g.g['cy']+g.g['B']*.5-21; ren=lambda b:{'hip':'seat','chest':'rchest','head':'rhead','root':'hip'}.get(b,b)
    for b,v in h.bones.items():
        if b!='root': p=v['piv']; g.bone(ren(b),ren(v['p']),(p[0],p[1]+dy,p[2]+1),v['rot'])
    for q in h.q:
        if q[0]!='hip' or True: g.q.append((ren(q[0]),*[c+V(0,dy,1) for c in q[1:4]],*q[4:]))
    P=C(k.get('pants','#4a4038'),'cloth'); top=g.g['cy']+g.g['B']*.5
    for s,S in((-1,'R'),(1,'L')): b='leg'+S; g.bone(b,'hip',(s*5,top+2,-1)); g.rod(b,(s*4,top+2,0),(s*11,top-7,-6),7,P,c=.3); g.rod(b,(s*11,top-7,-6),(s*10.6,top-17,-2),6,C(k.get('boots','#33271d'),'leather'),c=.3); g.box(b,(s*10.6,top-18.6,-4),(5.6,3.4,9),C(k.get('boots','#33271d'),'leather'))
    g.loft('hip',[(-6,top+.4,17,3),(8,top+.4,17,3)],C('#5a3a28','leather'),axis='z'); [g.box('hip',(s*8.4,top-4,1),(1.2,9,13),C('#5a4a30','cloth',hem='#8a6a3a')) for s in(-1,1)]
    H={k_:v for k_,v in h.anims.items()}; B=g.anims
    def mix_(a,b): return dict(loop=B[b]['loop'],len=B[b]['len'],b={**B[b]['b'],**{ren(k_):[[t*(B[b]['len']/H[a]['len']),*q] for t,*q in v] for k_,v in H[a]['b'].items() if k_[:3] in('arm','for','che','hea','wea')}})
    g.anims={**B,'idle':mix_('idle','idle'),'walk':mix_('idle','walk'),'thrust':mix_('thrust','bite'),'slash':mix_('slash','claw'),'pounce':mix_('thrust','pounce'),'shoot':mix_('throw','idle')}
    g.anims['shoot'].update(loop=0,len=2,b={k_:[[t if t<=2 else 2,*q] for t,*q in v if t<=2] for k_,v in mix_('throw','bite')['b'].items()}); return g
rider('majeok','#c07a3c','#3a281c','#7d7350',trim='#5a5238',under='#c8b890',sash='#5a4030',pants='#5a4a3a',boots='#3a2a20',hair='#33241a',band='#6e543a',eyes='angry',hold='ready',sleeve='long',bracer='#5a4030',extra=lambda r:spearhead(r,*pole(r,z0=22,z1=-34),L=13,h=7))
def dok():
    T=lambda c='#c9ab66',k=5:C(c,'thatch',cut=k); g='#6d8a3c'
    def ex(r):
        r.loft('chest',[(30,0,27,24,7),(40,0,20,16,5),(47,0,11,10,3)],T('#c2a25c',6),caps=False); r.loft('hip',[(15,0,23,20,6),(25,0,15,12,4)],T('#b99a54',6),caps=False); r.loft('chest',[(26,0,16,13,4),(28.4,0,16,13,4)],C('#8a6a38','thatch')); r.loft('head',[(57,0,28,28,8),(62,0,19,19,5.6),(66,0,16,16,4.6)],T('#cdb06a',4)); r.loft('head',[(62.6,0,18.4,18.4,5.2),(64.6,0,17.4,17.4,5)],C('#7a5a30','thatch'))
        [r.rod('head',(math.sin(a)*6,65,math.cos(a)*6),(math.sin(a)*8,72,math.cos(a)*8),1.8,C('#cdb06a'),w2=.6) for a in [i*1.05 for i in range(6)]]; r.bone('fl','head',(0,68,0)); fire(r,'fl',0,66,0,13,19,BLUE); fire(r,'fl',6,78,0,4,5,BLUE); [r.box('head',(s*3.6,53.4,-7.6),(4,2.4,1),C('#1d2413')) for s in(-1,1)]; [r.box('head',(s*3.6,53,-7.9),(1.6,1.4,1),C('#7fe8e0'),glow=True) for s in(-1,1)]; r.box('head',(0,49.4,-7.5),(6,1,1),C('#2c3518'))
        b,x,y=hand(r); r.chain(b,[(x,y,22),(x,y,2),(x+.6,y+.6,-18),(x,y+2,-28),(x,y+9,-33),(x,y+13,-28),(x,y+9,-25)],[2.4,2.8,2.6,2.6,2.4,2,1.2],WOOD('#6b4a30'))
    man('galdaedokkaebi',skin=g,robe='#6d8a3c',trim='#4f682a',under=g,sash='#8a6a38',pants=g,hair='#c9ab66',style='bald',eyes='none',sleeve='bare',foot='bare',skirt=0,W=12,scale=.88,hold='upright',extra=ex)
dok()
def moths():
    r=Form('jijeonnabi',1.0); r.bone('hip','root',(0,36,0)); rnd=random.Random(4); idle={}; at={}; dt={}
    def wart(flip):
        def f(w,h):
            im=Image.new('RGBA',(w,h),(0,0,0,0)); d=ImageDraw.Draw(im); R=ramp('#e6b552'); P=[(0,.3),(.35,.08),(.8,0),(1,.12),(.9,.45),(.62,.5),(.78,.62),(.8,.88),(.5,1),(.15,.82),(0,.62)]
            d.polygon([((1-x if flip else x)*(w-1),y*(h-1)) for x,y in P],fill=R[2],outline=R[1]); c=hx('#c03a24'); X=lambda x:int((1-x if flip else x)*(w-1))
            for a,b,x0,y0 in((.3,.75,.16,.18),(.3,.75,.32,.18),(.3,.6,.68,.7)): d.line((X(a),h*y0,X(b),h*y0),fill=c)
            d.line((X(.52),h*.16,X(.52),h*.36),fill=c); d.line((X(.3),h*.18,X(.3),h*.3),fill=c); d.line((X(.75),h*.18,X(.75),h*.3),fill=c); d.line((X(.4),h*.7,X(.4),h*.84),fill=c); return im
        return f
    for i in range(8):
        a=i*2.4; q=(4 if i==0 else 11+rnd.random()*9); x,y,z=math.cos(a)*q,24+(i*11%31),math.sin(a)*q; b=f'm{i}'; big=1.35 if i==0 else .8+rnd.random()*.35; r.bone(b,'hip',(x,y,z),(-30,0,0)); r.rod(b,(x,y,z-5*big),(x,y,z+5*big),1.8,C('#6a3a20','ring')); [r.rod(b,(x,y,z-5*big),(x+s*2.4,y+2,z-9*big),.6,C('#4a2a18')) for s in(-1,1)]
        for s,n in((-1,'a'),(1,'b')):
            r.bone(b+n,b,(x,y,z)); w,h=round(12*big),round(14*big); r.plate(b+n,(x+s*w/2,y,z),(w,h),wart(s<0),rot=(90,0,0),glow=i%3==0); f=rnd.choice((6,8)); idle[b+n]=[(j*f/2,0,0,s*(-62 if j%2 else 20)) for j in range(int(48/f*2)+1)]; at[b+n]=[(0,0,0,0),(.5,0,0,-s*60),(1,0,0,s*30),(1.5,0,0,-s*60),(2,0,0,0)]
        idle[b]=[(0,0,0,0,0,0,0),(24,0,50,0,rnd.uniform(-4,4),rnd.uniform(-5,5),rnd.uniform(-4,4)),(48,0,0,0,0,0,0)]; at[b]=[(0,0,0,0,0,0,0),(1,0,0,0,-x*.6,-(y-40)*.5,-z*.6+8),(1.2,0,0,0,x*.3,0,z*.3-22),(2,0,0,0,0,0,0)]; dt[b]=[(0,0,0,0,0,0,0),(20,rnd.uniform(-60,60),90,0,x*.8,-y+1,z*.8)]
    spin=[(0,0,0,0),(48,0,360,0)]; r.anims=dict(idle=A(1,48,hip=spin,**idle),walk=A(1,48,hip=spin,**idle),swarm=A(0,2,**at),stagger=A(0,10,hip=[(0,0,0,0),(3,0,90,20),(10,0,0,0)]),down=A(1,48,hip=[(0,0,0,0,0,-18,0),(48,0,360,0,0,-18,0)],**idle),death=A(0,20,**dt)); RIGS[r.name]=r
moths()
# ───────── 3 소소죽림
def leafsprig(r,b,x,y,z,s=1,c=('#5f9a3a','#8cc05a'),n=4):
    for i in range(n): a=-50+i*100/(n-1); r.box(b,(x,y+4*s,z+(i%2)*.6),(2.4*s,8*s,1),C(c[i%2],'hair',cut=2),rot=(0,0,a),piv=(x,y,z))
def collar(r,g):
    z=-g['L']/2-1; y=g['cy']+4; rc=C('#b8342a','ring'); N=10
    P=[(math.sin(i*math.tau/N)*(g['W']*.5+1.6),y+math.cos(i*math.tau/N)*(g['B']*.5+.5),z+2-math.cos(i*math.tau/N)*2.4) for i in range(N+1)]; [r.rod('chest',P[i],P[i+1],2.6,rc) for i in range(N)]; [r.box('chest',(x,y-g['B']*.5-3.5,z-1),(2.4,7,2),C('#b8342a','hair',cut=3),rot=(0,0,x*6)) for x in(-2,2)]
quad('jukyeoprang','#5f9440','#c3d49a',dark='#35602a',L=36,H=18,W=14,B=15,neck=(4,6),head=(13,12,11),snout=(7,7,9,.4),snoutc='#7fae58',ears=('point',5,9),eye='#f0c22c',legw=5.2,sock='#a9c784',claw='#3a4a2a',tail=tailfn((5,7,6,2),(13,12),'#6da348',tip='#bcd49a',kind='hair',rot=(-14,16)),mane=all_(ruff(('#4f8a30','#7db350','#5f9a3a'),27,(3.4,10,1.4),3),collar),deco=patch('#48792f',.7,3))
def lantern():
    r=Form('deungronggwi',1.0); r.bone('hip','root',(0,30,0)).bone('chest','hip',(0,44,0)).bone('head','chest',(0,44,0)).bone('jaw','head',(0,26,-9)); red='#c83a22'; P=C(red,'cloth'); lit=C('#e8622c','paper'); gr=C('#2f7a5e','metal')
    def fc(w,h):
        im=Image.new('RGBA',(w,h),hx('#e86a2e')); d=ImageDraw.Draw(im)
        for x in(0,w-1): d.line((x,0,x,h),fill=hx('#b8401f'))
        for y in(3,h-4): d.line((0,y,w,y),fill=hx('#d8542a'))
        c=hx('#fff0a0'); d.polygon([(2,5),(6,8),(6,9),(2,9)],fill=c); d.polygon([(w-3,5),(w-7,8),(w-7,9),(w-3,9)],fill=c); d.rectangle((3,13,w-4,16),fill=c); [d.rectangle((x,13,x+1,14),fill=hx('#e86a2e')) for x in(5,w-7)]; [d.rectangle((x,16,x+1,16),fill=hx('#e86a2e')) for x in(4,w//2-1,w-6)]; return im
    r.loft('head',[(24,0,12,12),(26,0,18,18),(30,0,24,24,7)],P); r.loft('head',[(30,0,24,24,7),(50,0,24,24,7)],lambda i,k:(lambda w,h:fc(w,h)) if k==0 and i==0 else lit,caps=False,glow=True); r.loft('head',[(50,0,24,24,7),(54,0,18,18),(56,0,12,12)],P)
    for y in(30,36.6,43.2,50): r.loft('head',[(y-.8,0,24.8,24.8,7.3),(y+.8,0,24.8,24.8,7.3)],C(red,'ring'),caps=False)
    r.loft('head',[(56,0,13,13),(59,0,11,11)],gr); r.loft('jaw',[(21,0,9,9),(24,0,12,12)],gr); r.chain('head',[(-3.6,59,0),(-4.4,65,0),(0,69,0),(4.4,65,0),(3.6,59,0)],[1.8]*5,C('#a8322a','ring'))
    for i,(x,z,c) in enumerate(((-7,-3,'#c02f24'),(0,-4,'#d9a23c'),(7,-3,'#c02f24'),(0,5,'#c02f24'))): b=f't{i}'; r.bone(b,'jaw',(x,22,z)); r.rod(b,(x,22,z),(x,17,z),1,C(c)); r.box(b,(x,12.6,z),(3,9,3),C(c,'hair',cut=2)); r.box(b,(x,17,z),(3.6,1.6,3.6),C('#d9a23c','metal'))
    for s in(-1,1): leafsprig(r,'head',s*12,24,0,1.1,n=4)
    r.bone('fl','hip',(0,40,0)); fire(r,'fl',20,50,0,7,11); fire(r,'fl',-20,34,4,7,11); fire(r,'fl',4,30,22,6,9); r.bone('tong','jaw',(0,23,-9))
    sw={f't{i}':[(0,0,0,-8),(24,8,0,8),(48,0,0,-8)] for i in range(4)}; r.anims=drift(0,4,spit=A(0,2,head=[(0,0,0,0),(1,-34,0,0),(1.15,20,0,0),(2,0,0,0)],jaw=[(0,0,0,0),(1,10,0,0),(1.15,30,0,0),(2,0,0,0)])); r.anims['idle']['b'].update({k:K(*v) for k,v in sw.items()},fl=K((0,0,0,0),(48,0,360,0))); r.anims['walk']['b'].update(fl=K((0,0,0,0),(30,0,360,0))); RIGS[r.name]=r
lantern()
def bamboopole(r,L=(20,-34),c='#8aa63e'): b,x,y=hand(r); r.rod(b,(x,y,L[0]),(x,y,L[1]),2.8,C(c,'wood'),c=.4); [r.rod(b,(x,y,z-.6),(x,y,z+.6),3.6,C(mul(c,.72)),c=.4) for z in range(int(L[1])+6,int(L[0]),11)]; return b,x,y,L[1]
def bspear(r): b,x,y,z=bamboopole(r); r.box(b,(x,y,z+1),(4.4,4.4,3),C('#b89a5c','thatch')); r.loft(b,[(z-13,y,.6,.6),(z-8,y,3,4),(z-3,y,5,6),(z,y,3.4,3.4)],C('#5fc08c','ice'),axis='z',o=(x,0,0)); leafsprig(r,b,x,y-3,z+4,.8)
man('jukchangsanjeok',robe='#3f7a42',trim='#d9cfae',under='#e6dcc0',sash='#6e5236',pants='#4a3626',foot='wrap',boots='#4e3524',hair='#2a1d16',style='topknot',band='#8a7a52',skirt=14,bracer='#a89468',eyes='angry',W=16,hold='low',extra=lambda r:(bspear(r),[r.box(a,(x*12.6,44,0),(8,5,10),C('#4f8c4c','cloth',hem='#8a7a52'),rot=(0,0,x*20)) for x,a in((-1,'armR'),(1,'armL'))]))
def mantis():
    r=Form('cheongsamagwi',1.05); c,c2='#3f9e62','#8ed8a0'; m=C(c,'plate'); m2=C(c2,'plate'); r.bone('hip','root',(0,24,4)).bone('chest','hip',(0,26,-2)).bone('head','chest',(0,46,-16)).bone('jaw','head',(0,44,-20))
    for i in range(5): z=2+i*7; w=11-abs(i-1.4)*1.9; r.loft('hip',[(z,25-i*.9,w,w*.8),(z+4,25.4-i*.9,w*1.12,w*.92),(z+7.6,24.6-i*.9,w*.88,w*.72)],m if i%2 else C(mix(c,c2,.4),'plate'),axis='z')
    r.rod('chest',(0,26,3),(0,45,-14),8,m,w2=5.6,c=.4); r.box('chest',(0,38,-9),(9,5,5),m2,rot=(40,0,0)); r.loft('head',[(41,-18,3,4),(46,-18,9,7),(51,-17,12,7),(53,-16,7,5)],m2); 
    for s in(-1,1): r.loft('head',[(47,0,3,4),(51,0,5,6),(54,0,3.4,4)],C('#c8f0b0','ice'),o=(s*6,0,-18),glow=True); r.chain('head',[(s*2,53,-18),(s*4,60,-20),(s*8,65,-19),(s*9,70,-16)],[1.4,1.2,1,.5],m); r.rod('jaw',(s*1.4,43,-19),(s*.4,39,-20),1.6,m)
    for s,S in((-1,'R'),(1,'L')):
        a,f='arm'+S,'fore'+S; r.bone(a,'chest',(s*4,41,-13)).bone(f,a,(s*9,34,-24)); r.rod(a,(s*4,41,-13),(s*9,34,-24),3.6,m,w2=4.4); r.rod(f,(s*9,34,-24),(s*10,47,-31),4.6,m2,w2=3.6); r.bone(f+'2',f,(s*10,47,-31)); g=f+'2'; r.chain(g,[(s*10,47,-31),(s*10,43,-38),(s*10,34,-40),(s*9.6,26,-37)],[3.4,3,2.4,.4],C('#2f8a56','plate')); [r.rod(g,(s*10,44-i*4.4,-38.4-(i==1)),(s*10,42.6-i*4.4,-35-(i==1)),1.1,C(c2),w2=.3) for i in range(4)]
        for i,(ry,l) in enumerate(((8,36),(26,32),(44,26))): b=f'wing{S}{i}'; r.bone(b,'chest',(s*2,33,-2),(-34-i*10,s*ry,0)); r.plate(b,(s*2,33,-2+l/2),(9,l),wingfly('#c4ecc0','#4faa62'),rot=(90,0,0))
    wk=crawl(r,2,24,22,31,m,x0=4,z0=0,dz=9,w=2.8,splay=40); st=lambda a,b,c:dict(armR=[(0,0,0,0),(1,a,18,0),(1.12,b,-14,0),(1.5,b,-14,0),(2,0,0,0)],armL=[(0,0,0,0),(1,a,-18,0),(1.12+c,b,14,0),(1.6,b,14,0),(2,0,0,0)],foreR2=[(0,0,0,0),(1,-20,0,0),(1.14,-70,0,0),(2,0,0,0)],foreL2=[(0,0,0,0),(1,-20,0,0),(1.14+c,-70,0,0),(2,0,0,0)],chest=[(0,0,0,0),(1,-20,0,0),(1.12,26,0,0),(1.6,20,0,0),(2,0,0,0)])
    fw={f'wing{S}{i}':[(t,0,0,s*(18 if k%2 else -6)) for k,t in enumerate((0,.3,.6,.9,1.2,1.5,2))] for s,S in((-1,'R'),(1,'L')) for i in range(3)}
    r.anims=bug_anims(wk,slash=A(0,2,**st(-40,34,.16)),pounce=A(0,2,root=[(0,0,0,0,0,0,0),(.6,0,0,0,0,-3,4),(.95,-16,0,0,0,9,0),(1.12,10,0,0,0,0,-3),(2,0,0,0,0,0,0)],**st(-50,30,0),**fw)); r.anims['idle']['b'].update(armR=K((0,0,0,0),(20,-5,4,0),(40,0,0,0)),armL=K((0,0,0,0),(20,-5,-4,0),(40,0,0,0))); RIGS[r.name]=r
mantis()
def firefly():
    r=Form('bandit',.95); h=34; r.bone('hip','root',(0,0,0)).bone('chest','hip',(0,h,0)).bone('head','chest',(0,h+3,-8)).bone('jaw','head',(0,h,-14)); d=C('#27503a','plate'); d2=C('#1c3a2c','plate')
    r.loft('chest',[(-8,h+2,10,10),(-3,h+2,13,13),(4,h,11,11)],d,axis='z'); [r.loft('chest',[(3+i*4,h-1-i*1.4,11-i*.5,11-i*.5),(7+i*4,h-2-i*1.4,11.6-i*.4,11.6-i*.4)],d2 if i%2 else d,axis='z') for i in range(3)]; r.bone('lamp','chest',(0,h-5,14)); r.loft('lamp',[(14,h-5,10,10),(18,h-6.4,15,15),(25,h-8.4,13,13),(29,h-10,6,6)],C('#b8f04a','ice'),axis='z',glow=True); r.loft('lamp',[(19.6,h-6.8,16,16),(21,h-7.2,16,16)],C('#4f9a3a'),axis='z',caps=False)
    r.loft('head',[(-20,h+3,9,9),(-15,h+4,14,13),(-8,h+3,11,11)],d,axis='z')
    for s,S in((-1,'R'),(1,'L')):
        r.box('head',(s*5.6,h+5,-17.4),(5,6.4,5),C('#a8f25a','ice'),glow=True); r.box('head',(s*5.6,h+5,-20),(3,4,.8),C('#e4ffb0'),glow=True); r.chain('head',[(s*3,h+10,-15),(s*4,h+16,-18),(s*7,h+18,-23)],[1.6,1.4,1.2],d2)
        for i in range(3): b=f'leg{S}{i}'; r.bone(b,'chest',(s*4,h-4,-4+i*4)); r.chain(b,[(s*4,h-3,-4+i*4),(s*8,h-7,-6+i*5),(s*7,h-13,-6+i*6)],[2,1.7,1],d2)
        for i,(a,l) in enumerate(((20,26),(48,20))): b=f'wing{S}{i}'; r.bone(b,'chest',(s*2.4,h+8,0),(0,0,0)); r.plate(b,(s*2.4,h+8+l/2,0),(9,l),wingfly('#c8f0dc','#5fb89a'),rot=(24+i*20,0,s*(26+a)),piv=(s*2.4,h+8,0))
    B=lambda n,ln:{f'wing{S}{i}':[(ln*t/(2*n),(0 if t%2 else 26),0,s*(20 if t%2 else -18)) for t in range(2*n+1)] for s,S in((-1,'R'),(1,'L')) for i in range(2)}
    fl=lambda *k:[(t,a,b,c,0,y,z) for t,a,b,c,y,z in k]; r.anims=drift(0,4); r.anims['idle']['b'].update({k:K(*v) for k,v in B(16,48).items()}); r.anims['walk']['b'].update({k:K(*v) for k,v in B(10,30).items()}); r.anims['burst']=A(0,2,hip=fl((0,0,0,0,0,0),(.5,-20,0,14,5,0),(.7,-26,0,-14,6,0),(.85,-28,0,14,7,0),(1,-30,0,0,8,0),(1.1,0,0,0,0,0),(2,0,0,0,0,0)),lamp=[(0,0,0,0),(.8,-60,0,0),(1,-80,0,0),(2,0,0,0)],**{k:[(t/24,*v) for t,*v in b] for k,b in B(8,48).items()}); RIGS[r.name]=r
firefly()
man('daenamugungsu',robe='#3d7a46',trim='#2c5a34',under='#d4cc9c',sash='#7a5632',pants='#33623a',boots='#5e412a',foot='tall',hair='#2a1f18',hat='satgat',hatc='#c2a654',skirt=15,rag=6,bracer='#6a4a30',eyes='narrow',W=16,hold='bow',extra=lambda r:(bow(r,c='#a08a5a',ck='bark',tip='#4fbf7a',shaft='#5f9a3a'),quiver(r,fl='#8cc05a'),[r.box(a,(x*12.4,43.6,0),(9,5.5,11),C('#4f9450','hair',cut=2),rot=(0,0,x*22)) for x,a in((-1,'armR'),(1,'armL'))]))
def monkey():
    fur='#5e6b34'; sk='#c49672'
    def ex(r):
        r.q=[q for q in r.q if q[0]!='head']; m=C(fur,'fur',deco=patch('#7f9a3f',1.2)); h=52
        r.loft('head',[(46,-1,10,10),(50,-1,16,14),(58,-.6,16,14.6),(62,0,11,11)],m); r.box('head',(0,53.4,-8),(11,9,2.4),C(sk)); r.loft('head',[(47,-9,7,5),(50,-9.6,8.6,6),(52.6,-8.6,7,4)],C(mix(sk,'#e8c8a4',.4))); r.box('head',(0,49.2,-12.8),(5.4,.9,.8),C('#6a4030')); [r.box('head',(s*2.8,55.2,-9.4),(2.6,2.4,1),C('#1c1410')) for s in(-1,1)]; r.box('head',(0,57.6,-9.2),(10,1.6,1.6),C(mul(fur,.8),'fur')); [r.box('head',(s*9,53.6,-1),(3,5.6,4),C(sk),rot=(0,s*20,0)) for s in(-1,1)]; leafsprig(r,'head',0,61,-1,.8); leafsprig(r,'head',-4,61,2,.7)
        for x,a in((-1,'armR'),(1,'armL')): leafsprig(r,a,x*11,43,0,1); leafsprig(r,a,x*12,41,3,.9)
        r.bone('tail','hip',(0,24,5)); r.chain('tail',[(0,24,5),(3,20,13),(8,24,20),(11,34,22),(9,43,20),(4,44,19),(3,39,19)],[4,3.8,3.6,3.4,3,2.6,2],m); b,x,y=hand(r); r.rod(b,(x,y,8),(x,y,-14),3.6,C('#86a83e','wood'),c=.4); r.rod(b,(x,y,-14),(x,y+1,-22),3.4,C('#cfd58a'),w2=.6); leafsprig(r,b,x,y+2,-8,.7)
        r.box('chest',(0,37,-5.8),(9,14,1),C('#b89468','fur'))
    man('ikkiwonsungi',skin='#a87c58',robe=fur,trim=fur,under='#b89468',sash=fur,pants=fur,style='bald',sleeve='bare',foot='bare',skirt=0,W=13,scale=.86,hold='claw',extra=ex)
    r=RIGS['ikkiwonsungi']; r.q=[(b,p,q,s,(C(fur,'fur',deco=patch('#7f9a3f',.8)).face('north',*im.size,len(im.tobytes())%7) if b in('armR','armL') and im.size[1]>6 else im),g) for b,p,q,s,im,g in r.q]; r.anims['idle']['b'].update(chest=K((0,22,0,0),(32,26,0,0),(64,22,0,0)),head=K((0,-18,0,0),(20,-18,10,0),(44,-20,-10,0),(64,-18,0,0)),armR=K((0,-120,0,20),(32,-128,0,22),(64,-120,0,20)),tail=K((0,0,0,-8),(32,0,0,8),(64,0,0,-8)))
monkey()
def guard3(r):
    leaf=('#5f8a3a','#7da64c')
    for x,a in((-1,'armR'),(1,'armL')): cx=x*20; r.loft(a,[(50,0,8,8),(56,0,6,6),(64,1,.6,.6)],C('#9ab050','wood'),o=(cx,0,2),rot=(0,0,0)); r.loft(a,[(50,0,5,5),(60,1,.6,.6)],C('#8aa244','wood'),o=(cx+x*6,0,-4)); leafsprig(r,a,cx+x*7,52,2,1.1,leaf); leafsprig(r,a,cx-x*3,53,-4,.9,leaf)
    for x,f in((-1,'foreR'),(1,'foreL')): leafsprig(r,f,x*27,26,0,.8,leaf)
    r.loft('chest',[(26,0,19,15),(30,0,20,16)],C('#5a5c50','stone')); r.loft('hip',[(13,0,20,15,4),(20,0,20,16,5)],C('#5a7a34','fur',cut=4),caps=False)
def bhead(r): w=C('#b08c4c','wood'); r.loft('head',[(46,-7,12,11),(50,-7,16,14),(60,-6.6,16,14),(63,-6,14,12)],w); r.box('head',(0,58.8,-14.4),(15,2.6,2.6),C('#8a6a38','wood')); [r.box('head',(s*3.8,55.6,-14),(3.6,2.2,1),C('#7fe87a'),glow=True) for s in(-1,1)]; r.box('head',(0,49.6,-14.6),(12,5,3),w); [r.box('head',(x,50.4,-16.3),(1.6,2,1),C('#e0c078')) for x in(-4,-1.4,1.4,4)]; r.box('head',(0,53.6,-14.4),(4,3,2),C('#8a6a38','wood')); leafsprig(r,'head',5,62,-4,1); leafsprig(r,'head',-5,62,0,.8)
golem('sumokryeong','#a08048',scale=1.25,kind='wood',c2='#7a5c30',deco=patch('#6a8c3a',1.0,4),head=bhead,W=28,D=17,arm=11,fist=13,leg=11,band='#5f8f84',joint='#8a6c3a',extra=guard3)
# ───────── 4 탑골
MOSS=patch('#7a8a4a',.7,3); ST='#8d8c82'
def totem():
    r=Form('seokjangseung',1.15); st=C(ST,'stone',deco=MOSS); r.bone('hip','root',(0,14,0)).bone('chest','hip',(0,16,0)).bone('head','chest',(0,38,0))
    r.loft('hip',[(0,0,30,26,4),(7,0,30,26,4),(9,0,26,22,3)],st); r.loft('chest',[(9,0,22,18,3),(24,0,23,19,3),(38,0,24,20,3)],st); r.plate('chest',(0,24,-10.4),(9,18),charm(),rot=(0,0,-6)); 
    r.loft('head',[(38,0,25,21,3),(60,0,26,22,3),(62,0,23,19,3)],st); lt,dk=C('#a6a59a','stone'),C('#5a5a52','stone')
    for s in(-1,1): r.box('head',(s*6.4,56.4,-11.6),(9,3.4,3),lt,rot=(0,0,s*-16)); r.box('head',(s*6,52,-11.6),(6.4,4.6,2),dk); r.box('head',(s*6,52,-12.6),(4.4,3,1),lt); r.box('head',(s*5.6,51.6,-13.2),(1.8,2,.8),C('#26251f')); r.box('head',(s*8,46,-11.4),(5,4,2),lt,rot=(0,0,s*20)); r.box('head',(s*14.6,51,0),(4,12,8),st); r.box('head',(s*15.6,67,1),(9,6,3),st); r.box('head',(s*19.4,69.4,1),(3,5,3),st); r.box('head',(s*16,67,-.8),(3,2.4,1),dk)
    r.box('head',(0,50,-12.6),(5,7,4),lt); r.box('head',(0,42,-11.4),(15,6.6,2),C('#33322c')); [r.box('head',(x,44.2,-12.2),(2,2,1),C('#dedccc')) for x in(-3,0,3)]; [r.rod('head',(s*5.4,39.4,-12.4),(s*5.8,44.6,-13),2.2,C('#dedccc','bone'),w2=.5) for s in(-1,1)]; r.box('head',(0,38.8,-12),(14,2.4,3),lt)
    r.loft('head',[(61,0,31,27,4),(65,0,31,27,4)],st); r.loft('head',[(65,0,23,20,3),(72,0,22,19,3)],st); r.loft('head',[(72,0,18,16,3),(78,0,17,15,3)],st)
    for x,a,f,l,s in((-1,'armR','foreR','legR','shinR'),(1,'armL','foreL','legL','shinL')): r.bone(a,'chest',(x*12,34,0)).bone(f,a,(x*17,26,-1)); r.rod(a,(x*11,34,0),(x*17.6,25,-1),10,st,c=.3); r.rod(f,(x*17.6,26,-1),(x*18,14,-5),9.6,st,w2=8.4,c=.3); r.bone(l,'hip',(x*6,12,0)).bone(s,l,(x*6,5,0))
    h=[(0,0,0,-6,0,0,0),(9,0,0,0,0,4,0),(18,0,0,6,0,0,0),(27,0,0,0,0,4,0),(36,0,0,-6,0,0,0)]; r.anims={**BASE,'idle':A(1,80,chest=[(0,0,0,0),(40,2,0,0),(80,0,0,0)],head=[(0,0,-4,0),(40,0,4,0),(80,0,-4,0)]),'walk':A(1,36,hip=h,armR=[(0,14,0,3),(18,-24,0,3),(36,14,0,3)],armL=[(0,-24,0,-3),(18,14,0,-3),(36,-24,0,-3)]),'overhead':A(0,2,root=[(0,0,0,0,0,0,0),(1,-20,0,0,0,9,4),(1.12,16,0,0,0,0,-2),(1.6,12,0,0,0,0,-2),(2,0,0,0,0,0,0)],armR=[(0,0,0,0),(1,-150,0,10),(1.12,-40,0,0),(2,0,0,0)],armL=[(0,0,0,0),(1,-150,0,-10),(1.12,-40,0,0),(2,0,0,0)]),'down':A(1,40,hip=[(0,-14,0,8,0,0,0),(20,-16,0,8,0,0,0),(40,-14,0,8,0,0,0)])}; RIGS[r.name]=r
totem()
TILE='#3a3c40'
def tileroof(r,b,y,W,D,H,c=TILE,rim=None,z=0,rows=5,up=5):
    """작은 기와지붕: 골을 세운 두 경사와 용마루, 들린 처마."""
    m=C(c,'ring'); 
    for s in(-1,1):
        a=math.degrees(math.atan2(H,D/2)); L=math.hypot(H,D/2)
        r.box(b,(0,y+H/2,z+s*D/4),(W,1.6,L),C(mul(c,.75),'stone'),rot=(s*a,0,0)); n=int(W/5)
        for i in range(n+1): x=-W/2+i*W/n; e=(abs(i/n*2-1)**3)*up; r.rod(b,(x,y+H+1,z+s*.6),(x,y+1+e,z+s*(D/2+1)),2.8,m,c=.4)
        if rim: r.box(b,(0,y-1,z+s*(D/2-2)),(W-4,2.4,2),C(rim,'wood'))
    r.box(b,(0,y+H+2,z),(W-4,3.6,3.4),C(c,'stone')); [r.box(b,(s*(W/2-3),y+H+4,z),(5,6,4),C(c,'stone'),rot=(0,0,s*-16)) for s in(-1,1)]
def tileghost():
    r=Form('wadanggwi',1.05); h=0; r.bone('hip','root',(0,30,0)).bone('chest','hip',(0,34,0)).bone('head','chest',(0,40,0)).bone('jaw','head',(0,32,-6)); g=C('#5ad8b0'); d=C(TILE,'stone',deco=patch('#6e4a34',.5,2)); ghost(r,'chest',8,46,24,18,'#4fae98',cut=14,glow=True,z=3); ghost(r,'chest',16,44,18,14,'#a0f0d4',cut=10,glow=True,z=2)
    for s in(-1,1): r.box('head',(s*6,47,-9),(12,4.4,4),d,rot=(0,s*16,s*-24)); r.box('head',(s*7,41,-9.4),(8,3.4,3),g,rot=(0,s*16,s*-12),glow=True); r.box('head',(s*9,37,-8),(7,5,4),d,rot=(0,s*24,s*20)); r.rod('head',(s*8,49,-9),(s*13,55,-8),4,d,w2=1.4); r.rod('jaw',(s*4.4,31,-11),(s*5,36,-11.6),2,C('#d8d4c4','bone'),w2=.4); r.box('jaw',(s*5,30.6,-9),(9,4,4),d,rot=(0,s*16,s*-14))
    r.box('head',(0,41,-11.4),(4.6,10,4),d); r.box('head',(0,35,-9.6),(10,2.4,2),g,glow=True); tileroof(r,'chest',52,44,30,12,rim='#8a5a34',z=0)
    def shard(r,n,x,y,z,a,i): r.box(n,(x,y,z),(8,9,2),C(TILE,'ring',deco=patch('#9a5a34',1,2)),rot=(20*(i%3-1),-a,30*(i%2)-15)); r.box(n,(x,y-3,z),(8,2.4,2.4),C('#8a5a3a'),rot=(20*(i%3-1),-a,30*(i%2)-15))
    o=orbit(r,None,6,25,30,shard,None,yv=7); r.anims=drift(0,4,throw=A(0,2,hip=[(0,0,0,0,0,0,0),(1,-20,0,0,0,6,6),(1.12,18,0,0,0,0,-8),(2,0,0,0,0,0,0)],o=[(0,0,0,0,0,0,0),(1,0,-120,0,0,10,0),(1.14,0,60,0,0,0,-24),(2,0,360,0,0,0,0)])); [r.anims[k]['b'].update(o=K((0,0,0,0),(l,0,360,0))) for k,l in(('idle',48),('walk',30))]; RIGS[r.name]=r
tileghost()
def lsentry(r):
    st=C(ST,'stone',deco=MOSS); b,x,y,z=pole(r,z0=26,z1=-24,c='#5a4632'); slab(r,b,[(z+2,y+2),(z-4,y+5),(z-10,y+4),(z-13,y+6),(z-22,y+4),(z-24,y-1),(z-14,y-4),(z+2,y-2)],x,1.6,IRON('#8e9296',deco=patch('#6a6e62',.8,2)))
    r.loft('head',[(46,0,16,16,3),(49,0,18,18,4)],st); r.box('head',(0,54.6,0),(11,11,11),C('#ffcf6a'),glow=True); [r.box('head',(i*6.4,54.6,k*6.4),(3,11,3),st) for i in(-1,1) for k in(-1,1)]; [r.box('head',(i*6.6,54.6,0),(1,11,1.4),st) for i in(-1,1)]; [r.box('head',(0,54.6,i*6.6),(1.4,11,1),st) for i in(-1,1)]
    r.loft('head',[(60,0,31,31,9),(62,0,30,30,9),(66,0,17,17,5),(68,0,8,8,2)],st); [r.box('head',(i*13,63,k*13),(5,4,5),st,rot=(0,45,0)) for i in(-1,1) for k in(-1,1)]; r.loft('head',[(68,0,6,6),(71,0,8,8),(75,0,5,5)],st)
man('seokdeungbyeong',robe='#7d8070',trim='#66685c',under='#7d8070',sash='#7a5232',pants='#75786a',boots='#83867a',head=False,W=18,armor='#8b8d80',ak='plate',edge='#6c7058',pads=3,tasset=12,skirt=11,bracer='#8b8d80',hands='#8b8d80',hold='low',scale=1.05,extra=lsentry)
def beaktag(r,y): r.plate('head',(0,y+1,-24),(5.6,12),charm(),rot=(0,40,0)); 
bird('biseokkkamagwi','#23232a','#23232a',('#1c1c22','#2f2f38'),beak='#3a3a40',eye='#f4f4f0',leg='#2a2a2e',hook=1.6,scale=1.2,tail=16,ruffc='#2c2c36',extra=beaktag,span=1.05)
turtle('ikkigeobuk','#8d9184','#6d7f52','#9a9d8c',scale=1.0,deco=patch('#6f8a44',.9,3),top=lambda r:(r.loft('chest',[(25,2,20,17,3),(29,2,20,17,3)],C(ST,'stone',deco=MOSS)),r.loft('chest',[(29,2,15,11,2),(44,2,14.4,10.6,2)],C('#98978c','stone',deco=MOSS)),r.box('chest',(-3.4,45,2),(7,6,9),C('#98978c','stone'),rot=(0,0,12)),r.box('chest',(4,44,2.4),(5,3,9),C('#98978c','stone'),rot=(0,0,-20))))
BR='#4d8272'; RUST=patch('#9a6238',.9,3)
def bellbody(r,b,y0,s,c=BR,z=0,crack=True):
    m=C(c,'metal',deco=RUST); q=lambda *a:[(y0+t*s,z,w*s,w*s) for t,w in a]; r.loft(b,q((0,26),(3,27),(4,25),(16,24),(26,21),(31,16),(33,8)),m); r.loft(b,q((3.4,27.6),(6,27.2)),C(mul(c,.8),'metal'),caps=False); r.loft(b,q((25,22.6),(27,21.6)),C(mul(c,.8),'metal'),caps=False)
    for i in range(8): a=i*45; g=math.radians(a); [r.box(b,(math.sin(g)*(23.4-k*1.5)*s/2*1.0,y0+(18+k*3.4)*s,z-math.cos(g)*(23.4-k*1.5)*s/2),(6*s,2.4*s,2*s),C(mix(c,'#c8d8b8',.2),'metal'),rot=(0,-a,0)) for k in range(2)]
    r.chain(b,[(-7*s,y0+33*s,z),(-8*s,y0+39*s,z),(-3*s,y0+43*s,z),(3*s,y0+43*s,z),(8*s,y0+39*s,z),(7*s,y0+33*s,z)],[4*s,4.4*s,4*s,4*s,4.4*s,4*s],C(mul(c,1.05),'scale')); [r.rod(b,(x*8*s,y0+39*s,z),(x*12*s,y0+44*s,z-2),2.4*s,C(c,'metal'),w2=.5) for x in(-1,1)]; r.box(b,(0,y0+44*s,z),(5*s,5*s,4*s),C(c,'metal'))
def bell():
    r=Form('jongryeong',1.1); r.bone('hip','root',(0,58,0)).bone('chest','hip',(0,58,0)).bone('head','chest',(0,30,0)); bellbody(r,'chest',20,1.0); r.loft('head',[(12,0,11,11),(15,0,18,18),(21,0,21,21)],C('#16302e','metal')); [r.box('head',(s*4.4,17.6,-9.4),(4,2.4,1.4),C('#7ff0dc'),glow=True,rot=(0,0,s*-14)) for s in(-1,1)]
    P=[(5,48),(8,43),(4,39),(8,34),(5,29),(8,25)]; [r.rod('chest',(P[i][0],P[i][1],-11.8-(48-P[i][1])*.05),(P[i+1][0],P[i+1][1],-11.8-(48-P[i+1][1])*.05),1.8,C('#7ff0dc'),glow=True) for i in range(5)]; r.rod('chest',(5,36.6,-12.6),(1,34,-12.8),1.2,C('#7ff0dc'),glow=True)
    for s in(-1,1): r.bone('tag'+('R' if s<0 else 'L'),'chest',(s*11,26,-7)); r.plate('tag'+('R' if s<0 else 'L'),(s*11.6,18,-8),(6,15),charm('#dca060'),rot=(0,s*-40,s*-8))
    r.anims=drift(0,3); [r.anims[k]['b'].update(tagR=K((0,0,0,-6),(l/2,0,0,8),(l,0,0,-6)),tagL=K((0,0,0,6),(l/2,0,0,-8),(l,0,0,6))) for k,l in(('idle',48),('walk',30))]; RIGS[r.name]=r
bell()
def pick(r):
    b,x,y=hand(r); r.rod(b,(x,y,8),(x,y,-22),2.4,WOOD(),c=.3); r.chain(b,[(x,y+15,-15),(x,y+8,-21),(x,y,-22.6),(x,y-8,-21),(x,y-14,-15)],[.8,3.4,4.4,3.4,.8],IRON('#8b9094')); lampart(r,'weaponL',r.wl,20,0,1.0); [r.box('hip',(s*8,24,-4),(5,6,5),C('#7a4f30','leather')) for s in(-1,1)]
man('dogulkkun',robe='#3e3a3a',trim='#6a5a48',under='#9a8a72',sash='#6e4c30',pants='#343034',boots='#6a4830',foot='wrap',hair='#2a221e',band='#2f2c30',skirt=12,rag=3,bracer='#a08a6a',eyes='angry',W=16,hold='low+lamp',extra=pick)
def pagoda(r):
    st=C('#8f8272','stone'); y=47
    for i,(w,h) in enumerate(((22,6),(18,5.4),(14,5))):
        r.loft('head',[(y,-1,w*.8,w*.8,2),(y+h,-1,w*.74,w*.74,2)],C('#7d7062','stone')); y+=h; r.loft('head',[(y,-1,w*1.5,w*1.5,w*.3),(y+1.6,-1,w*1.44,w*1.44,w*.3),(y+4,-1,w*.8,w*.8,w*.2)],st); [r.box('head',(a*w*.6,y+3,c*w*.6-1),(3.4,3.4,3.4),st,rot=(0,45,0)) for a in(-1,1) for c in(-1,1)]; y+=4
    r.loft('head',[(y,-1,5,5),(y+3,-1,6.4,6.4),(y+5,-1,3,3),(y+13,-1,.8,.8)],st); r.plate('chest',(0,43,-12.8),(9,19),charm('#dca860'),rot=(-6,0,5)); saber(r,L=36,h=8,c='#9aa0a4',curve=1.5,tip=8,gold='#6a4a34')
man('cheungtapseokin',robe='#857868',trim='#6b5e50',under='#857868',sash='#6e4a32',pants='#7c7060',boots='#8a7e6e',head=False,W=20,D=13,big=5,armor='#93867a',ak='plate',edge='#6e6154',pads=4,tasset=13,skirt=12,bracer='#93867a',hands='#857868',hold='low',scale=1.25,extra=pagoda)
# ───────── 5 귀문혈
def jhat(r,c='#26262e',btn='#26262e',trimc=None): r.loft('head',[(60,0,20,20,5),(66,0,24,24,6)],C(c,'cloth',hem=trimc)); r.loft('head',[(66,0,13,13,3.4),(74,0,11.4,11.4,3)],C(mul(c,1.2),'cloth')); 
def tag(r,c='#e8a53c',ink='#a8281c',x=-1,z=-8.6,h=17): r.plate('head',(x,57,z),(6.4,h),charm(c,ink,torn=1),rot=(-7,0,3))
man('gangsi',skin='#7fa08c',robe='#3a4160',trim='#8a7a58',under='#3a4160',sash='#5e3038',pants='#d8d4c4',boots='#26222a',foot='wrap',hair='#1b1b22',style='bald',eyes='closed',beard=None,glow='#f0ecb0',skirt=21,flare=3,rag=3,W=17,hold='zombie',extra=lambda r:(jhat(r),tag(r),r.box('chest',(0,35,-6),(8,8,1),C('#6a6a7a','cloth',line='#8a7a58')),[r.box('head',(s*3.6,53.6,-7.8),(3.4,1.6,1),C('#f2f0c4'),glow=True) for s in(-1,1)],r.box('head',(5,49,-7.7),(3,2,1),C('#8a3a34'))))
def bat():
    y=36; r=Form('bakjwi',1.15); f='#2b2a3a'; m=C(f,'fur'); r.bone('hip','root',(0,y,0)).bone('chest','hip',(0,y,0)).bone('head','chest',(0,y+8,-3)).bone('jaw','head',(0,y+7,-9)); r.loft('chest',[(y-10,2,7,7),(y-5,0,12,11),(y+3,-1,15,13),(y+8,-1,11,10)],m); [r.box('chest',(x,y+3-abs(x)*.4,-7),(4,8,2),C('#3a394c','hair',cut=3),rot=(-10,0,x*3)) for x in(-5,-1.6,1.6,5)]
    r.loft('head',[(y+5,-4,9,8),(y+9,-4,14,12),(y+16,-3,13,11),(y+18,-2,8,8)],m); r.box('head',(0,y+9.4,-10.6),(6,4,4),C('#6a4a54')); r.box('head',(0,y+11.4,-12.4),(4,2,1),C('#a86a6a')); r.box('jaw',(0,y+6,-9.4),(7,2.4,5),C('#4a3040')); r.box('jaw',(0,y+7.4,-9.6),(5,.8,4),C('#b04a4a')); r.bones['jaw']['rot']=(20,0,0); [fang(r,'head',s*2.2,y+8,-12,3.6) for s in(-1,1)]
    for s,S in((-1,'R'),(1,'L')):
        r.box('head',(s*4,y+13,-9.8),(3.4,2.6,1.4),C('#5ff0d0'),glow=True,rot=(0,0,s*-16)); r.loft('head',[(0,0,6,2.4),(6,0,6.4,2),(13,0,1,1)],m,o=(s*5,y+16,-3),rot=(0,s*-16,s*14)); r.box('head',(s*6,y+21,-4.4),(3,7,.8),C('#7a4a58'),rot=(0,s*-16,s*14)); w='wing'+S; r.bone(w,'chest',(s*6,y+4,0)); r.bone(w+'2',w,(s*24,y+12,0)); im=batwing('#5a4560','#2b2a3a')(44,34); im=im if s>0 else im.transpose(Image.FLIP_LEFT_RIGHT)
        k=20; a=im.crop((0,0,k,34)) if s>0 else im.crop((44-k,0,44,34)); b=im.crop((k,0,44,34)) if s>0 else im.crop((0,0,44-k,34)); r.plate(w,(s*(5+k/2),y+2,0),(k,34),a); r.plate(w+'2',(s*(5+k+(44-k)/2),y+2,0),(44-k,34),b); r.rod(w,(s*6,y+6,0),(s*24,y+18,0),3,C('#2b2a3a','fur'),w2=2.4); r.rod(w+'2',(s*24,y+18,0),(s*48,y+15,0),2.4,C('#2b2a3a','fur'),w2=1); r.rod(w+'2',(s*24,y+18,0),(s*24,y+24,-1),2.4,C('#8a8494','bone'),w2=.4)
        g='leg'+S; r.bone(g,'chest',(s*3,y-8,2)); r.rod(g,(s*3,y-8,2),(s*4,y-15,-1),3.4,m,w2=2.4); [r.rod(g,(s*4,y-15,-1),(s*4+q*2,y-18,-3),1.3,C('#1c1a24'),w2=.4) for q in(-1,0,1)]
    W=lambda n,l,a=34,b=26:dict(wingR=[(l*t/(2*n),0,(-22 if t%2 else 16),(a if t%2 else -b)) for t in range(2*n+1)],wingL=[(l*t/(2*n),0,(22 if t%2 else -16),(-a if t%2 else b)) for t in range(2*n+1)],wingR2=[(l*t/(2*n),0,(-10 if t%2 else 26),(20 if t%2 else -10)) for t in range(2*n+1)],wingL2=[(l*t/(2*n),0,(10 if t%2 else -26),(-20 if t%2 else 10)) for t in range(2*n+1)])
    B=bird_anims(); fix=lambda k:{b:[[q[0],q[1]+(24 if b=='hip' else 0),*q[2:]] for q in v] for b,v in B[k]['b'].items() if b not in('head','wingR2','wingL2')}; r.anims={k:{**B[k],'b':fix(k)} for k in B}; r.anims['idle']['b'].update({k:K(*v) for k,v in W(2,24).items()}); r.anims['walk']['b'].update({k:K(*v) for k,v in W(2,22).items()}); RIGS[r.name]=r
bat()
def bones(r):
    bn=C('#d6ccae','bone'); dk=C('#1d1914'); r.q=[q for q in r.q if q[0] not in('chest','hip','head','armR','armL','foreR','foreL','legR','legL','shinR','shinL')]; r.loft('head',[(46,-2,8,8,2),(49,-1.4,11,11,2.6),(54,-.4,15,15,3.6),(61,.4,14,14,4),(63,.6,9,9)],bn)
    for s in(-1,1): r.box('head',(s*3.4,55.2,-7.6),(4.2,4,1.4),dk); r.box('head',(s*3.4,58.4,-7.8),(5,1.4,1.6),bn,rot=(0,0,s*-10))
    r.box('head',(0,52,-7.4),(2.4,2.6,1.4),dk); r.box('head',(0,49,-7),(8,2,1.2),dk); [r.box('head',(x,49.4,-7.5),(1.4,1.8,1),bn) for x in(-3,-1,1,3)]; r.box('head',(0,46.8,-5.4),(9,2.4,5),bn); r.rod('chest',(0,25,1),(0,47,1),3.4,C('#cfc4a4','ring')); r.box('chest',(0,38,-5.6),(2.6,11,1.4),bn)
    for i in range(5):
        y=43-i*3.4; w=8.4-i*.7
        for s in(-1,1): r.chain('chest',[(0,y+.6,1.4),(s*w,y,2),(s*w,y-1.4,-3),(s*1.4,y-2,-5.6)],[1.6]*4,bn)
    r.box('chest',(0,45.4,0),(19,2.2,3),bn); r.loft('hip',[(20,0,10,6),(25,0,13,7.6)],bn); r.loft('hip',[(23,0,15,10),(26,0,15,10)],C('#5e4630','leather')); r.box('hip',(0,16,-4.6),(7,15,1),C('#8a7656','cloth',cut=6)); r.box('hip',(0,17,4.6),(8,13,1),C('#8a7656','cloth',cut=6)); ir=C('#6e6660','plate',deco=RUST,line='#8a5a38')
    for x,a,f,l,sn in((-1,'armR','foreR','legR','shinR'),(1,'armL','foreL','legL','shinL')):
        cx=x*12; r.rod(a,(cx,44,0),(cx,33,0),2.8,bn); r.box(a,(cx,33,0),(4,3.4,4),bn); r.rod(f,(cx-1,33,0),(cx-1,24,0),1.8,bn); r.rod(f,(cx+1,33,0),(cx+1,24,0),1.8,bn); r.box(f,(cx,22,0),(4.4,4.4,3.4),bn); r.loft(f,[(25,0,5.6,5.6),(31,0,6.6,6.6)],ir,o=(cx,0,0)); r.box(a,(cx+x*1.4,46,0),(10,3.6,11),ir,rot=(0,0,x*18)); r.box(a,(cx+x*2.8,42.4,0),(9,3.4,10),ir,rot=(0,0,x*30)); lx=x*4.4; r.rod(l,(lx,23,0),(lx,13,0),3.2,bn); r.box(l,(lx,12.4,-.6),(4.6,4,4.6),bn); r.rod(sn,(lx,12,0),(lx,3,0),2.8,bn); r.box(sn,(lx,1.4,-2),(5,2.4,9),bn); r.box(l,(x*8.4,19,0),(1.6,8,9),ir,rot=(0,0,x*-10))
        if x<0: r.loft(sn,[(3,0,6,6.4),(11,0,7,7.4)],ir,o=(lx,0,0))
    r.wx,r.wl=-12,12; b,x,y,z=pole(r,z0=26,z1=-28,c='#54402e'); slab(r,b,[(z+2,y+1.4),(z-4,y+3.4),(z-16,y),(z-4,y-3.4),(z+2,y-1.4)],x,1.6,IRON('#7e8084',deco=RUST)); slab(r,b,[(z+4,y-1),(z-3,y-4),(z-7,y-11),(z+2,y-14),(z+10,y-9),(z+7,y-3)],x,1.6,IRON('#7e8084',deco=RUST)); slab(r,b,[(z+3,y+1),(z+2,y+9),(z-2,y+2)],x,1.4,IRON('#7e8084',deco=RUST)); r.box(b,(x,y,26),(4,4,4),IRON('#7e8084',deco=RUST))
man('baekgolchangbyeong',W=16,hold='low',extra=bones)
def spider(n,c,mark,eye,scale=1.0,ab=(24,20,26)):
    r=Form(n,scale); m=C(c,'plate'); h=14; r.bone('hip','root',(0,h,0)).bone('chest','hip',(0,h,0)).bone('head','chest',(0,h,-8)).bone('jaw','head',(0,h-2,-17)); r.loft('chest',[(-9,h,14,10),(-2,h+1,18,12),(8,h+1,12,10)],C(c,'plate',deco=patch(mark,.8,2)),axis='z'); w,hh,l=ab; r.bone('abd','hip',(0,h+3,7)); r.loft('abd',[(6,h+3,8,8),(11,h+7,w*.86,hh*.86),(18,h+9,w,hh),(27,h+8,w*.86,hh*.84),(33,h+6,8,8)],C(c,'plate',deco=both(hoops(mark,9),cracks(mark,1.4,1))),axis='z'); r.loft('head',[(-19,h,11,9),(-14,h+.6,14,11),(-7,h,12,9)],m,axis='z')
    for x,y,q in((-3.4,2.6,2.8),(3.4,2.6,2.8),(-5.6,4.4,1.8),(5.6,4.4,1.8),(-1.6,5.4,1.6),(1.6,5.4,1.6)): r.box('head',(x,h+y-1,-19),(q,q,1.4),C(eye),glow=True)
    for s in(-1,1): r.chain('jaw',[(s*3,h-2,-18),(s*3.6,h-5,-22),(s*2.4,h-10,-21)],[4,3.4,.5],m); r.chain('head',[(s*6,h-1,-16),(s*9,h-2,-23),(s*8,h-8,-25)],[2.6,2.4,1.4],m)
    B=lambda i:C(c,'plate',deco=hoops(mark,7)); wk=crawl(r,4,h,30,26,B,x0=6,z0=-6,dz=4.4,w=4,splay=30); r.anims=bug_anims(wk,web=A(0,2,abd=[(0,0,0,0),(1,-60,0,0),(1.12,30,0,0),(2,0,0,0)],hip=[(0,0,0,0,0,0,0),(1,-14,0,0,0,6,0),(1.12,10,0,0,0,0,0),(2,0,0,0,0,0,0)])); RIGS[n]=r
spider('hyeolgeomi','#34343c','#b02a26','#ff4a3a',1.0)
def wisps():
    r=Form('dokkaebibul',1.1); r.bone('hip','root',(0,30,0))
    for i,(x,y,z,s) in enumerate(((0,34,0,1.15),(-15,22,-3,.95),(14,18,3,1))):
        b=f'w{i}'; r.bone(b,'hip',(x,y,z)); w,h=round(17*s),round(28*s); [r.plate(b,(x,y+h*.28,z),(w,h),flame(BLUE,i+k),rot=(0,a,0),glow=True) for k,a in enumerate((0,60,120))]; r.loft(b,[(y-6*s,z,4,4),(y-2*s,z,8*s,8*s),(y+3*s,z,7*s,7*s),(y+7*s,z,2,2)],C('#e4fffa'),o=(x,0,0),glow=True)
    r.anims=drift(0,4); 
    for k,l in(('idle',48),('walk',30)): r.anims[k]['b'].update(w0=K((0,0,0,-6,0,0,0),(l/2,0,60,6,0,4,0),(l,0,0,-6,0,0,0)),w1=K((0,0,0,6,0,3,0),(l/2,0,-60,-6,2,-3,4),(l,0,0,6,0,3,0)),w2=K((0,0,0,-4,0,-2,0),(l/2,0,60,4,-3,4,-3),(l,0,0,-4,0,-2,0)))
    r.anims['spit']=A(0,2,**{f'w{i}':[(0,0,0,0,0,0,0),(1,0,0,0,(0,8,-8)[i],8,10),(1.1+i*.2,0,0,0,0,0,-22),(2,0,0,0,0,0,0)] for i in range(3)}); RIGS[r.name]=r
wisps()
def cent(r,b,i,z,q,y,k):
    for s,S in((-1,'R'),(1,'L')):
        bb=f'g{S}{i}'; r.bone(bb,b,(s*q*.45,y,z+5)); r.chain(bb,[(s*q*.42,y,z+5),(s*(q*.5+6*k+2),y+2,z+5),(s*(q*.5+9*k+3),y-5,z+7)],[2.6,2.2,.4],C('#8a4028','plate'))
def centhead(r,y,z):
    m=C('#34333a','plate',deco=patch('#7a4632',.6,2)); r.loft('head',[(z-13,y,8,5),(z-7,y+1,15,9),(z+1,y,14,10)],m,axis='z'); [r.box('head',(s*5,y+4,z-10),(3,2.4,3),C('#ff7a3a'),glow=True) for s in(-1,1)]
    for s in(-1,1): r.chain('head',[(s*4,y+3,z-12),(s*9,y+10,z-20),(s*16,y+14,z-22),(s*20,y+10,z-18)],[1.8,1.6,1.4,.5],C('#9a4a2c','ring')); r.chain('jaw',[(s*5,y-2,z-9),(s*9,y-3,z-15),(s*3,y-4,z-20)],[4,3.6,.5],C('#9a4a2c','plate'))
gait=lambda n,l:{f'g{S}{i}':[(l*t/8,0,14*math.sin(math.tau*t/8+i*.9+(s>0)*3.1),s*-10*max(0,math.cos(math.tau*t/8+i*.9+(s>0)*3.1))) for t in range(9)] for i in range(n) for s,S in((-1,'R'),(1,'L'))}
worm('mudeomjine','#3a3940','#2a2930','#5a4038',scale=.92,N=14,w=13,L=9,kind='plate',head=centhead,seg=cent,deco=patch('#6a4636',.5,2),prof=lambda i:1-.03*i)
RIGS['mudeomjine'].anims['walk']['b'].update({k:K(*v) for k,v in gait(14,26).items()}); RIGS['mudeomjine'].anims['idle']['b'].update({k:K(*v) for k,v in gait(14,60).items()})
def keeper(r):
    b,x,y,z=pole(r,z0=26,z1=-22,c='#5e4630'); slab(r,b,[(z+4,y+2),(z+2,y+5.4),(z-10,y+5.4),(z-16,y),(z-10,y-5.4),(z+2,y-5.4),(z+4,y-2)],x,1.6,IRON('#80858a')); r.box(b,(x,y,27),(2.4,8,2.4),WOOD('#5e4630')); r.box(b,(x,y,30),(2.4,8,2),WOOD('#5e4630')); lampart(r,'weaponL',r.wl,20,0,1.05,frame='#3a4450',lit='#8ff4e8'); r.box('head',(0,52,-7.7),(14,9,1),C('#17161a')); r.loft('chest',[(38,0,24,17,5),(47,0,14,12,3)],C('#4a3f38','cloth',cut=5))
man('myojigi',skin='#8f8b80',robe='#34384a',trim='#4a4048',under='#5a5460',sash='#5e4638',pants='#a89f8c',boots='#5a4636',foot='wrap',hair='#8f8b84',style='long',beard='#a8a49a',hat='satgat',skirt=20,flare=4,rag=7,eyes='closed',W=16,hold='low+lamp',hands='#a8a496',extra=keeper)
def armz(r,plume='#c8402a',tg=True):
    m=C('#5b5c64','plate',line='#3a3b42'); r.loft('head',[(52,0,17.4,17,4),(60,0,18,17.4,4),(65,.4,13,13,4),(67,.4,6,6)],lambda i,k:C('#23242a') if k==0 and i==0 else C('#5b5c64','metal')); r.loft('head',[(58,0,19,18.4,4),(60.6,0,19,18.4,4)],C('#44454e','metal')); [r.rod('head',(s*8,62,-2),(s*12,70,-4),4,C('#8a8a90','bone'),w2=.4) for s in(-1,1)]; r.box('head',(4,55.6,-8.6),(4,2.6,1),C('#ff5a34'),glow=True); [r.box('head',(s*8.6,51,-3),(3,10,9),m) for s in(-1,1)]; r.box('head',(0,47,-7.6),(9,3,2),C('#6a7a6a')); [r.box('head',(q,49,-8.2),(1.4,2.4,1),C('#d8d4c0')) for q in(-3,-1,1,3)]
    if tg: tag(r,x=-3,z=-9.8,h=16)
    r.chain('head',[(0,67,1),(0,73,3),(2,74,9),(1,70,15)],[4,4.4,3.6,1],C(plume,'hair')); r.box('head',(4,71,13),(2,4,14),C(plume,'hair',cut=2),rot=(-20,20,0))
def claws(r,c='#9a9ca4',n=3,l=8):
    for f,x in(('foreR',r.wx),('foreL',r.wl)): [r.rod(f,(x+(i-(n-1)/2)*2.4,21,-1.6),(x+(i-(n-1)/2)*3,21-l,-4),2,C(c,'bone'),w2=.3) for i in range(n)]
man('ssangbugangsi',skin='#6f8478',robe='#3a3440',trim='#5a4a48',under='#3a3440',sash='#5a3a30',pants='#35333c',boots='#4c4d55',head=False,W=19,D=12,big=3,armor='#5b5c64',ak='plate',edge='#3a3b42',pads=3,spike='#a8a8ae',tasset=13,skirt=15,rag=6,bracer='#5b5c64',hands='#6a6e70',hold='claw',scale=1.12,extra=lambda r:(armz(r),claws(r),[r.rod(f,(x,28,3),(x*1.2,31,8),3,C('#a8a8ae','metal'),w2=.3) for f,x in(('foreR',r.wx),('foreL',r.wl))]))
# ───────── 6 운몽택
def fin(r,b,x,y,z,pts,c='#a89a68',ray='#6e6440',rot=(0,0,0)): slab(r,b,[(z+a,y+h) for a,h in pts],x,1,C(c,'bark',ray),rot=rot,piv=(x,y,z))
def angler():
    c='#3a6a6a'; spot=patch('#7a5a34',1.1,2)
    def ex(r,g):
        for b in('jaw',): r.q=[q for q in r.q if q[0]!=b]
        hz,hy=g['hz'],g['hy']; m=C(c,'scale',deco=spot); r.bones['jaw']['rot']=(24,0,0); r.bones['jaw']['piv']=(0,hy-6,hz+2)
        r.loft('head',[(hz-18,hy+3,16,8),(hz-10,hy+4,23,12),(hz,hy+3,25,17),(hz+6,hy+1,20,16)],m,axis='z'); r.box('head',(0,hy-1.4,hz-8),(20,2,17),C('#7c3634')); r.loft('jaw',[(hz-19,hy-8,17,6),(hz-8,hy-9,23,8),(hz+3,hy-8,22,9)],C(mix(c,'#c8a878',.35),'scale',deco=spot),axis='z'); r.box('jaw',(0,hy-4.6,hz-8),(18,1.2,20),C('#a8504a'))
        for i in range(6): t=i/5; r.rod('jaw',(-8+16*t,hy-5,hz-18),(-8+16*t,hy+(1 if i%2 else -1),hz-18.6),2,C('#efe4c4'),w2=.3); r.rod('head',(-7+14*t,hy,hz-17),(-7+14*t,hy-(5 if i%2 else 3.6),hz-17.6),1.8,C('#efe4c4'),w2=.3)
        for s in(-1,1):
            [r.rod('jaw',(s*9.6,hy-5,hz-14+i*5),(s*10,hy,hz-14+i*5),1.8,C('#efe4c4'),w2=.3) for i in range(3)]; r.box('head',(s*10,hy+6,hz-9),(4,5,5),C('#23413f')); r.box('head',(s*11.4,hy+6,hz-9.6),(2,3.4,3.4),C('#e8f0b0'),glow=True); fin(r,'head',s*12.6,hy-2,hz+3,[(0,-5),(12,-8),(15,-1),(13,6),(0,5)],rot=(0,s*30,0))
            for b in('legFR','legBR') if s<0 else ('legFL','legBL'): x,_,z=r.bones[b]['piv']; [r.box(b+'2',(x+q*3.4,.8,z-6),(2.4,1.6,6),C('#4f7a72'),rot=(0,-q*18,0)) for q in(-1,0,1)]; r.box(b+'2',(x,.5,z-5),(9,.8,5),C('#a89a68'))
        r.chain('head',[(0,hy+11,hz-6),(0,hy+20,hz-7),(0,hy+26,hz-13),(0,hy+26,hz-20)],[2.8,2.2,1.8,1.4],m); r.bone('lamp','head',(0,hy+26,hz-20)); r.box('lamp',(0,hy+20.6,hz-20),(5.4,6,5.4),C('#d8f8a8'),glow=True); r.box('lamp',(0,hy+24.2,hz-20),(6,1.4,6),C('#2f5554')); fin(r,'chest',0,g['cy']+g['B']*.45,-6,[(-10,0),(-8,7),(-4,10),(-2,6),(3,12),(6,7),(10,10),(12,3),(16,0)]); fin(r,'tailb',0,g['ty'],g['tz']+12,[(0,-2),(10,-12),(13,-5),(17,-9),(16,0),(19,8),(12,7),(10,15),(0,3)])
    quad('neupagwi',c,'#8a9a78',dark='#23413f',scale=1.05,L=30,H=12,W=20,B=18,neck=(1,1),head=(3,3,3),snout=(3,3,3,0),ears=(None,1,1),eye='#e8f0b0',legw=6.4,sock='#37605e',claw='#c8b88a',teeth=0,kind='scale',deco=spot,tail=tailfn((9,6,4,2),(12,8),c,rot=(4,4),kind='scale',deco=spot),extra=ex)
angler()
PALE='#d8f0f0'
def lady(r):
    ic=C('#5ad8c0','ice'); r.bone('orb','hip',(0,33,-17)); r.box('orb',(0,33,-17),(9,9,9),ic,rot=(0,24,0),glow=True); fire(r,'orb',0,36,-17,12,15,('#4fb8b0','#8fe8d8','#c8fff0','#ffffff')); ghost(r,'hip',-6,24,18,13,'#bfe4ea',cut=9,z=1); [r.plate('foreR' if s<0 else 'foreL',(s*12.6,20,2),(8,17),(lambda w,h:lace(w,h)),rot=(0,90,0)) for s in(-1,1)]; [r.box('chest',(s*13,30,8),(3,24,1),C('#cdeef2','cloth',cut=5),rot=(24,s*20,s*8)) for s in(-1,1)]
def lace(w,h,c='#cfeef2'):
    im=Image.new('RGBA',(w,h),(0,0,0,0)); R=ramp(c); [im.putpixel((x,y),R[2+(x%3==0)]) for x in range(w) for y in range(h-(x*5%7))]; return im
man('mulandokkaebi',skin='#cdeaea',robe=PALE,trim='#a8d4dc',under='#eefafa',sash='#9fd0d8',hair='#e6f6f6',style='long',eyes='closed',glow='#6ae0d0',legs=False,skirt=0,W=13,D=9,flare=5,rag=6,hands='#d8f0f0',hold='sit',hover=8,extra=lady)
def toad():
    r=Form('jinheukdukkeobi',1.0); c='#77683f'; m=C(c,'scale',deco=patch('#5c5030',1,2)); be=C('#b8a878','scale'); r.bone('hip','root',(0,12,8)).bone('chest','hip',(0,12,6)).bone('head','chest',(0,20,-10)).bone('jaw','head',(0,17,-8))
    r.loft('chest',[(16,14,20,12),(10,17,34,24),(-2,20,36,28),(-10,20,30,24)],lambda i,k:be if k==4 else m,axis='z'); r.loft('head',[(-27,21,18,9),(-20,24,29,14),(-10,25,32,18),(-4,24,26,18)],m,axis='z'); r.loft('jaw',[(-26,15,18,7),(-18,13.6,28,9),(-7,13,30,12)],be,axis='z'); r.box('head',(0,18,-18),(27,1.2,17),C('#4a3a26')); r.loft('chest',[(3,-9,24,8),(9,-11,28,13),(15,-10,26,10)],be)
    for s in(-1,1):
        r.loft('head',[(28,0,9,9),(33,0,9,9),(36,0,6,6)],m,o=(s*10,0,-15)); r.box('head',(s*12.6,32,-17.4),(5,4.4,5),C('#d8b058'),glow=True); r.box('head',(s*13.4,32,-18),(4.6,1.6,4.6),C('#1a1610')); r.box('head',(s*3,24.6,-26),(1.6,1.6,2),C('#4a4028'))
        S='RL'[s>0]; f='legF'+S; b='legB'+S; r.bone(f,'chest',(s*13,14,-6)).bone(f+'2',f,(s*18,8,-8)); r.rod(f,(s*12,15,-5),(s*18,7,-8),10,m,w2=8,c=.4); r.rod(f+'2',(s*18,8,-8),(s*17,1.6,-13),7.4,m,w2=6,c=.4); [r.box(f+'2',(s*17+q*3.4,.9,-17),(2.6,1.8,7),m,rot=(0,-q*20,0)) for q in(-1,0,1)]
        r.bone(b,'hip',(s*13,14,12)).bone(b+'2',b,(s*20,16,2)); r.rod(b,(s*13,12,15),(s*20,15,2),14,m,w2=10,c=.4); r.rod(b+'2',(s*20,14,2),(s*21,3,13),9,m,w2=6,c=.4); r.box(b+'2',(s*21,1.4,7),(8,2.8,15),m); [r.box(b+'2',(s*21+q*3,.8,-2),(2.4,1.6,6),m,rot=(0,-q*18,0)) for q in(-1,0,1)]
    for i,(x,y,z,q) in enumerate(((-7,33,4,10),(4,35,2,12),(0,32,12,11),(12,30,7,9),(-13,28,10,8),(-4,36,-5,8),(10,31,-4,7),(7,28,16,7),(-10,31,-4,6))): cc='#8a5ac0' if i%3!=1 else '#86b83a'; r.loft('chest',[(-q*.5,0,q*.5,q*.5),(-q*.2,0,q*.95,q*.95),(q*.2,0,q*.95,q*.95),(q*.5,0,q*.5,q*.5)],C(cc,'ice',deco=patch('#a8d84a' if cc=='#8a5ac0' else '#a878d8',1.4,2)),o=(x,y,z),glow=i<3)
    t=C('#c9a866','thatch'); r.loft('chest',[(-12,16,31,22),(-10,16,33,24)],t,axis='z',caps=False); r.box('chest',(0,6,-15),(5,5,4),t); [r.box('chest',(s*3,3,-15.4),(2.4,5,2),t,rot=(0,0,s*24)) for s in(-1,1)]
    G=beast_anims(); jump=A(0,2,root=[(0,0,0,0,0,0,0),(.8,0,0,0,0,-3,2),(1,-22,0,0,0,10,0),(1.12,10,0,0,0,-2,0),(1.4,0,0,0,0,-2,0),(2,0,0,0,0,0,0)],legBR=[(0,0,0,0),(.95,0,0,0),(1.02,50,0,0),(1.15,-10,0,0),(2,0,0,0)],legBL=[(0,0,0,0),(.95,0,0,0),(1.02,50,0,0),(1.15,-10,0,0),(2,0,0,0)])
    r.anims={**G,'idle':A(1,50,jaw=[(0,0,0,0),(20,6,0,0),(28,0,0,0),(50,0,0,0)],chest=[(0,0,0,0),(25,-3,0,0),(50,0,0,0)],head=[(0,0,0,0),(30,0,8,0),(50,0,0,0)]),'walk':A(1,20,root=[(0,0,0,0,0,0,0),(5,-10,0,0,0,10,0),(10,8,0,0,0,0,0),(20,0,0,0,0,0,0)],legBR=[(0,0,0,0),(4,40,0,0),(10,0,0,0),(20,0,0,0)],legBL=[(0,0,0,0),(4,40,0,0),(10,0,0,0),(20,0,0,0)]),'pounce':jump,'spit':A(0,2,head=[(0,0,0,0),(1,-22,0,0),(1.12,10,0,0),(2,0,0,0)],jaw=[(0,0,0,0),(1.1,30,0,0),(1.5,28,0,0),(2,0,0,0)],chest=[(0,0,0,0),(1,-14,0,0),(1.12,8,0,0),(2,0,0,0)])}; RIGS[r.name]=r
toad()
def reed(r):
    g=('#5f7a34','#86a04c','#a8b060'); wm=C('#b89a6a','wood'); r.q=[q for q in r.q if q[0]!='head' or q[1][1]<30]; r.loft('head',[(46,-6,10,3),(50,-7,13,5),(59,-7,14,5),(63,-6,10,4)],wm); r.box('head',(0,54,-10.4),(2.6,6,2.4),C('#a8885a','wood')); r.box('head',(0,49,-9.8),(6,1.8,1),C('#3a2a18')); [r.box('head',(s*3.4,56,-9.8),(3.6,1.8,1),C('#2a1e12')) or r.box('head',(s*3.4,58.4,-10),(4.4,1.2,1),C('#7a5a38'),rot=(0,0,s*-10)) for s in(-1,1)]; r.loft('head',[(47,0,11,10),(60,0,13,12),(64,0,9,8)],C(g[0],'hair'))
    for i in range(15): a=math.radians(-100+i*14.3); x,z=math.sin(a)*6,2-abs(math.cos(a))*2+4; r.rod('head',(x*.8,58,z),(x*2.1,66+3*math.cos(a)+(i%3)*2,z+2),2.4,C(g[i%3],'hair'),w2=.5)
    for x,z,h in((7,4,84),(3,6,90),(10,5,78)): r.rod('chest',(x*.6,42,5),(x*1.8,h,z+4),1.2,C(g[1])); r.rod('chest',(x*1.7,h-7,z+3.6),(x*1.85,h+4,z+4),3.6,C('#6e4428','bark'),c=.4)
    for b,x,y0,y1 in(('armR',-1,33,44),('armL',1,33,44),('foreR',-1,24,33),('foreL',1,24,33),('legR',-.36,12,22),('legL',.36,12,22),('shinR',-.36,3,12),('shinL',.36,3,12)):
        cx=r.wl*x if 'g' not in b and 'n' not in b else 4.4*(1 if x>0 else -1); cx=(4.4 if x>0 else -4.4) if b[:3] in('leg','shi') else r.wl*x; [r.rod(b,(cx+q*3,y0,-3.4),(cx-q*2,y1,-3.6),1.6,C(g[(j+1)%3],'hair')) for j,q in enumerate((-1,1))]; r.box(b,(cx+3*(1 if x>0 else -1),(y0+y1)/2+2,0),(1.4,8,3),C(g[1],'hair',cut=3),rot=(0,0,-24 if x>0 else 24))
    [r.rod('chest',(s*8,28+j*5,-6),(-s*7,34+j*5,-6.4),2,C(g[(j+(s>0))%3],'hair')) for j in range(3) for s in(-1,1)]
    v=C('#5f8a3a','bark'); b,x,y=hand(r); P=[(x,y,-2),(x-2,y-8,-14),(x-6,y-12,-28),(x-12,y-2,-34),(x-14,y+14,-30),(x-8,y+22,-24),(x-3,y+18,-26)]; r.chain(b,P,[2.6,2.4,2.2,2,1.8,1.4,.6],v); [r.box(b,(p[0]+2,p[1]+2,p[2]),(4,2.4,1),C('#86b04c','hair',cut=1),rot=(0,i*60,30)) for i,p in enumerate(P[1:])]
    b,x,y=hand(r,1); r.chain(b,[(x,y,0),(x+3,y-10,-4),(x+7,y-16,-10),(x+12,y-14,-14)],[2.4,2,1.6,.5],v)
man('sucho',skin='#a88a58',robe='#6e8440',trim='#8a7040',under='#8a7040',sash='#8a6a3c',pants='#7a7440',boots='#8a7040',foot='bare',style='bald',eyes='none',sleeve='bare',skirt=6,rag=4,W=13,hold='low',scale=1.05,extra=reed)
def crab():
    r=Form('yeonkkotge',1.05); g='#4f8a3e'; m=C(g,'plate',deco=patch('#79b04e',1,3)); sh=C('#c8b888','bone'); h=15; r.bone('hip','root',(0,h,0)).bone('chest','hip',(0,h,0)).bone('head','chest',(0,h+4,-15)).bone('jaw','head',(0,h,-16)); r.loft('chest',[(9,0,24,20,7),(14,0,36,28,9),(20,0,38,30,10),(22,0,32,24,8)],lambda i,k:sh if i<2 else m); [r.box('chest',(s*6*q,14,-13.4),(5,5,3),sh) for s in(-1,1) for q in(.4,1.4)]
    def pad(w,hh):
        im=Image.new('RGBA',(w,hh),(0,0,0,0)); R=ramp('#5f9a3e'); cx,cy=(w-1)/2,(hh-1)/2
        for x in range(w):
            for y in range(hh):
                a=math.atan2(y-cy,x-cx); q=math.hypot((x-cx)/(w/2),(y-cy)/(hh/2)); e=.94+.06*math.cos(a*9)
                if q<e and not(abs(a+1.5)<.09 and q>.2): im.putpixel((x,y),R[1] if q>e-.09 else R[3] if abs(math.sin(a*4.5))<.13 and q>.12 else R[2])
        return im
    r.plate('chest',(0,24.6,1),(50,44),pad,rot=(-90,0,0)); r.plate('chest',(0,23.4,1),(48,42),pad,rot=(-90,0,0)); r.loft('chest',[(22,0,34,28,9),(24.2,0,20,16,5)],C('#6aa846'))
    r.bone('flower','chest',(7,25,3)); [r.box('flower',(7,27+j*1,3),(6,1.6,16-j*5),C(('#e88ab0','#f4b0c8')[j],'feather'),rot=(-28-j*30,a+j*22,0),piv=(7,26+j,3)) for j in(0,1) for a in range(0,360,45)]; r.box('flower',(7,29,3),(3.6,3,3.6),C('#f2c94a'))
    for s in(-1,1): r.rod('head',(s*5,h+6,-14),(s*5,h+11,-16),2,m); r.box('head',(s*5,h+12.4,-16.4),(3.6,4,3.6),C('#1a1a16')); r.box('head',(s*5.6,h+13,-18),(1.4,1.4,1),C('#f4f4e0'))
    for s,S in((-1,'R'),(1,'L')):
        a,f='arm'+S,'fore'+S; r.bone(a,'chest',(s*15,h+2,-10)).bone(f,a,(s*25,h,-16)); r.rod(a,(s*15,h+2,-10),(s*25,h,-16),7,m,w2=8,c=.4); r.loft(f,[(-32,h-3,11,10),(-25,h-2,15,14),(-17,h-1,12,12)],m,axis='z',o=(s*25,0,0)); cl=C('#a89a80','bone'); slab(r,f,[(-31,h+3),(-41,h+3),(-45,h-1),(-38,h-1),(-31,h-2)],s*27,5,cl); r.bone(f+'2',f,(s*23,h-3,-31)); slab(r,f+'2',[(-30,h-3),(-39,h-4),(-43,h-2),(-38,h-7),(-30,h-9)],s*24,5,cl)
    wk=crawl(r,3,h,24,20,m,x0=15,z0=-4,dz=8,w=4.6,splay=26); wk['hip']=[(0,0,0,-2),(8,0,0,2),(16,0,0,-2)]; P=lambda x:[(0,0,0,0),(1,-50,x*30,0),(1.12,10,-x*24,0),(1.5,8,-x*20,0),(2,0,0,0)]
    r.anims=bug_anims(wk,slash=A(0,2,armR=P(1),armL=P(-1),hip=[(0,0,0,0,0,0,0),(1,-10,0,0,0,3,6),(1.12,8,0,0,0,0,-10),(2,0,0,0,0,0,0)]),shell=A(0,2,hip=[(0,0,0,0,0,0,0),(.5,0,0,0,0,-7,0),(1.7,0,0,0,0,-7,0),(2,0,0,0,0,0,0)],armR=[(0,0,0,0),(.5,0,-60,0),(1.7,0,-60,0),(2,0,0,0)],armL=[(0,0,0,0),(.5,0,60,0),(1.7,0,60,0),(2,0,0,0)])); RIGS[r.name]=r
crab()
def leechhead(r,y,z):
    m=C('#3a5f62','scale',deco=patch('#7a5a34',.8,2)); r.loft('head',[(z-9,y,23,23,7),(z-3,y,21,21,6),(z+3,y,15,15,5)],m,axis='z',caps=False); r.loft('head',[(z-9.6,y,23.6,23.6,7),(z-7.6,y,24,24,7)],C('#7a4a48'),axis='z',caps=False); r.box('head',(0,y,z-5),(17,17,1),C('#3a1218')); r.box('head',(0,y,z-6),(11,11,1),C('#6e2028'))
    for R,n,l in((9,10,6),(6,7,5)):
        for i in range(n): a=i*math.tau/n; r.rod('head',(math.cos(a)*R,y+math.sin(a)*R,z-7.6+(R<8)*2),(math.cos(a)*(R-l*.8),y+math.sin(a)*(R-l*.8),z-10.4),2.2,C('#efe2c0'),w2=.3)
def bristle(r,b,i,z,q,y,k): 
    if i%2==0: [r.rod(b,(math.cos(a)*q*.5,y+math.sin(a)*q*.5,z+5),(math.cos(a)*(q*.5+5),y+math.sin(a)*(q*.5+5),z+7),1.4,C('#a89068'),w2=.5) for a in(0,.9,1.57,2.24,3.14)]
worm('pigeomeori','#33585c','#22393e','#6a5c40',N=12,w=18,L=10,kind='ring',head=leechhead,seg=bristle,deco=patch('#7a5434',.7,2),prof=lambda i:1-.055*i)
def ferry(r):
    T=lambda c='#c2a05a',k=6:C(c,'thatch',cut=k); r.loft('chest',[(26,0,29,22,7),(38,0,22,17,5),(48,0,12,11,3)],T(),caps=False); r.loft('chest',[(37,0,25,19,6),(48,0,12.4,11.4,3)],T('#cfae68',5),caps=False); r.q=[q for q in r.q if q[0]!='head' or q[1][1]>=62]; bn=C('#a8c8b8','bone'); dk=C('#16201e'); r.loft('head',[(46,-2,9,8),(49,-1,12,11),(54,0,15,14),(62,0,14,13)],bn)
    for s in(-1,1): r.box('head',(s*3.6,55,-7.2),(4.6,4.4,1.2),dk); r.box('head',(s*3.6,55,-7.9),(2.4,2.4,1),C('#4ff0d8'),glow=True)
    r.box('head',(0,51.6,-7),(2.2,2.4,1),dk); r.box('head',(0,48.6,-6.8),(8,2.4,1),dk); [r.box('head',(x,48.8,-7.4),(1.3,2,1),bn) for x in(-3,-1,1,3)]
    b,x,y,z=pole(r,z0=30,z1=-26,c='#8a6238',w=2.8); r.box(b,(x,y,30),(3,8,3),WOOD('#8a6238')); slab(r,b,[(z+3,y+2),(z-3,y+5),(z-19,y+5),(z-20,y-5),(z-3,y-5),(z+3,y-2)],x,2,WOOD('#a87c48'))
man('sagong',skin='#7fb0a0',robe='#66807c',trim='#54706c',under='#54706c',sash='#6a6048',legs=False,skirt=0,rag=6,flare=4,W=14,style='bald',eyes='none',hat='satgat',hold='ready',hover=8,hands='#8fc0b0',extra=ferry)
def scutes(r,g):
    m=C('#4c5c30','plate'); [r.rod('chest' if z<0 else 'hip',(x,g['cy']+g['B']*.42,z),(x*1.2,g['cy']+g['B']*.42+4.4,z+2.4),4,m,w2=.6) for z in range(-20,24,6) for x in(-7,-2.4,2.4,7)]; hy,hz=g['hy'],g['hz']
    for s in(-1,1): r.loft('head',[(-3,0,5,7),(1.6,0,4,5)],C('#5f7038','scale'),o=(s*4.6,hy+6,hz-6)); [r.rod('head',(s*(g['sw']*.46-i*.35),hy-3,g['z0']-4-i*4),(s*(g['sw']*.5-i*.35),hy-7.4,g['z0']-4-i*4),1.8,C('#f0e6c8'),w2=.3) for i in range(6)]; [r.rod('jaw',(s*(g['sw']*.42-i*.35),g['jy']+1,g['z0']-6-i*4),(s*(g['sw']*.44-i*.35),g['jy']+5,g['z0']-6-i*4),1.7,C('#f0e6c8'),w2=.3) for i in range(5)]
    for t,w in(('tail',5),('tailb',4)): 
        for i in range(4): z=g['tz']+3+i*5+(17 if t=='tailb' else 0); [r.rod(t,(x,g['ty']+w*.8,z),(x*1.3,g['ty']+w*.8+4,z+2),2.6,m,w2=.4) for x in(-2,2)]
G_CROC=patch('#4f6034',1.0,3)
quad('akeogwi','#6d8040','#c2b880',dark='#4c5c30',scale=1.3,L=44,H=7,W=22,B=13,hip=(.9,.92),neck=(2,-4),head=(15,10,12),snout=(12,8,24,0),snoutc='#74863f',ears=(None,1,1),eye='#f0c040',legw=6.4,sock='#5f7038',claw='#2e3220',teeth=0,gape=18,kind='scale',deco=G_CROC,tail=tailfn((11,8,5,1.6),(20,22),'#6d8040',rot=(-4,-14),kind='scale',deco=G_CROC),extra=scutes)
RIGS['akeogwi'].anims['roll']=A(0,2,root=[(0,0,0,0,0,0,0),(1,-8,0,0,0,2,6),(1.1,0,0,60,0,8,-8),(1.35,0,0,220,0,14,-10),(1.6,0,0,360,0,0,-8),(2,0,0,360,0,0,0)],jaw=[(0,0,0,0),(1,34,0,0),(1.12,-14,0,0),(1.7,-14,0,0),(2,0,0,0)])
# ───────── 7 낙안성 성 밖
BLK='#26262b'
def hoodneck(r,c): r.loft('chest',[(40,0,22,16,5),(48,0,14,12,3)],C(c,'cloth')); r.loft('head',[(45.4,.4,17,15.4,4),(52,.6,17.4,16,4)],C(mul(c,1.2),'cloth'),caps=False)
def scab(r,c='#1e1c20',x=9): r.rod('hip',(x,28,-8),(x+4,18,18),2.8,C(c,'leather')); r.box('hip',(x+.6,27,-6),(3.4,3.4,3),C('#b8924a','metal'))
def tails(r,c,y=27,x=7): r.bone('knot','chest',(x,y,5)); r.box('knot',(x+6,y+1,8),(14,3,1),C(c,'cloth',cut=1),rot=(0,-24,8)); r.box('knot',(x+5,y-4,8),(13,3,1),C(c,'cloth',cut=1),rot=(0,-24,-14))
man('heukgeon',skin='#17161a',robe=BLK,trim='#3a3a42',under='#17161a',sash='#8a2c28',pants='#24242a',boots='#1e1e22',foot='tall',eyes='none',style='bald',hat='wide',hatc='#34323a',skirt=15,flare=5,rag=5,bracer='#34343c',hold='ready',W=16,extra=lambda r:(hoodneck(r,BLK),saber(r,L=38,h=4,c='#b8bec4',curve=3,tip=5,grip='#5e4632',gold='#b8924a'),scab(r),tails(r,'#a8322c')))
def ironmask(r,c='#6c6e72',hz=C('#141318')):
    m=C(c,'metal'); r.loft('head',[(46,0,14,14,3),(50,0,17.4,16.8,3.6),(61,0,17.4,16.8,4),(65,.4,12,12,3)],m); [r.box('head',(s*3.8,55,-8.6),(4.4,2.4,1),C('#141318'),rot=(0,0,s*-10)) for s in(-1,1)]; r.box('head',(0,49.4,-8.5),(7,3,1),C('#141318')); [r.box('head',(x,49.4,-8.9),(1,3,1),m) for x in(-2.4,0,2.4)]; r.box('head',(0,53,-8.8),(2.6,8,2),m); [r.box('head',(s*3.8,57.4,-8.8),(6,2,2),m,rot=(0,0,s*-14)) for s in(-1,1)]; r.loft('head',[(59,0,18.4,17.8,4),(61,0,18.4,17.8,4)],C('#54565c','metal')); [r.rod('head',(s*8,62,-1),(s*11,71,-2),4,m,w2=1) for s in(-1,1)]
def bigblade(r): saber(r,L=40,h=10,c='#9aa0a4',curve=3,tip=9,grip='#6e2e28',gold='#8a6a44'); b,x,y=hand(r); r.box(b,(x,y,8),(4,4,4),C('#8a6a44','metal')); r.box(b,(x,y-1,-12),(2.6,9,10),C('#6e5640','plate'))
man('seongmunmangnani',robe='#4a3a34',trim='#9a6e44',under='#4a3a34',sash='#a8322c',pants='#3a3030',boots='#6a6c72',W=19,big=5,D=11,armor='#74767a',ak='plate',edge='#9a6e44',pads=4,tasset=13,skirt=12,bracer='#74767a',hands='#4a3a34',head=False,hold='shoulder',scale=1.1,extra=lambda r:(ironmask(r),bigblade(r)))
def ninja(r,c,band=None): r.loft('head',[(45.6,0,16.4,15.2,1.2),(52.6,0,16.8,15.6,1.2)],C(c,'cloth'),caps=False); r.loft('head',[(57,0,17,15.8,1.2),(61.6,0,16.8,15.6,2.4),(64.4,0,11,10,3)],C(c,'cloth')); r.box('head',(0,49,-7.6),(12,6.6,1.6),C(c,'cloth')); r.bone('hb','head',(7,59,8)); [r.box('hb',(12,59-i*3,11+i),(12,3,1),C(band or c,'cloth',cut=1),rot=(0,-30,-6-i*16)) for i in(0,1)]
def dirk(r,s,L=11,h=4,c='#b4babf'): b,x,y=hand(r,s); r.rod(b,(x,y,4),(x,y,-4),2.2,C('#2a2426','leather')); r.box(b,(x,y,5.4),(3.6,3.6,1.6),IRON('#8a8e94')); slab(r,b,[(-4,y+h*.5),(-4-L*.5,y+h*.6),(-6-L,y),(-4-L*.5,y-h*.6),(-4,y-h*.5)],x,1.2,IRON(c))
man('bisukkun',robe='#2e3448',trim='#3e465e',under='#23283a',sash='#8a2c30',pants='#2a3042',boots='#23273a',foot='tall',hair='#1a1a20',style='bald',eyes='narrow',skirt=7,bracer='#3a4058',hands='#d0a07a',W=15,hold='dual',extra=lambda r:(ninja(r,'#2e3448'),dirk(r,-1),dirk(r,1),[r.box('chest',(x,30+x*.8,-6.8),(2,7,1.4),IRON('#aeb4ba'),rot=(0,0,-34)) for x in(-5,-1,3)],r.box('chest',(0,33,-6),(3,20,1),C('#5a4030','leather'),rot=(0,0,-52))))
def helmhat(r,c='#4a3a30'): r.loft('head',[(60,0,33,33,9.6),(62,0,31,31,9),(67,0,17,17,5),(71,0,6,6,1.6)],C(c,'plate',line=mul(c,.7))); r.rod('head',(0,71,0),(0,75,0),2,C('#a88a50','metal'))
def patrol(r): helmhat(r); b,x,y=hand(r); r.rod(b,(x,y,28),(x,y,-36),2.4,C('#8fa04e','wood'),c=.4); [r.box(b,(x,y,z),(3.2,3.2,1),C('#6e7e38')) for z in range(-30,28,9)]; spearhead(r,b,x,y,-36,L=15,h=6); lampart(r,'weaponL',r.wl,20,0,1.0)
man('yasun',robe='#3a4058',trim='#8a7048',under='#3a4058',sash='#7a7068',pants='#343a50',boots='#6a4a34',foot='tall',beard='#33241c',eyes='open',style='bald',armor='#5e4636',ak='leather',edge='#8a7048',pads=3,tasset=17,skirt=18,W=16,hold='upright+lamp',extra=patrol,deco=None)
def drunk(r):
    b,x,y=hand(r); g=C('#c8a058','bone'); r.loft(b,[(4,-2,5,5),(10,-2,11,11),(17,-2,13,13),(21,-2,8,8),(24,-2,5,5),(28,-2,8,8),(33,-2,6,6),(36,-2,3,3)],g,o=(x,-3,0)); r.loft(b,[(22,-2,6.4,6.4),(24,-2,6.4,6.4)],C('#8a2c24','cloth'),o=(x,-3,0)); r.box(b,(x,11,-8.8),(6,6,1),C('#a8322c','cloth'),rot=(0,0,45))
    b,x,y=hand(r,1); p=C('#a8603a','stone',deco=cracks('#ffb04a',1.4)); r.loft(b,[(13,-3,8,8),(17,-3,15,15),(22,-3,16,16),(26,-3,10,10),(28,-3,13,13)],p,o=(x,0,0)); fire(r,b,x,27,-3,12,16)
man('sulgaek',robe='#3a3f56',trim='#2c3044',under='#d8a880',sash='#a8322c',pants='#33343e',foot='sandal',beard='#3a2a20',hair='#2a221e',band='#3a4260',skirt=13,rag=4,flare=4,W=16,hold='cup',deco=patch('#6a5038',.4,2),extra=drunk)
def cloakbow(r): bow(r,c='#6e4630'); quiver(r,c='#5a3e2c'); [r.box('sh' and 'shin'+S,(s*4.4,8,0),(8.4,1.6,8.6),C('#a8322c')) for s,S in((-1,'R'),(1,'L'))]
man('heukuigungsu',robe='#2a2a30',trim='#3c3c44',under='#1c1c20',sash='#5a4032',pants='#26262c',boots='#4a3228',foot='tall',style='bald',eyes='none',skin='#c09070',hat='hood',hatc='#2a2a30',cape='#26262c',bracer='#5e4030',skirt=10,W=16,hold='bow',extra=cloakbow)
GO='#c09040'
def studs(r): pass
def mace(r):
    b,x,y,z=pole(r,z0=18,z1=-26,c='#6a4632',w=2.8); m=C('#6c7076','metal'); r.loft(b,[(z-17,y,8,8),(z-14,y,12,12),(z-3,y,12,12),(z,y,8,8)],m,axis='z',o=(x,0,0)); [r.rod(b,(x+math.cos(a)*5.4,y+math.sin(a)*5.4,z-4-k*4.6),(x+math.cos(a)*10,y+math.sin(a)*10,z-4-k*4.6),2.8,C('#8a8e94','metal'),w2=.8) for k in range(3) for a in [q*math.tau/8+k*.4 for q in range(8)]]; r.box(b,(x,y,18),(5,5,5),m)
def gen_helm(r,c,plume=None,ed=GO): r.rod('head',(0,66,0),(0,72,0),2.4,C(ed,'metal'),w2=.8) if not plume else (r.rod('head',(0,66,0),(0,70,0),2,C(ed,'metal')),r.chain('head',[(0,69,1),(0,74,3),(1,76,9),(1,70,15)],[4,5,4.6,1],C(plume,'hair')),r.box('head',(1,71,13),(3,10,2),C(plume,'hair',cut=4),rot=(-20,0,0)))
man('gyeongbidaejang',robe='#7a2e28',trim=GO,under='#7a2e28',sash='#a8322c',pants='#3a3a40',boots='#5a4030',beard='#2a1e18',hair='#2a1e18',eyes='angry',armor='#5c6068',ak='lamel',edge=GO,pads=4,spike=GO,tasset=15,skirt=15,bracer='#6a5038',helm='#5c5a5c',cape='#8a2a26',W=19,D=12,big=5,scale=1.2,hold='shoulder',extra=lambda r:(gen_helm(r,'#5c5a5c'),mace(r),r.box('chest',(0,38,-8.2),(12,9,1.6),C('#6c7078','lamel',line=GO)),[r.rod('head',(s*8,64,-2),(s*11,69,-3),2.6,C(GO,'metal'),w2=.4) for s in(-1,1)]))
def silver(r):
    ninja(r,'#24262e','#a8322c'); m=C('#d2d8dc','metal'); r.loft('head',[(45,-6.4,6,4),(49,-7,11,4),(56,-7.4,14,4),(61,-6.6,13,4)],m); [r.box('head',(s*3.4,54.6,-9.6),(4.4,2,1),C('#15151a'),rot=(0,0,s*14)) for s in(-1,1)]; r.box('head',(0,52,-9.8),(2,6,1.6),m); r.box('head',(0,58.6,-9.2),(2,4,1),C('#9aa2a8','metal'))
    [saber(r,s,L=22,h=3.8,c='#c8ced2',curve=3,tip=4,gold=GO) for s in(-1,1)]; tails(r,'#a8322c')
man('eunmyeonjagaek',robe='#262830',trim='#3c3f4a',under='#1c1e24',sash='#a8322c',pants='#24262e',boots='#343842',foot='tall',style='bald',eyes='none',skin='#1c1e24',armor='#343842',ak='plate',edge='#565c6a',pads=2,skirt=9,tasset=8,bracer='#3c404c',hands='#24262e',W=15,hold='dual',scale=1.05,extra=silver)
# ───────── 8 홍엽협
def firetail(n=1,s=1.0,spread=34):
    def f(r,g):
        for i in range(n):
            a=(i-(n-1)/2)*spread; t=f'tail{i or ""}'; y,z=g['ty'],g['tz']; r.bone(t,'hip',(0,y,z),(38,a,0)).bone(t+'b',t,(0,y,z+13*s),(24,0,0)); r.loft(t,[(z-1,y,4*s,4*s),(z+8*s,y,7*s,7*s),(z+14*s,y,9*s,9*s)],C('#d2582a','fur'),axis='z'); r.loft(t+'b',[(z+12*s,y,9*s,9*s),(z+18*s,y,12*s,12*s),(z+25*s,y,8*s,8*s),(z+33*s,y,1,1)],lambda q,k:C(('#ee7a2a','#f6a83a','#fbd060')[q],'hair'),axis='z',glow=True); [r.rod(t+'b',(x*4*s,y+q*4*s,z+17*s),(x*8*s,y+q*8*s,z+(26+q)*s),4*s,C('#f29a34','hair'),w2=.5,glow=True) for x,q in((-1,0),(1,0),(0,1),(0,-1))]
    return f
def foxface(w='#f0e2cc'):
    def f(r,g): hy,hz=g['hy'],g['hz']; [r.box('head',(s*5.4,hy-2.6,hz-6),(3,6,8),C(w,'fur',cut=2),rot=(0,s*-8,s*8)) for s in(-1,1)]; r.box('chest',(0,g['cy']+1,-g['L']/2-1.4),(8,11,3),C(w,'fur',cut=4),rot=(-12,0,0))
    return f
FOX=dict(belly='#f0e2cc',dark='#5a2018',L=30,H=17,W=11,B=12,neck=(3,7),head=(12,11,10),snout=(5,5,8,.6),snoutc='#f0e2cc',ears=('point',5.4,10,'#7a2a1c'),legw=4.2,sock='#5a2018',claw='#2a1410')
quad('hongyeop','#d8522a',eye='#f0a030',tail=firetail(1,1.1),extra=foxface(),**FOX)
def scarfcape(r): r.loft('chest',[(41,0,20,15,5),(48,0,15,13,4)],C('#a8382a','cloth')); r.bone('cape','chest',(4,44,6),(18,0,0)); r.box('cape',(4,33,8),(20,22,1.4),C('#a8382a','cloth',cut=6)); saber(r,L=36,h=4.4,c='#b8bec2',curve=2.4,gold=GO,grip='#3a2a24'); scab(r); tails(r,'#3a3438',y=58,x=6)
man('danpunghyeopgaek',robe='#9a3428',trim='#c88a44',under='#3a3440',sash='#5a4030',pants='#34303a',boots='#3a2c28',foot='wrap',hair='#241c1a',style='short',eyes='closed',hat='satgat',skirt=15,flare=5,rag=5,bracer='#4a3830',W=16,hold='low',extra=scarfcape)
bird('bulgeundoksuri','#9a3822','#d8824a',('#a83c20','#e8a870'),beak='#f0b030',hook=3,eye='#f0c040',leg='#e8a830',headc='#f4ead8',ruffc='#f4ead8',tip='#d8642a',tailc='#c8583a',scale=1.3,span=1.25,tail=16,bw=13,feat=8)
def leafspirit():
    r=Form('danpungwonryeong',1.05); r.bone('hip','root',(0,30,0)); r.bone('core','hip',(0,34,0)); L=lambda w,h:maple(w,h); r.plate('core',(0,40,-3),(26,28),L,rot=(0,0,-14)); r.plate('core',(1,38,2),(20,22),lambda w,h:maple(w,h,'#b83c20','#e88a3a'),rot=(0,40,20)); [r.box('core',(x,y,z),(s,s,s),C('#f06a3a','ice'),rot=(30,45,0),glow=True) for x,y,z,s in((-4,26,2,7),(6,24,-2,6),(0,20,3,5))]
    for j,(R,y,n,w) in enumerate(((21,34,10,7),(16,25,8,6),(10,16,6,5),(5,8,4,4))):
        b=f'ring{j}'; r.bone(b,'hip',(0,y,0),((8,-6,5,0)[j],0,(-10,8,-6,0)[j])); [r.box(b,(math.sin(q)*R,y+i*.7,-math.cos(q)*R),(R*.62,w*(1-.5*i/n),1.4),C(('#f0a040','#e8642c')[i%2],'hair',cut=1),rot=(0,-math.degrees(q),4),glow=True) for i in range(n) for q in [i/n*4.9]]
    for i in range(7): a=i*2.1; r.bone(f'lf{i}','hip',(math.sin(a)*25,16+i*5,math.cos(a)*25)); r.plate(f'lf{i}',(math.sin(a)*25,16+i*5,math.cos(a)*25),(11,12),L,rot=(i*30,i*50,i*40))
    r.anims=drift(0,3); 
    for k,l in(('idle',48),('walk',30)): r.anims[k]['b'].update(core=K((0,0,0,-6),(l/2,0,30,6),(l,0,0,-6)),**{f'ring{j}':K((0,0,0,0),(l,0,360*(1+j%2),0)) for j in range(4)},**{f'lf{i}':K((0,0,0,0,0,0,0),(l/2,40,180,30,0,5,0),(l,0,360,0,0,0,0)) for i in range(7)})
    r.anims['cast']['b'].update({f'ring{j}':K((0,0,0,0),(1,0,360,0),(2,0,1080,0)) for j in range(4)}); RIGS[r.name]=r
leafspirit()
def halberd(r,z1=-28,c='#5a3a2c'): b,x,y,z=pole(r,z0=26,z1=z1,c=c,w=2.6); spearhead(r,b,x,y,z,L=15,h=6,tassel=None); slab(r,b,[(z+4,y+1),(z+2,y+7),(z+7,y+13),(z-3,y+12),(z-7,y+6),(z-3,y+1)],x,1.6,IRON('#8e9499')); slab(r,b,[(z+3,y-1),(z,y-8),(z-3,y-1)],x,1.6,IRON('#8e9499')); r.box(b,(x,y,z+3),(4,4.4,6),C(GO,'metal'))
man('jangyobyeong',robe='#7a2c26',trim=GO,under='#7a2c26',sash='#8a5a34',pants='#6a2824',boots='#4a4640',beard='#2a1e18',hair='#2a1e18',eyes='angry',armor='#6a5a48',ak='lamel',edge=GO,pads=3,tasset=15,skirt=15,bracer='#6a5a48',helm='#5e4a40',W=17,hold='upright',extra=lambda r:(gen_helm(r,0,'#a8281e'),halberd(r)))
def flamefin(r,g):
    for i in range(11): z=-22+i*4.2; b='chest' if z<0 else 'hip'; h=9+3*math.sin(i*2.1); r.plate(b,(0,g['cy']+g['B']*.42+h/2,z),(7,h),flame(FIRE,i),rot=(0,90,0),glow=True); r.plate(b,(0,g['cy']+g['B']*.42+h*.4,z),(5,h*.8),flame(FIRE,i+1),rot=(0,20,0),glow=True)
    for t,w,z0 in(('tail',5,2),('tailb',3,20)): [r.plate(t,(0,g['ty']+w+2,g['tz']+z0+i*6),(6,8),flame(FIRE,i),rot=(0,90,0),glow=True) for i in range(3)]
LAV=both(cracks('#ff8a2a',1.6),patch('#a83c1c',.6,2))
quad('dorongnyong','#4a342e','#c8562a',dark='#2e201c',scale=1.12,L=40,H=9,W=17,B=12,neck=(2,-1),head=(17,11,13),snout=(14,8,7,0),snoutc='#54382e',ears=(None,1,1),eye='#ffc040',legw=6,sock='#4a342e',claw='#e8742a',teeth=0,gape=4,kind='scale',deco=LAV,tail=tailfn((9,7,5,2),(18,20),'#4a342e',rot=(-6,-30),kind='scale',deco=LAV),extra=flamefin)
def foxbell(r,g): foxface()(r,g); collar(r,g); z=-g['L']/2-3; r.box('chest',(0,g['cy']-3,z),(5,5,1.6),C('#e0b050','metal'),rot=(0,0,45)); r.box('chest',(0,g['cy']-9,z),(2.6,7,1.6),C('#3f8a6a','hair',cut=2)); [r.box('head',(x,g['hy']+4,g['hz']-8.4),(1.6,3.4,1),C('#f8d070'),glow=True) for x in(-2,0,2)]; r.bone('orb','hip',(0,0,0)); fire(r,'orb',-13,2,-24,9,12)
quad('sammihongho','#d84a26',eye='#ffc840',tail=firetail(3,1.25,38),tails=3,extra=foxbell,scale=1.3,**FOX)
def tigermask(r):
    o=C('#e0842e','fur'); wh=C('#f0e6d4','fur'); k=C('#241a16'); r.loft('head',[(45,-1,16,14,3),(49,-1,20,17,4),(60,-.4,20,17,5),(64,0,14,13,4)],o); [r.box('head',(s*7.4,48.6,-7),(6,10,5),C('#f0e6d4','fur',cut=4),rot=(0,s*-16,s*14)) for s in(-1,1)]; r.loft('head',[(-14,51,9,5.4),(-8,52,12,8)],wh,axis='z'); r.box('head',(0,53.4,-14),(5,2.4,2),C('#c0504a')); r.box('head',(0,47.4,-9.4),(9,4,3),C('#6e1f1c')); [r.rod('head',(s*3.4,49.4,-13),(s*3.6,44,-12.6),2,wh,w2=.4) for s in(-1,1)]; r.box('head',(0,44.8,-9.6),(10,2.4,4),wh)
    for s in(-1,1): r.box('head',(s*5,56.4,-9),(4.4,2.6,1.4),C('#ffe070'),glow=True,rot=(0,0,s*14)); r.box('head',(s*5,59,-9),(6.4,2,2),wh,rot=(0,0,s*16)); r.loft('head',[(0,0,7,2.4),(5,0,5,2)],o,o=(s*8.4,62,0),rot=(0,s*-14,s*22)); [r.box('head',(s*(9.9),60-i*4,-2),(1.4,1.6,8-i),k) for i in range(4)]
    [r.box('head',(0,62.4-i*2.4,-8.6+i*-.1),(9-i*3,1.2,1.2),k) for i in range(3)]
def hammer(r):
    b,x,y,z=pole(r,z0=22,z1=-32,c='#5a3a2c',w=3.2); m=C('#6c6e74','plate',line=GO); r.box(b,(x,y,z-2),(9,9,13),C('#6a4a34','leather')); r.box(b,(x,y+8,z-2),(11,14,16),m); r.box(b,(x,y+13,z-2),(11.6,3,16.6),C(GO,'metal')); slab(r,b,[(z+6,y-4),(z+9,y-15),(z-13,y-15),(z-10,y-4)],x,3,IRON('#8e9296')); r.box(b,(x,y,22),(4,4,4),C(GO,'metal')); r.box(b,(x,y-5,22),(2.4,7,2.4),C('#d0a050','hair',cut=2))
man('sangunsu',robe='#8a2c26',trim=GO,under='#8a2c26',sash='#c09a5a',pants='#33303a',boots='#4a3a30',head=False,armor='#4a4650',ak='lamel',edge=GO,pads=4,tasset=16,skirt=15,bracer='#5a4a40',W=20,D=13,big=6,hands='#5a4036',scale=1.3,hold='shoulder',extra=lambda r:(tigermask(r),hammer(r),r.loft('chest',[(41,0,26,19,6),(47,0,19,16,5)],C('#f0e6d4','fur',cut=4),caps=False)))
# ───────── 9 무영사 터
def smoke(r,b,x,y,z,s=1.0,n=3): [r.plate(b,(x+(i%2)*4*s-2*s,y+i*6*s,z),(8*s,9*s),flame(ASH,i*2),rot=(0,40*i,0)) for i in range(n)]
def beads(r,b,pts,w,c='#a8322c',glow=False): [r.box(b,p,(w,w,w),C(c),rot=(20,45*(i%2),0),glow=glow) for i,p in enumerate(pts)]
def loop(cx,cy,cz,R,n,ry=1.2,pl='xy'): return [((cx+math.sin(a)*R,cy+math.cos(a)*R*ry,cz) if pl=='xy' else (cx,cy+math.cos(a)*R*ry,cz+math.sin(a)*R)) for a in [i*math.tau/n for i in range(n)]]
def novice(r):
    b,x,y,z=pole(r,z0=26,z1=-36,c='#5a3c28',w=2.8); beads(r,b,[(x+math.sin(a)*7,y-7+math.cos(a)*8,-26) for a in [i*math.tau/12 for i in range(12)]],2.4); r.box(b,(x,y-18,-26),(2.4,6,2.4),C('#a8322c','hair',cut=2)); r.box('chest',(1,36,0),(r.W+2,8,r.D+3),C('#c8862e','cloth'),rot=(0,0,-34)); r.loft('armL',[(33,0,9.6,10),(45,0,9.6,10)],C('#c8862e','cloth',cut=3),o=(r.wl,0,0)); smoke(r,'chest',10,38,9,1.1); smoke(r,'chest',-9,30,9,.9,2); [r.box('head',(s*3.6,53.8,-7.8),(3.2,2,1),C('#ff3a30'),glow=True) for s in(-1,1)]
man('samiseung',robe='#b8b0a4',trim='#8a8278',under='#d8d0c0',sash='#c8862e',pants='#c8c0b0',foot='wrap',boots='#8a6a44',style='bald',eyes='angry',hair='#5a4a40',skirt=14,W=15,scale=.92,hold='upright',extra=novice)
def moktak():
    r=Form('moktakgwi',1.0); w=C('#9a6636','wood'); d=C('#4a2c18','wood'); r.bone('hip','root',(0,32,0)).bone('chest','hip',(0,32,0)).bone('head','chest',(0,40,0)).bone('jaw','head',(0,38,8)); r.loft('jaw',[(27,0,18,17,5),(31,0,28,26,8),(38,0,31,29,9)],w); r.loft('head',[(41,0,31,29,9),(50,0,29,27,8),(57,0,19,17,6),(59,0,10,9,3)],w); r.loft('head',[(37.6,1,26,23,7),(41.4,1,26,23,7)],C('#1e120a')); [r.loft('head',[(y,0,q,q-2,8),(y+1,0,q,q-2,8)],d,caps=False) for y,q in((45,31),(51,29))]
    for s in(-1,1): r.loft('head',[(-2,0,7,3,2),(2,0,7,3,2)],d,o=(s*8,47.6,-13.4)); r.box('head',(s*8,47.6,-15),(3,2,1),C('#7fe8e0'),glow=True)
    ghost(r,'chest',4,29,17,15,'#8a7a62',cut=9)
    for s,S in((-1,'R'),(1,'L')): m='mal'+S; r.bone(m,'hip',(s*25,28,-4)); r.rod(m,(s*25,20,-4),(s*27,40,-5),2.4,WOOD('#7a5230')); r.loft(m,[(38,0,6,6),(40,0,9,8),(47,0,9,8),(49,0,6,6)],C('#a8845a','wood'),o=(s*27,0,-5))
    r.bone('fl','hip',(0,40,0)); fire(r,'fl',-22,54,2,7,11,BLUE); fire(r,'fl',20,58,4,8,12,BLUE); hit=lambda s:[(0,0,0,s*-10,0,0,0),(.8,0,0,s*-46,s*4,4,0),(1,0,0,s*-50,s*4,4,0),(1.1,0,0,s*30,s*-6,0,0),(1.3,0,0,s*-30,0,2,0),(1.45,0,0,s*30,s*-6,0,0),(2,0,0,s*-10,0,0,0)]
    r.anims=drift(0,4); r.anims['ring']=A(0,2,malR=hit(1),malL=hit(-1),jaw=[(0,0,0,0),(1,0,0,0),(1.1,24,0,0),(1.7,22,0,0),(2,0,0,0)]); [r.anims[k]['b'].update(malR=K((0,0,0,10,0,0,0),(l/2,0,0,-6,0,3,0),(l,0,0,10,0,0,0)),malL=K((0,0,0,-10,0,0,0),(l/2,0,0,6,0,3,0),(l,0,0,-10,0,0,0))) for k,l in(('idle',48),('walk',30))]; RIGS[r.name]=r
moktak()
CU='#9a6234'; VERD=patch('#4f8a72',1.0,3)
def censer(r):
    m=C(CU,'metal',deco=VERD); ln=C(mul(CU,.7),'metal'); r.q=[q for q in r.q if q[0] not in('chest','head')]; r.loft('chest',[(20,0,28,22,3),(26,0,33,26,3),(46,0,33,26,3),(48,0,30,23,3)],m); r.loft('chest',[(48,0,24,18,2),(53,0,24,18,2)],m); r.loft('chest',[(53,0,33,25,3),(57,0,34,26,3)],m); r.box('chest',(0,57,0),(26,1,18),C('#c84a1e'),glow=True); [r.box('chest',(s*15,30+j*12,-13.2),(3,10,1),ln) for s in(-1,1) for j in(0,1)]; r.box('chest',(0,45.4,-13.2),(28,1.6,1),ln)
    for s in(-1,1): r.chain('chest',[(s*13,56,0),(s*17,62,0),(s*17,68,0),(s*11,69,0)],[4,4,4,3],m); r.box('chest',(s*5,40,-14),(5,3,2),C('#ffb040'),glow=True,rot=(0,0,s*12)); r.box('chest',(s*5,43,-14),(8,2.4,3),m,rot=(0,0,s*16)); r.box('chest',(s*9,38,-13.8),(4,6,2),m,rot=(0,0,s*20)); r.rod('chest',(s*5,35,-14.6),(s*5,30.6,-15),2,C('#e8c890','bone'),w2=.4)
    r.box('chest',(0,37.6,-15),(6,5,4),m); r.box('chest',(0,33,-13.6),(14,4,1.4),C('#2a1410')); r.bone('head','chest',(0,57,0)); [r.plate('head',(x,63+h/2-6,z),(9,h),flame(FIRE,i),rot=(0,i*50,0),glow=True) for i,(x,z,h) in enumerate(((-6,0,14),(5,2,17),(0,-3,20),(0,4,13)))]; smoke(r,'head',2,74,0,1.5); [r.plate('foreR' if s<0 else 'foreL',(r.wl*s+s*4,28,2),(9,14),flame(FIRE,s),rot=(0,30*s,0),glow=True) for s in(-1,1)]; claws(r,'#b8a080',3,7)
golem('hwangnohwaryeong',CU,scale=1.0,kind='metal',deco=VERD,head=lambda r:None,W=30,D=22,arm=9,fist=9,leg=10,belt=CU,joint='#7a4a28',extra=censer)
golem('nahansang','#85877c',scale=1.25,deco=both(MOSS,cracks('#ffb83a',.9)),W=28,D=17,arm=12,fist=15,leg=12,eye='#ffc04a',joint='#76786e')
def spidermonk(n,legc,extra,dy=0,reach=30,knee=34,nleg=4,body=None,foot=None,lw=3.6,**k):
    """윗몸은 사람, 아래는 긴 다리 여러 쌍."""
    r=man(n,legs=False,skirt=0,hover=dy,extra=extra,**k); wk=crawl(r,nleg,20+dy,reach,knee,C(legc,'wood' if not foot else 'bone'),x0=6,z0=-7,dz=5,par='root',w=lw,splay=34,foot=foot); r.anims['walk']=dict(loop=1,len=16,b={**{q:v for q,v in ((q,[[t*16/r.anims['walk']['len'],*z] for t,*z in v]) for q,v in r.anims['walk']['b'].items()) if q[:3] not in('leg','shi')},**{q:K(*v) for q,v in wk.items()}})
    for a in r.anims.values(): [a['b'].pop(q,0) for q in('legR','legL','shinR','shinL')]
    return r
def rosary(r):
    c='#8a4a2c'; [beads(r,'chest',[(s*(8-i*.6),44-i*3,-7-math.sin(i/5*3.1)*1.5) for i in range(7)],3.2,c) for s in(-1,1)]; beads(r,'chest',[(x,23,-9) for x in(-3,0,3)],3.4,c); r.box('chest',(-2,36,0),(r.W+2,9,r.D+3),C('#c8862e','cloth',deco=patch('#8a5a2a',.8,2)),rot=(0,0,34)); b,x,y=hand(r); beads(r,b,[(x+i*1.6,y-3-abs(i)*-.6*0-math.cos(i/3)*4,-3) for i in range(-3,4)],2.8,c)
spidermonk('geomiseung','#7a5230',rosary,dy=6,robe='#8a7262',trim='#6a5648',under='#a8927a',sash='#a8322c',style='bald',eyes='closed',hat='satgat',rag=5,W=14,hold='sit')
def bellman(r):
    pole_=pole(r,z0=22,z1=-28,c='#6a4a30',w=3); b,x,y,z=pole_; m=C('#4f7a50','metal',deco=patch('#6a9a68',.6,2)); r.loft(b,[(-13,z,13,13,3),(-11,z,15,15,3),(-4,z,13,13,3),(4,z,13,13,3),(11,z,15,15,3),(13,z,13,13,3)],m,o=(x,y,0)); r.box(b,(x,y,22),(4.4,4.4,4),C(GO,'metal')); r.bone('bell','chest',(0,40,12)); bellbody(r,'bell',18,1.05,c='#4a6e50',z=r.D/2+15); [r.rod('chest',(s*9,46,-8),(s*7,28,-9),2.4,C('#c9a866','thatch')) for s in(-1,1)]; [r.rod('chest',(s*9,47,-7),(s*6,50,14),2.4,C('#c9a866','thatch')) for s in(-1,1)]
man('jongpasu',robe='#c8862e',trim='#8a5a24',under='#c8862e',sash='#c9a866',pants='#6a5a40',foot='wrap',boots='#8a6a44',style='bald',eyes='angry',hair='#3a2a20',armor='#5a7c50',ak='lamel',edge='#a8843e',pads=3,tasset=13,skirt=15,bracer='#5a7c50',W=20,D=12,big=6,scale=1.15,hold='ready',extra=bellman)
def chime():
    r=Form('punggyeongryeong',1.0); r.bone('hip','root',(0,30,0)).bone('chest','hip',(0,36,0)).bone('head','chest',(0,42,0)); ghost(r,'chest',6,48,22,18,'#a8dcd0',cut=14,glow=True,z=1); ghost(r,'chest',12,40,27,20,'#cfeee6',cut=16,z=4); dk=C('#1c3a38'); [r.box('head',(s*4.6,42,-9.4),(4,5,1.4),dk,rot=(0,0,s*10)) for s in(-1,1)]; r.box('head',(0,34.6,-9.4),(4,6.4,1.4),dk); T='#2f6a54'; tileroof(r,'chest',49,42,34,14,c=T,rim='#8a4e2c'); [r.rod('chest',(s*17,51,-13),(s*17,56,-10),2,C('#8a4e2c','wood')) for s in(-1,1)]; r.rod('chest',(0,66,0),(0,76,0),1.6,C('#8a8e94','ring')); [r.box('chest',(sx*20,53,sz*16),(7,4,7),C('#a8623a','stone'),rot=(0,45,sx*-16)) for sx in(-1,1) for sz in(-1,1)]
    P={}
    for i,(x,z) in enumerate(((-17,-14),(17,-14),(17,14),(-17,14))):
        b=f't{i}'; r.bone(b,'chest',(x,49,z)); r.rod(b,(x,49,z),(x,40,z),1,C('#8a8e94')); m=C('#a8683a','scale'); 
        if i%2==0: slab(r,b,[(z-3,40),(z+3,37),(z+4,31),(z+1,27),(z+4,22),(z-4,22),(z-1,27),(z-4,31),(z-3,37)],x,2.6,m); r.box(b,(x,35.6,z-1),(3,1.4,1.4),dk)
        else: r.loft(b,[(28,0,8,8),(31,0,7,7),(37,0,5,5),(39,0,2,2)],C('#5a8a70','metal'),o=(x,0,z)); r.box(b,(x,24.6,z),(3,5,1),C('#a8683a'))
        P[b]=lambda l,i=i:K((0,8,0,-10),(l/2,-8,0,10),(l,8,0,-10))
    r.anims=drift(0,4); [r.anims[k]['b'].update({b:f(l) for b,f in P.items()}) for k,l in(('idle',48),('walk',30))]; r.anims['ring']['b'].update({b:K((0,0,0,0),(1,0,0,30),(1.2,0,0,-40),(1.4,0,0,36),(1.6,0,0,-26),(2,0,0,0)) for b in P}); RIGS[r.name]=r
chime()
def highmonk(r):
    P=C('#8a2c24','cloth',hem='#c8862e'); Y=C('#c8862e','cloth'); [r.rod('hip',(s*5,22,0),(s*16,17,-7),10,Y,w2=9,c=.4) or r.rod('hip',(s*16,17,-7),(-s*3,15,-15),9,Y,w2=6,c=.4) for s in(-1,1)]; r.loft('hip',[(11,0,30,24,7),(16,0,27,21,6),(24,0,18,13,4)],P); r.box('hip',(0,8,-9),(13,13,1.4),C('#8a2c24','cloth',cut=4)); r.box('chest',(1.4,36,0),(r.W+3,12,r.D+3.4),C('#a8301e','cloth',deco=patch('#d88a3a',.8,2)),rot=(0,0,-36)); r.box('chest',(8,42,-7),(4,4,1.6),C(GO,'metal')); r.box('head',(0,42,-9),(9,17,3),C('#ece8dc','hair',cut=7),rot=(6,0,0)); [r.box('head',(s*3.6,56.8,-8),(5.4,1.8,1.6),C('#ece8dc','hair'),rot=(0,0,s*-8)) for s in(-1,1)]; [r.box('head',(s*3.6,47.4,-8.6),(4,2,2),C('#ece8dc','hair'),rot=(0,0,s*-16)) for s in(-1,1)]
    r.spin=orbit(r,None,8,31,30,charm('#f0c258','#a8281c'),(9,17),yv=3)
def spinner(r,n='o',l=dict(idle=64,walk=22),turn=1):
    for k,a in r.anims.items():
        L=a['len']; a['b'][n]=K((0,0,0,0),(L,0,360*(1 if a['loop'] else 2)*turn,0))
r=man('jeokbugoseung',robe='#c8862e',trim='#8a2c24',under='#c8862e',sash='#8a2c24',style='bald',eyes='closed',age=2,hair='#ece8dc',legs=False,skirt=0,W=16,flare=6,hold='sit',hover=12,extra=highmonk); r.q=[q for q in r.q if not(q[0]=='hip' and min(p[1] for p in q[1:4])<8 and q[4].size[1]>10 and q[4].size[0]<9)]; spinner(r)
# ───────── 10 북설령
def stripes(c='#4a5058'):
    def f(im,d,w,h,face):
        for x in range(1,w,5): y0=(x*7)%4; d.line((x,y0,x+1,h*2//3+y0),fill=hx(c)); d.line((x+1,y0,x+1,h//2),fill=hx(c))
    return f
WH=dict(belly='#f4f8fa',kind='fur')
def tigface(r,g): hy,hz=g['hy'],g['hz']; [r.box('head',(s*6.4,hy-3,hz-6),(4,9,7),C('#f4f8fa','fur',cut=3),rot=(0,s*-14,s*10)) for s in(-1,1)]; [r.box('head',(0,hy+g['hh']*.5-.2-i*1.6,hz-9-i*.4),(8-i*2.4,1.2,1.4),C('#4a5058')) for i in range(3)]; [r.rod('head',(s*3.4,hy-3+q,g['z0']-5),(s*13,hy-4+q*3,g['z0']-6),.6,C('#a8e4f4'),glow=True) for s in(-1,1) for q in(-1,0,1)]
quad('baekho','#dfe6ea',dark='#5a626a',scale=1.25,L=42,H=17,W=17,B=17,neck=(2,1),head=(16,14,12),snout=(9,8,6,1),snoutc='#f4f8fa',ears=('round',5,5,'#c8d0d6'),eye='#5fe0f0',legw=6.6,fr=1.12,sock='#eef3f6',claw='#3a4048',deco=stripes(),tail=tailfn((5,4.4,4.6,4),(16,18),'#dfe6ea',rot=(-20,40),tip='#5a626a',deco=hoops('#4a5058',5)),extra=tigface,**WH)
ICE='#9fdcec'
def iceh(r,b,p,q,w,w2=.4,c=ICE,glow=False): r.rod(b,p,q,w,C(c,'ice'),w2=w2,glow=glow)
def yaksha(r):
    for s in(-1,1): r.chain('head',[(s*5,61,-3),(s*9,66,-4),(s*11,73,-5),(s*9,80,-7)],[6,5,4,.6],C(ICE,'ice')); r.rod('head',(s*4,47,-8.6),(s*4.6,52,-9.4),2.4,C('#f0f4f0','bone'),w2=.5); r.box('head',(s*10,54,1),(6,5,2),C('#4a86b8'),rot=(0,s*30,s*24)); r.box('head',(s*3.6,53.6,-7.9),(3.4,2,1),C('#c8fff8'),glow=True); [iceh(r,'armR' if s<0 else 'armL',(s*(14+q*2),45-q*3,2),(s*(19+q*3),51-q*4,3),4) for q in(0,1)]
    r.box('head',(0,47.4,-7.6),(9,3,1.6),C('#2a4a68')); r.loft('chest',[(37,0,25,17,5),(47,0,17,13,4)],C('#c8d4d8','fur',cut=6),caps=False); b,x,y=hand(r); r.rod(b,(x,y,9),(x,y,-8),2.8,C('#5a4a44','leather')); r.loft(b,[(-34,y,8,8),(-31,y,11,11),(-12,y,8,8),(-8,y,4,4)],C(ICE,'ice'),axis='z',o=(x,0,0)); [iceh(r,b,(x+math.cos(a)*4,y+math.sin(a)*4,-14-k*6),(x+math.cos(a)*10,y+math.sin(a)*10,-15-k*6),3.4) for k in range(4) for a in [q*math.tau/4+k*.7 for q in range(4)]]
man('bingbyeokyacha',skin='#5a94c4',robe='#6a7480',trim='#c8d4d8',under='#5a94c4',sash='#8a7058',pants='#3e4c60',boots='#3e4c60',foot='bare',hair='#e6f0f4',style='long',eyes='angry',sleeve='bare',skirt=13,rag=6,bracer='#8a7a68',W=19,D=12,big=4,scale=1.2,hold='low',extra=yaksha)
def icetail(n,s=1.0,sp=24):
    def f(r,g):
        for i in range(n): a=(i-(n-1)/2)*sp; t=f'tail{i or ""}'; y,z=g['ty'],g['tz']; r.bone(t,'hip',(0,y,z),(34-abs(a)*.18,a,0)); r.bone(t+'b',t,(0,y,z+12*s),(12,0,0)); r.loft(t,[(z-1,y,3.6*s,3.6*s),(z+13*s,y,8*s,6*s)],C('#c4e6f0','ice'),axis='z'); r.loft(t+'b',[(z+12*s,y,8*s,6*s),(z+22*s,y,10*s,6*s),(z+34*s,y,1,1)],C(ICE,'ice'),axis='z')
    return f
quad('nunyeou','#eef4f6','#ffffff',dark='#5a6a78',L=30,H=17,W=11,B=12,neck=(3,7),head=(12,11,10),snout=(5,5,8,.6),ears=('point',5.4,10,'#7fa8ba'),eye='#4ac8f0',legw=4.2,sock='#cfe0e8',claw='#5a6a78',tail=icetail(5),tails=5,deco=patch('#d4e6ee',.8,3),extra=foxface('#ffffff'))
def frozen(r):
    I=C(ICE,'ice'); r.loft('head',[(60,0,20,20,5),(66,0,24,24,6)],C('#3a5a72','cloth')); r.loft('head',[(63.6,0,23.4,23.4,6),(66.6,0,25,25,6)],I); r.loft('head',[(66,0,13,13,3.4),(73,0,11.4,11.4,3)],C('#3a5a72','cloth')); r.loft('head',[(73,0,7,7),(76,0,8,8),(79,0,3,3)],I); tag(r,'#dceaf0','#4a6a7a'); beads(r,'chest',loop(0,38,-6.4,7,12,1.0),3,'#8fd4e8'); [r.box('head',(s*3.6,53.6,-7.8),(3.4,1.6,1),C('#e8ffff'),glow=True) for s in(-1,1)]
    for f,x in(('foreR',r.wx),('foreL',r.wl)): r.box(f,(x,29,0),(9.6,7,9.6),I); [iceh(r,f,(x+q*3,26,5),(x+q*3.4,25,11),2.4) for q in(-1,0,1)]
    [iceh(r,'hip',(x,13,-9),(x,7,-9.4),2.2) for x in(-7,-2,3,8)]
man('dongsanggangsi',skin='#86b8cc',robe='#3e6480',trim='#8fd4e8',under='#3e6480',sash='#8fd4e8',pants='#4a6a80',boots='#2a3a48',style='bald',eyes='closed',hair='#2a3a48',skirt=20,flare=3,W=17,hands='#a8dcea',deco=patch('#a8dcea',.6,3),scale=1.05,hold='zombie',extra=frozen)
bird('seorikkamagwi','#2c3c54','#3a4c66',('#26364c','#5a86a4'),beak='#4a5a6c',eye='#a8f0ff',leg='#3a4658',hook=1.4,scale=1.15,tail=17,tip='#7fc4dc',tailc='#3a5a78',ruffc='#3a4e6a',span=1.08)
def icespk(r): [iceh(r,'chest',(math.sin(a)*R,y,-math.cos(a)*R*1.1),(math.sin(a)*(R+3),y+7,-math.cos(a)*(R+3)*1.1),5) for R,y,n in((16,17.5,7),(9,23,5)) for a in [i*math.tau/n+.3 for i in range(n)]]; iceh(r,'chest',(0,26,0),(0,35,1),6)
turtle('binggyeolgeobuk','#a4d4e0','#7cc4dc','#c4ecf4',scale=1.0,claw='#e4f8fc',eye='#2a4a5a',kind='ice',sk='ice',top=icespk)
def hunter(r): F=C('#e8e4da','fur',cut=2); r.loft('head',[(45,1,19,17,4),(54,.6,19.4,18.6,4),(62,1.4,17,17,5),(65,3,10,11,3)],lambda i,k:C('#c09070') if k==0 and i<1 else C('#a8aaa8','cloth')); [r.box('head',p,s,F,rot=q) for p,s,q in(((0,62,-8.6),(16,5,4),(0,0,0)),((-8.6,53,-8),(4.4,15,4),(0,0,0)),((8.6,53,-8),(4.4,15,4),(0,0,0)))]; r.box('head',(0,49,-8.4),(13,7,2),C('#4a5668','cloth')); [r.box('head',(s*3.6,54.8,-8.2),(3,2,1),C('#23303c')) for s in(-1,1)]; r.loft('chest',[(38,0,25,18,5),(47,0,17,14,4)],C('#c8c6bc','fur',cut=4),caps=False); bow(r,c='#7cc8e0',ck='ice',tip='#c8f4fc',shaft='#8ab8c8'); quiver(r,c='#5a4a40',fl='#8fd8ec'); [r.loft(l,[(9,0,9,9.6),(12.4,0,9.6,10)],F,o=(s*4.6,0,0)) for s,l in((-1,'shinR'),(1,'shinL'))]
man('seolwonsanyangkkun',robe='#b0aea4',trim='#e8e4da',under='#8a8a84',sash='#6a5040',pants='#6a6a6c',boots='#6a4e3c',foot='tall',style='bald',eyes='narrow',hands='#5a4a40',skirt=14,rag=0,bracer='#5a4a40',W=18,big=2,scale=1.1,hold='bow',extra=hunter)
def bearice(r,g): top=g['cy']+g['B']*.48; [iceh(r,'chest',(x,top-1-abs(x)*.25,z),(x*1.5,top+h,z+5),7) for x,z,h in((0,-18,15),(-5,-11,17),(6,-13,13),(0,-5,14),(-9,-17,9),(10,-6,8),(-10,-4,8))]; [iceh(r,'chest',(s*g['W']*.46,g['cy']+q,-12+q),(s*(g['W']*.46+6),g['cy']+q+8,-9+q),5) for s in(-1,1) for q in(0,5)]
quad('mannyeonseolgom','#dcebf0','#eef6f8',dark='#7a98a8',scale=1.6,L=44,H=15,W=26,B=24,hip=(.95,.94),hump=3,neck=(2,-4),head=(17,15,13),snout=(9,9,8,2),snoutc='#eef6f8',ears=('round',6,5,'#b8d0da'),eye='#2a4a5a',legw=9.4,fr=1.1,sock='#cfe2ea',claw='#2c3a46',tail=tailfn((6,5,4,3),(4,3),'#dcebf0'),deco=patch('#b4d8e4',.8,4),extra=bearice)
# ───────── 11 흑룡담
def beetle():
    r=Form('cheolgap',1.05); m=C('#3a3740','plate',deco=None); lv=C('#ff7a2a','lava'); h=17; r.bone('hip','root',(0,h,0)).bone('chest','hip',(0,h,0)).bone('head','chest',(0,h,-17)).bone('jaw','head',(0,h-3,-24)); r.loft('hip',[(-6,h+2,30,20,8),(20,h+2,30,20,8)],lv,axis='z',glow=True)
    for s,S in((-1,'R'),(1,'L')): 
        for i in range(3): z=-7+i*10; w=15.4-abs(i-.7)*1.6; r.loft('hip',[(z,h+6,w,21-abs(i-.8)*2,5),(z+9,h+6,w*.96,20-abs(i-.4)*3,5)],m,axis='z',o=(s*8.4,0,0))
    r.loft('hip',[(-6,h-6,27,7),(20,h-5,24,6)],C('#2a282e','plate'),axis='z'); r.loft('chest',[(-18,h+3,24,15,5),(-8,h+5,32,22,7)],m,axis='z'); r.loft('head',[(-29,h,13,8),(-23,h+1,18,12),(-17,h+1,19,13)],m,axis='z'); [r.box('head',(s*7.6,h+3,-26),(3,3,4),C('#ffa03a'),glow=True) for s in(-1,1)]
    r.chain('head',[(0,h+4,-27),(0,h+8,-35),(0,h+17,-39),(0,h+25,-38)],[7,6,5,4.4],m); [r.chain('head',[(0,h+25,-38),(s*5,h+29,-38),(s*6,h+35,-37)],[4.4,3.8,1.4],m) for s in(-1,1)]; r.chain('chest',[(0,h+15,-13),(0,h+23,-18),(0,h+25,-26)],[8,6,1.4],m); [r.chain('jaw',[(s*4,h-4,-28),(s*7,h-5,-34),(s*3,h-5,-37)],[3.4,3,.6],m) for s in(-1,1)]
    wk=crawl(r,3,h-3,27,22,m,x0=11,z0=-11,dz=10,w=5,splay=30); r.anims=bug_anims(wk,gore=A(0,2,hip=[(0,0,0,0,0,0,0),(1,10,0,0,0,-3,8),(1.12,-16,0,0,0,4,-14),(1.5,-14,0,0,0,3,-10),(2,0,0,0,0,0,0)],head=[(0,0,0,0),(1,28,0,0),(1.12,-40,0,0),(1.5,-36,0,0),(2,0,0,0)]),shell=A(0,2,hip=[(0,0,0,0,0,0,0),(.5,0,0,0,0,-9,0),(1.7,0,0,0,0,-9,0),(2,0,0,0,0,0,0)])); RIGS[r.name]=r
beetle()
OBS='#322e34'; MAG=both(cracks('#ff7a28',1.5),patch('#5a3a38',.4,2))
def shards(r,g):
    for i in range(10): z=-22+i*4.6; b='chest' if z<0 else 'hip'; h=9+4*math.sin(i*1.9); [r.rod(b,(x,g['cy']+g['B']*.4,z),(x*1.8,g['cy']+g['B']*.4+h*(1 if x==0 else .55),z+5),4.4,C('#f0522a','ice'),w2=.4,glow=x==0) for x in(0,-4,4)]
    [r.rod('head',(s*(4+i*3),g['hy']+4,g['hz']-3),(s*(6+i*4),g['hy']+9-i*2,g['hz']+5),3,C(OBS,'plate'),w2=.5) for s in(-1,1) for i in(0,1)]; [r.rod(t,(0,g['ty']+w,g['tz']+z0+i*5),(0,g['ty']+w+6,g['tz']+z0+i*5+3),3,C('#f0522a','ice'),w2=.4,glow=True) for t,w,z0 in(('tail',4,2),('tailb',3,20)) for i in range(3)]
quad('heugyoseok',OBS,'#a83a24',dark='#1e1a20',scale=1.1,L=40,H=10,W=16,B=12,neck=(3,1),head=(15,11,12),snout=(11,8,9,0),snoutc='#3e3840',ears=(None,1,1),eye='#ffb03a',legw=5.8,sock='#2a262c',claw='#ff8a3a',teeth=3,gape=22,kind='scale',deco=MAG,tail=tailfn((9,7,5,1.6),(18,22),OBS,rot=(6,18),kind='scale',deco=MAG),extra=shards)
def wraith(r):
    r.loft('chest',[(38,0,26,18,6),(47,0,17,14,4)],C('#3a3234','plate')); ghost(r,'hip',-6,26,22,15,'#2e282a',cut=13,z=2); [r.box('chest',(s*(6+q*4),22-q*3,9),(6,30,1.4),C('#282224','cloth',cut=9),rot=(18+q*6,s*14,s*(6+q*6))) for s in(-1,1) for q in(0,1)]; [r.box('head',(s*3.4,54.6,-9.4),(3.4,2.4,1.2),C('#ff8a2a'),glow=True,rot=(0,0,s*14)) for s in(-1,1)]; claws(r,'#6a5a54',3,6)
    def em(r,n,x,y,z,a,i): r.box(n,(x,y,z),(6,6,6),C('#c8421e','lava'),rot=(30,45,0),glow=True); r.box(n,(x,y,z),(7,2,7),C('#4a2a22','plate'),rot=(30,45,0))
    orbit(r,None,3,28,44,em,None,yv=5)
r=man('jaeuimangnyeong',skin='#16100e',robe='#342c2e',trim='#4a3e3c',under='#16100e',sash='#241e20',style='bald',eyes='none',hat='hood',hatc='#342c2e',legs=False,skirt=0,flare=7,rag=8,hands='#4a3e3a',W=16,hold='claw',hover=12,extra=wraith); spinner(r)
golem('hwayeomseoksu','#46404a',scale=1.35,c2='#2a262c',deco=both(cracks('#ff8a2a',1.8,1),patch('#5e5660',.5,3)),W=30,D=18,arm=13,fist=15,leg=12,eye='#ffb040',joint='#38323a',extra=lambda r:[r.rod('chest',(x,48,5),(x*1.3,60+h,8),9,C('#46404a','stone',deco=cracks('#ff8a2a',1.8,1)),w2=5) for x,h in((-8,0),(2,5),(10,-2))])
def hornhelm(r,c='#4a4448',w='#8a7a70'): [r.chain('head',[(s*7,62,-2),(s*13,64,-3),(s*15,70,-4),(s*13,76,-5)],[5,4.4,3.4,.6],C(w,'bone')) for s in(-1,1)]
def hotspear(r): b,x,y,z=pole(r,z0=26,z1=-26,c='#4a3028',w=2.6); r.box(b,(x,y,z),(4,5,6),C('#3a3438','metal')); slab(r,b,[(z-2,y+2.4),(z-7,y+5),(z-22,y),(z-7,y-5),(z-2,y-2.4)],x,2,C('#ff9a3a','lava'),glow=True); [r.chain(b,[(x,y+s*2,z),(x,y+s*7,z-4),(x,y+s*6,z-9)],[2.6,2.2,.4],C('#4a4448','metal')) for s in(-1,1)]
man('heukcheolchang',robe='#5e2620',trim='#6a4a40',under='#5e2620',sash='#8a2c22',pants='#4e221e',boots='#3a3236',beard='#1e1614',hair='#1e1614',eyes='angry',armor='#403c42',ak='lamel',edge='#6e5248',pads=3,tasset=14,skirt=13,bracer='#403c42',helm='#403c42',W=17,hold='ready',extra=lambda r:(hornhelm(r),hotspear(r)))
def sulfur():
    r=Form('yuhwangpokchung',1.05); m=C('#4a3228','plate'); y='#f4b42a'; h=15; r.bone('hip','root',(0,h,0)).bone('chest','hip',(0,h,0)).bone('head','chest',(0,h,-11)).bone('jaw','head',(0,h-3,-19)).bone('lamp','hip',(0,h+3,6)); r.loft('chest',[(-12,h+1,16,13),(-3,h+3,19,15),(6,h+1,14,12)],m,axis='z'); r.loft('head',[(-24,h,10,8),(-18,h+1,15,12),(-11,h,13,11)],m,axis='z'); [r.box('head',(s*6,h+3,-21),(5,6,5),C('#ffce4a','ice'),glow=True) for s in(-1,1)]; r.loft('lamp',[(6,h+4,14,12),(11,h+10,28,26,8),(24,h+12,32,30,9),(36,h+9,24,22,7),(41,h+7,12,11)],C(y,'ice'),axis='z',glow=True)
    rnd=random.Random(5); [r.box('lamp',(math.cos(b)*math.cos(a)*15.4,h+11+math.sin(a)*14.6,22+math.sin(b)*math.cos(a)*15.4),(q,q,q),C(('#ffd660','#f0a024','#ffe68a')[i%3],'ice'),rot=(math.degrees(a),45,math.degrees(b)),glow=True) for i in range(26) for a,b,q in [(rnd.uniform(-.5,1.4),rnd.uniform(0,6.28),rnd.uniform(6,9.5))]]
    for s in(-1,1): r.chain('head',[(s*3,h+6,-20),(s*6,h+13,-25),(s*12,h+14,-31),(s*15,h+11,-35)],[2.2,2,1.8,2.2],C('#8a5a24','ring')); r.chain('jaw',[(s*4,h-4,-22),(s*6,h-7,-27),(s*2,h-9,-29)],[3,2.6,.5],C(y))
    wk=crawl(r,3,h-2,25,23,C('#4a3228','plate',deco=hoops('#f4b42a',9)),x0=7,z0=-8,dz=7,w=3.6,splay=32); r.anims=bug_anims(wk,burst=A(0,2,hip=[(0,0,0,0,0,0,0),(.4,0,0,8,0,-2,0),(.55,0,0,-8,0,-2,0),(.7,0,0,9,0,-3,0),(.85,0,0,-9,0,-3,0),(1,0,0,0,0,-4,0),(1.1,-20,0,0,0,8,0),(2,0,0,0,0,0,0)],lamp=[(0,0,0,0),(1,34,0,0),(2,0,0,0)])); RIGS[r.name]=r
sulfur()
def dragonhead(r,y,z):
    c='#38323a'; m=C(c,'scale',deco=cracks('#ff7a28',.7)); O=C('#f0702a','hair'); r.loft('head',[(z-25,y+2,9,6),(z-14,y+3,12,8),(z-7,y+4,18,14),(z+2,y+1,15,14)],m,axis='z'); r.loft('jaw',[(z-23,y-5,8,3),(z-10,y-5,12,4),(z,y-3,12,6)],C('#5a3a34','scale'),axis='z'); r.box('jaw',(0,y-2.8,z-13),(8,.8,17),C('#c8482a'),glow=True); r.bones['jaw']['rot']=(26,0,0)
    for s in(-1,1):
        r.box('head',(s*7.4,y+6,z-9),(3,3,5),C('#ffc040'),glow=True); r.box('head',(s*6.4,y+9,z-8),(5,2.4,9),m,rot=(12,0,s*-16)); [r.rod('head',(s*3.4,y,z-13-i*4),(s*3.4,y-4,z-13.4-i*4),1.8,C('#f0e4cc'),w2=.3) for i in range(3)]; r.chain('head',[(s*4,y+10,z-3),(s*7,y+18,z+4),(s*8,y+23,z+13)],[4.4,3.4,.6],C('#6a5a54','bone')); r.chain('head',[(s*4,y+3,z-24),(s*10,y+6,z-29),(s*15,y+1,z-32),(s*20,y+5,z-31)],[1.8,1.6,1.4,.5],O,glow=True); [r.rod('head',(s*8,y+4-i*4,z-1),(s*(14+i),y+8-i*6,z+10),5,O,w2=.5,glow=True) for i in range(3)]; r.box('head',(s*2.6,y+6,z-23),(3,3,4),m)
def mane_(r,b,i,z,q,y,k): r.rod(b,(0,y+q*.42,z+3),(0,y+q*.42+9*k+2,z+11),5,C(('#e8582a','#f4883a')[i%2],'hair'),d=2.4,w2=.5,glow=True); (i>=11) and [r.rod(b,(0,y,z+8),(s*6,y+6,z+20),5,C('#f0702a','hair'),w2=.5,glow=True) for s in(-1,0,1)]
worm('geomeunbineulbaem','#38323a','#201c22','#6a3a30',scale=1.1,N=13,w=14,L=11,head=dragonhead,seg=mane_,deco=cracks('#ff7a28',.35))
def lavaknight(r):
    m=C('#3a343a','plate',line='#1e1a1e',deco=cracks('#ff6a2a',1.6)); r.loft('head',[(46,0,15,14,3),(52,0,17.6,17,4),(60,0,17.6,17,4),(66,.6,9,10,3)],m); [r.box('head',(s*4,55,-8.7),(5,1.8,1),C('#ff8a3a'),glow=True,rot=(0,0,s*18)) for s in(-1,1)]; r.box('head',(0,50,-8.8),(2,8,1.4),m); [r.chain('head',[(s*7,61,-2),(s*11,66,-2),(s*10,74,-3)],[4.4,3.6,.5],C('#4a4248','plate')) for s in(-1,1)]; r.rod('head',(0,62,-7),(0,72,-4),3,C('#4a4248','plate'),w2=.5); r.box('chest',(0,38,-r.D/2-2),(9,8,1.4),C('#ff7a2a','lava'),glow=True,rot=(0,0,45))
    b,x,y=hand(r); r.rod(b,(x,y,10),(x,y,-6),2.8,C('#2a2226','leather')); r.box(b,(x,y,-7),(4,13,4),C('#3a343a','plate')); slab(r,b,[(-8,y+4),(-14,y+5.4),(-46,y+4.4),(-54,y),(-46,y-4.4),(-14,y-5.4),(-8,y-4)],x,2.4,C('#f0702a','lava'),glow=True); slab(r,b,[(-9,y+1.6),(-38,y+1),(-38,y-1),(-9,y-1.6)],x,3,C('#4a2a26','plate'))
man('yongamgapju',robe='#3a2022',trim='#5a2a24',under='#3a2022',sash='#5a2420',pants='#2e2428',boots='#38323a',head=False,armor='#3a343a',ak='plate',edge='#c8482a',pads=4,spike='#4a4248',tasset=14,skirt=15,rag=6,bracer='#3a343a',hands='#2a2428',cape='#3a2224',W=19,D=12,big=4,scale=1.3,hold='low',extra=lavaknight)
# ───────── 12 귀문곡
def links(r,b,pts,c='#7a7e86'):
    for i in range(len(pts)-1):
        p,q=V(pts[i]),V(pts[i+1]); r.rod(b,p,q,(3.4,1.6)[i%2],C(c,'metal'),d=(1.6,3.4)[i%2])
def sag(p,q,n,d): p,q=V(p),V(q); return [p+(q-p)*t-V(0,d*4*t*(1-t),0) for t in [i/n for i in range(n+1)]]
def hookw(r):
    m=C('#4a4c58','plate',line='#2c2d36'); r.loft('head',[(46,0,16.4,15.6,3),(52,0,18,17.4,4),(60,0,18,17.4,4),(66,.4,10,11,3)],m); [r.box('head',(x,53.4,-9),(1.6,8,1.4),C('#8a7050','metal')) for x in(-5,-2.5,0,2.5,5)]; r.box('head',(0,53.4,-8.4),(13,8,1),C('#111016')); r.box('head',(0,59,-8.8),(17,2.4,2),C('#8a7050','metal')); r.box('head',(0,62,-6),(2.4,8,8),C('#8a7050','metal'),rot=(-30,0,0))
    b,x,y,z=pole(r,z0=10,z1=-22,c='#4a3830',w=2.8); r.chain(b,[(x,y-2,z),(x,y+7,z-4),(x,y+14,z-3),(x,y+18,z+6)],[5,4.4,3.4,.6],IRON('#8a8e96')); r.chain(b,[(x,y,z),(x,y-9,z-3),(x,y-13,z+4)],[4.4,3.6,.6],IRON('#8a8e96')); links(r,b,sag((x,y,10),(x+2,y-14,24),8,-4)); f='foreL'; X=r.wl; links(r,f,sag((X-4,26,-3),(X+4,24,3),7,16)); links(r,f,sag((X+4,28,-2),(X-3,22,4),7,20)); links(r,'chest',sag((-9,45,-8),(8,28,-9),9,3))
man('gwimunsaseul',robe='#2e3044',trim='#5a4a3c',under='#2e3044',sash='#6a5038',pants='#33343e',boots='#4a3c36',head=False,armor='#4a4c58',ak='plate',edge='#6e5a46',pads=3,tasset=12,skirt=14,rag=6,bracer='#4a4c58',W=18,D=11,big=3,scale=1.12,hold='low',extra=hookw)
def whitemask(r):
    c=C('#d8d6cc','cloth'); r.loft('head',[(46,1,17,16,4),(56,.6,18,17.4,4),(63,1,15,15,4),(65,2,9,10,3)],c); m=C('#f4f2ea'); r.loft('head',[(46,-7.6,8,3),(50,-8.4,12,3),(59,-8.4,13,3),(62,-7.6,10,3)],m); [r.box('head',(s*3.2,55.4,-10.1),(3.6,2,.8),C('#15131a')) for s in(-1,1)]; r.box('head',(0,49.6,-10.1),(3.4,1.6,.8),C('#15131a')); [r.box('head',(s*3.2,52.6,-10.1),(1,3,.8),C('#8a8a90')) for s in(-1,1)]; [saber(r,s,L=17,h=4,c='#c4cace',curve=2.4,tip=4,grip='#6a4a30',gold='#a8843e') for s in(-1,1)]
man('baekjigamyeon',skin='#c8c4ba',robe='#dcd9ce',trim='#a8a49a',under='#b4b0a6',sash='#4a4a50',pants='#cfccc0',boots='#cfccc0',foot='bare',style='bald',eyes='none',skirt=17,flare=5,rag=7,W=15,hold='dual',deco=patch('#a8a49a',.4,2),extra=whitemask)
def redlamp(r):
    b,x,y=hand(r); w=WOOD('#4a3228'); r.chain(b,[(x,y,26),(x,y,0),(x+1,y,-22),(x,y+1,-34),(x,y+8,-40),(x,y+15,-37),(x,y+17,-31)],[3,3,2.8,2.8,2.6,2.2,1.6],w); r.bone('lamp',b,(x,y+17,-31),(88,0,0)); lampy(r,'lamp',x,y+17,-31); [r.plate('chest',(q,34,-7.6),(4.4,14),charm('#c8a868'),rot=(-6,0,q)) for q in(-6,6)]; [r.plate('hip',(q,16,-9),(4.4,12),charm('#c8a868'),rot=(-8,0,-q)) for q in(-5,5)]; [r.plate('armR' if s<0 else 'armL',(s*17,36,0),(4.4,12),charm('#c8a868'),rot=(0,s*90,0)) for s in(-1,1)]; [r.rod('head',(s*7,60,-3),(s*7,44,-7),.9,C('#a8322c')) for s in(-1,1)]
def lampy(r,b,x,y,z,s=1.0):
    r.rod(b,(x,y,z),(x,y-4,z),1,C('#2a2024')); r.loft(b,[(y-7,z,8,8),(y-4,z,4,4)],C('#3a2428','metal'),o=(x,0,0)); r.loft(b,[(y-20,z,8,8),(y-17,z,13,13,4),(y-10,z,13,13,4),(y-7,z,8,8)],C('#e8342a','ice'),o=(x,0,0),glow=True); r.loft(b,[(y-14.4,z,13.6,13.6,4),(y-13,z,13.6,13.6,4)],C('#5a1a1c'),o=(x,0,0),caps=False); r.loft(b,[(y-22,z,5,5),(y-20,z,8,8)],C('#3a2428','metal'),o=(x,0,0)); r.box(b,(x,y-27,z),(3,9,3),C('#a8281e','hair',cut=3))
man('deungbuljigi',skin='#b8b8b4',robe='#2c2a34',trim='#8a2c2c',under='#6a2428',sash='#8a2c2c',pants='#c8c4b8',boots='#1e1c22',foot='wrap',hair='#1e1c22',beard='#2a282e',eyes='closed',hat='gat',hatc='#26242c',skirt=21,flare=4,W=15,hold='upright',extra=redlamp)
def talis():
    r=Form('bujeokryeong',1.0); r.bone('hip','root',(0,32,0)); r.bone('core','hip',(0,40,0)); rnd=random.Random(3); [r.box('core',(rnd.uniform(-6,6),40+rnd.uniform(-6,6),rnd.uniform(-6,6)),(q,q,q),C('#2a1a1e' if i%3 else '#e8342a','ice' if i%3==0 else 'stone'),rot=(20*i,30*i,0),glow=i%3==0) for i in range(16) for q in [rnd.uniform(5,8)]]
    def strip_(w,h): return charm('#cfc0a0','#2a2226')(h,w).transpose(Image.ROTATE_90)
    for j,(R,y,n,dy) in enumerate(((15,48,9,-.9),(18,33,10,1.0),(10,22,7,-.8),(6,58,5,1.2))):
        b=f'ring{j}'; r.bone(b,'hip',(0,y,0),((10,-8,6,0)[j],0,(-12,10,-8,6)[j])); L=R*1.0*.62; [r.plate(b,(math.sin(q)*R,y+i*dy,-math.cos(q)*R),(round(R*.6+2),8),strip_,rot=(0,-math.degrees(q),dy*8)) for i in range(n) for q in [i/n*5.4]]
    def tg(r,n,x,y,z,a,i): r.plate(n,(x,y,z),(9,17),charm('#cfc0a0','#a8281e',torn=1),rot=(8,-a,12*(i%2*2-1)))
    orbit(r,None,5,27,40,tg,None,yv=6); r.chain('hip',[(0,18,0),(3,12,1),(-2,7,0),(0,2,0)],[4,3,2,.4],C('#1e1418')); r.anims=drift(0,4); 
    for k,l in(('idle',48),('walk',30)): r.anims[k]['b'].update(core=K((0,0,0,0),(l,0,-360,0)),**{f'ring{j}':K((0,0,0,0),(l,0,360*(1 if j%2 else -1),0)) for j in range(4)})
    [r.anims[k]['b'].update({f'ring{j}':K((0,0,0,0),(1,0,-120,0),(2,0,720,0)) for j in range(4)}) for k in('cast','spit')]; spinner(r); RIGS[r.name]=r
talis()
def captain(r):
    armz(r,plume='#2c2a34',tg=False); r.plate('head',(0,55,-10.2),(6.6,16),charm('#ece4d0','#a8281c'),rot=(-4,0,0)); saber(r,L=36,h=6.4,c='#9aa0a8',curve=4,tip=6,gold='#8a7050'); f='foreL'; X=r.wl; [r.rod(f,(X+(i-1)*2.4,21,-1.6),(X+(i-1)*3.4,10,-5),2.2,C('#b8bcc4','bone'),w2=.3) for i in range(3)]; r.loft('chest',[(34,-r.D/2-1,7,1.4,2),(42,-r.D/2-1,7,1.4,2)],C('#8a8e96','metal')); [r.box('chest',(x,y,-r.D/2-1.8),(1.4,1.4,1),C('#a8acb4','metal')) for x in(-7,7) for y in(33,37,41)]
man('gangsidaejang',skin='#6f8478',robe='#2e3040',trim='#5a4a40',under='#2e3040',sash='#7a3430',pants='#2e3040',boots='#3e4048',head=False,armor='#454852',ak='plate',edge='#7a6650',pads=4,tasset=15,skirt=16,rag=4,bracer='#454852',hands='#6a7a76',W=19,D=12,big=4,scale=1.18,hold='low',extra=captain)
def hag(r): [r.box('head',(s*7.9,49,-5),(2.4,22,5),C('#17151a','hair',cut=7),rot=(0,0,s*-4)) for s in(-1,1)]; r.box('head',(0,48.6,-7.9),(5,3.4,1),C('#1e1216')); [r.box('head',(s*3.6,53.6,-7.8),(3.6,2.8,1),C('#17131a')) for s in(-1,1)]; [r.box('head',(s*3.6,53.6,-8.4),(1.2,1.2,.8),C('#ff5a4a'),glow=True) for s in(-1,1)]; claws(r,'#d8ccb0',4,11); ghost(r,'hip',7,26,17,13,'#8a7a62',cut=10)
spidermonk('golsugeomi','#d8ccac',hag,dy=10,reach=33,knee=42,nleg=3,foot=C('#a89a78','bone'),lw=4,skin='#d8d4cc',robe='#34323c',trim='#5a4e48',under='#34323c',sash='#5e4a3a',hair='#17151a',style='long',eyes='none',sleeve='short',rag=6,W=14,hold='claw')
def scribe(r):
    b,x,y=hand(r); r.rod(b,(x,y,14),(x,y,-24),3.4,C('#5a3428','wood'),c=.4); r.loft(b,[(-24,y,4.4,4.4),(-28,y,6,6)],C('#a8843e','metal'),axis='z',o=(x,0,0)); r.loft(b,[(-28,y,7,7),(-34,y,10,10),(-40,y,8,8)],C('#e6e0d0','hair'),axis='z',o=(x,0,0)); r.loft(b,[(-39,y,8.4,8.4),(-45,y,5,5),(-51,y,.6,.6)],C('#17151a','hair'),axis='z',o=(x,0,0)); r.box(b,(x,y,15),(2,2,5),C('#a8322c'))
    X=r.wl; f='foreL'; r.bone('scroll',f,(X,22,0),(80,0,0)); 
    def sc(w,h):
        im=C('#dccaa0','paper').face('north',w,h,3).copy(); d=ImageDraw.Draw(im); [d.line((q,3+q%3,q,h-4-(q*7)%9),fill=hx('#3a3230')) for q in range(3,w-2,3)]; return im
    r.plate('scroll',(X+4,26,-4),(17,28),sc); w=WOOD('#7a5236'); [(r.rod('scroll',(X-7,y_,-4),(X+15,y_,-4),4,C('#cdb98e','cloth'),c=.4),r.rod('scroll',(X-9,y_,-4),(X+17,y_,-4),2,w)) for y_ in(40,12)]
    r.box('head',(0,42,-8),(3.4,14,1.6),C('#17151a','hair',cut=6)); [r.box('head',(s*2.6,48.6,-8.2),(3.4,1.4,1.2),C('#17151a','hair'),rot=(0,0,s*-16)) for s in(-1,1)]; ghost(r,'hip',-4,26,20,15,'#3a4256',cut=12,z=2)
man('myeongbuseogigwan',skin='#c4c4c0',robe='#3a4258',trim='#23283a',under='#e0dccc',sash='#23283a',hair='#17151a',eyes='closed',hat='gat',hatc='#26262c',legs=False,skirt=0,flare=7,W=16,hold='cup',hover=10,scale=1.08,extra=scribe)
BZ='#a07a3c'
def gate(r):
    m=C(BZ,'metal',deco=patch('#6a7a50',.4,2)); d=C(mul(BZ,.6),'metal'); r.loft('head',[(44,-1,15,13,3),(48,-1,20,18,4),(60,-.4,20,18,5),(65,0,14,13,4)],m); r.box('head',(0,58.8,-11),(18,4,4),m,rot=(10,0,0)); r.box('head',(0,53,-12),(7,5,5),m); r.box('head',(0,47.4,-10.6),(14,4,3),C('#2a1a10')); [r.rod('head',(s*5,45.6,-12),(s*5.6,52,-12.4),2.6,C('#ece0c0','bone'),w2=.5) for s in(-1,1)]; [r.box('head',(x,48.6,-11.8),(2,2.4,1),C('#ece0c0')) for x in(-2.4,0,2.4)]; r.box('head',(0,44,-10),(12,3,4),m)
    for s in(-1,1): r.box('head',(s*5,56,-11),(5,2.6,1.6),C('#ffd060'),glow=True,rot=(0,0,s*14)); r.box('head',(s*8,51,-10),(5,5,4),m); r.chain('head',[(s*8,62,-4),(s*13,67,-5),(s*12,75,-6)],[6,5,.8],m); r.box('head',(s*12,54,-1),(6,8,3),m,rot=(0,s*30,s*14)); r.rod('head',(s*3,64,-5),(s*4,71,-5),3.4,m,w2=.6)
    r.box('chest',(0,28,-r.D/2-2.4),(10,8,3),m); [r.box('chest',(s*2.6,29.4,-r.D/2-4.2),(2,1.4,1),C('#2a1a10')) for s in(-1,1)]; [r.box('chest',(s*5,39,-r.D/2-2),(8,8,1.4),m,rot=(0,0,s*-8)) for s in(-1,1)]
    b,x,y,z=pole(r,z0=30,z1=-30,c='#4a3228',w=3); r.box(b,(x,y,z),(5,6,7),m); slab(r,b,[(z-2,y+4),(z-8,y+8),(z-14,y+6),(z-18,y+9),(z-30,y+5),(z-34,y-1),(z-24,y-3),(z-10,y-5),(z-2,y-3)],x,2,IRON('#a4aab0')); r.box(b,(x,y-6,z+2),(3,9,3),C('#a8281e','hair',cut=3)); r.box(b,(x,y,30),(4.4,4.4,5),m)
man('munjigihowi',robe='#7a2a24',trim='#6a4a24',under='#7a2a24',sash='#8a2c24',pants='#4a3428',boots='#7a5a30',head=False,armor=BZ,ak='lamel',edge='#6a4a24',pads=4,spike='#c8a050',tasset=17,skirt=16,bracer=BZ,hands='#5a4030',W=21,D=13,big=6,scale=1.4,hold='upright',extra=gate)
# 게임에서 쓰는 옛 이름을 그대로 잇는다
for a,b in(('hongyeop','hongyeopho'),('baekho','seolho'),('cheolgap','cheolgapchung')): r=RIGS.pop(a); r.name=b; RIGS[b]=r
