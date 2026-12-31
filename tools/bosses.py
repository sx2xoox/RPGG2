"""우두머리 열넷. 시안의 실루엣과 색, 2막에 달라지는 부위까지 옮긴다.
뼈 이름 뒤의 @a-b 는 겉모습 단계가 a부터 b일 때만 보인다는 표시다(@2는 2부터 끝까지)."""
import kit
from kit import *
RIGS={}
STEEL=lambda c='#7e868c',**k:C(c,'metal',**k)
def soft(m,k=.5): m.mild=k; return m
def only(r,b,parent,piv=(0,0,0)): r.bone(b,parent,piv); return b
def px(rows,pal,flip=False):
    """글자로 찍은 그림을 면 가운데에 얹는다. '.'은 비움."""
    def f(im,d,w,h):
        x0=(w-len(rows[0]))//2; y0=max(0,(h-len(rows))//2)
        for y,row in enumerate(rows):
            for x,ch in enumerate(row[::-1] if flip else row):
                if ch!='.' and 0<=x+x0<w and 0<=y+y0<h: im.putpixel((x+x0,y+y0),hx(pal[ch]))
    return f
def human(n,**k):
    k.setdefault('head',False); r=man(n,reg=RIGS,**k); return r
def skull(r,skin,rows,pal,w=15,h=15,d=14,y=53.5,nose=True,ears=True):
    r.box('head',(0,y,-.3),(w,h,d),C(skin,'paper',front=px(rows,pal))); 
    if nose: r.box('head',(0,y-1.4,-d/2-1.1),(3,4,1.8),C(mul(skin,.94)))
    if ears: [r.box('head',(s*(w/2+.7),y-.6,.6),(1.6,4.6,3.4),C(mul(skin,.92))) for s in(-1,1)]
    r.box('head',(0,45.4,0),(8.4,4,8),C(mul(skin,.86)))
def tufts(r,b,pts,c,k='hair'):
    for x,y,z,w,h,d,a,bb,g in pts: r.box(b,(x,y,z),(w,h,d),C(c,k,cut=2 if h>5 else 0),rot=(a,bb,g))
def studs(c='#9aa0a4',step=6):
    def f(im,d,w,h,face):
        if w<5 or h<4: return
        R=ramp(c)
        for x in range(2,w-2,step):
            y=h//2-1; im.putpixel((x,y),R[3]); im.putpixel((x+1,y),R[3]); im.putpixel((x,y+1),R[1]); im.putpixel((x+1,y+1),R[1])
    return f
def grid(c,step=6):
    def f(im,d,w,h,face):
        for x in range(3,w,step): d.line((x,0,x,h),fill=hx(c))
        for y in range(3,h,step): d.line((0,y,w,y),fill=hx(c))
    return f
# ───────── 곽칠: 산발 수염에 철퇴와 술 호리병
def gwakchil():
    HA='#34343a'; SK='#d99a6c'
    def ex(r):
        W,D=r.W,r.D; F=['..kkkk....kkkk..','.kkkkkk..kkkkkk.','...kkkk..kkkk...','................','...www....www...','...wkk....kkw...','...wkk....kkw...','................','................','..kkkk....kkkk..','.kkkkkkkkkkkkkk.','.kkwwwwwwwwwwkk.','.kkwwwwwwwwwwkk.','.kkkrrrrrrrrkkk.','.kkkkkkkkkkkkkk.','kkkkkkkkkkkkkkkk']
        skull(r,SK,F,dict(k='#26262b',w='#f0e8dc',r='#a8554a'),w=17,h=16,d=15,y=54)
        r.box('head',(0,60.4,-8.2),(16,2.4,1.6),C('#26262b'),rot=(0,0,0)); r.bones['head']['rot']=(0,0,0)
        # 산발
        r.loft('head',[(57.4,.6,20.6,18.4,4),(63,.6,20,18.6,5),(67.4,1,14,13,4)],C(HA,'hair')); r.box('head',(0,53,7.6),(20,20,5),C(HA,'hair',cut=5)); [r.box('head',(s*9.8,54,3.4),(3.4,18,10),C(HA,'hair',cut=5),rot=(0,0,s*4)) for s in(-1,1)]
        tufts(r,'head',[(-7,61.6,-8.8,6,6,3,-12,10,-18),(6.5,62,-8.8,7,6,3,-12,-8,20),(-1.5,63.4,-9,6,5,3,-14,0,8),(-11.4,58.6,-3,4,8,5,0,0,-24),(11.4,58.6,-3,4,8,5,0,0,24),(-11.8,50,3,3.4,9,6,0,0,-16),(11.8,50,3,3.4,9,6,0,0,16),(-4,69.2,0,7,3.4,7,0,14,-14),(4,69.4,2,7,3.4,7,0,-14,16),(0,69.6,-3,4,4,4,-20,0,6),(-6,45,8.4,8,8,4,12,0,-8),(6,45,8.4,8,8,4,12,0,8),(0,43.6,8.6,8,8,4,16,0,0)],HA)
        # 수염
        r.box('head',(0,46.2,-7.2),(16.6,5,5),C(HA,'hair',cut=1)); r.box('head',(0,42.6,-7),(10,4,4.4),C(HA,'hair',cut=3)); [r.box('head',(s*8.4,50.4,-4.6),(2.4,9,6),C(HA,'hair',cut=2)) for s in(-1,1)]
        r.box('head',(0,52,-8.6),(12,1.6,1.8),C(HA,'hair')); r.box('head',(0,49.8,-8),(9.6,2,.8),C('#f2ece0')); [r.box('head',(s*5.8,50,-8),(2.4,4,1.6),C(HA,'hair')) for s in(-1,1)]
        # 배와 앞섶
        r.loft('chest',[(26,-2,W-1,D+2,5),(32,-3,W+.6,D+4.6,6),(39,-1.6,W-1,D+2,5)],C('#8a5a38','cloth')); 
        chest=C(SK,'paper',front=px(['..h....h..','....hh....','..hhhhhh..','...hhhh...','....hh....','....hh....','.....h....'],dict(h='#a86e4a'))); r.facet('chest',[(-10,47,-D/2-2.2),(10,47,-D/2-2.2),(0,34.6,-D/2-5.4)],(0,0,-1),C(SK,'paper',deco=lambda im,d,w,h,f:[im.putpixel((w//2+a,y),hx('#a86e4a')) for a,y in((-2,3),(-1,3),(1,4),(2,4),(0,5),(-1,6),(0,6),(0,7)) if 0<=w//2+a<w and y<h]))
        T=C('#b79c74','cloth',cut=1); r.rod('chest',(-10.4,47.6,-D/2-2),(0,34,-D/2-5.6),3.6,T,d=1.6); r.rod('chest',(10.4,47.6,-D/2-2),(0,34.6,-D/2-5.4),3.6,T,d=1.6); r.rod('chest',(0,36,-D/2-5),(-2.6,27.6,-D/2-4.4),2.6,T,d=1.4); r.box('chest',(0,47.4,3),(17,3.4,10),T)
        # 띠
        for y0,y1,c,w in((20.6,23,'#a8322c',1.6),(23,28,'#4a3226',2.4),(28,30.4,'#a8322c',2)): r.loft('chest',[(y0,-1,W+w,D+3.4+w*.6,5),(y1,-1,W+w,D+3.4+w*.6,5)],C(c,'cloth' if c[1]=='a' else 'leather',deco=None if c[1]=='a' else studs('#8a6a4a',9)))
        z=-D/2-4.4; [r.box('chest',(x,y,z),q,STEEL('#8d969c')) for x,y,q in((-3.4,25.5,(1.8,7,1.6)),(3.4,25.5,(1.8,7,1.6)),(0,28.2,(8.4,1.8,1.6)),(0,22.8,(8.4,1.8,1.6)),(1.4,25.5,(4,1.4,1.8)))]
        red=C('#b83430','cloth',cut=2); r.box('chest',(8.6,24.6,z+.6),(5,5,3),C('#b83430','cloth'),rot=(0,0,20)); r.bone('sash','chest',(9,23,z)); [r.box('sash',(x,y,z+.4),(3.4,h,1.2),red,rot=(0,0,a)) for x,y,h,a in((8.6,14.6,17,4),(12.4,16,14,14))]
        # 호리병
        G=C('#d6a04c','bone'); r.bone('gourd','chest',(-11,26,z)); o=(-12.4,0,z-.6); r.loft('gourd',[(8.6,0,5,5,1.4),(11,0,10,10,3),(15,0,10.6,10.6,3.2),(18,0,5.4,5.4,1.6),(19.6,0,5,5,1.4),(22,0,7.2,7.2,2.2),(24.6,0,6,6,1.8),(26.4,0,3,3,.8)],G,o=o); r.box('gourd',(o[0],27.8,o[2]),(2.6,3.4,2.6),WOOD('#8a5a34')); r.loft('gourd',[(18,0,6.2,6.2,1.8),(19.6,0,6.2,6.2,1.8)],C('#b83430','cloth'),o=o); r.box('gourd',(o[0]+3.6,14.6,o[2]-3.4),(1.4,8,1.2),red,rot=(0,0,8))
        for s,f in((-1,'foreR'),(1,'foreL')):
            x=s*r.wl; r.loft('arm'+f[-1],[(34,0,11.6,12),(39,0,11.8,12.2)],C('#b79c74','cloth'),o=(x,0,0)); r.loft(f,[(25.4,0,9.4,9.8),(30.6,0,10,10.4)],C('#54382a','leather',deco=studs('#8d969c',5)),o=(x,0,0))
        for s,f in((-1,'shinR'),(1,'shinL')):
            x=s*(4.4+4*.25); r.loft(f,[(7.4,0,11,11.6),(10,0,11.6,12)],C('#7a5636','leather'),o=(x,0,0)); r.box(f,(x,2.6,-5),(10.4,5.2,6.6),STEEL('#7d8388',deco=studs('#b4bcc0',4))); r.box(f,(x,.8,0),(10.8,1.6,15),STEEL('#5e6468'))
        # 모난 철퇴
        b,x,y=hand(r); r.rod(b,(x,y,10),(x,y,-18),3,WOOD('#6e4a30'),c=.3); [r.box(b,(x,y,q),(3.6,3.6,1.6),C('#4a3022','leather')) for q in(-4,-1,2,5)]; r.box(b,(x,y,11),(4.6,4.6,3.4),STEEL('#8d969c')); r.box(b,(x,y,-26),(9.4,9.4,17),STEEL('#666e74')); r.box(b,(x,y,-35),(7.4,7.4,1.4),STEEL('#7e868c'))
        for q in(-20.6,-26,-31.4):
            for a,c in((1,0),(-1,0),(0,1),(0,-1)): r.rod(b,(x+a*4.6,y+c*4.6,q),(x+a*8.2,y+c*8.2,q-.4),3.4,STEEL('#9aa2a8'),w2=.4)
    r=human('gwakchil',robe='#8a5a38',trim='#b79c74',under=SK,sash='#4a3226',pants='#3b3634',boots='#5a3e2c',skin=SK,W=22,D=14,big=4,foot='boot',sleeve='short',skirt=7,flare=1.5,rag=2,hold='low',scale=1.42,extra=ex)
    r.anims['cast']=A(0,2,chest=[(0,2,0,0),(1,-14,0,0),(1.7,-16,0,0),(2,2,0,0)],head=[(0,0,0,0),(1,-24,0,0),(1.7,-26,0,0),(2,0,0,0)],armL=[(0,-4,0,-5),(1,-118,40,0),(1.7,-122,40,0),(2,-4,0,-5)],foreL=[(0,-14,0,0),(1,-76,0,0),(1.7,-76,0,0),(2,-14,0,0)],armR=[(0,-4,0,5),(1,10,0,30),(1.7,10,0,30),(2,-4,0,5)])
# ───────── 백무경: 흰 두루마기, 큰 갓, 이 빠진 검
def baek():
    WH='#eef1f4'; NV='#3a4a72'; HA='#c4c8cc'; SK='#dfa57c'
    def ex(r):
        W,D=r.W,r.D; F=['...............','...............','.gggg.....gggg.','..kkkk...kkkk..','..wkkk...kkkw..','...............','...............','...wwwwwwwww...','..wwwwwwwwwww..','..www.....www..','.wwwwwwwwwwwww.','.wwwwwwwwwwwww.','.wwwwwwwwwwwww.','.wwwwwwwwwwwww.','.wwwwwwwwwwwww.']
        skull(r,SK,F,dict(g='#8d9298',k='#241d1a',w='#dfe3e6'),w=15,h=15,d=14)
        H=C(HA,'hair',cut=2); r.box('head',(0,54,6.4),(15.8,13,3),H); [r.box('head',(s*7.5,52,-3.4),(1.6,10,4),H) for s in(-1,1)]; [r.box('head',(s*7.6,56,4),(1.4,7,6),H) for s in(-1,1)]
        B=C('#e2e6e9','hair',cut=3); r.box('head',(0,46.4,-6.8),(12,7,4),B); r.box('head',(0,42,-6.8),(7,6,3.4),B); r.box('head',(0,50.6,-7.8),(9,1.8,1.6),C('#e2e6e9','hair'))
        # 갓
        G='#2a2b30'; r.loft('head',[(61.2,0,39,39,11.4),(62.6,0,37,37,10.8)],C(G,'cloth')); r.loft('head',[(61.6,0,16,16,4),(66,0,15,15,4),(75,0,12.6,12.6,3.4),(76,0,11.6,11.6,3)],C('#33343a','cloth')); r.loft('head',[(59.4,0,15.8,15,3.6),(61.4,0,15.8,15,3.6)],C('#1e1f24','cloth')); r.loft('head',[(61.6,0,16.8,16.8,4.2),(63.4,0,16.4,16.4,4.2)],C('#1b1c20','cloth'))
        K=C('#24252a','cloth'); [r.rod('head',(s*7.8,60,-4),(s*7.8,47,-3.4),1.7,K) for s in(-1,1)]; [r.rod('head',(s*7.8,47,-3.4),(s*1.6,42.4,-8.6),1.6,K) for s in(-1,1)]; [r.box('head',(s*2.2,38.4,-9),(2,8,1),K,rot=(0,0,s*12)) for s in(-1,1)]
        r.box('head',(0,57.6,8.6),(5,3.6,2.4),K); r.bone('tie','head',(0,57,8.8)); [r.box('tie',(s*3,49.6,9.4),(3,16,1),C('#24252a','cloth',cut=1),rot=(8,0,s*10)) for s in(-1,1)]
        # 깃과 옷고름
        N=C(NV,'cloth'); z=-D/2-.9; r.rod('chest',(5,47.6,z+1),(-5.6,33.6,z-.6),3.2,N,d=1.4); r.rod('chest',(-5,47.6,z+1),(-1.4,42.6,z),3.2,N,d=1.3); r.rod('chest',(-5.6,34.4,z-.6),(-5.8,28,z-.6),2.6,N,d=1.4); r.box('chest',(0,47.6,3.6),(12,3,7),N); r.box('chest',(-3.4,34.6,z-1.2),(7,3.2,1.6),N)
        r.loft('chest',[(24.6,0,W+1.8,D+2.6,3),(30,0,W+1.6,D+2.4,3)],C(NV,'cloth',deco=hoops(mul(NV,.78),2))); r.box('chest',(5.4,27,z-1.4),(4.4,4.6,1.8),N); r.bone('sash','chest',(5,25,z-1.4)); [r.box('sash',(x,y,z-1.6),(2.8,h,1),C(NV,'cloth'),rot=(0,0,a)) for x,y,h,a in((4.4,13.6,24,1),(8,16,19,8))]
        # 자락
        for s,l in((-1,'legR'),(1,'legL')):
            x=s*(W/4+.2); r.loft(l,[(3.4,0,W/2+6,D+7,3),(12,0,W/2+3.6,D+4,2.6),(24.6,0,W/2+1,D+1.4,2)],soft(C(WH,'cloth')),o=(x,0,0),caps=False); r.loft(l,[(2,0,W/2+4,D+5,2.6),(8,0,W/2+3,D+4,2.4)],C('#a9dbe2','cloth'),o=(x,0,0),caps=False)
        r.rod('legR',(-1.8,24,-D/2-1.6),(-1.4,3.4,-D/2-4),2.6,N,d=1); 
        for s,f in((-1,'foreR'),(1,'foreL')):
            x=s*r.wl; r.loft(f,[(20.4,1.6,11,14,2.4),(23,1.2,10.4,13,2.2)],N,o=(x,0,0),caps=False); r.loft(f,[(23,1.2,10.2,12.8,2.2),(33.6,0,8.4,8.8,2)],soft(C(WH,'cloth')),o=(x,0,0),caps=False); r.loft('arm'+f[-1],[(34,0,10.6,11),(38,0,10,10.4)],soft(C(WH,'cloth',cut=1)),o=(x,0,0),caps=False)
        for s,f in((-1,'shinR'),(1,'shinL')): r.box(f,(s*4.4,3,1),(8,2.6,7),C('#8d9398','cloth')); r.box(f,(s*4.4,.8,-1.4),(8.6,1.6,12.4),C('#17181b'))
        broken(r)
    def broken(r):
        b,x,y=hand(r); r.rod(b,(x,y,8),(x,y,-5),2.6,C('#26272c','leather',deco=hoops('#454852',3)),c=.3); r.box(b,(x,y,8.8),(3.4,3.4,2),STEEL('#5a6168')); r.box(b,(x,y,-5.8),(3.4,8.4,2),STEEL('#454b52')); S=C('#cfe0e8','plate'); slab(r,b,[(-6.6,y+2),(-33,y+2),(-35,y+3),(-36.4,y+1.4),(-38.6,y+2),(-37,y),(-39.6,y-1),(-36,y-1.6),(-6.6,y-2)],x,1.4,S); slab(r,b,[(-7,y+.5),(-24,y+.5),(-26,y),(-24,y-.5),(-7,y-.5)],x,1.8,C('#8fd6e4'),glow=False)
    r=human('baek',robe=WH,trim=NV,under='#f6f6f2',sash=NV,pants='#dfe3e6',boots='#26272b',skin=SK,W=18,D=11,foot='boot',skirt=0,flare=4,hold='low',scale=1.22,extra=ex)
# ───────── 귀문 문지기: 푸른 살, 구리 테 두른 찰갑, 이 빠진 월도
def munjigi():
    BR='#b98a4a'; IR='#54505a'; SK='#8fb4c0'
    pl=lambda **k:C(IR,'lamel',line=BR,deco=dots,**k)
    def dots(im,d,w,h,face):
        for y in range(3,h-2,5):
            for x in range(3+(y//5%2)*2,w-2,4): im.putpixel((x,y),hx('#8c7a6a')); im.putpixel((x,min(h-1,y+1)),hx('#8c7a6a'))
    def ex(r):
        W,D=r.W,r.D; F=['...............','...............','...............','.kkkk.....kkkk.','..kkkkk.kkkkk..','..wkkk...kkkw..','...............','.....d...d.....','....d.....d....','...............','...ddddddddd...','...............','....ddddddd....','...............','...............']
        skull(r,SK,F,dict(k='#1e2a34',w='#e6f0f0',d='#5e8494'),ears=False); B=C(BR,'metal'); M=C('#4c4850','metal')
        r.loft('head',[(59,0,19,18.4,4),(62,0,18.4,18,4.6),(66.4,.4,14,14,4),(68.6,.4,6,6,2)],M); r.loft('head',[(58.4,-.2,20,19.4,4),(61,-.2,19.8,19,4)],B); r.box('head',(0,63,-8.8),(3.6,9,2),B,rot=(-12,0,0)); r.box('head',(0,61,-10.4),(5,5,1.8),B,rot=(0,0,45)); r.rod('head',(0,68,.4),(0,73,.4),3.6,B,w2=2.6,c=.3)
        for s in(-1,1): r.box('head',(s*9.8,52,1),(2,11,13),C(IR,'lamel',line=BR),rot=(0,0,s*-8)); r.box('head',(s*9.4,52,-6.8),(2.2,13,2),B); r.box('head',(s*11,60,-2),(1.6,6,5),B,rot=(0,0,s*-14))
        r.box('head',(0,50.6,9),(18,12,2),C(IR,'lamel',line=BR),rot=(-14,0,0))
        r.bone('plume','head',(0,72,.4)); r.chain('plume',[(0,72,0),(0,77,2),(0,78,8),(0,73,14),(0,66,18),(0,60,20)],[5,6.6,7.4,6.4,4.6,.8],C('#d8502a','hair')); [r.chain('plume',[(s*1.6,76,4),(s*3.4,74,11),(s*3,67,15),(s*4,63,19)],[4,4.6,3.4,.6],C('#b83a22','hair')) for s in(-1,1)]
        r.loft('chest',[(45,0,14,13,3),(48,0,11.6,11,3)],C('#3f5f70','cloth'))
        # 배띠와 둥근 띠쇠
        r.loft('chest',[(25,0,W+3.6,D+4,3.6),(31.6,0,W+3.6,D+4,3.6)],C('#5e4236','leather',line=BR,deco=studs('#c9a05a',6))); z=-D/2-3; r.loft('chest',[(z-2,0,7,7,2),(z,0,11,11,3.4)],B,axis='z',o=(0,28.4,0)); r.box('chest',(0,28.4,z-2.2),(4.4,1.6,1),C('#7a5a2c')); r.box('chest',(0,28.4,z-2.2),(1.6,4.4,1),C('#7a5a2c'))
        for s in(-1,1): r.box('chest',(s*7,45,-D/2-1),(4.4,4.4,1.8),B,rot=(0,0,s*12)); r.box('chest',(s*8,46.6,2),(3.6,3,D),C('#5e4236','leather')); r.box('chest',(s*7,45,D/2+1),(4.4,4.4,1.8),B)
        # 날개 어깨와 팔
        for s,f in((-1,'R'),(1,'L')):
            x=s*r.wl; a='arm'+f; r.box(a,(x+s*2,44.4,0),(16,2.6,18),C(IR,'plate',line=BR),rot=(0,0,s*30)); [r.box(a,(x+s*(6.8+i*1.4),40.6-i*4.6,0),(2,7,18+i*.8),pl(),rot=(0,0,s*-14)) for i in range(2)]; r.box(a,(x-s*5,49.6,0),(2.4,8,15),B,rot=(0,0,s*-22)); r.loft(a,[(31.6,0,10.6,11),(36,0,11,11.4)],C('#3f5f70','cloth'),o=(x,0,0))
            r.loft('fore'+f,[(23.8,0,10,10.6),(32,0,11.4,12)],C('#5e4236','leather'),o=(x,0,0)); r.box('fore'+f,(x+s*5.6,28,0),(2,9.6,9),C(IR,'plate',line=BR,deco=studs('#d8b064',4)),rot=(0,0,s*5)); r.box('fore'+f,(x,28,-6.2),(8,9.6,1.6),C(IR,'plate',line=BR,deco=studs('#d8b064',4)))
            r.box('hip',(0,14.4,(-1 if s<0 else 1)*(D/2+2.4)),(10.4,17,1.8),pl(),rot=((-8 if s<0 else 8)*-1*-1,0,0)); q='shin'+f; lx=s*(4.4+r.big*.25) if hasattr(r,'big') else s*5.6; r.loft(q,[(12,0,12,12.4),(14,0,12.2,12.6)],B,o=(lx,0,0)); r.loft(q,[(5,0,10.8,11.4),(6.6,0,10.8,11.4)],B,o=(lx,0,0)); r.box(q,(lx,10.6,-6),(5,5,1.6),B,rot=(0,0,45)); r.box(q,(lx,2.6,-2),(11,5.2,14),C('#5a5650','leather'))
        b,x,y,z=pole(r,z0=30,z1=-26,c='#3a3c42',w=2.8); [r.rod(b,(x,y,a),(x,y,c),3.4,C('#a8322c','cloth',deco=hoops('#7a201c',3)),c=.3) for a,c in((-24,-16),(16,25))]; r.box(b,(x,y,31.6),(4,4,3.4),STEEL('#8d969c')); [r.box(b,(x,y,q),(4,4,1.4),B) for q in(-15,-25,15,26)]
        r.loft(b,[(-34,y,3,6),(-31,y+.4,5,8.6),(-27,y,4.4,5.4)],B,axis='z',o=(x,0,0)); r.rod(b,(x,y-3,-30),(x,y-8,-35),2.6,B,w2=.6); r.rod(b,(x,y+4,-30),(x,y+8,-27),2.6,B,w2=.6); r.rod(b,(x,y-3.6,-28),(x,y-8.4,-26),2.2,B,w2=.6)
        slab(r,b,[(-33,y+2.4),(-40,y+4.6),(-50,y+5.4),(-60,y+3),(-67,y-6),(-60,y-5),(-54,y-3),(-50,y-8),(-48.4,y-3.4),(-44,y-6),(-39,y-3.4),(-33,y-2.6)],x,2,C('#a9b8c0','plate'),rim=C('#d2dde2','metal'))
    r=human('munjigi',robe='#3f5f70',trim=BR,under='#3f5f70',sash='#5e4236',pants='#3f5f70',boots='#5e4236',skin=SK,armor=IR,ak='lamel',edge=BR,W=22,D=13,big=5,foot='tall',skirt=17,tasset=15,bracer=None,hands=SK,hold='upright',scale=1.75,deco=None,extra=ex)
# ───────── 허수대장: 켜켜이 쌓인 삿갓, 먹으로 그린 얼굴, 두 자루 낫
def heosudaejang():
    ST='#d4a850'; BL='#5a6880'; RP=C('#a27a44','straw')
    def ex(r):
        r.q=[q for q in r.q if q[0] in('foreR',) and False]; W,D=18,11; T=lambda k=5,c=ST:C(c,'straw',cut=k); J=lambda **k:C(BL,'cloth',deco=both(grid('#46536a',6)),**k); wd=WOOD('#7a5638')
        # 얼굴 자루
        F=['...............','...............','...............','...............','.kkk.......kkk.','.kkkkk...kkkkk.','..kkkkk.kkkkk..','..kkkk...kkkk..','...............','kk...........kk','.kk.kk.k.kk.kk.','..kkkkkkkkkkk..','...kk.kkk.kk...','....k..k..k....','...............','...............']
        r.box('head',(0,53,-1.4),(15,16,14),C('#e4dcc6','paper',front=px(F,dict(k='#1c1a1a')))); r.box('head',(0,52,5),(16.4,14,8),T(0,'#c49a48')); r.box('head',(0,44.6,0),(11,3.4,10),RP); [r.rod('head',(s*7.9,58,-4),(s*7,46,-5),1.8,RP) for s in(-1,1)]; r.box('head',(0,45,-6.6),(5,3,2.4),RP); [r.box('head',(s*2,41.6,-7),(1.6,5,1.4),RP,rot=(0,0,s*14)) for s in(-1,1)]
        # 삿갓 다섯 켜
        for i,(y,R) in enumerate(((61,21),(64,17.4),(67,13.8),(70,10),(72.8,6))): r.loft('head',[(y,0,R*2,R*2,R*.586),(y+3.4,0,R*2-4,R*2-4,(R-2)*.586)],C(ST if i%2 else mul(ST,1.05),'straw'))
        for i in range(16): a=i*math.tau/16; r.box('head',(math.sin(a)*20.4,60.4,math.cos(a)*20.4),(8,3,1),T(2),rot=(18*0,math.degrees(a),0))
        r.loft('head',[(60.4,0,36,36,10.6),(61,0,41,41,12)],C('#8a6830','straw'))
        # 몸
        r.loft('chest',[(25,0,W-2,D,2),(38,0,W+.8,D+1,2.6),(45,0,W+2,D+1,3)],T(0)); r.loft('chest',[(46,0,13,11,3),(47.4,0,9,8,2)],T(0))
        for s in(-1,1): 
            r.loft('chest',[(24,0,8,D+3.2,1.6),(44,0,8.4,D+3,1.8),(47,0,6,D,1.6)],J(),o=(s*(W/2-2.4),0,0)); r.box('hip',(s*7.4,21,0),(9.4,9,D+4.4),J(cut=5)); 
        r.box('chest',(0,36,D/2+1.6),(W-3,22,1.4),J()); r.box('hip',(0,21,D/2+2),(W-1,9,1.4),J(cut=5)); [r.box('chest',q,v,C('#4a4450','cloth'),rot=(0,0,a)) for q,v,a in(((6,41,D/2+2.6),(6,6,.8),8),((-5,33,D/2+2.6),(7,6,.8),-6),((-7,20,-D/2-2.5),(5,6,.8),10),((7,30,-D/2-2),(4,4,.8),-8))]
        for i in range(12): a=i*math.tau/12; r.box('chest',(math.sin(a)*8.6,43.4,math.cos(a)*7),(5.4,9,1.4),T(5),rot=(-34*math.cos(a)*-1*0+0,math.degrees(a),0),piv=None)
        for i in range(12): a=i*math.tau/12; r.rod('chest',(math.sin(a)*6,46,math.cos(a)*5.4),(math.sin(a)*13,40-i%3*1.6,math.cos(a)*10.6),4,T(0),d=1,w2=1.2)
        z=-D/2-2.2; [r.rod('chest',(s*9,42,z),(-s*9,33,z-.4*(s>0)),1.8,RP) for s in(-1,1)]; r.loft('chest',[(26,0,W+4,D+5,2.6),(28,0,W+4,D+5,2.6)],RP); r.box('chest',(4.4,26.6,z-1),(4.4,4,2),RP); [r.box('chest',(x,21.4,z-1),(1.8,h,1.4),RP,rot=(0,0,a)) for x,h,a in((3,9,-6),(6.4,8,10))]
        for w,y,k in((W+3,22,6),(W+1,24,5)): r.loft('hip',[(y-8,0,w+5,D+7,3),(25,0,w-2,D+1,2.4)],T(k),caps=False)
        for s,q in((-1,'R'),(1,'L')):
            x=s*r.wl; a,f,l,h='arm'+q,'fore'+q,'leg'+q,'shin'+q; lx=s*5
            r.loft(a,[(33,0,7,7.4),(45,0,7,7.4)],T(0),o=(x,0,0)); r.loft(a,[(35,0,11.6,12,2.4),(45,0,9.6,11,2.4),(46.8,0,6,8,2)],J(cut=5),o=(x,0,0),caps=False); r.box(a,(x+s*5.7,40.6,-1),(.8,5,5),C('#4a4450','cloth'),rot=(0,0,s*9)); r.loft(a,[(32.6,0,8.4,8.8),(34.2,0,8.4,8.8)],RP,o=(x,0,0))
            r.loft(f,[(25,0,6.6,7),(34,0,7.4,7.8)],T(0),o=(x,0,0)); r.loft(f,[(26,0,8,8.4),(27.6,0,8,8.4)],RP,o=(x,0,0)); r.loft(f,[(21.4,0,10,10.4),(26,0,7,7.4)],T(4),o=(x,0,0),caps=False); r.box(f,(x,21,0),(6,6.4,6.6),wd); [r.box(f,(x-s*1+i*2.2-1.6,17.8,-1.6),(1.8,4,4),wd) for i in range(3)]
            r.loft(l,[(13,0,9,9.6),(24,0,9.4,10)],WOOD('#6e4c34'),o=(lx,0,0)); r.loft(h,[(3,0,6.6,7),(14,0,7,7.4)],T(0),o=(lx,0,0)); r.loft(h,[(4.4,0,8,8.4),(6,0,8,8.4)],RP,o=(lx,0,0)); r.loft(h,[(1.6,0,9.6,10),(5,0,7.4,7.8)],T(3),o=(lx,0,0),caps=False); r.box(h,(lx,1.6,-2.6),(7,3.2,10.6),wd)
            b='weapon' if s<0 else 'weaponL'; y=21; r.rod(b,(x,y,6),(x,y,-7),2.8,C('#c4a066','cloth',deco=hoops('#8a6a3c',2)),c=.3); r.box(b,(x,y,7),(3,3,2.4),wd)
            P=[(-7,0),(-12,1.6),(-17,0),(-21,-4.6),(-22,-11),(-19.4,-17),(-14,-20),(-9.4,-20.4)]; r.chain(b,[(x,y+c,z_) for z_,c in P],[2.6,3.6,4.2,4.4,4.2,3.6,2.6,.6],lambda i:C('#8a5a44' if i%3==1 else '#8d8f94','plate'),d=None)
    r=human('heosudaejang',W=18,D=11,skirt=0,hold='low',scale=1.95,extra=ex)
    r.anims['idle']=dict(loop=1,len=64,b=dict(armR=K((0,0,0,14),(64,0,0,14)),armL=K((0,0,0,-14),(64,0,0,-14)),head=K((0,6,0,8),(40,6,0,8),(44,6,0,-3),(60,6,0,-3),(64,6,0,8)),hip=K((0,0,0,0),(64,0,0,0))))
# ───────── 뱀: 밑동에서 목이 S자로 서고 꼬리가 바닥에 똬리를 튼다
def checker(c,s=4):
    def f(im,d,w,h,face):
        for x in range(0,w,s):
            for y in range(0,h,s):
                if (x//s+y//s)%2: d.rectangle((x,y,min(w,x+s)-1,min(h,y+s)-1),fill=mul(im.getpixel((x,y))[:3] and c,1) if False else hx(c))
    return f
def seams(c,s):
    def f(im,d,w,h,face):
        for y in range(s-1,h,s): d.line((0,y,w,y),fill=hx(c))
    return f
def crackart(c='#7fe8f4',core='#e4ffff',n=1.0,seed=0):
    """비늘 틈으로 새는 빛: 굵은 줄기 하나와 가지 둘. 바탕은 비운다."""
    def f(w,h):
        im=Image.new('RGBA',(w,h),(0,0,0,0)); r=random.Random(w*7+h*13+seed)
        if w<5 or h<5: return im
        for k in range(max(1,int(n*w*h/170))):
            x,y=r.randrange(w),0 if k%2==0 else r.randrange(h); dx=r.choice((-1,1))
            for i in range(int(h*.9)):
                for a in(0,1):
                    if 0<=x+a<w and 0<=y<h: im.putpixel((x+a,y),hx(core if a==0 else c))
                if i%4==3: dx=-dx if r.random()<.5 else dx; x+=dx; 
                x+=dx if i%3==0 else 0; y+=1
                if i==int(h*.4):
                    for q in range(int(w*.35)):
                        X,Y=x-dx*q,y+q//2
                        if 0<=X<w and 0<=Y<h: im.putpixel((X,Y),hx(c)); Y+1<h and im.putpixel((X,Y+1),hx(c))
        return im
    return f
def serp(n,scale,w,L,neck,tail,m,bm,head,seg=None,taper=.55,lead=0,overlay=None):
    r=Form(n,scale); NK=['k0','k1','k2','chest']+[f'k{i}' for i in range(4,len(neck))]; NT=[f'c{i}' for i in range(len(tail))]; par='root'; y0=w*.5
    for i,b in enumerate(NK):
        y=y0+i*L; k=1-.045*i; q=w*k; r.bone(b,par,(0,y,0),(neck[i],0,0)); par=b; r.box(b,(0,y+L/2,0),(q,L+4,q*.96),m); r.box(b,(0,y+L/2,-q*.49),(q*.76,L+1.6,3.4),bm); r.box(b,(0,y+1.4,-q*.49-1),(q*.8,3,3.6),bm)
        if overlay: r.bone(b+'x@2',b,(0,y,0)); r.box(b+'x@2',(0,y+L/2,0),(q,L+2,q*.96),crackart(seed=i),inf=.35,glow=True,skip='ud'); r.box(b+'x@2',(0,y+L/2,-q*.49-1.9),(q*.7,L,.4),crackart(n=1.4,seed=i+9),glow=True,skip='uds')
        if seg: seg(r,b,i,q,y,'neck')
    hy=y0+len(neck)*L; r.bone('head',par,(0,hy,0),(-sum(neck),0,0)); r.bone('jaw','head',(0,hy,-6)); head(r,hy); par='root'
    N=len(tail)
    for i,b in enumerate(NT):
        z=i*L+(-L*.4); k=1-taper*max(0,i-N*.45)/(N*.55); q=w*k; r.bone(b,par,(0,y0,z),(tail[i][0],tail[i][1],0)); par=b; r.box(b,(0,q/2,z+L/2),(q,q*.96,L+4),m); r.box(b,(0,q*.09,z+L/2),(q*1.04,q*.2,L+2),bm)
        if overlay and i<N-2: r.bone(b+'x@2',b,(0,y0,z)); r.box(b+'x@2',(0,q/2,z+L/2),(q,q*.96,L+2),crackart(seed=i+20),inf=.35,glow=True,skip='nsd')
        if seg: seg(r,b,i,q,z,'tail')
    r.w0,r.L0=w,L
    # 동작
    tau=math.tau; S=lambda t,ph,amp=1:{**{b:(1.4*amp*math.sin(ph-i*.5),0,2.6*amp*math.sin(ph-i*.6)) for i,b in enumerate(NK)},**{b:(0,2.4*amp*math.sin(ph-i*.7),0) for i,b in enumerate(NT)},'head':(0,-5*math.sin(ph),0)}
    def mk(loop,ln,*ps):
        B={}; names=sorted({b for _,d in ps for b in d})
        for t,d in ps:
            for b in names: v=list(d.get(b,(0,0,0))); B.setdefault(b,[]).append([t]+[round(x,2) for x in v+[0]*(6-len(v))])
        return dict(loop=loop,len=ln,b=B)
    def pose(nk=None,hd=0,jw=0,root=(0,0,0,0,0,0),un=0,**o):
        """nk: 목 마디마다 더할 각. 머리는 앞을 보도록 되돌린다."""
        nk=list(nk or [0]*len(NK)); d={b:(v,0,0) for b,v in zip(NK,nk)}; d['head']=(-sum(nk)+hd,0,0); d['jaw']=(jw,0,0); d['root']=root
        for i,b in enumerate(NT): d[b]=(0,-tail[i][1]*un,0)
        d.update(o); return d
    k=len(NK); fl=[80-neck[0]]+[-v+(2 if i%2 else -2) for i,v in enumerate(neck)][1:]; back=[-9]*k; fwd=[24,18,14,14]+[4]*(k-4); R=w
    lay=pose(fl,0,14); dead=dict(lay,head=(-sum(fl),0,50)); 
    W=lambda t:{**S(t,tau*t/26,1),**{b:(0,-tail[i][1]*.45+15*math.sin(tau*t/26-i*.8),0) for i,b in enumerate(NT)},'root':(0,4*math.sin(tau*t/26),0)}
    r.anims=dict(idle=mk(1,64,*[(64*i/8,S(0,tau*i/8)) for i in range(9)]),walk=mk(1,26,*[(26*i/8,W(26*i/8)) for i in range(9)]),
     bite=mk(0,2,(0,pose()),(.7,pose(back,-6,30)),(1,pose([v*1.2 for v in back],-8,46)),(1.12,pose(fwd,-14,30,(0,0,0,0,0,-R*.5))),(1.24,pose(fwd,-4,0,(0,0,0,0,0,-R*.5))),(1.55,pose(fwd,0,0,(0,0,0,0,0,-R*.4))),(2,pose())),
     sweep=mk(0,2,(0,pose()),(1,pose([v*-.6 for v in back],0,0,(0,70,0,0,0,0),.5)),(1.35,pose([v*-.8 for v in back],0,10,(0,-230,0,0,0,0),.8)),(1.6,pose(None,0,0,(0,-330,0,0,0,0),.6)),(2,pose(None,0,0,(0,-360,0,0,0,0)))),
     spit=mk(0,2,(0,pose()),(1,pose(back,-30,14)),(1.1,pose([v*.5 for v in fwd],6,52)),(1.7,pose([v*.45 for v in fwd],4,50)),(2,pose())),
     roar=mk(0,2,(0,pose()),(1,pose([-v*.35 for v in neck],-34,54)),(1.3,dict(pose([-v*.35 for v in neck],-36,56),chest=(0,8,0))),(1.6,dict(pose([-v*.35 for v in neck],-34,54),chest=(0,-8,0))),(2,pose())),
     stagger=mk(0,10,(0,pose()),(2,dict(pose(back,-20,20),k1=(0,0,14))),(10,pose())),down=mk(1,40,(0,lay),(20,{**lay,'jaw':(20,0,0)}),(40,lay)),
     death=mk(0,30,(0,pose()),(8,dict(pose([-v*.4 for v in neck],-50,54),k2=(0,0,12))),(20,dead),(30,dead)))
    RIGS[n]=r; return r
def leafy(r,b,x,y,z,s=1.5,c='#7fae4a',n=3,ph=0):
    """대나무 잎 몇 장."""
    def art(w,h):
        im=Image.new('RGBA',(w,h),(0,0,0,0)); d=ImageDraw.Draw(im); K=ramp(c); d.polygon([(0,h*.5),(w*.3,0),(w-1,h*.5),(w*.3,h-1)],fill=K[2]); d.line((0,h//2,w*.8,h//2),fill=K[1]); return im
    for i in range(n): a=ph+i*360/n; q=math.radians(a); r.plate(b,(x+math.cos(q)*4*s,y-1+(i%2)*1.6,z-math.sin(q)*4*s),(9*s,4.6*s),art,rot=(64,0,0) if False else (0,a,-16),piv=(x+math.cos(q)*4*s,y,z-math.sin(q)*4*s))
def stalk(r,b,p,h,w=2.6,dirv=(0,1,0),leaf=True,c='#7fa83e',ph=0):
    p=V(*p); u=unit(V(*dirv)); k=max(1,int(h//5)); step=h/k
    for i in range(k):
        a=p+u*step*i; e=p+u*step*(i+1); r.rod(b,a,e,w*(1-.05*i),C(c,'bone')); r.rod(b,e-u*.5,e+u*.5,w*(1-.05*i)+.9,C(mul(c,1.18),'bone'))
    if leaf: e=p+u*h; leafy(r,b,*(p+u*h*.9),1.5,n=4,ph=ph); h>13 and leafy(r,b,*(p+u*h*.6),1.3,n=2,ph=ph+60)
def jukmang():
    G='#3f7f4a'; m=C(G,'paper',deco=checker('#4c9054',4)); bm=C('#d8cc9c','paper',deco=patch('#c8b984',.5,2))
    def head(r,y):
        H=C('#4a8f52','paper'); H2=C('#3f7f4a','paper'); r.loft('head',[(-30,y+2.6,11,8,2),(-20,y+4,15,11,2.6),(-12,y+5.4,22,15,4),(-2,y+5.4,22,16,4),(8,y+2,18,15,4)],H,axis='z'); r.box('head',(0,y+13.6,-5),(12,2.6,16),H2,rot=(8,0,0)); r.box('head',(0,y+9.4,-20),(9,2.4,12),H2,rot=(14,0,0)); [r.box('head',(s*3.2,y+5.6,-30.3),(2,1.8,1),C('#1f3a24')) for s in(-1,1)]
        [r.box('head',(s*9.4,y+11.4,-13),(5,3,13),H2,rot=(10,s*-8,s*-14)) for s in(-1,1)]
        r.loft('jaw',[(-28,y-2.4,9,3.6,1),(-14,y-2.8,16,5,1.6),(2,y-3,16,6,2)],C('#dccf9e','paper'),axis='z'); r.box('jaw',(0,y-.2,-15),(9,.8,22),C('#8a4a4a')); 
        only(r,'jg@2','jaw',(0,y,-6)); r.box('jg@2',(0,y+.5,-14),(8,.8,20),C('#5fe0b4'),glow=True); r.box('jg@2',(0,y+1.4,-17),(4,1.2,15),C('#a4f4d4'),glow=True)
        for s in(-1,1): fang(r,'head',s*4,y,-28,5.6,w=2); fang(r,'head',s*5.6,y+.6,-21,3,w=1.6); r.rod('jaw',(s*3.6,y-1.4,-26),(s*3.6,y+2.2,-26.4),1.4,C('#f0e6cf'),w2=.3)
        for b,c,p in(('e1@1-1','#f0a030','#1c1410'),('e2@2','#54e8c4','#d8fff2')):
            only(r,b,'head',(0,y,0))
            for s in(-1,1): r.box(b,(s*10.4,y+7.4,-13.6),(2,5,6),C('#17241a'),rot=(0,s*-14,0)); r.box(b,(s*10.8,y+7.4,-14),(2,3.8,4.6),C(c),rot=(0,s*-14,0),glow=True); r.box(b,(s*11,y+7.4,-14.4),(2.2,3.8,1.2),C(p),rot=(0,s*-14,0),glow=b[1]=='2')
        for s in(-1,1):
            for x,yy,z,dx,dy,dz,h in((6,14,0,.35,1,.55,17),(9.6,11,2,.8,.8,.6,12),(11,6.6,3,1.1,.3,.6,10),(9.6,1,3,1,-.25,.6,8)): stalk(r,'head',(s*x,y+yy,z),h,3.6,(s*dx,dy,dz),leaf=False,c='#86ac40')
        stalk(r,'head',(0,y+14,2),8,1.6,(.1,1,.4)); stalk(r,'head',(3,y+14,5),6,1.4,(.3,1,.5))
    def seg(r,b,i,q,a,kind):
        if kind=='neck':
            if i>1: stalk(r,b,(0,a+r_L*.6,q*.48),9+i%2*3,2,(.25*(-1)**i,.55,1),ph=i*40); r.box(b,(0,a+r_L/2,q*.5),(2,r_L,1),C('#86ac40','bone'))
        else:
            if i>=len(tail)-1: [r.loft(b,[(a+r_L*.5+j*4.4,q*.5,9-j*1.7,9-j*1.7,1),(a+r_L*.5+j*4.4+5,q*.5,7.4-j*1.7,7.4-j*1.7,.8)],C(('#8fb04a','#a8bf5e')[j%2],'bone'),axis='z') for j in range(5)]; leafy(r,b,3,q*.7,a+r_L,1.0); return
            for j,(x,z,h) in enumerate(((-.22,.25,1),(.24,.65,.7),(.02,.95,.42))): 
                if i<len(tail)-2 or j==2: stalk(r,b,(q*x,q*.94,a+r_L*z),(30,20,26,17,23,15)[(i*2+j)%6]*h*(1 if i<6 else .6),2.8-j*.5,(.12*(-1)**(i+j),1,.05),leaf=h*(1 if i<6 else .6)>.55,ph=i*50+j*70)
    r_L=13; tail=[(0,-6),(0,-34),(0,-40),(0,-42),(0,-40),(0,-36),(0,20),(0,30),(14,22),(26,10)]
    serp('jukmang',1.5,24,13,[34,-22,-30,-14,6,24,26],tail,m,bm,head,seg)
def imugi():
    c='#2e3852'; TL='#6fa8a4'; m=C(c,'paper',deco=checker('#38445f',5)); bm=C(TL,'paper',deco=patch('#83bab2',.4,3)); FN=C('#4f8a92','feather')
    def head(r,y):
        H=C('#2e3852','paper'); H2=C('#39466a','paper'); r.loft('head',[(-34,y+2.4,13,8,2),(-25,y+3.4,13,9,2),(-14,y+5.4,22,15,4),(-2,y+5.4,23,17,4),(9,y+2,20,17,4)],H,axis='z'); r.box('head',(0,y+13.4,-6),(13,3.4,18),H2,rot=(8,0,0)); r.box('head',(0,y+8.6,-25),(8,2.6,14),H2,rot=(10,0,0)); [r.box('head',(s*4,y+6.6,-33),(3.6,3,4),H2) for s in(-1,1)]; [r.box('head',(s*4,y+5.4,-34.6),(1.8,1.8,1),C('#121826')) for s in(-1,1)]; r.rod('head',(0,y+14,0),(0,y+25,5),3,FN,d=5,w2=.6)
        [r.box('head',(s*9.4,y+12.6,-13),(7,4,13),H2,rot=(12,s*-8,s*-18)) for s in(-1,1)]
        J=C(TL,'paper'); r.loft('jaw',[(-32,y-3,10,4,1),(-16,y-3.4,17,5.4,1.6),(3,y-3.4,18,7,2)],J,axis='z'); r.box('jaw',(0,y-.4,-17),(11,.8,25),C('#7c2f3a')); [r.box('jaw',(x,y-6,z),(1.8,h,1.6),J) for x,z,h in((-3.4,-30,5),(0,-31,7),(3.4,-29,4),(-5,-24,4),(5,-22,5))]
        only(r,'jg@2','jaw',(0,y,-6)); r.box('jg@2',(0,y+.4,-16),(9.6,.9,23),C('#f08a34'),glow=True); r.box('jg@2',(0,y+1.6,-14),(5,1.6,18),C('#ffd060'),glow=True)
        for s in(-1,1): fang(r,'head',s*5.2,y,-31,6,w=2.2); fang(r,'head',s*5.4,y+.4,-26,4,w=1.8); fang(r,'head',s*7.2,y+.8,-19,4,w=1.8); [r.rod('jaw',(s*(4.6+i*.8),y-1.4,-29+i*5),(s*(4.6+i*.8),y+2.8,-29.4+i*5),1.6,C('#f0e6cf'),w2=.3) for i in range(3)]
        for b,c1,c2 in(('e1@1-1','#f0801e','#ffc04a'),('e2@2','#ff9a2a','#fff0b0')):
            only(r,b,'head',(0,y,0)); [ (r.box(b,(s*10.2,y+8.2,-14.4),(2.4,4.6,6.4),C('#141a2a'),rot=(0,s*-14,0)),r.box(b,(s*10.7,y+8,-14.9),(2.4,3.2,5),C(c1),rot=(0,s*-14,s*-6),glow=True),r.box(b,(s*11,y+8,-15.2),(2.4,1.8,2.6),C(c2),rot=(0,s*-14,0),glow=True)) for s in(-1,1)]
        BN=lambda i:C(('#b8a888','#d8c9a6','#e2d6b8','#cfbf9c')[i%4],'bone'); r.chain('head',[(8,y+13,0),(12,y+22,5),(12,y+31,9),(17,y+40,13),(20,y+48,17)],[7.4,6.4,5.4,4,.8],BN,c=.3); r.chain('head',[(-8,y+13,0),(-12.4,y+20,4),(-14,y+25,7)],[7.4,6.4,5.4],BN,c=.3); [r.rod('head',(-14+a,y+25,7+b),(-14+a*1.6,y+29+h,8+b),2,BN(1),w2=.4) for a,b,h in((-1.4,-1,1),(1.4,0,-1),(0,1.4,2.4))]
        for s in(-1,1):       # 귀 지느러미
            for j,(dx,dy) in enumerate(((1,.62),(1.12,.1),(.95,-.45))): r.rod('head',(s*10,y+6,0),(s*(10+dx*13),y+6+dy*13,8),2,C(c,'bone'),w2=.8)
            slab(r,'head',[(0,y+8),(5,y+14),(9,y+12),(8,y+8),(11,y+6),(8,y+3),(9,y-1),(3,y)],s*12.6,1,C('#5f9c9c','feather'),rot=(0,s*52,0),piv=(s*11,y+6,0))
        if False: pass
    def finart(w,h):
        im=Image.new('RGBA',(w,h),(0,0,0,0)); K=ramp('#4f8a92')
        for x in range(w):
            top=(0,.35,.1,.5,.2,.6,.35,.7,.5,.8)[min(9,x*10//w)]
            for yy in range(int(h*top),h): im.putpixel((x,yy),K[3 if yy<h*top+2 else 1 if x%5==4 else 2])
        return im
    def seg(r,b,i,q,a,kind):
        if kind=='neck': slab(r,b,[(q*.46,a+1),(q*.46+9,a+4),(q*.46+6,a+6),(q*.46+11,a+r_L*.7),(q*.46+6,a+r_L*.75),(q*.46+7,a+r_L),(q*.46,a+r_L+1)],0,2,FN); 
        elif i<len(tail)-1: slab(r,b,[(a,q*.94),(a+2,q*.94+7),(a+5,q*.94+5),(a+8,q*.94+10),(a+10,q*.94+5),(a+r_L,q*.94+6),(a+r_L+1,q*.94)],0,2,FN)
        else:
            for an,l in((-34,20),(-12,28),(12,30),(34,22)): slab(r,b,[(a+r_L,q*.3),(a+r_L+l*.5,q*.2-2),(a+r_L+l*.62,q*.5-1),(a+r_L+l,q*.5),(a+r_L+l*.7,q*.5+3),(a+r_L+l*.5,q*.9+2),(a+r_L,q*.7)],0,1.6,FN,rot=(an,0,0),piv=(0,q*.5,a+r_L))
        if kind=='neck' and i in(2,3): r.bone(b+'w@1-1',b,(0,a,0)); r.box(b+'w@1-1',(0,a+r_L/2,0),(q,r_L,q*.96),crackart(n=.5,seed=i),inf=.35,glow=True,skip='nsud')
        if kind=='neck' and i in(1,4,6): D=C('#a8e4ec','ice'); [r.box(b,(s*q*.55,a+3+j*5,-q*.4+j*4),(1.8,2.6,1.8),D,glow=True) for s,j in((-1,0),(1,1))]
    r_L=14; tail=[(0,8),(0,34),(0,38),(0,40),(0,40),(0,38),(0,30),(0,-16),(16,-30),(34,-20),(22,0)]
    serp('imugi',2.0,28,14,[40,-20,-26,-22,-10,8,24,30],tail,m,bm,head,seg,taper=.6,overlay=True)
# ───────── 삼목두꺼비
def dukkeobi():
    SK='#6d6b4c'; r=Form('dukkeobi',1.62); m=C(SK,'paper',deco=patch('#5b593f',.7,3)); TN=C('#c9b684','paper',deco=patch('#b8a472',.4,3)); WT=lambda i:C(('#8b8070','#7d7264','#968b78')[i%3],'bone')
    r.bone('hip','root',(0,26,14)).bone('chest','hip',(0,28,6)); H='head'; r.bone('head','chest',(0,42,-16)).bone('jaw','head',(0,40,-18))
    r.loft('chest',[(-22,41,50,38,11),(-10,43,60,46,14),(4,41,62,46,15)],m,axis='z'); r.loft('hip',[(2,41,62,46,15),(18,34,58,42,14),(32,25,44,30,10),(40,18,24,16,6)],m,axis='z')
    r.loft('chest',[(-25,25,38,22,8),(-12,20,48,26,9),(6,18,48,24,9)],TN,axis='z'); r.loft('hip',[(4,18,47,23,9),(22,15,38,18,8),(34,13,22,12,5)],TN,axis='z'); [r.box('chest',(0,y,-25.4+k),(34-k,1.4,1.4),C('#a8946a')) for y,k in((30,0),(22,.4))]
    r.loft('head',[(-49,48,30,12,4),(-43,50,46,19,6),(-30,52,56,24,8),(-14,51,56,28,9)],m,axis='z'); r.box('head',(0,62.4,-31),(26,3,16),C('#76734f','paper'),rot=(16,0,0)); [r.box('head',(s*5,55,-46.6),(2.6,2.2,2),C('#33301f')) for s in(-1,1)]
    r.loft('jaw',[(-48,38.6,32,9,4),(-40,36.4,48,13,6),(-24,34,54,18,8),(-14,33,50,20,8)],TN,axis='z'); r.loft('jaw',[(-49,43,33,1.8,.6),(-41,43,50,1.8,.6),(-20,43,56,1.8,.6)],C('#2a261a'),axis='z'); r.box('jaw',(0,44,-30),(36,1,28),C('#7c3f3a')); r.box('head',(0,44.6,-28),(42,1.4,30),C('#6a3430'))
    for s in(-1,1):
        r.loft('head',[(-43,58,12,12,3),(-34,61,17,16,4),(-24,60,14,13,4)],m,axis='z',o=(s*19,0,0)); r.box('head',(s*19.4,66.6,-35),(16,4,15),C('#7b7854','paper'),rot=(6,0,s*-14))
        for b,c,p,g in(('e1@1-1','#e8c23a','#1c1710',False),('e2@2','#e83c2c','#ffe4c8',True)):
            if b not in r.bones: only(r,b,'head',(0,50,-30))
            r.box(b,(s*21.4,59.4,-41.6),(11,9.4,5),C('#2a2418'),rot=(0,s*-26,0)); r.box(b,(s*21.7,59.4,-42.4),(9,7.6,5),C(c,'bone'),rot=(0,s*-26,0),glow=g); r.box(b,(s*21.9,59.4,-43),(6,2.4,5),C(p),rot=(0,s*-26,0),glow=g)
    # 이마의 세 번째 눈
    A_=(24,0,0); only(r,'t1@1-1','head',(0,60,-40)); r.box('t1@1-1',(0,62.6,-41),(15,6,2),C('#a83c40'),rot=(52,0,0)); r.box('t1@1-1',(0,63,-41.6),(11,1.6,2),C('#5a1c22'),rot=(52,0,0)); [r.box('t1@1-1',(s*8.4,62.4,-41),(3,3,2),C('#8a3034'),rot=(52,0,0)) for s in(-1,1)]
    only(r,'t2@2','head',(0,60,-40)); [r.box('t2@2',(0,62.8+k*.35,-41.4-k*.4),q,C(c),rot=(-38,0,0),glow=True) for k,q,c in((0,(20,11,2),'#b81c24'),(1,(16,8.4,2),'#f0403a'),(2,(8,7,2),'#ffd0c0'),(3,(2.6,6,2),'#7a0c14'))]
    def wisp(w,h):
        im=Image.new('RGBA',(w,h),(0,0,0,0))
        for y in range(h): x=int(w/2+math.sin(y*.55)*w*.3); [im.putpixel((q,y),hx('#ff5a50' if y>h*.4 else '#d83a3a')) for q in(x,x+1) if 0<=q<w]
        return im
    [r.plate('t2@2',(x,74,-40),(6,14),wisp,rot=(0,y,0),glow=True) for x,y in((-7,20),(0,-30),(7,10))]
    # 등의 돌혹
    P=[(-14,-8,10,6),(14,-8,10,6),(-15,8,11,6),(15,8,11,6),(-12,22,8,5),(12,22,8,5),(-7,32,6,4),(7,32,6,4),(0,-2,6,3)]
    for i,(x,z,s,h) in enumerate(P):
        b='chest' if z<3 else 'hip'; y=(65.4-abs(x)*.12) if z<6 else 63-(z-6)*.92-abs(x)*.12; tl=0 if z<6 else 24+z*.4; R_=rotm((-tl,0,(-x*.8))); p=V(x,y-1,z); r.rod(b,p,p+R_@V(0,h,0),s,WT(i),w2=s*.72)
    for s in(-1,1):
        for i,(y,z,q) in enumerate(((52,-6,8),(44,6,5),(50,12,7),(40,18,5))): x=s*(29.4-abs(y-42)*.36); r.rod('chest' if z<3 else 'hip',(x,y,z),(x+s*4,y+2,z),q,WT(i),w2=q*.7)
        S='L' if s>0 else 'R'; a='legF'+S; r.bone(a,'chest',(s*28,38,-10)).bone(a+'2',a,(s*38,24,-8)); r.rod(a,(s*24,44,-10),(s*38,23,-7),19,m,w2=16,c=.35); r.rod(a,(s*33.6,37,-9),(s*37.6,39.4,-9),8,WT(s+1),w2=6); r.rod(a+'2',(s*38,25,-8),(s*34,5,-20),15,m,w2=12,c=.35); r.box(a+'2',(s*34,3,-24),(17,6,15),m); [r.box(a+'2',(s*34+j*6.4,1.8,-33-(j==0)*2),(4.6,3.6,8),C('#b3a273','bone'),rot=(0,j*-14,0)) for j in(-1,0,1)]
        a='legB'+S; r.bone(a,'hip',(s*24,26,20)).bone(a+'2',a,(s*42,26,6)); r.rod(a,(s*22,26,26),(s*43,27,6),24,m,w2=17,c=.35); r.rod(a+'2',(s*43,28,7),(s*39,7,25),15,m,w2=11,c=.35); r.box(a+'2',(s*40,3,17),(15,6,22),m); [r.box(a+'2',(s*40+j*6,1.8,4-(j==0)*2),(4.4,3.6,8),C('#b3a273','bone'),rot=(0,j*-14,0)) for j in(-1,0,1)]
    r.bone('tail','hip',(0,14,40)); r.bone('tongue','head',(0,45,-20)); r.rod('tongue',(0,45,-12),(0,45,-40),6,C('#c45a5e'),d=2.4); r.box('tongue',(0,45,-43),(9,3.4,7),C('#d8706e'))
    a=beast_anims(); q=lambda d,k:{b:([[t,*[x*k for x in v[:3]],*v[3:]] for t,*v in ks] if b[:3]=='leg' else ks) for b,ks in d.items()}
    hop=dict(loop=1,len=28,b=dict(root=K((0,0,0,0,0,0,0),(5,4,0,0,0,-3,0),(11,-10,0,0,0,12,-3),(18,6,0,0,0,8,-3),(22,2,0,0,0,-2,0),(28,0,0,0,0,0,0)),legFR=K((0,0,0,0),(11,-30,0,0),(18,-20,0,0),(24,0,0,0),(28,0,0,0)),legFL=K((0,0,0,0),(11,-30,0,0),(18,-20,0,0),(24,0,0,0),(28,0,0,0)),legBR=K((0,0,0,0),(10,46,0,0),(18,10,0,0),(28,0,0,0)),legBL=K((0,0,0,0),(10,46,0,0),(18,10,0,0),(28,0,0,0))))
    r.anims={**{k:{**v,'b':q(v['b'],.45)} for k,v in a.items()},'walk':hop,'idle':A(1,40,chest=[(0,0,0,0),(20,1.4,0,0),(40,0,0,0)],jaw=[(0,0,0,0,0,0,0),(10,0,0,0,0,-1.4,-1),(20,0,0,0,0,0,0),(30,0,0,0,0,-1.4,-1),(40,0,0,0,0,0,0)]),
     'tongue':A(0,2,head=[(0,0,0,0),(1,-14,0,0),(1.1,6,0,0),(2,0,0,0)],jaw=[(0,0,0,0),(1,14,0,0),(1.1,30,0,0),(1.6,28,0,0),(2,0,0,0)],tongue=[(0,0,0,0,0,0,0),(1,0,0,0,0,0,0),(1.1,0,0,0,0,-2,-34),(1.4,0,0,0,0,-2,-30),(1.7,0,0,0,0,0,0),(2,0,0,0,0,0,0)])}
    r.anims['down']=A(1,40,root=[(0,0,0,16,0,-4,0),(20,0,0,18,0,-4,0),(40,0,0,16,0,-4,0)],head=[(0,14,0,0),(40,14,0,0)],jaw=[(0,10,0,0),(20,14,0,0),(40,10,0,0)]); RIGS['dukkeobi']=r
# ───────── 홍엽산군
def tiger(c):
    """범 무늬: 몸에는 계단지게 기운 세로 줄, 다리에는 뒤에서 감기는 가로 줄."""
    def f(im,d,w,h,face):
        if w<4 or h<4: return
        if h>w*1.15 and h>10:
            for n,y in enumerate(range(3,h-3,9)):
                L=int(w*(.62,.45,.7)[n%3]); x0=0 if n%2 else w-L
                for x in range(L): q=y+(x if n%2 else L-x)//4; d.line((x0+x,q,x0+x,q+(2 if x>1 and x<L-1 else 1)),fill=hx(c))
        else:
            for n,x in enumerate(range(2+h%3,w,8)):
                e=int(h*(.8,.6,.92)[n%3])
                for y in range(0 if n%2 else h//6,e): q=x+y//4; d.line((q,y,q+(2 if y<e-3 else 1),y),fill=hx(c))
    return f
def sangun():
    OR='#e08a34'; WHT='#ece4d2'; BK='#33241c'; ST=tiger(BK)
    LF=[('#c8402a','#dc6a34'),('#e07a2e','#ee9c42'),('#a83028','#c84a30'),('#d8662c','#e88a3c')]
    def leaf(r,b,ctr,R,a,s,lean,i,glow=False):
        x=math.sin(math.radians(a))*R; y=math.cos(math.radians(a))*R; c=V(ctr)+V(x,y,0); art=(lambda w,h:maple(w,h,*LF[i%4])) if not glow else flame(FIRE,i); r.plate(b,tuple(c+rotm((-lean,0,a))@V(0,s*.42,0)),(s if not glow else s*.6,s*1.15),art,rot=(-lean,0,a),glow=glow)
    def ex(r,g):
        r.q=[q for q in r.q if q[0] not in('head','jaw') and not(q[0]=='chest' and max(p[1] for p in q[1:4])<31.4)]; m=C(OR,'fur'); w=C(WHT,'fur'); hy=g['hy']+3; hz=g['hz']+2; r.bones['jaw']['rot']=(0,0,0); r.bones['jaw']['piv']=(0,hy-4,hz-13)
        F=['......kk..kk......','...kkkkkkkkkkkk...','........kk........','.....kkkkkkkk.....','........kk........','.wwwww......wwwww.','wwwwww......wwwwww','.kkkkk......kkkkk.','.kyyk........kyyk.','k.kk..........kk.k','kk..............kk','.kk............kk.','ww..............ww','kkww..........wwkk','wwww..........wwww','wkkw..........wkkw','wwww..........wwww']
        r.loft('head',[(hz-18,hy+1,17,17,3),(hz-15,hy+1.4,21,20,3.4),(hz-4,hy+2,22,21,4),(hz+2,hy+1,18,18,4)],m,axis='z'); r.box('head',(0,hy+1.4,hz-17.4),(19,18,2.6),C(OR,'paper',front=px(F,dict(k=BK,w=WHT,y='#f4c83a'))))
        for s in(-1,1): r.box('head',(s*10.4,hy-3.6,hz-11),(3,13,9),C(WHT,'fur',cut=2),rot=(0,s*-16,s*6)); [r.box('head',(s*11.7,hy-1-k*4,hz-10.6),(1,2,7),C(BK),rot=(0,s*-16,0)) for k in(0,1)]; r.loft('head',[(0,0,7,3),(5,0,8,3),(8,0,5,2.4)],C('#3a2a22','fur'),o=(s*8.4,hy+10,hz-9),rot=(0,s*-10,s*14)); r.box('head',(s*8.8,hy+13.4,hz-10.9),(4,5,1),C('#d8b8a0'),rot=(0,s*-10,s*14)); r.box('head',(s*6,hy+5.8,hz-18.8),(7,2.4,1.6),w,rot=(0,0,s*10))
        r.loft('head',[(hz-28,hy-3.4,10,7,2),(hz-22,hy-2.4,13,9,2.6),(hz-16,hy-1.4,15,11,3)],w,axis='z'); r.box('head',(0,hy+3.4,hz-22),(7,4,12),C(OR,'fur'),rot=(14,0,0)); r.box('head',(0,hy+.6,hz-28.4),(6.6,3.4,2.4),C('#7a3f42')); r.box('head',(0,hy-2.6,hz-28.6),(1.4,3.4,1),C('#4a2628')); [r.box('head',(s*4,hy-6.6,hz-27),(6,1,3),C('#4a3228')) for s in(-1,1)]; [r.box('head',(s*7,hy-3-k*2,hz-24),(.8,1,5),C('#8a8070')) for s in(-1,1) for k in(0,1)]
        for b,rx,op in(('jc@1-1',0,0),('jo@2',32,1)):
            r.bone(b,'jaw',(0,hy-6,hz-13),(rx,0,0)); r.loft(b,[(hz-26,hy-8,8,4,1.4),(hz-16,hy-8,12,5.4,2)],w,axis='z'); r.box(b,(0,hy-11,hz-24),(6,6,4),C(WHT,'fur',cut=2))
            r.box(b,(0,hy-5.6,hz-20),(9,.9,13),C('#8a3a3c')); 
            if op: r.box(b,(0,hy-4.6,hz-19.6),(5,1.2,11),C('#c8605e')); [r.rod(b,(s*3.4,hy-6,hz-25),(s*3.4,hy-1.6,hz-25.4),2,C('#f4ecd8'),w2=.4) for s in(-1,1)]; [r.rod(b,(x,hy-6,hz-25.6),(x,hy-4,hz-25.8),1.2,C('#f4ecd8'),w2=.4) for x in(-1.2,1.2)]
        only(r,'fg@2','head',(0,hy,hz)); [fang(r,'fg@2',s*4,hy-6,hz-26,6.4,w=2.2,dz=.6) for s in(-1,1)]; [r.box('fg@2',(s*7.2,hy+3.2,hz-19),(4,2,1.4),C('#fff0a0'),glow=True,rot=(0,0,s*10)) for s in(-1,1)]; r.box('fg@2',(0,hy-7,hz-18),(8,1,10),C('#6a2a2c'))
        # 갈기
        cz=hz+1; cy=hy-1; r.loft('chest',[(hz-1,cy,20,20,5),(hz+8,cy-1,27,28,8),(hz+19,cy-3,23,24,7)],C('#b8522a','fur'),axis='z')
        for j,(nn,R,s,ln,z,b) in enumerate(((11,10,17,34,0,'head'),(10,11,21,50,5,'head'),(10,10,21,58,9,'chest'),(9,9,21,60,13,'chest'))):
            for i in range(nn): leaf(r,b,(0,cy-(j>1)*1,cz+z),R,(i+.5*(j%2))*360/nn,s,ln,i+j)
        r.bone('mf@2','chest',(0,cy,cz+10)); r.bone('mh@2','head',(0,cy,cz)); [leaf(r,'mh@2',(0,cy,cz+3),15,i*36-162,14,34,i,True) for i in range(10)]; [leaf(r,'mf@2',(0,cy+1,cz+11+(i%2)*6),16,i*28-126,18,58,i,True) for i in range(10)]
        tz=r.bones['tailb']['piv'][2]; ty=r.bones['tailb']['piv'][1]; [r.plate('tailb',(0,ty,tz+31),(16,18),lambda w,h,k=k:maple(w,h,*LF[k]),rot=(-90,0,k*60),piv=(0,ty,tz+24)) for k in range(4)]
        only(r,'tf@2','tailb',(0,ty,tz)); [r.plate('tf@2',(0,ty+5,tz+30),(10,15),flame(FIRE,k),rot=(0,k*60,0),glow=True) for k in range(3)]
    r=kit.quad('sangun',OR,WHT,dark=BK,scale=1.5,L=52,H=30,W=24,B=26,hip=(.88,.92),neck=(5,8),head=(20,18,15),snout=(12,9,8,0),ears=('none',1,1),eye='#f4c83a',legw=9,sock=OR,claw='#3a2a22',deco=ST,tail=tailfn((7,6,5.4,5),(26,24),OR,rot=(-52,24),tip=OR,deco=hoops(BK,5)),extra=ex)
    for b in('legFR','legFL','legBR','legBL'): x,y,z=r.bones[b]['piv']; r.box(b+'2',(x,2.4,z-3),(11,4.8,13),C('#d8d0c0','fur')); [r.box(b+'2',(x+j*3.4,1.6,z-9.8),(1.4,2.8,2),C('#2e241e')) for j in(-1,0,1)]
    kit.RIGS.pop('sangun'); RIGS['sangun']=r
# ───────── 무영 목불: 연꽃 자리에 선 나무 부처, 등 뒤로 여섯 팔
def raise_(r,dy,skip=('root',)):
    r.q=[(q if q[0] in skip else (q[0],*[p+V(0,dy,0) for p in q[1:4]],*q[4:])) for q in r.q]
    for b,v in r.bones.items():
        if b not in skip: v['piv']=tuple(V(v['piv'])+V(0,dy,0))
def flake(c='#b8923e',n=1.0):
    """벗겨지다 남은 금박: 아래쪽 가장자리에 붙은 큰 덩이."""
    def f(im,d,w,h,face):
        if w<4 or h<6: return
        r=random.Random(w*11+h*3+len(face)); K=ramp(c)
        for k in range(max(1,int(w*n/9))):
            x=r.randrange(w); y=int(h*(.55+.4*r.random())); a=r.randint(2,4)
            for j in range(r.randint(3,6)):
                for i in range(-a+j//2,a-j//2+1):
                    if 0<=x+i<w and 0<=y+j<h: im.putpixel((x+i,y+j),K[3 if j==0 else 2])
    return f
def drape(c,step=6,sl=.55):
    """어깨에서 비스듬히 흐르는 천 주름."""
    def f(im,d,w,h,face):
        for k in range(-w,h,step):
            for x in range(w):
                y=int(k+x*sl); 
                if 0<=y<h: im.putpixel((x,y),hx(c))
                if 0<=y+1<h: im.putpixel((x,y+1),hx(mul(c,1.55)))
    return f
def muyeong():
    WD='#7d5a42'; w=lambda **k:C(WD,'wood',**k); LT='#94704f'; GO_='#b8923e'; IR='#6c6a68'; HR='#4a3428'
    def openhand(r,b,x,y,z,s,mat):
        """펼친 손. 뼈가 +y로 뻗었다고 보고 붙인다."""
        r.box(b,(x,y+3.4,z),(7,7,3.4),mat); [r.box(b,(x-2.7+i*1.8,y+9.6+(i in(1,2))*1,z),(1.6,6.4,2.4),mat) for i in range(4)]; r.box(b,(x+s*4.6,y+5,z),(2.4,5.6,2.4),mat,rot=(0,0,s*-28))
    def ex(r):
        W,D=r.W,r.D; F=['...............','...............','.......o.......','...............','.kkkkk...kkkkk.','.....k...k.....','...............','.k...........k.','.kkkkk...kkkkk.','...............','...............','...............','....kkkkkkk....','.....kkkkk.....','...............','...............']
        skull(r,LT,F,dict(k='#54392a',o='#c2673e'),w=15,h=16,d=14,ears=False); [r.box('head',(s*8.4,50.6,1),(2,13,4),C(LT,'wood')) for s in(-1,1)]; [r.box('head',(s*8.5,49,1),(2.2,5,1.6),C('#54392a')) for s in(-1,1)]
        K=C(HR,'paper',deco=curl); r.loft('head',[(57,.6,17.4,17,3.6),(63,.8,16.4,16,4),(66.6,1,11,11,3)],K); r.box('head',(0,56,5.6),(17,17,6),K); r.loft('head',[(66,1,9,9,2.4),(70,1,8,8,2.2),(71.6,1,4,4,1)],K)
        # 염주
        for i in range(15): a=math.radians(-152+i*304/14); x,yy=math.sin(a)*8.6,40-math.cos(a)*9-3; r.box('chest',(x,yy,-D/2-1.8-(abs(a)<1.6)*1),(3.2,3.2,3.2),C('#9a3028','bone'),rot=(0,0,math.degrees(a)))
        # 어깨에 걸친 가사
        G=lambda dc=None:C(WD,'wood',deco=both(drape('#5b3f2e',6),flake()) if dc is None else dc); r.facet('chest',[(-8,46,-D/2-1.2),(4,46,-D/2-1.2),(9,30,-D/2-1.4),(-9,30,-D/2-1.4)],(0,0,-1),C(LT,'wood')); 
        for k in range(5): r.rod('chest',(9.6-k*.5,46-k*1.8,-D/2-1.4),(-9.4,33-k*2.6,-D/2-2),2.8,C(mul(WD,1.1-(k%2)*.22),'wood',deco=flake(n=.5) if k%2 else None),d=2.4)
        r.box('chest',(8,45.6,0),(7,3.4,D+3.4),w(),rot=(0,0,-8)); r.box('chest',(8,36,D/2+1.2),(8,18,1.6),w(deco=flake()),rot=(0,0,8))
        r.loft('hip',[(14,0,W+5,D+6,3),(24,0,W+2,D+3,2.6),(30,0,W+.8,D+1.6,2.4)],G()); r.loft('hip',[(4,0,W+3,D+4,2.6),(16,0,W+2.4,D+3.4,2.4)],w(deco=flake(n=.8)),caps=False); r.rod('hip',(9,27,-D/2-2),(-11,14,-D/2-3.6),3,C(GO_,'wood'),d=1.4)
        for s in(-1,1): r.box('hip',(s*5,-10,-3),(7.6,4.4,13),C(LT,'wood')); [r.box('hip',(s*5-2.7+i*1.8,-10.4,-10.4),(1.5,3,2.6),C(LT)) for i in range(4)]
        for s,q in((-1,'R'),(1,'L')):
            x=s*r.wl; r.loft('arm'+q,[(32,0,10,10.6,1.6),(45,0,10,11,1.6),(47,0,7,8,1.4)],w(deco=None),o=(x,0,0)); r.loft('fore'+q,[(20.6,0,8.6,9.4,1.4),(32,0,9,9.8,1.4)],w(deco=flake()),o=(x,0,0)); r.box('fore'+q,(x,17.6,0),(5.6,6,5.6),C(LT,'wood')); [r.box('fore'+q,(x-s*.4,12.8+abs(i-1)*.6,-1.8+i*1.8),(1.8,5.6,1.6),C(LT,'wood'),rot=(0,0,s*6)) for i in range(3)]
        for s in(-1,1): r.box('chest',(s*6,40,D/2+2),(5,18,3),STEEL(IR,deco=studs('#9a9894',4)))
        # 등 뒤 여섯 팔: 위·가운데·아래
        for i,(a,yy) in enumerate(((52,45),(84,40),(112,35))):
            for s,S in((-1,'R'),(1,'L')):
                b=f'ex{S}{i}'+('' if i==0 else '@1-1'); b2=f'ex{S}{i}2'; p=(s*7,yy,D/2+4); r.bone(b,'chest',p,(0,0,s*a)); X,Y,Z=p; r.box(b,(X,Y+3,Z),(5,7,5),STEEL(IR)); r.box(b,(X,Y+13,Z),(7.4,14,7.4),w()); r.box(b,(X,Y+21,Z),(4.4,3,4.4),STEEL(IR)); r.bone(b2,b,(X,Y+21,Z),(0,0,s*(-20,-8,-2)[i])); r.box(b2,(X,Y+29,Z),(8,14,8),w(deco=flake())); openhand(r,b2,X,Y+36.4,Z,s,C(LT,'wood'))
        # 2막: 합장한 두 쌍, 온몸의 금빛 금
        cr=lambda n=1,sd=0:crackart('#f0b428','#fff0a8',n,sd); r.bone('ap@2','chest',(0,40,-D/2)); 
        for k,yy in enumerate((37,27)):
            for s in(-1,1):
                A0,A1=(s*13,yy-3,2),(s*11,yy-5,-11-k*2); B1=(s*2.4,yy-1,-15-k*2); r.rod('ap@2',A0,A1,7,w(),c=.2); r.rod('ap@2',A1,B1,6.6,w(),c=.2); r.box('ap@2',(s*1.7,yy+4,-15.6-k*2),(2.6,9,6),C(LT,'wood'),rot=(0,0,s*7)); [r.box('ap@2',(s*1.2,yy+10.4,-17.6+j*1.9-k*2),(1.8,5,1.7),C(LT,'wood'),rot=(0,0,s*9)) for j in range(3)]; r.rod('ap@2',A0,A1,7.5,cr(1.6,k),glow=True); r.rod('ap@2',A1,B1,7.1,cr(1.8,k+3),glow=True)
        r.bone('cr@2','chest',(0,30,0)); r.box('cr@2',(0,38,0),(W+4.6,16,D+6),cr(1.2,2),glow=True,skip='ud'); r.bone('ch@2','hip',(0,20,0)); r.box('ch@2',(0,17,0),(W+5.6,24,D+7),cr(1,5),glow=True,skip='ud'); r.box('cr@2',(0,38,-D/2-4),(5,8,.6),C('#ffd860'),glow=True)
        for s,S in((-1,'R'),(1,'L')):
            x=s*r.wl; r.bone(f'c{S}@2','fore'+S,(x,30,0)); r.box(f'c{S}@2',(x,26.4,0),(9.8,11,10.6),cr(1.4,7),glow=True,skip='ud'); b2=f'ex{S}02'; X,Y,Z=(s*7,45,D/2+4); r.bone(f'd{S}@2',b2,(X,Y,Z)); r.box(f'd{S}@2',(X,Y+29,Z),(8.8,13,8.8),cr(1.6,8),glow=True,skip='ud')
    def curl(im,d,w,h,face):
        for y in range(0,h,3):
            for x in range(0,w,3):
                im.putpixel((x,y),hx('#6e5040')); 
                if x+1<w: im.putpixel((x+1,y),hx('#6e5040'))
                if x+2<w: d.line((x+2,y,x+2,min(h-1,y+2)),fill=hx('#33231b'))
                if y+2<h: d.line((x,y+2,min(w-1,x+2),y+2),fill=hx('#33231b'))
    r=human('muyeong',robe=WD,trim=WD,under=LT,sash=WD,pants=WD,skin=LT,legs=False,skirt=0,W=19,D=11,sleeve='bare',hands=LT,scale=1.4,extra=ex)
    W0,D0=r.W,r.D
    r.loft('hip',[(-4,0,W0+4,D0+5,2.8),(8,0,W0+2.4,D0+3.4,2.4)],C(WD,'wood',deco=both(drape('#5b3f2e',7,.2),flake(n=.8)))); [r.rod('hip',(s*5,-10,0),(s*5,-2,0),7,C(LT,'wood')) for s in(-1,1)]; r.q=[q for q in r.q if not(q[0]=='hip' and max(p[1] for p in q[1:4])<5 and q[1][2]<-2 and abs(q[1][0])<30 and False)]; raise_(r,27)
    # 연꽃 자리
    B='root'; r.loft(B,[(0,0,44,44,12),(4,0,44,44,12)],w()); r.loft(B,[(4,0,39,39,10.6),(7,0,39,39,10.6)],C('#6c4c38','wood')); r.loft(B,[(7,0,34,34,9.6),(13,0,37,37,10.4),(15.6,0,34,34,9.6)],C('#5c4030','wood'))
    def petal(w_,h_):
        im=Image.new('RGBA',(w_,h_),(0,0,0,0)); K=ramp('#8a6440'); Q=ramp(GO_)
        for y in range(h_):
            k=min(1,(y+1.5)/(h_*.5))
            for x in range(w_):
                q=abs((x+.5)/w_*2-1)
                if q<k: im.putpixel((x,y),(Q[3] if q>k-.3 else Q[2]) if y<h_*.55 else K[2 if q<.7 else 1])
        return im
    for k,(n_,R_,yy,ln) in enumerate(((12,18.6,11.6,24),(12,17.4,13,12))):
        for i in range(n_): a=(i+.5*k)*360/n_; q=math.radians(a); r.plate(B,(math.sin(q)*R_,yy,-math.cos(q)*R_),(12,13),petal,rot=(-ln,-a,0) if False else (ln,-a,0))
    ex_=lambda **k:k; a=r.anims; sway={f'ex{S}{i}{t_}':[(0,0,0,0),(35,0,4*s,5*s),(70,0,0,0)] for i in range(3) for s,S in((1,'R'),(-1,'L')) for t_ in(('' if i==0 else '@1-1'),)}
    r.anims={**a,'idle':A(1,70,chest=[(0,0,0,0),(35,1.6,0,0),(70,0,0,0)],head=[(0,2,0,0),(35,4,0,0),(70,2,0,0)],armR=[(0,0,0,3),(70,0,0,3)],armL=[(0,0,0,-3),(70,0,0,-3)],**sway),
     'walk':A(1,30,root=[(0,0,0,0,0,0,0),(7,-4,0,3,0,3.4,0),(14,3,0,0,0,0,0),(22,-4,0,-3,0,3.4,0),(30,0,0,0,0,0,0)],armR=[(0,0,0,4),(15,-8,0,6),(30,0,0,4)],armL=[(0,-8,0,-6),(15,0,0,-4),(30,-8,0,-6)]),
     'fan':A(0,2,chest=[(0,0,0,0),(1,-6,0,0),(1.12,12,0,0),(1.7,10,0,0),(2,0,0,0)],armR=[(0,0,0,3),(1,-100,0,50),(1.14,-80,0,-30),(1.6,-70,0,-20),(2,0,0,3)],armL=[(0,0,0,-3),(1,-100,0,-50),(1.14,-80,0,30),(1.6,-70,0,20),(2,0,0,-3)],**{f'ex{S}{i}'+('' if i==0 else '@1-1'):[(0,0,0,0),(1,10,0,-14*s),(1.12+i*.1,-74,0,-30*s),(1.35+i*.1,-20,0,0),(1.55+i*.1,-74,0,-30*s),(2,0,0,0)] for i in range(3) for s,S in((-1,'R'),(1,'L'))})}
    for n_ in('stagger','down','death'):
        r.anims[n_]={'stagger':A(0,10,root=[(0,0,0,0),(2,-9,14,5),(10,0,0,0)],head=[(0,0,0,0),(2,-14,10,0),(10,0,0,0)]),'down':A(1,40,root=[(0,14,0,0,0,-1,0),(20,16,0,0,0,-1,0),(40,14,0,0,0,-1,0)],head=[(0,20,0,0),(20,24,0,0),(40,20,0,0)],armR=[(0,-30,0,4),(40,-30,0,4)],armL=[(0,-30,0,-4),(40,-30,0,-4)]),'death':A(0,24,root=[(0,0,0,0,0,0,0),(8,-6,0,0,0,0,0),(18,84,0,0,0,8,0),(24,80,0,0,0,8,0)])}[n_]
# ───────── 외짝 해태
def swirl(c):
    """돌에 새긴 네모 소용돌이."""
    def f(im,d,w,h,face):
        if w<6 or h<6: return
        k=min(w,h)-2; x0,y0=(w-k)//2,(h-k)//2; c_=hx(c); d.line((x0,y0,x0+k-1,y0),fill=c_); d.line((x0,y0,x0,y0+k-1),fill=c_); d.line((x0,y0+k-1,x0+k-1,y0+k-1),fill=c_)
        if k>5: d.line((x0+k-1,y0+k-1,x0+k-1,y0+2),fill=c_); d.line((x0+2,y0+2,x0+k-1,y0+2),fill=c_); d.line((x0+2,y0+2,x0+2,y0+k-3),fill=c_)
    return f
def haetae():
    ST='#9a9c95'; MO=patch('#6f8a45',.8,9); s_=lambda c=ST,**k:C(c,'paper',**k); SW=lambda c=ST:C(c,'bone',deco=swirl('#6e706a'))
    def ex(r,g):
        r.q=[q for q in r.q if q[0] not in('head','jaw') and not(q[0]=='chest' and max(p[1] for p in q[1:4])<g['H']+1.4)]; hy,hz=g['hy'],g['hz']+3; m=s_(); r.bones['jaw']['rot']=(0,0,0); r.bones['jaw']['piv']=(0,hy-6,hz-12)
        r.loft('head',[(hz-19,hy+1,22,20,4),(hz-14,hy+1.4,27,24,5),(hz-2,hy+2,28,25,5),(hz+4,hy+1,22,20,4)],m,axis='z')
        r.loft('head',[(hz-31,hy-2.4,15,9,2.4),(hz-25,hy-2,18,11,3),(hz-17,hy-1,20,13,3)],m,axis='z'); r.box('head',(0,hy+2.6,hz-30.6),(11,4.6,4),s_('#a6a8a1')); [r.box('head',(s*3.2,hy+1.4,hz-32.7),(3,2,1),C('#3e403c')) for s in(-1,1)]; r.box('head',(0,hy+4.6,hz-24),(8,4,10),m,rot=(16,0,0))
        for s in(-1,1): r.box('head',(s*8,hy+9.6,hz-20.4),(11,5,5),SW('#a6a8a1'),rot=(0,s*-10,s*16)); r.box('head',(s*8,hy+4.8,hz-19.6),(8,4,2),C('#5d5f59')); r.box('head',(s*12.6,hy-4,hz-18),(6,9,7),SW(),rot=(0,s*-20,0)); r.loft('head',[(0,0,8,4),(6,0,8,4),(9,0,4,3)],s_('#8e9089'),o=(s*14,hy+10,hz-6),rot=(0,s*-14,s*36))
        only(r,'e1@1-1','head',(0,hy,hz)); [r.box('e1@1-1',(s*8,hy+4.6,hz-20.8),(6,2.6,1.4),s_('#b9bbb4')) for s in(-1,1)]
        only(r,'e2@2','head',(0,hy,hz)); [r.box('e2@2',(s*8,hy+4.8,hz-20.8),(6.6,3.4,1.6),C('#ff9a2a'),glow=True) or r.box('e2@2',(s*8,hy+4.8,hz-21.2),(3.4,1.8,1.6),C('#ffe9a0'),glow=True) for s in(-1,1)]
        HN=lambda i:C(('#c9a45c','#d8b670','#dcbd7c')[i%3],'bone'); r.chain('head',[(0,hy+11,hz-17),(0,hy+20,hz-20),(0,hy+28,hz-19),(0,hy+35,hz-15)],[8,6.6,5,3],HN,c=.3)
        # 턱과 이
        r.loft('jaw',[(hz-29,hy-14,13,5,1.6),(hz-14,hy-13.4,18,7,2.4)],m,axis='z'); r.box('jaw',(0,hy-18,hz-25),(9,6,6),SW()); r.box('jaw',(0,hy-10.8,hz-20),(12,1,17),C('#4a3c38')); r.box('head',(0,hy-8,hz-20),(12,1,16),C('#4a3c38')); r.box('head',(0,hy-9,hz-14),(15,5,3),C('#2e2926'))
        for s in(-1,1): fang(r,'head',s*5.4,hy-6.4,hz-29,5,c='#d8d6ca',w=2.6); r.rod('jaw',(s*3.6,hy-12,hz-28),(s*3.6,hy-7,hz-28.6),2.4,C('#d8d6ca'),w2=.5); [r.box('head',(s*(1+k*2)*1,hy-7.4,hz-30.4),(1.5,2,1.4),C('#d8d6ca')) for k in(0,)]
        only(r,'mg@2','jaw',(0,hy,hz)); r.box('mg@2',(0,hy-10.2,hz-20),(11,1,16),C('#ff9a2a'),glow=True); r.box('mg@2',(0,hy-9.4,hz-13.6),(13,3.4,3.4),C('#ffc850'),glow=True)
        # 갈기: 소용돌이 새긴 돌기와
        cy=hy; 
        for j,(n_,R_,z,ln,b) in enumerate(((11,13,1,20,'head'),(11,14.6,8,36,'chest'),(9,15,15,48,'chest'),(7,14,22,58,'chest'))):
            for i in range(n_):
                a=(i-(n_-1)/2)*(292 if j<2 else 230 if j==2 else 170)/(n_-1); q=math.radians(a); c0=V(math.sin(q)*R_,cy+math.cos(q)*R_*.96-j*1.2,hz+z); r.box(b,tuple(c0+rotm((-ln,0,a))@V(0,6,0)),(8.4-j*.3,13,3.6),SW(mul(ST,(1.06,.95,1.02,.9)[(i+j)%4])),rot=(-ln,0,a))
        # 방울
        zc=-g['L']/2-3; r.box('chest',(0,g['cy']+4,zc+1),(25,5,9),C('#7a5232','leather'),rot=(-20,0,0)); r.bone('bell','chest',(0,g['cy']+1,zc-5)); BR=C('#c89a3e','metal'); o=(0,0,zc-6.4); y=g['cy']; r.box('bell',(0,y,o[2]),(3,3,3),BR); r.loft('bell',[(y-13,0,13,13,3.6),(y-10.6,0,11,11,3),(y-4,0,8.6,8.6,2.4),(y-1,0,5,5,1.4)],BR,o=o); r.box('bell',(0,y-14,o[2]),(3.4,3,3.4),C('#8a6424','metal'))
        # 왼 어깨의 깨진 구멍: 약점
        X=g['W']/2+4.4; Y=g['H']+13; Z=-g['L']/2+10; r.box('legFL',(X-2,Y,Z),(7,21,19),s_()); r.box('legFL',(X+1.7,Y,Z),(.8,12,11),C('#17130f')); r.box('legFL',(X+1.7,Y+1,Z-1),(.9,15,6),C('#17130f'))
        for k in range(9): a=k*40; q=math.radians(a); r.box('legFL',(X+1.8,Y+math.cos(q)*9,Z+math.sin(q)*8),(3,5.6,4),C(('#8a8c85','#b0a49a','#7d6f66')[k%3],'bone'),rot=(-a+20*(k%2),0,0))
        only(r,'hg@2','legFL',(X,Y,Z)); r.box('hg@2',(X+2.2,Y,Z),(.8,11,10),C('#ff8a24'),glow=True); r.box('hg@2',(X+2.7,Y,Z),(.8,6,5),C('#ffe08a'),glow=True)
        cr=lambda sd:crackart('#ff8a24','#ffe08a',.9,sd); only(r,'cr@2','chest',(0,30,0)); W,B,L,H=g['W'],g['B'],g['L'],g['H']; r.box('cr@2',(0,H+B/2,-L*.2),(W+2,B*.8,L*.5),cr(1),glow=True,skip='uns'); only(r,'ch@2','hip',(0,30,0)); r.box('ch@2',(0,H+B/2,L*.24),(W*.9+1.4,B*.8,L*.44),cr(4),glow=True,skip='un')
        for i,s in((0,-1),(1,1)):
            for S_,z in(('F',-L/2+20),('B',L/2+4)): b='leg'+S_+('R' if s<0 else 'L')+'2'; xx=r.bones[b]['piv'][0]; r.box(b,(xx,H*.5,z-7+(S_=='B')*4),(4,9,6),SW()); r.box(b,(xx,H*.5+5,z-4+(S_=='B')*4),(4,5,5),SW())
        t_='tail'; y,z=g['ty']-2,g['tz']; r.bone(t_,'hip',(0,y,z)); r.rod(t_,(0,y-4,z-2),(0,y-6,z+8),8,m,w2=7,c=.3); r.rod(t_,(0,y-6,z+7),(0,y+4,z+15),7,m,c=.3); r.box(t_,(0,y+10,z+16),(8,17,16),SW('#a6a8a1')); r.box(t_,(0,y+21,z+14),(7,7,7),SW()); r.box(t_,(0,y+17,z+21),(7,6,5),SW())
    r=kit.quad('haetae',ST,'#8f9189',dark='#5d5f59',scale=1.4,L=50,H=28,W=28,B=27,hip=(.9,.92),neck=(5,11),head=(24,22,18),snout=(14,10,10,0),ears=('none',1,1),legw=11,sock=ST,claw='#6e706a',kind='paper',deco=MO,teeth=0,extra=ex)
    for b in('legFR','legFL','legBR','legBL'): x,y,z=r.bones[b]['piv']; r.box(b+'2',(x,3,z-3),(14,6,16),s_('#a6a8a1')); [r.box(b+'2',(x+j*4.6,2.6,z-11),(3.6,5,4),s_('#b2b4ad')) for j in(-1,0,1)]
    kit.RIGS.pop('haetae'); RIGS['haetae']=r
# ───────── 꽃상여
def rose(c):
    def f(w,h):
        im=Image.new('RGBA',(w,h),(0,0,0,0)); K=ramp(c); cx,cy=(w-1)/2,(h-1)/2
        for x in range(w):
            for y in range(h):
                a=math.atan2(y-cy,x-cx); q=math.hypot(x-cx,y-cy)/(w/2); e=.84+.16*math.cos(a*6)
                if q<e: im.putpixel((x,y),K[1] if q>e-.2 else K[3] if q>.45 else K[0] if .3<q<=.45 else K[2])
        return im
    return f
def bellart(r,b,x,y,z,s=1.0,tas=True):
    BR=C('#c89a3e','metal'); r.rod(b,(x,y,z),(x,y-3*s,z),1,C('#8a6424')); r.loft(b,[(y-12*s,z,9*s,9*s),(y-10*s,z,7.4*s,7.4*s),(y-5*s,z,6*s,6*s),(y-3*s,z,3*s,3*s)],BR,o=(x,0,0)); r.box(b,(x,y-13*s,z),(2.2*s,2*s,2.2*s),C('#8a6424','metal'))
    if tas: r.box(b,(x,y-18*s,z),(2.6*s,7*s,2.6*s),C('#b8302a','hair',cut=2))
def sangyeo():
    WD='#6e4a32'; RD='#9a3a30'; CR='#e6dcc4'; w=lambda c=WD:C(c,'wood'); r=Form('sangyeo',1.2); BN=C('#dcd4bc','bone'); cl=C('#d6d0c0','cloth'); Y0=46
    r.bone('hip','root',(0,Y0,0)).bone('chest','hip',(0,Y0+4,0)).bone('head','chest',(0,112,0))
    # 가마채와 바닥
    for s in(-1,1): r.box('hip',(s*19,Y0+1,0),(5.4,6,116),w('#7a5236')); [r.box('hip',(s*19,Y0+1,z),(6.4,7,3),C('#8a8078','metal')) for z in(-52,-34,34,52)]
    [r.box('hip',(0,Y0+1,z),(38,4,4),w()) for z in(-24,0,24)]; r.box('chest',(0,Y0+5,0),(40,3.4,58),w('#7a5236')); 
    B=C(RD,'wood'); 
    for z in(-28,28): [r.box('chest',(x,Y0+11,z),(2,9,2),B) for x in(-18,-9,9,18)]; r.box('chest',(-13,Y0+14,z),(11,1.6,1.6),B); r.box('chest',(13,Y0+14,z),(11,1.6,1.6),B)
    for s in(-1,1): [r.box('chest',(s*18.4,Y0+11,z),(2,9,2),B) for z in(-19,-9,0,9,19)]; [r.box('chest',(s*18.4,yy,0),(1.6,1.6,56),B) for yy in(Y0+10,Y0+15)]
    [r.box('chest',(sx*17,Y0+22,sz*26),(4.4,34,4.4),w()) for sx in(-1,1) for sz in(-1,1)]; r.box('chest',(0,Y0+6.4,0),(34,1,52),w('#54362a'))
    # 휘장
    def swag(W_,H_):
        im=Image.new('RGBA',(W_,H_),(0,0,0,0)); K=ramp(CR,.7)
        for x in range(W_):
            e=abs(x/(W_-1)*2-1); b=H_*(.3+.7*e**2.4)
            for y in range(int(b)): im.putpixel((x,y),K[1 if (x+int(y*.5)*(1 if x<W_/2 else -1))%7==0 else 3 if (x+int(y*.5)*(1 if x<W_/2 else -1))%7==1 else 2])
        return im
    for s in(-1,1): r.plate('chest',(0,Y0+28,s*27),(30,24),swag,rot=(0,0 if s<0 else 180,0)); r.plate('chest',(s*17.4,Y0+28,0),(48,24),swag,rot=(0,90*s,0))
    def lattice(W_,H_):
        im=Image.new('RGBA',(W_,H_),hx('#ece4d0')); d=ImageDraw.Draw(im); [d.line((x,0,x,H_),fill=hx(WD)) for x in range(0,W_,3)]; [d.line((0,y,W_,y),fill=hx(WD)) for y in range(0,H_,3)]; return im
    [r.plate('chest',(sx*11.6,Y0+18,sz*25.6),(7,20),lattice,rot=(0,0 if sz<0 else 180,0)) for sx in(-1,1) for sz in(-1,1)]
    # 처마와 층층 지붕
    y=Y0+39; r.box('chest',(0,y,0),(46,3.4,66),B); r.box('chest',(0,y+2.8,0),(50,2.6,70),w('#8a4a3a')); [r.box('chest',(sx*24.6,y+5,sz*34.6),(5,7,5),w()) for sx in(-1,1) for sz in(-1,1)]
    T=[(47,67),(40,60),(33,53),(26,46),(19,39)]
    for i,(a,b) in enumerate(T): r.box('chest',(0,y+5.8+i*3.6,0),(a,3.8,b),w('#7a5236' if i%2 else '#6a4630'))
    yt=y+5.8+5*3.6; r.box('chest',(0,yt,0),(12,4,36),w()); [r.box('chest',(0,yt+3,s*17),(11,5,5),w()) for s in(-1,1)]
    k=0
    for s in(-1,1):
        for row,(xo,yo,n_,sp) in enumerate(((23,y+9,6,11.4),(15.6,y+17,5,10.6))):
            for i in range(n_): k+=1; r.plate('chest',(s*xo,yo+(i%2)*1,(i-(n_-1)/2)*sp),((11,11),(9,9),(12,12))[k%3],rose(('#efe4b8','#cf5a62','#efe4b8','#d8707a')[k%4]),rot=(44,90*s,0) if False else (0,90*s,0),piv=None)
        for row,(zo,yo,n_,sp) in enumerate(((33.4,y+9,4,11.4),(26.4,y+17,3,10.4))):
            for i in range(n_): k+=1; r.plate('chest',((i-(n_-1)/2)*sp,yo,s*zo),((11,11),(9,9),(12,12))[k%3],rose(('#cf5a62','#efe4b8','#efe4b8')[k%3]),rot=(0,0 if s<0 else 180,0))
    for i in range(10): k+=1; r.plate('chest',(((-1)**i)*(8+i%3*5),y+21-i%3*4.4,(i-4.5)*5.6),(10,10),rose(('#efe4b8','#cf5a62')[k%2]),rot=(90,0,k*30))
    [bellart(r,'chest',sx*25,y+2,sz*35,1.0) for sx in(-1,1) for sz in(-1,1)]; [bellart(r,'chest',s*21,y-2,z,.6) for s in(-1,1) for z in(-14,14)]
    # 앞의 요령
    r.bone('bell','chest',(0,y-1,-33)); r.rod('bell',(0,y,-33),(0,y-8,-33),2.4,w()); G=C('#c89a3e','metal'); r.box('bell',(0,y-1,-33),(4,3.4,4),G); r.loft('bell',[(y-20,-33,14,14,1),(y-17.4,-33,11.6,11.6,1),(y-10,-33,8.6,8.6,1),(y-7.6,-33,4,4,.6)],G); r.box('bell',(0,y-21,-33),(3,3,3),C('#8a6424','metal'))
    # 꼭대기 봉황
    P=C('#8a5a38','wood'); yb=yt+2; r.box('head',(0,yb+3,0),(3,5,3),P); r.loft('head',[(-7,yb+10,6,7,1.6),(0,yb+9,8,9,2),(8,yb+8,4,5,1)],P,axis='z'); r.rod('head',(0,yb+12,-6),(0,yb+19,-10),4,P,w2=3.4); r.box('head',(0,yb+20,-11),(4,4,6),P); r.rod('head',(0,yb+20,-13.6),(0,yb+19,-18),2,C('#c89a3e'),w2=.4); r.box('head',(0,yb+23.4,-9),(1.4,4,4),P)
    for s in(-1,1): [r.box('head',(s*(5+i*3.4),yb+12+i*2.6,2+i*.5),(3.6,11-i*.8,2.4),C(('#8a5a38','#7a4c30')[i%2],'wood'),rot=(0,0,s*(-34+i*4))) for i in range(5)]
    [r.rod('head',(0,yb+8,7),(a*3,yb+7+b,22),2.6,P,w2=1.6) for a,b in((-1,3),(0,6),(1,2))]
    # 늘어진 해진 천
    rag=lambda W_,H_:ragged(W_,H_)
    def ragged(W_,H_):
        im=C('#b8b0a2','cloth').face('north',W_,H_,7).convert('RGBA'); p_=im.load(); Z=(.2,.75,.4,.95,.1,.6,.3,.85)
        for x in range(W_):
            e=int(H_*.45*Z[(x//4)%8]); [p_.__setitem__((x,q),(0,0,0,0)) for q in range(H_-e,H_)]
            for q in range(max(0,H_-e-4),H_-e): p_[x,q]=hx('#6e6a68')
        return im
    only(r,'rg@1-2','hip',(0,Y0,0)); only(r,'rl@3','root')
    for s in(-1,1): r.plate('rg@1-2',(s*16.6,Y0-13,0),(56,26),rag,rot=(0,90*s,0)); r.plate('rg@1-2',(0,Y0-13,s*27),(33,26),rag,rot=(0,0 if s<0 else 180,0)); r.plate('rl@3',(s*28,.7,4),(26,56),rag,rot=(90,0,0)) if s>0 else 0
    # 메는 이 여섯
    M_=[]
    for i,(s,z) in enumerate([(s,z) for z in(-42,0,42) for s in(-1,1)]):
        b=f'm{i}'; X=s*28; r.bone(b,'root',(X,0,z)); bz=z; M_.append((b,s))
        for q in(-1,1): l=f'{b}{"R" if q<0 else "L"}'; r.bone(l,b,(X+q*2.8,20,bz)); r.loft(l,[(2,bz,2.6,2.8,.6),(20,bz,3,3.2,.8)],BN,o=(X+q*2.8,0,0)); r.box(l,(X+q*2.8,1.2,bz-1.4),(3.4,2.4,7),BN); r.loft(l,[(9,bz,4.4,4.6,1),(11,bz,4.4,4.6,1)],BN,o=(X+q*2.8,0,0))
        r.loft(b,[(11,bz,14,11,2.4),(24,bz,11.4,8.6,2),(40,bz,14,9.4,2)],lambda i_,k_:C('#d6d0c0','cloth',cut=6) if i_==0 else cl,o=(X,0,0)); r.loft(b,[(9.4,bz,13,10,2.2),(14,bz,12.6,9.8,2)],C('#5a5a62','cloth',cut=4),o=(X,0,0),caps=False); r.loft(b,[(23,bz,12.4,9.6,2),(25.4,bz,12.4,9.6,2)],C('#4a4a54','cloth'),o=(X,0,0)); r.rod(b,(X+3.4,40,bz-5),(X-3,26,bz-5),1.8,C('#8a8478','cloth'),d=.8)
        r.box(b,(X,46.4,bz-.4),(10,10,9.6),C('#dcd4bc','bone',front=px(['..........','..........','.kkk..kkk.','.kkk..kkk.','..........','....kk....','..........','.kwkwkwkw.','..........'],dict(k='#1c1a1a',w='#dcd4bc')))); H=C('#2a2b30','cloth'); r.loft(b,[(51.4,bz,20,20,5.8),(52.4,bz,19,19,5.4)],H,o=(X,0,0)); r.loft(b,[(52.4,bz,10.6,10.6,2.8),(59,bz,8.6,8.6,2.4)],C('#33343a','cloth'),o=(X,0,0))
        r.rod(b,(X-s*6,38,bz),(X-s*9,33,bz-7),5,cl,w2=6); r.rod(b,(X-s*9,33,bz-7),(X-s*9,46,bz-6),2.4,BN); r.box(b,(X-s*9,48,bz-5.4),(4,4,4),BN); r.rod(b,(X+s*7,39,bz),(X+s*8.6,26,bz),5,C('#d6d0c0','cloth',cut=4),w2=6.6); r.rod(b,(X+s*8.6,27,bz),(X+s*8.6,18,bz-1),2.2,BN)
    # 무너진 뒤 흩어진 꽃과 부러진 채
    only(r,'debris@3','root'); [r.plate('debris@3',(x,.4+i*.05,z),(9,9),rose(('#efe4b8','#cf5a62')[i%2]),rot=(90,0,i*40)) for i,(x,z) in enumerate(((-36,-30),(34,-38),(-30,20),(40,10),(12,-52),(-14,-56),(30,44),(-40,46)))]; [r.box('debris@3',(x,2.6,z),(5,5,18),w('#7a5236'),rot=(0,a,0)) for x,z,a in((-34,-56,30),(26,-60,-20),(38,52,40))]
    lg=lambda ph:[(0,ph*20,0,0),(7,ph*-20,0,0),(14,ph*20,0,0)]
    st=lambda **k:A(0,1,**{b:[(0,*v),(1,*v)] for b,v in k.items()})
    walk=A(1,14,hip=[(0,0,0,-1.4,0,0,0),(3.5,0,0,0,0,1.6,0),(7,0,0,1.4,0,0,0),(10.5,0,0,0,0,1.6,0),(14,0,0,-1.4,0,0,0)],bell=[(0,10,0,0),(7,-10,0,0),(14,10,0,0)],**{f'm{i}{q}':lg((1 if q=='R' else -1)*(1 if i%2 else -1)) for i in range(6) for q in'RL'})
    H_=lambda *k:[(t,a,b_,c,x,yy,z_) for t,a,b_,c,x,yy,z_ in k]
    r.anims=dict(idle=A(1,60,hip=[(0,0,0,-.8,0,0,0),(30,0,0,.8,0,.6,0),(60,0,0,-.8,0,0,0)],bell=[(0,3,0,0),(30,-3,0,0),(60,3,0,0)]),walk=walk,
     charge=A(0,2,hip=H_((0,0,0,0,0,0,0),(1,-9,0,0,0,4,8),(1.12,9,0,0,0,-4,-10),(1.6,5,0,0,0,-2,-6),(2,0,0,0,0,0,0))),sweep=A(0,2,root=[(0,0,0,0),(1,0,40,0),(1.4,0,-220,0),(1.7,0,-340,0),(2,0,-360,0)]),
     slam=A(0,2,hip=H_((0,0,0,0,0,0,0),(1,-6,0,0,0,16,0),(1.1,3,0,0,0,-12,0),(1.6,0,0,0,0,-8,0),(2,0,0,0,0,0,0))),
     ring=A(0,2,bell=[(0,0,0,0),(.25,46,0,0),(.5,-46,0,0),(.75,46,0,0),(1,-50,0,0),(1.2,46,0,0),(1.4,-46,0,0),(1.6,40,0,0),(1.8,-20,0,0),(2,0,0,0)],hip=H_((0,0,0,0,0,0,0),(1,0,0,3,0,3,0),(1.5,0,0,-3,0,3,0),(2,0,0,0,0,0,0))),
     roar=A(0,2,hip=H_((0,0,0,0,0,0,0),(1,-5,0,4,0,8,0),(1.3,0,0,-5,0,6,0),(1.6,0,0,5,0,6,0),(2,0,0,0,0,0,0)),head=[(0,0,0,0),(1,-20,0,0),(1.6,-20,0,0),(2,0,0,0)]),
     stagger=A(0,10,hip=[(0,0,0,0),(2,0,0,9),(10,0,0,0)]),down=A(1,40,hip=[(0,0,0,7,0,-14,0),(20,0,0,9,0,-14,0),(40,0,0,7,0,-14,0)]),death=A(0,24,hip=[(0,0,0,0,0,0,0),(8,0,0,14,0,-16,0),(24,0,0,20,0,-22,0)],bell=[(0,0,0,0),(24,60,0,0)],**{f'm{i}':[(0,0,0,0),(10+i,0,0,(-1 if i%2==0 else 1)*-84),(24,0,0,(-1 if i%2==0 else 1)*-84)] for i in range(6)}))
    lie=lambda i,k=84:(0,0,(k if i%2 else -k),(1 if i%2 else -1)*3,4,0)
    r.anims['s2']=st(hip=(9,0,7,0,-6,0),m5=lie(5),m4=lie(4)); r.anims['s3']=st(hip=(0,0,5,0,-40,0),**{f'm{i}':lie(i) for i in range(6)}); RIGS['sangyeo']=r
# ───────── 흑건대장 마천웅: 1막 마상, 2막 하마
def macheonung():
    BK='#33343a'; AR='#50545a'; CP='#a8683a'; HB='#5a4030'; ck=checker('#63686e',3); am=lambda **k:C(AR,'paper',deco=ck,**k); TR=C(CP,'leather'); ST=lambda c='#8d9499':C(c,'metal'); SK='#d99a6c'
    def plate_(r,b,p,s,rot=(0,0,0),piv=None):
        """구리 테 두른 비늘판."""
        k=dict(rot=rot,piv=piv or p); x,y,z=p; w,h,d=s; r.box(b,p,s,am(),**k); thin=min(range(3),key=lambda i:s[i])
        for a in range(3):
            if a==thin: continue
            o=[i for i in range(3) if i not in(a,thin)][0]
            for q in(-1,1): c=list(p); c[a]+=q*(s[a]/2-.6); e=[0,0,0]; e[a]=1.8; e[thin]=s[thin]+.9; e[o]=s[o]+.6; r.box(b,tuple(c),tuple(e),TR,**k)
    def ex(r):
        W,D=r.W,r.D; F=['...............','...............','...............','kkk.......bbbb.','.kkkk....bbbb..','.kkkkk.........','.kkkkk..wwd....','..kkk....wd....','...............','kkkkkkkkkkkkkkk','kkkkkkkkkkkkkkk','kkkkkkkkkkkkkkk','kkkkkkkkkkkkkkk','kkkkkkkkkkkkkkk']
        skull(r,SK,F,dict(k='#1c1c20',b='#4a2c1c',w='#f0e8dc',d='#2a1a12'),ears=False); hd=C(BK,'cloth'); r.box('head',(0,49.4,-1.2),(15.8,8,14.6),C('#24252a','cloth'))
        r.loft('head',[(47,1.4,20,17,4),(57,1.6,20,17.4,4),(62,1.6,19.4,17.6,4.6),(65,2.4,13,13,4)],lambda i,k:C('#17181b') if k==0 and i<2 else hd); r.box('head',(0,61.6,-7),(19,4.4,4),hd,rot=(-8,0,0)); [r.box('head',(s*8.9,54,-6.6),(3,15,5),hd,rot=(0,0,s*3)) for s in(-1,1)]; r.box('head',(0,62,9),(9,8,4),hd,rot=(20,0,0))
        for i,(y,w,d) in enumerate(((47,20,18),(44.6,23,20),(42,20,17))): r.loft('chest',[(y-1.8,0,w,d,5),(y+1.6,0,w-1.6,d-1.4,4.6)],C(('#3b3c42','#2c2d32')[i%2],'cloth'))
        r.box('chest',(0,34,-D/2-1.6),(W-2,9,1.4),am()); r.box('chest',(0,39,-D/2-1.8),(W-1,1.6,1.6),TR); r.box('chest',(0,29.6,-D/2-1.8),(W-1,1.6,1.6),TR); r.box('chest',(0,34.4,-D/2-2),(1.8,9,1.4),TR); r.box('chest',(0,26.8,-D/2-2),(6,4,1.6),TR)
        for s,S in((-1,'R'),(1,'L')):
            x=s*r.wl; plate_(r,'arm'+S,(x+s*2.4,43,0),(2.4,13,15),rot=(0,0,s*-28)); r.box('arm'+S,(x-s*.6,48.6,0),(7,2,14),am(),rot=(0,0,s*12)); r.box('fore'+S,(x+s*3.8,28,0),(1.8,8,7.6),ST('#6a6f74')); [r.loft('fore'+S,[(y,0,9.6,9.8),(y+1.6,0,9.6,9.8)],C(HB,'leather'),o=(x,0,0)) for y in(24.6,31)]
            plate_(r,'hip',(s*6.2,17.6,-D/2-2.6),(9,12,1.6),rot=(-10,0,s*4)); plate_(r,'hip',(s*(W/2+2.6),17.4,0),(1.6,12,D+2),rot=(0,0,s*14)); plate_(r,'hip',(s*5,17.6,D/2+2.4),(9,11,1.6),rot=(10,0,0))
            r.box('cape',(s*(W/2+2.4),28,D/2+1),(1.4,35,2.4),C('#8e2a2e','cloth',cut=4))
        r.box('cape',(0,28,D/2+.7),(W+3,34,.8),C('#8e2a2e','cloth',cut=4))
        b,x,y,z=pole(r,z0=30,z1=-36,c='#6a4630',w=2.4); r.rod(b,(x,y,30),(x,y,33),3.6,ST()); r.rod(b,(x,y,-36),(x,y,-39),4,ST('#6a6f74')); r.box(b,(x,y,-40),(2,8,2.4),ST()); r.box(b,(x,y,-47),(1.8,6,13),ST('#a2a9ad')); r.box(b,(x,y,-56),(1.6,4,6),ST('#b4bbbf')); r.box(b,(x,y,-60),(1.4,2,4),ST('#c4cbce')); [r.box(b,(x+a,y+c,-33+d),(1.8,1.8,8),C('#8e2a2e','hair',cut=2),rot=(e,f,0)) for a,c,d,e,f in((1.6,0,0,8,-14),(-1.6,0,1,-6,14),(0,-1.8,0,18,0),(0,1.4,1,-14,0))]
        only(r,'sw@2','weaponL',(r.wl,22.6,0)); q=(r.wl,22.6); r.rod('sw@2',(*q,5),(*q,-3),2.2,C(HB,'leather')); r.box('sw@2',(*q,-3.6),(2.4,6.4,1.6),ST('#6a6f74')); slab(r,'sw@2',[(-4,q[1]+2),(-17,q[1]+2),(-22,q[1]),(-17,q[1]-2),(-4,q[1]-2)],q[0],1.2,C('#b4bbbf','plate'))
    r=human('macheonung',skin=SK,robe='#3a3a40',trim=CP,sash=HB,pants='#33333a',boots=HB,armor=AR,ak='lamel',edge=CP,cape=BK,W=20,D=12,foot='tall',skirt=0,sleeve='long',scale=1.3,hold='upright',extra=ex)
    # 걸을 때 다리는 2막에만, 1막에는 등자를 디딘 다리
    r.bones={**{k:v for k,v in r.bones.items() if k[:3] not in('leg','shi')},'legs@2':dict(p='hip',piv=(0,23,0),rot=(0,0,0)),**{k:({**v,'p':'legs@2'} if k[:3]=='leg' else v) for k,v in r.bones.items() if k[:3] in('leg','shi')}}
    lg='rd@1-1'; r.bone(lg,'hip',(0,23,0)); P=C('#33333a','cloth')
    for s in(-1,1): r.rod(lg,(s*5,22,-1),(s*13.6,14,-8),9,P,c=.3); r.rod(lg,(s*13.6,15,-8),(s*14,1,-3),7.6,C(HB,'leather'),c=.3); r.box(lg,(s*14,7,-8),(6,9,1.6),ST('#6a6f74')); r.box(lg,(s*14,-1,-5),(7.4,4,12),C(HB,'leather')); r.box(lg,(s*14,-3.4,-5),(9,1.6,5),ST()); [r.box(lg,(s*(14+a*4.4),0,-5),(1.2,7,4),ST()) for a in(-1,1)]
    # 말
    def hx_(g,G):
        L,H,W,B=G['L'],G['H'],G['W'],G['B']; hy,hz,cy=G['hy'],G['hz'],G['cy']
        for b in('legFR','legFL','legBR','legBL'): x,y,z=g.bones[b]['piv']; g.box(b+'2',(x,3,z-1),(9,6,10),ST('#6a6f74'))
        # 머리 가리개
        g.box('head',(0,hy+7.4,hz-10),(10.4,1.8,13),ST('#9aa1a5'),rot=(12,0,0)); g.box('head',(0,hy+3.8,hz-19.6),(9.4,1.8,10),ST('#9aa1a5'),rot=(16,0,0)); [g.box('head',(s*6.6,hy+3.4,hz-9.6),(1.2,7,8),ST('#8d9499'),rot=(16,0,0)) for s in(-1,1)]; [g.box('head',(s*7,hy+2.6,hz-10.4),(1.2,3,4),C('#1c1410')) for s in(-1,1)]
        [g.box('head',(0,hy-5+k,hz-17-j),(10.6,1.6,1.6),C('#7a4c30','leather'),rot=(20,0,0)) for k,j in((0,2),(4,-6))]
        for i in range(5): t_=i/4; g.box('chest',(0,cy+B*.34+4+(hy-cy-B*.1)*(t_)*.9,-L/2+7-t_*13),(W*.72-i*.8,5,8.4),ST(('#8d9499','#7a8186')[i%2]),rot=(38,0,0))
        # 가슴과 엉덩이 갑주
        for s in(-1,1): 
            plate_(g,'chest',(s*(W/2+1.3),H+4,-L/2+9),(1.6,B+7,17)); plate_(g,'hip',(s*(W/2+1),H+4,L/2-8),(1.6,B+5,17)); [g.box('hip',(s*(W/2-1.6),H+B-1-j*3.6,L/2-8),(7,3.8,18),ST(('#8d9499','#7a8186')[j%2]),rot=(0,0,s*-20)) for j in(0,1)]
            [g.box('chest',(s*(W/2-3+j*2.4),cy+6-j*3.4,-L/2-1+j*1.6),(8,5,4),ST(('#8d9499','#7a8186')[j%2]),rot=(0,s*-30,s*-16)) for j in(0,1,2)]
            g.box('hip',(s*(W/2+1),H+7,-1),(1.8,B,14),C('#8a5432','leather',line=CP)); g.box('hip',(s*(W/2+2),H+9,-1),(1.8,10,9),C('#6e4128','leather'))
        plate_(g,'chest',(0,H+3,-L/2-2.4),(W-1,B+3,1.8)); g.box('chest',(0,cy+3,-L/2-3.4),(W+1,6,3),ST()); g.box('hip',(0,H+B+.6,L/2-7),(W-6,2,18),ST('#7a8186')); g.loft('hip',[(-9,H+B+1,17,4),(8,H+B+1,17,4)],C('#7a4c30','leather'),axis='z'); g.box('hip',(0,H+B+4,8.6),(15,6,3),C('#8a5432','leather'))
        [g.rod('chest',(s*5,hy-4,hz-18),(s*11,H+B+11,-6),1.4,C('#7a4c30','leather')) for s in(-1,1)]
    g=kit.quad('_h','#6a4a38','#5a3e2e',dark='#2a2224',scale=1,L=50,H=26,W=19,B=19,neck=(8,16),head=(12,14,12),snout=(9,9,13,4),ears=('point',4,8),eye='#1c1210',legw=7,sock='#4e3628',teeth=0,gape=2,toes=False,tail=tailfn((4,7,8,3),(15,26),'#26262b',rot=(-26,-50),kind='hair'),extra=hx_); kit.RIGS.pop('_h')
    pre=lambda b:'root' if b=='root' else 'h.'+b; dy=g.g['H']+g.g['B']-19; only(r,'horse@1-1','root'); g.bones['head']['rot']=(26,0,0)
    for b,v in g.bones.items():
        if b!='root': r.bone(pre(b),'horse@1-1' if v['p']=='root' else pre(v['p']),v['piv'],v['rot'])
    r.q+=[((pre(q[0]) if q[0]!='root' else 'horse@1-1'),*q[1:]) for q in g.q]
    hz_=lambda n,T,m=1:{(pre(b) if b!='root' else 'horse@1-1'):[[k[0]*T/g.anims[n]['len'],*k[1:]] for k in v] for b,v in g.anims[n]['b'].items()}
    A_={**r.anims}; MAP=dict(idle='idle',walk='walk',roar='roar',down='down',death='death',stagger='stagger',charge='pounce',dash='pounce')
    A_['charge']=dict(loop=0,len=2,b={**A_['thrust']['b']}); 
    for n_,a_ in list(A_.items()):
        s_=MAP.get(n_) or ('bite' if a_['len']==2 else 'idle'); 
        if s_ not in g.anims: s_='idle'
        if g.anims[s_]['loop'] and not a_['loop']: continue
        A_[n_]={**a_,'b':{**a_['b'],**hz_(s_,a_['len'])}}
    A_['s1']=A(0,1,hip=[(0,0,0,0,0,dy,3),(1,0,0,0,0,dy,3)]); r.anims=A_; r.dy=dy
# ───────── 큰물
def flow(c='#5fb2bf',c2='#2c7488',step=9):
    """물살: 두 줄 굵기로 굽이치는 밝은 결과 어두운 결."""
    def f(im,d,w,h,face):
        if w<5 or h<5: return
        for k,x0 in enumerate(range(2+(w*3+h)%4,w,step)):
            col=hx((c,c2)[k%2]); a=int(h*(.1+.3*((k*7)%3)/3)); b=int(h*(.95-.3*((k*5)%4)/4))
            for y in range(a,b):
                x=x0+int(round(1.6*math.sin(y*.22+k*1.7)))
                for q in(0,1): 0<=x+q<w and im.putpixel((x+q,y),col)
    return f
def tiles():
    def f(im,d,w,h,face):
        for x in range(0,w,5): d.line((x,0,x,h),fill=hx('#24272c')); d.line((x+2,0,x+2,h),fill=hx('#565c64')); d.line((x+3,0,x+3,h),fill=hx('#4a5058'))
        for y in range(4,h,6): [d.line((x+1,y,min(w-1,x+4),y),fill=hx('#2c3036')) for x in range(0,w,5)]
    return f
def keunmul():
    r=golem('keunmul','#3f8a9c',W=30,D=20,eye='#000000'); kit.RIGS.pop('keunmul'); r.q=[]; r.scale=1.12 if hasattr(r,'scale') else 1; WA='#3d8799'; w=lambda c=WA,**k:soft(C(c,'paper',deco=flow(),**k),.8); FO=C('#dcebec','paper'); WD=lambda c='#7a5236',**k:C(c,'wood',**k); IR=C('#5a5e64','metal',deco=studs('#8a9096',5)); GW='#3a3e45'
    r.bones={}; [r.bone(b,p,v) for b,p,v in(('root',None,(0,0,0)),('hip','root',(0,44,0)),('chest','hip',(0,48,0)),('head','chest',(0,78,-2)),('armR','chest',(-17,72,0)),('foreR','armR',(-23,52,0)),('armL','chest',(17,72,0)),('foreL','armL',(23,52,0)))]
    def foam(b,pts,s=3):
        for i,(x,y,z) in enumerate(pts): q=s*(.8+.5*((i*5)%3)/2); r.box(b,(x,y,z),(q*1.5,q,q*1.2),FO,rot=(0,i*37%60,0))
    ring=lambda n_,rx,rz,y,a0=0,am=0:[(math.sin(a0+i*math.tau/n_)*rx,y+am*((i*3)%4-1.5),math.cos(a0+i*math.tau/n_)*rz) for i in range(n_)]
    # 받침 물결과 치마
    r.loft('root',[(0,0,54,42,12),(5,0,55,43,12),(7.4,0,51,39,11)],w('#4a95a6')); r.loft('root',[(6,0,44,33,9),(10,0,43,32,9)],w('#357c8f')); foam('root',ring(26,25,19,8,0,.7),3.4); 
    r.loft('hip',[(8,0,41,31,8),(24,0,38,29,8),(31,0,35,27,7),(42,0,32,24,6),(48,0,29,20,5)],w()); 
    for s in(-1,1): 
        r.loft('hip',[(8,-2,14,30,4),(26,-1.4,13,28,4),(28,-1,10,24,3)],w('#4a95a6'),o=(s*14.6,0,0)); foam('hip',[(s*(8+i*2.6),27+(i%2)*1.4,-15.6+i*.6) for i in range(6)]+[(s*21.4,26.6,-10+i*5) for i in range(5)],2.6); r.loft('hip',[(28,0,9,24,3),(43,0,7.6,20,3)],w('#458f9f'),o=(s*13.6,0,0))
    r.box('hip',(0,22,-14.8),(13,32,2),w('#2f7285')); foam('hip',ring(22,16.6,12.4,47,0,1.2),3.4)
    for x,z,a,b_,l in((-24,-12,20,-30,9),(-26,4,10,-40,8),(20,-20,40,30,12),(13,-20,50,-40,10),(26,2,20,40,9),(-8,-21,60,10,7),(-14,20,-30,-20,10),(16,20,-24,24,9),(-22,16,-20,-30,8)): r.box('root',(x,12,z),(3.6,l,3.6),WD('#8a6040'),rot=(a*(1 if z<0 else -1)*(1 if a>0 else -1),0,b_*-1 if x<0 else -b_))
    # 몸통: 가슴 속이 비친다
    r.loft('chest',[(47,0,28,19,5),(56,0,29,20,5),(68,0,33,22,6),(76,0,27,18,5)],w()); LC='#8fc3c6'; r.box('chest',(0,62,-10.6),(23,20,2.2),soft(C(LC,'paper'),.7)); r.box('chest',(0,51.6,-10),(13,4,2),soft(C(LC,'paper'),.7)); r.box('chest',(0,62,10.6),(23,20,2),soft(C(LC,'paper'),.7)); foam('chest',[(x,73.4-abs(x)*-.08,-11.4) for x in(-11,-7,-3,1,5,9,12)],2.8)
    for i,(x,y) in enumerate(((-7,65),(-1,62),(6.4,65.4),(2.6,57.6),(-4,54.4))):
        for sd in(-1,1):
            z=sd*12.2; X=x; r.rod('chest',(X,73,z),(X,y+3.4,z),.8,C('#2c3036')); u,l=f'lu{i}{"f" if sd<0 else "b"}@1-{1+i}',f'll{i}{"f" if sd<0 else "b"}@{2+i}'
            for b,c,g in((u,'#c9c48e',False),(l,'#ffb040',True)): only(r,b,'chest',(0,60,0)); r.box(b,(X,y,z),(4,5,2.4),C(c),glow=g); 
            r.box(l,(X,y-.4,z+sd*.5),(2,3,2.4),C('#fff0b0'),glow=True); F_=C('#2c3036','metal'); r.box('chest',(X,y+3,z),(5.2,1.4,3.4),F_); r.box('chest',(X,y-3,z),(5.2,1.2,3.4),F_); r.box('chest',(X,y+4.2,z),(2.4,1.4,2),F_); [r.box('chest',(X+q*2.2,y,z+sd*.4),(.8,5,2.6),F_) for q in(-1,1)]
    def warm(w_,h_):
        im=Image.new('RGBA',(w_,h_),(0,0,0,0)); 
        for x in range(w_):
            for y in range(h_):
                q=math.hypot((x+.5)/w_*2-1,(y+.5)/h_*2-1)
                if q<.96: im.putpixel((x,y),hx('#f0c27a' if q<.45 else '#dcae7c' if q<.75 else '#b9b49a'))
        return im
    only(r,'wm@2','chest',(0,60,0)); r.plate('wm@2',(0,61,-11.9),(23,21),warm,glow=True); r.plate('wm@2',(0,61,11.8),(23,21),warm,rot=(0,180,0),glow=True)
    # 돌탈 얼굴
    ST='#8c8e80'; s_=lambda c=ST,**k:C(c,'paper',deco=patch('#6f8a45',.7,4),**k); r.box('head',(0,88,1),(17,20,17),w('#4a95a6')); r.loft('head',[(97,1,15,15,4),(101,1,10,10,3)],w('#63abb8'))
    r.box('head',(0,86.4,-8.6),(17,17,3),s_()); r.box('head',(0,95.4,-9.4),(18,4,4),s_('#9a9c8e')); r.box('head',(0,86.6,-11),(4,8,3),s_('#9a9c8e')); r.box('head',(0,77.4,-9),(9,4,3.4),s_())
    for s in(-1,1): r.box('head',(s*4.6,91.6,-10.6),(8,2.4,2.4),s_('#9a9c8e'),rot=(0,0,s*-16)); r.box('head',(s*4.6,88,-10.2),(5.4,3,1),C('#1c2a30')); r.box('head',(s*6,83.6,-10.6),(4.6,5,2.4),s_('#9a9c8e'),rot=(0,0,s*-14)); r.box('head',(s*3.6,79.8,-10.4),(4.6,2,1.4),C('#1c2422'),rot=(0,0,s*-20)); r.box('head',(s*9.4,87,-2),(3,9,8),s_()); r.box('head',(s*4,95,1),(2.8,17 if s>0 else 16,20),WD(),rot=(0,0,0)) if False else None
    r.box('head',(0,81,-10.4),(5,2,1.4),C('#1c2422')); [r.box('head',(s*4.4,101,0),(3,5,21),WD()) for s in(-1,1)]; [r.box('head',(s*4.4,93,10.6),(3,18,2.4),WD()) for s in(-1,1)]; [r.box('head',(s*4.4,100,-9),(3,7,3),WD('#8a6040')) for s in(-1,1)]; [r.box('head',(s*9.8,96.4,0),(2.4,3.6,21),WD('#8a6040')) for s in(-1,1)]; r.box('head',(0,97,10.8),(21,3.4,2.4),WD('#8a6040')); [r.box('head',(s*10,88,3),(2,13,3),WD()) for s in(-1,1)]
    e2='ey@2'; only(r,e2,'head',(0,88,0)); [r.box(e2,(s*4.6,88,-10.5),(3,1.8,1),C('#ffb040'),glow=True) for s in(-1,1)]
    # 기와지붕 어깨
    T_=C(GW,'paper',deco=tiles()); RG=C('#33373d','bone'); by='chest'
    for s in(-1,1):
        for q in(-1,1): x0,x1=(9.6,33); r.box(by,(s*(x0+x1)/2,77.6,q*9.4),(x1-x0,2.6,21),T_,rot=(q*-34,0,0)); r.box(by,(s*(x0+x1)/2,71.4,q*17.8),(x1-x0,2,2.4),WD('#6a4630'),rot=(q*-34,0,0)); [r.box(by,(s*(x0+2.6+i*4.6),72.6,q*18.6),(3,3,2),C('#4a5058','bone')) for i in range(5)]; r.box(by,(s*33,75.2,q*18),(4,6,4),RG,rot=(0,0,s*-20)); r.box(by,(s*33,78.6,q*9.4),(3,3,21),RG,rot=(q*-34,0,0))
        r.box(by,(s*21,84.6,0),(23,4,5),RG); r.box(by,(s*30,87.4,0),(5,5,5),RG); r.box(by,(s*33,90.6,0),(4,4,4.4),RG); r.box(by,(s*30.4,92.6,0),(4,2.4,4),RG); r.box(by,(s*30,75,0),(2,9,16),WD('#5a3e2c'))
    r.box(by,(0,78,10.6),(21,2.6,19),T_,rot=(-34,0,0)); r.box(by,(0,71.6,18),(20,2,2.4),WD('#6a4630'),rot=(-34,0,0))
    # 팔
    for s,S in((-1,'R'),(1,'L')):
        r.loft('arm'+S,[(50,0,11,12,3),(62,0,13,14,3),(73,0,13,13,3)],w('#4a95a6'),o=(s*21.6,0,0),rot=(0,0,0)); r.loft('fore'+S,[(34,-1,12,12.6,3),(42,0,13,13.4,3),(51,0,10,11,2.6)],w(),o=(s*24,0,0)); r.box('fore'+S,(s*24,31,-2),(11,8,12),w('#4a95a6')); r.box('fore'+S,(s*18.6,31,-7),(4,7,4),w('#4a95a6')); r.box('fore'+S,(s*24,51.4,0),(8,4,9),C('#8c8e80','paper')); foam('fore'+S,[(s*(19+i*3),42+i%2,-7) for i in range(4)],2.6)
        [r.box('fore'+S,(s*24+a,b_,c),(l,2.8,2.8),WD('#8a6040'),rot=(0,d_,e)) for a,b_,c,l,d_,e in((0,46,-6,17,10,s*30),(2*s,40,-7,14,-14,s*-32),(0,47,6.6,16,0,s*-18))]
    # 문짝 방패(왼팔)
    D_='foreL'; zz=-13; X=27; r.box(D_,(X,40,zz),(27,46,3.4),WD('#7a4e30')); [r.box(D_,(X-11+i*5.5,40,zz),(4.6,45,4.4),WD(('#7a4e30','#6c452b')[i%2])) for i in range(5)]
    for y in(57,40,23): r.box(D_,(X,y,zz),(28,3.6,5.6),IR)
    [r.box(D_,(X+a*11.6,40+b_*21,zz),(6,6,6),IR) for a in(-1,1) for b_ in(-1,1)]; r.box(D_,(X,40,zz-2.6),(8,8,3),C('#5a5e64','metal')); r.box(D_,(X,38.6,zz-4.6),(4.4,5,1.6),C('#8a9096','metal')); r.box(D_,(X,38.4,zz-5),(2,2.4,1.6),C('#24272c'))
    S2=lambda n_,k:{**r.anims[n_]}
    r.anims['idle']=A(1,70,chest=[(0,0,0,0),(35,2,0,0),(70,0,0,0)],hip=[(0,0,0,0,0,0,0),(35,0,0,0,0,-.8,0),(70,0,0,0,0,0,0)],head=[(0,4,0,0),(35,7,0,0),(70,4,0,0)],armR=[(0,-6,0,3),(35,-9,0,5),(70,-6,0,3)],foreR=[(0,-14,0,0),(70,-14,0,0)],armL=[(0,-10,0,-3),(35,-12,0,-4),(70,-10,0,-3)],foreL=[(0,-6,0,0),(70,-6,0,0)])
    r.anims['walk']=A(1,40,root=[(0,0,-2,0,0,0,0),(20,0,2,0,0,0,0),(40,0,-2,0,0,0,0)],hip=[(0,6,0,-2,0,0,0),(10,6,0,0,0,1.6,0),(20,6,0,2,0,0,0),(30,6,0,0,0,1.6,0),(40,6,0,-2,0,0,0)],armR=[(0,14,0,4),(20,-24,0,4),(40,14,0,4)],armL=[(0,-18,0,-4),(20,-4,0,-4),(40,-18,0,-4)])
    r.anims['bash']=A(0,2,chest=[(0,0,0,0),(1,-4,-34,0),(1.12,14,34,0),(1.6,12,30,0),(2,0,0,0)],armL=[(0,-10,0,-3),(1,-10,0,-30),(1.12,-74,20,0),(1.6,-70,20,0),(2,-10,0,-3)],foreL=[(0,-6,0,0),(1,-50,0,0),(1.12,60,0,0),(1.6,58,0,0),(2,-6,0,0)],hip=[(0,0,0,0,0,0,0),(1.12,0,0,0,0,0,-8),(2,0,0,0,0,0,0)])
    r.anims['wave']=A(0,2,chest=[(0,0,0,0),(1,-16,0,0),(1.14,26,0,0),(1.6,24,0,0),(2,0,0,0)],armR=[(0,-6,0,3),(1,-170,0,14),(1.14,-60,0,0),(1.6,-56,0,0),(2,-6,0,3)],armL=[(0,-10,0,-3),(1,-150,0,-14),(1.14,-60,0,0),(1.6,-56,0,0),(2,-10,0,-3)])
    r.anims['down']=A(1,40,chest=[(0,26,0,0),(20,28,0,0),(40,26,0,0)],hip=[(0,0,0,0,0,-12,0),(40,0,0,0,0,-12,0)],head=[(0,20,0,0),(40,20,0,0)],armR=[(0,-30,0,6),(40,-30,0,6)],armL=[(0,-30,0,-6),(40,-30,0,-6)])
    r.anims['death']=A(0,30,chest=[(0,0,0,0),(8,-14,0,0),(20,40,0,0),(30,44,0,0)],hip=[(0,0,0,0,0,0,0),(8,0,0,0,0,2,0),(30,0,0,0,0,-40,0)],head=[(0,0,0,0),(20,24,0,0),(30,24,0,0)],armR=[(0,0,0,0),(30,-60,0,16)],armL=[(0,0,0,0),(30,-60,0,-16)])
    RIGS['keunmul']=r
# ───────── 구룡탑주 무명
def inkdragon(body,edge,eye,pts,W_,H_,flip):
    """먹으로 그린 듯 납작한 용. pts는 왼아래를 원점으로 한 목의 길, 마지막이 머리."""
    def f(w,h):
        im=Image.new('RGBA',(w,h),(0,0,0,0)); d=ImageDraw.Draw(im); P=[pts[0]]+pts+[pts[-1]]; path=[]
        for i in range(1,len(P)-2):
            a,b,c,e=[V(*q,0) for q in P[i-1:i+3]]
            for k in range(24): u_=k/24; path.append(.5*((2*b)+(c-a)*u_+(2*a-5*b+4*c-e)*u_**2+(3*b-a-3*c+e)*u_**3))
        n_=len(path); at=lambda p_:(p_[0],h-1-p_[1])
        for i in range(0,n_-4,7):       # 등지느러미
            t_=unit(path[min(n_-1,i+3)]-path[i]); q=V(-t_[1],t_[0],0)*(1 if flip else -1); q=q if q[1]>-2 else -q; r_=2.7-.7*i/n_; c=path[i]; d.polygon([at(c+q*r_*.6-t_*2),at(c+q*(r_+3)-t_*1.6),at(c+q*r_*.6+t_*2.4)],fill=hx(edge))
        for c_,g in((edge,1.1),(body,0)):
            for i,p_ in enumerate(path): r_=2.8-.8*i/n_+g; x,y=at(p_); d.ellipse((x-r_,y-r_,x+r_,y+r_),fill=hx(c_))
        s=-1 if flip else 1; x,y=at(path[-1]); q=lambda L_:[(x+s*a,y+b) for a,b in L_]
        d.polygon(q([(-4,-4),(-8,-7),(-5,-2),(-9,-2),(-5,1),(-8,4),(-3,4)]),fill=hx(edge)); d.polygon(q([(-4,-4),(2,-4),(5,-2),(9,-2),(10,1),(4,2),(-1,4),(-4,3)]),fill=hx(body)); d.polygon(q([(0,3),(8,5),(3,6),(-2,5)]),fill=hx(body)); d.line(q([(-1,-4),(-5,-10)]),fill=hx(body),width=2); d.line(q([(2,-4),(0,-8)]),fill=hx(body)); X,Y=q([(2,-1)])[0]; d.rectangle((X,Y,X+1,Y),fill=hx(eye)); return im
    return f
def mumyeong():
    SK='#d9a57c'; CR='#ddd3bc'; BK='#2b2c31'; HA='#c4cad4'; GR='#4f7f62'
    def scale_(im,d,w,h,face): pass
    def ex(r):
        W,D=r.W,r.D; F=['ggGggg.........','gGgggGg........','GggGgg.........','ggggGg.........','gGggggg........','kkkkgg...hhhhh.','ggkkkk..hhh....','gGggg..........','gwwwg....www...','ggGgg....www...','Ggggg..........','gggGgg.........','gGgg...........','GggggG.........','ggg..kkkkk.....','gGg............']
        skull(r,SK,F,dict(g='#5b8a6a',G='#3f6a50',k='#2a2a28',h='#aab0ba',w='#e8f4e4'),w=16,h=16,d=14.6); H=C(HA,'hair'); Hc=lambda k:C(HA,'hair',cut=k)
        r.loft('head',[(57,1.6,18.6,16,4),(62.6,.4,18.6,17.4,4.4),(66,.8,14,13,4)],H); [r.box('head',(s*3.4,62,-8.2),(8,4,1.8),H,rot=(0,0,s*-24)) for s in(-1,1)]; [r.box('head',(s*8.6,58,-6.4),(2.6,9,4),H,rot=(0,0,s*4)) for s in(-1,1)]
        r.bone('hair','head',(0,58,8),(2,0,0)); r.box('hair',(0,43,9.4),(18,40,4.4),Hc(9)); r.box('hair',(0,36,11.4),(12,40,3),Hc(8)); [r.box('hair',(s*8.8,45,4.4),(3.4,33,9),Hc(8),rot=(0,0,s*2)) for s in(-1,1)]; [r.box('head',(s*8.6,46,-6),(2.6,22,3),Hc(6),rot=(0,0,s*3)) for s in(-1,1)]; r.box('head',(5.4,46,-8.6),(1.6,12,1.4),Hc(4),rot=(0,0,4))
        for b,c,g in(('e1@1-1','#d8ecd4',True),('e2@2','#fff0e8',True)):
            only(r,b,'head',(0,53,0)); [r.box(b,(s*4.2,53.4,-7.7),(3.4 if s<0 else 3.6,1.8,.8),C(c),glow=g) for s in(-1,1)]
        [r.box('e2@2',(s*4.2,53.4,-7.5),(5,3.2,.8),C('#e8402c'),glow=True) for s in(-1,1)]
        r.box('chest',(0,42.6,-D/2-.9),(6.6,7,1.2),C(BK,'cloth')); r.box('hip',(5,17,-D/2-2.2),(3,17,1.2),C(BK,'cloth',cut=2),rot=(-4,0,4)); r.box('hip',(8,18,-D/2-2),(2.6,13,1.2),C(BK,'cloth',cut=2),rot=(-4,0,-6)); r.loft('chest',[(24.6,0,W+2,D+2.8,3),(29.6,0,W+1.8,D+2.6,3)],C(BK,'cloth')); r.box('chest',(5.6,27.4,-D/2-2),(4.4,5,2),C(mul(BK,1.25),'cloth'))
        for s,S in((-1,'R'),(1,'L')):
            x=s*r.wl; r.loft('arm'+S,[(28,0,11,11.6,2),(36,0,10,10.4,2)],C(CR,'cloth',cut=5),o=(x,0,0),caps=False); [r.loft('fore'+S,[(y,0,8.2,8.2),(y+2.4,0,8,8)],C(('#5a5c64','#47494f')[i%2],'cloth'),o=(x,0,0)) for i,y in enumerate((23.6,26,28.4))]; [r.loft('shin'+S,[(y,0,8.8,9.2),(y+2.6,0,8.6,9)],C(('#6a6c74','#55575e')[i%2],'cloth'),o=(s*r.bones['leg'+S]['piv'][0]*s,0,0)) for i,y in enumerate((4,6.6,9.2))]
        r.box('armL',(r.wl+4.3,40,0),(1,5,6),C('#5b8a6a','scale')); r.box('chest',(5,35,-D/2-1),(4,2,.8),C('#5b8a6a','scale'),rot=(0,0,30))
        for s in(-1,1): r.loft('hip',[(5,0,W*.5+4,D+8,2.4),(15,0,W*.5+1.6,D+4,2.4),(24.4,0,W*.5,D+1.4,2)],C(CR,'cloth',cut=6),o=(s*(W/4+.9),0,0),caps=False)
        # 아홉 용
        r.bone('fan','chest',(0,38,D/2+8)); zz=D/2+11
        L=[(0,(17,30),[(9,0),(9,16),(9,32)]),(1,(42,52),[(2,2),(12,14),(9,29),(16,41),(26,39)]),(2,(52,44),[(2,4),(17,9),(18,22),(28,33),(38,30)]),(3,(56,34),[(2,8),(18,7),(25,17),(34,23),(43,19)]),(4,(54,28),[(2,20),(17,14),(27,8),(35,12),(41,17)])]
        k=0
        for i,(w_,h_),pts in L:
            for s in((1,) if i==0 else (-1,1)):
                k+=1; n1,n2=f'dk{k}@1-1',f'dr{k}@2-{1+k}'; y0=(46,38,33,24,11)[i]; x0=0 if i==0 else s*(6+w_/2)
                for b,bd,ed,ey in((n1,'#1d2226','#3f7058','#9fe0b8'),(n2,'#4a1418','#8e2a28','#ffd0a0')):
                    r.bone(b,'fan',(s*6 if i else 0,40,zz)); 
                    if i==0:
                        art=frontdragon(bd,ed,ey); [r.plate(b,(0,y0+h_/2+6,zz+q),(w_+5,h_+10),art,rot=(0,0 if q==0 else 180,0),glow=b==n2) for q in(0,1.2)]
                    else: [r.plate(b,(x0,y0+h_/2,zz+i*1.5-3+q),(w_,h_),inkdragon(bd,ed,ey,pts if (s>0)!=(q>0) else [(w_-a,c) for a,c in pts],w_,h_,not((s>0)!=(q>0))),rot=(0,0 if q==0 else 180,0),glow=False) for q in(0,1.2)]
        def aura(w_,h_):
            im=Image.new('RGBA',(w_,h_),(0,0,0,0))
            for j in range(3):
                x0_=3+j*(w_-7)//2; a_,b_=((.35,1),(.1,.7),(.45,.95))[j]
                for y in range(int(h_*a_),int(h_*b_)): x=x0_+int(round(1.5*math.sin(y*.5+j))); [0<=x+q<w_ and im.putpixel((x+q,y),hx('#e8584a')) for q in(0,1)]
            return im
        only(r,'au@2','head',(0,55,0)); [r.plate('au@2',(s*14,60,2),(10,22),aura,glow=True) for s in(-1,1)]
    r=human('mumyeong',skin=SK,robe=CR,trim=mul(CR,.86),sash=BK,pants=BK,under=BK,W=19,D=11,foot='bare',boots='#4a4c54',skirt=0,rag=5,sleeve='long',scale=1.3,extra=ex)
    sw={}; 
    for k in range(1,10): s=0 if k==1 else (1 if k%2 else -1); [sw.__setitem__(b,[(0,0,0,0),(16,0,0,3*(s or .6)*(-1)**k),(32,0,0,0),(48,0,0,-3*(s or .6)*(-1)**k),(64,0,0,0)]) for b in(f'dk{k}@1-1',f'dr{k}@2-{1+k}')]
    r.anims={**r.anims,'idle':{**r.anims['idle'],'b':{**r.anims['idle']['b'],**{b:K(*v) for b,v in sw.items()},'hair':K((0,0,0,0),(32,3,0,0),(64,0,0,0))}}}
def frontdragon(body,edge,eye):
    def f(w,h):
        im=Image.new('RGBA',(w,h),(0,0,0,0)); d=ImageDraw.Draw(im); c=w//2; d.rectangle((c-4,14,c+4,h),fill=hx(edge)); d.rectangle((c-2,18,c+2,h),fill=hx(mul(edge,.75))); [d.polygon([(c-5*s,10+k*4),(c-s*(10-k),7+k*4),(c-4*s,15+k*4)],fill=hx(edge)) for s in(-1,1) for k in range(3)]; d.polygon([(c-5,9),(c+5,9),(c+4,16),(c+2,23),(c-2,23),(c-4,16)],fill=hx(body)); [d.line((c+s*3,9,c+s*6,1),fill=hx(body),width=2) for s in(-1,1)]; [d.rectangle((c+s*3-(s>0),14,c+s*3+(s<0),14),fill=hx(eye)) for s in(-1,1)]; return im
    return f
if __name__=='__main__' or True:
    NAMES=['gwakchil','jukmang','dukkeobi','sangun','muyeong','baek','munjigi','imugi','heosudaejang','haetae','sangyeo','macheonung','keunmul','mumyeong']
def build(names=None):
    for n in names or NAMES:
        if n in globals(): globals()[n]()
    return RIGS
