"""건축 블록 키트: 텍스처·모델·블록스테이트·등록 매니페스트를 만든다."""
import json, math, os, shutil
from pix import *
NS='guryong'; MAN=[]; LANG={}
for d in ('models/block','blockstates','items','textures/block'): shutil.rmtree(os.path.join(ASSETS,d),ignore_errors=True)
def wj(rel,o):
    p=os.path.join(ASSETS,rel+'.json'); os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(o,open(p,'w'),ensure_ascii=False,separators=(',',':'))
def r3(v): return round(v,3)
def T(n): return n if ':' in n else f'{NS}:block/{n}'
FACES=('north','south','east','west','up','down')
def box(a,b,tex,rot=None,org=None,faces=None,uv=None,stretch=False,shade=True):
    """a,b: 모서리. tex: '#키' 또는 면별 dict. uv는 픽셀 밀도(1블록=16px)를 유지하도록 계산."""
    a=[r3(v) for v in a]; b=[r3(v) for v in b]; w,h,d=b[0]-a[0],b[1]-a[1],b[2]-a[2]; f={}
    dims={'north':(w,h,16-b[0],16-b[1]),'south':(w,h,a[0],16-b[1]),'east':(d,h,16-b[2],16-b[1]),'west':(d,h,a[2],16-b[1]),'up':(w,d,a[0],a[2]),'down':(w,d,a[0],16-b[2])}
    for k in faces or FACES:
        t=tex.get(k,tex.get('*')) if isinstance(tex,dict) else tex
        if t is None: continue
        W,H,u,v=dims[k]
        if uv and k in uv: q=uv[k]
        elif stretch: q=[0,0,16,16]
        else:
            W=min(W,16);H=min(H,16);u%=16;v%=16
            if u+W>16:u=16-W
            if v+H>16:v=16-H
            q=[u,v,u+W,v+H]
        f[k]={'texture':t,'uv':[r3(x) for x in q]}
    e={'from':a,'to':b,'faces':f}
    if rot: e['rotation']={'origin':[r3(v) for v in (org or [8,8,8])],'x':r3(rot[0]),'y':r3(rot[1]),'z':r3(rot[2])}
    if not shade: e['shade']=False
    return e
def model(name,els,tex,particle=None,ao=False,extra=None):
    t={k:T(v) for k,v in tex.items()}; t['particle']=T(particle) if particle else list(t.values())[0]
    m={'ambientocclusion':ao,'textures':t,'elements':els}; m.update(extra or {}); wj('models/block/'+name,m)
def item(name,m=None): wj('items/'+name,{'model':{'type':'minecraft:model','model':f'{NS}:block/{m or name}'}})
def reg(id,type,ko,light=0,shape=None,solid=True,sound='stone',**k):
    MAN.append(dict(id=id,type=type,light=light,shape=shape or [0,0,0,16,16,16],solid=solid,sound=sound,**k)); LANG[f'block.{NS}.{id}']=ko
ROT={'south':0,'west':90,'north':180,'east':270}
def prop(id,ko,els,tex,particle=None,**k):
    model(id,els,tex,particle); wj('blockstates/'+id,{'variants':{f'facing={f}':({'model':f'{NS}:block/{id}','y':r} if r else {'model':f'{NS}:block/{id}'}) for f,r in ROT.items()}}); item(id); reg(id,'prop',ko,**k)
def cube(id,ko,tex=None,top=None,bottom=None,**k):
    t=tex or id
    if top: m={'parent':'minecraft:block/cube_bottom_top','textures':{'side':T(t),'top':T(top),'bottom':T(bottom or top)}}
    else: m={'parent':'minecraft:block/cube_all','textures':{'all':T(t)}}
    wj('models/block/'+id,m); wj('blockstates/'+id,{'variants':{'':{'model':f'{NS}:block/{id}'}}}); item(id); reg(id,k.pop('type','cube'),ko,**k)

# ───────── 텍스처
def planks(name,base,n=4,seed=1,amt=.1,vert=False):
    t=Tex(16,16,base,seed); s=16//n
    for i in range(n):
        f=1+t.r.uniform(-.1,.1)
        for a in range(16):
            for b in range(s):
                x,y=(i*s+b,a) if vert else (a,i*s+b); t.p[x,y]=mul(base,f*(.72 if b==s-1 else 1.08 if b==0 else 1))
        j=t.r.randrange(2,14)
        for b in range(s-1):
            x,y=(i*s+b,j) if vert else (j,i*s+b); t.p[x,y]=mul(t.p[x,y],.72)
    t.grain(amt*.6,vert).noise(.04).save('block/'+name)
planks('maru','#8a5f3c',4,1); planks('maru_old','#6d5a47',4,2,.2); planks('panja','#5d3b26',4,3,vert=True); planks('panja_red','#7a3326',4,4,vert=True); planks('seokkarae','#6b4429',2,5)
def giwa(name,c,moss=0,seed=0):
    t=Tex(16,16,c,seed)
    for y in range(16):
        for x in range(16):
            f=.80+.10*math.cos((x%8-4)/8*math.pi*2)
            if y%8==0: f*=1.32
            if y%8==7: f*=.68
            t.p[x,y]=mul(c,f)
    t.noise(.06)
    for _ in range(moss):
        x,y=t.r.randrange(16),t.r.randrange(16)
        for dx,dy in ((0,0),(1,0),(0,1),(t.r.choice((-1,1)),1)): t.put((x+dx)%16,(y+dy)%16,mix('#5a6a3a','#76813f',t.r.random()))
    t.save('block/'+name)
    e=Tex(16,16,mul(c,.9),seed+1)   # 수막새(처마 끝 둥근 기와)
    e.d.ellipse((0,0,15,15),fill=mul(c,1.25)); e.d.ellipse((2,2,13,13),fill=mul(c,.7)); e.d.ellipse((6,6,9,9),fill=mul(c,1.4))
    for k in range(8):
        a=k*math.pi/4; e.put(int(8+4*math.cos(a)),int(8+4*math.sin(a)),mul(c,1.35))
    e.p=e.im.load(); e.save('block/'+name+'_mak')
giwa('giwa','#4b5058'); giwa('giwa_moss','#4a4e4c',9,5); giwa('cheonggiwa','#2f6d68',0,9)
t=Tex(16,16,'#a88a4e',3)
for x in range(16):
    for y in range(16): t.p[x,y]=mix('#8b6d38','#c4a563',t.r.random()) if t.r.random()<.75 else hx('#6f5429')
t.grain(.14,True)
for x in range(16): t.p[x,15]=mul(t.p[x,15],.7)
t.save('block/choga'); t.save('block/choga_mak')
def pillar(name,c,s=1):
    t=Tex(16,16,c,s)
    for x in range(16):
        for y in range(16): t.p[x,y]=mul(c,.82+.3*math.sin((x+.5)/16*math.pi))
    t.grain(.07,True).noise(.03).save('block/'+name)
pillar('gidung_red','#8e2f23'); pillar('gidung_brown','#5b3a26',2); pillar('gidung_old','#6e6052',3)
def dancheong(name,base,g,r,y):
    t=Tex(16,16,base,1)
    for x in range(16):
        t.put(x,0,mul(g,.7)); t.put(x,15,mul(g,.6)); t.put(x,1,g); t.put(x,14,g)
        t.put(x,3,mul(base,1.2))
        k=x%8
        for yy in range(4,13):
            d=abs(yy-8)+abs(k-4)
            if d==4: t.put(x,yy,y)
            elif d==3: t.put(x,yy,g)
            elif d<=1: t.put(x,yy,r)
    t.noise(.05).save('block/'+name)
dancheong('dancheong','#7d2c22','#2f7a66','#c4553a','#d9c48a'); dancheong('dancheong_old','#5d4038','#50685c','#7c5444','#948868')
planks('bo','#4e3221',1,8)
def stone(name,c,style,s=1,moss=0):
    t=Tex(16,16,c,s).noise(.05)
    if style=='ashlar':
        for (x,y,w,h) in ((0,0,10,8),(10,0,6,8),(0,8,5,8),(5,8,11,8)): 
            f=1+t.r.uniform(-.08,.08)
            for j in range(y,y+h):
                for i in range(x,x+w): t.p[i,j]=mul(t.p[i,j],f)
            t.edge(x,y,w,h,1.14,.74)
    if style=='slab': t.edge(0,0,16,16,1.12,.8)
    if style=='pave':
        for (x,y,w,h) in ((0,0,7,5),(7,0,9,7),(0,5,7,6),(7,7,5,9),(12,7,4,9),(0,11,7,5)):
            f=1+t.r.uniform(-.13,.13)
            for j in range(y,y+h):
                for i in range(x,x+w): t.p[i,j]=mul(t.p[i,j],f)
            t.edge(x,y,w,h,1.1,.72)
    for _ in range(moss):
        x,y=t.r.randrange(16),t.r.randrange(16)
        for dx,dy in ((0,0),(1,0),(0,1),(1,1),(2,0)):
            if t.r.random()<.8: t.put((x+dx)%16,(y+dy)%16,mix('#59693c','#7a8746',t.r.random()))
    t.save('block/'+name)
stone('gidan','#a9a49a','ashlar'); stone('gidan_moss','#918f84','ashlar',2,8); stone('panseok','#b1aca1','slab',3); stone('panseok_moss','#97958a','slab',4,7); stone('bakseok','#9b958b','pave',5); stone('bakseok_moss','#86857b','pave',6,8)
def plaster(name,c,s,crack=0):
    t=Tex(16,16,c,s).noise(.025)
    for _ in range(crack):
        x,y=t.r.randrange(16),t.r.randrange(8)
        for k in range(7): t.put(x%16,y+k,mul(c,.72)); x+=t.r.choice((-1,0,1))
    t.save('block/'+name)
plaster('hoe','#e6ddc9',1); plaster('hoe_old','#c4b9a2',2,3); plaster('hwangto','#b98d5c',3)
t=Tex(16,16,'#e9dfc6',4).noise(.02)      # 창호지
t.save('block/hanji'); 
t=Tex(16,16,'#f3d69a',5)
for x in range(16):
    for y in range(16): t.p[x,y]=mix('#fbe7b4','#e8b965',min(1,math.hypot(x-7.5,y-8)/11))
t.noise(.02).save('block/hanji_lit')
planks('sal','#5a3a26',1,11)
def silk(name,c,trim):
    t=Tex(16,16,c,1)
    for x in range(16):
        for y in range(16): t.p[x,y]=mul(c,.86+.2*abs(math.sin((x+.5)/16*math.pi*4)))
    for x in range(16):
        for y in (0,1,14,15): t.put(x,y,mul(trim,1.1 if y%2 else .85))
    t.save('block/'+name)
silk('deung_red','#c8372a','#c79a45'); silk('deung_blue','#33607a','#c79a45'); silk('deung_old','#8b6a52','#6b5a44')
t=Tex(16,16,'#c79a45',1).noise(.12); t.save('block/hwangdong'); t=Tex(16,16,'#4a4843',2).noise(.1); t.save('block/mussoe')
t=Tex(16,16,'#6d3f28',1); 
for x in range(16):
    for y in range(16): t.p[x,y]=mul('#6e4026',.75+.45*math.sin((x+3)/19*math.pi)*(1 if y%5 else .86))
t.noise(.04).save('block/onggi')
t=Tex(16,16,'#b8322a',1).grain(.12,True); t.save('block/susil')
def hemp(name,c,s): Tex(16,16,c,s).grain(.05).grain(.05,True).save('block/'+name)
hemp('cheon_indigo','#33475f',1); hemp('cheon_red','#9c3328',2); hemp('cheon_hemp','#c9b48a',3); hemp('cheon_jade','#4d8a78',4)
t=Tex(16,16,'#3a2418',1).noise(.2)
for _ in range(26): t.put(t.r.randrange(16),t.r.randrange(16),t.r.choice(('#f0a23a','#e0632a','#ffd27a')))
t.save('block/sutbul')
# 간판·현판
def sign(name,txt,bg='#2b2019',fg='#e3c98d',w=96,h=32,frame='#8e2f23',vert=False):
    t=Tex(w,h,bg,len(txt)).grain(.1,vert).noise(.03)
    for k in range(3):
        c=mul(frame,(1.15,1,.75)[k]); t.d.rectangle((k,k,w-1-k,h-1-k),outline=c)
    t.p=t.im.load()
    if vert:
        n=len(txt); s=min(w-10,(h-10)//n)
        for i,ch in enumerate(txt): t.text(ch,w//2,h/2+(i-(n-1)/2)*s*1.04,int(s*.94),fg)
    else: t.text(txt,w//2,h//2-1,int(min(h*.66,(w-12)/len(txt)*1.05)),fg)
    t.save('block/'+name)
SIGNS={'gaekjan':('淸河客棧','청하객잔 현판'),'daejang':('鐵匠','대장간 현판'),'yakbang':('藥房','약방 현판'),'geoyeseo':('換市','거래소 현판'),'pyoguk':('鏢局','표국 현판'),'muyeong':('無影寺','무영사 현판'),'guryongtap':('九龍塔','구룡탑 현판'),'gwimun':('鬼門','귀문 현판'),'ilju':('淸河鎭','청하진 현판'),'sanjang':('紅葉山莊','홍엽산장 현판'),'juga':('酒家','주막 현판'),'bukseol':('北雪堂','북설당 현판'),'nakan':('落雁城','낙안성 현판'),'gwana':('官衙','관아 현판'),'cheongsong':('靑松劍門','청송검문 현판'),'heukcheol':('黑鐵刀幇','흑철도방 현판'),'baekryeon':('白蓮庵','백련암 현판'),'biyeon':('飛燕閣','비연각 현판'),'hyeoneum':('玄音谷','현음곡 현판')}
for k,(tx,ko) in SIGNS.items():
    sign('hyeonpan_'+k,tx,*(('#3a362f','#d9c79a') if k in('muyeong','gwimun') else ()))
    prop('hyeonpan_'+k,ko,[box((-14,3,13),(30,14,15.5),{'south':'#a','*':'#b'},rot=(8,0,0),org=(8,3,15),uv={'south':[0,0,16,16]})],{'a':'hyeonpan_'+k,'b':'bo'},shape=[0,3,12,16,14,16],solid=False,sound='wood')
for k,(tx,c,ko) in {'juk':('酒','cheon_red','주막 깃발'),'yong':('龍','cheon_indigo','용 깃발'),'pyo':('鏢','cheon_jade','표국 깃발'),'mu':('武','cheon_hemp','수련장 깃발')}.items():
    base={'cheon_red':'#9c3328','cheon_indigo':'#33475f','cheon_jade':'#4d8a78','cheon_hemp':'#c9b48a'}[c]
    t=Tex(32,64,base,3).grain(.04).grain(.04,True); t.text(tx,16,22,22,'#2a1c14' if c=='cheon_hemp' else '#efe2c2')
    for x in range(32):
        cut=int(4*abs(((x+4)%8)-4)/4*1.5)
        for y in range(64-cut,64): t.p[x,y]=(0,0,0,0)
        for y in (2,3): t.put(x,y,'#c79a45')
    t.save('block/gi_'+k)
    prop('gitbal_'+k,ko,[box((7,-16,1),(9,32,3),'#w'),box((8,-6,3),(8.05,30,15),{'east':'#a','west':'#a'},uv={'east':[16,0,0,16],'west':[0,0,16,16]},rot=(0,6,0),org=(8,0,2)),box((7.4,29,2),(8.6,30.2,15.5),'#w')],{'a':'gi_'+k,'w':'gidung_brown'},shape=[6,0,0,10,16,4],solid=False,sound='wood')
t=Tex(32,32,'#33475f',5).grain(.05,True); t.text('九',16,17,18,'#e8dcc0')
for x in (0,10,11,21,31):
    for y in range(8,32): t.p[x,y]=(0,0,0,0)
t.save('block/noren_t')
prop('noren','포렴',[box((0,14.5,7.4),(16,15.5,8.4),'#w'),box((0,2,7.9),(16,15,7.95),{'north':'#a','south':'#a'},uv={'north':[0,0,16,16],'south':[0,0,16,16]})],{'a':'noren_t','w':'gidung_brown'},shape=[0,8,7,16,16,9],solid=False,collide=False,sound='wool')

# ───────── 기와: 1/4칸 격자의 기울기 타일
def roof_family(tex,ko,thatch=False):
    for base in range(4):
        for rise in range(7):
            for skew in range(3):
                for eave in range(2):
                    sk=skew-1; a=math.degrees(math.atan2(rise*4,16)); z=math.degrees(math.atan2(sk*4,16)); L=16/math.cos(math.radians(a)); W=16/math.cos(math.radians(z))
                    cy=base*4+rise*2+sk*2; lo=8-L/2-.25; hi=8+L/2+(2.2 if eave else .25); x0,x1=8-W/2,8+W/2; R=(a,0,z); O=(8,cy,8); e=[]
                    if thatch:
                        e.append(box((x0,cy-3,lo),(x1,cy+2,hi),{'south':'#m','*':'#t'},rot=R,org=O))
                    else:
                        e.append(box((x0,cy-1.6,lo),(x1,cy+.4,hi),{'down':'#s','*':'#t'},rot=R,org=O))
                        for c in (4,12):
                            e.append(box((c-2.4,cy,lo),(c+2.4,cy+1.7,hi),{'up':'#t','east':'#t','west':'#t'},rot=R,org=O)); e.append(box((c-1.4,cy+1.6,lo),(c+1.4,cy+2.7,hi),{'up':'#t','east':'#t','west':'#t'},rot=R,org=O))
                            if eave: e.append(box((c-2.4,cy-1.9,hi-.6),(c+2.4,cy+2.9,hi+.35),{'south':'#m','*':'#t'},rot=R,org=O,uv={'south':[0,0,16,16]}))
                    if eave and not thatch:
                        for c in (4,12): e.append(box((c-1.3,cy-4.2,lo),(c+1.3,cy-1.6,hi-2.4),{'south':'#g','*':'#s'},rot=R,org=O))
                        e.append(box((x0,cy-2.6,hi-2.6),(x1,cy-1.4,hi-.4),{'*':'#r'},rot=R,org=O))
                    n=f'{base}{rise}{skew}{eave}'
                    model(f'{tex}/t{n}',e,{'t':tex,'m':tex+'_mak','s':'seokkarae','g':'dancheong','r':'gidung_red'},tex)
            for eave in range(2):   # 추녀(모서리) 칸: 낮은 꼭짓점이 남동쪽
                e=[]; s=rise*4/16; a=math.degrees(math.atan2(rise*4,16)); y0=base*4
                for k in range(8):
                    xm=k*2+1; ln=16-xm; y=y0+s*ln/2; L=ln/math.cos(math.radians(a)); up=1.9 if (not thatch and k in(1,2,5,6)) else .4
                    ov=2.2 if eave else .2; th=3 if thatch else 1.6
                    c=16-ln/2
                    e.append(box((xm-1,y-th,c-L/2-.8),(xm+1,y+(2 if thatch else up),c+L/2+ov),{'south':'#m','down':'#s','*':'#t'} if thatch else {'down':'#s','*':'#t'},rot=(a,0,0),org=(8,y,c)))
                    e.append(box((c-L/2-.8,y-th,xm-1),(c+L/2+ov,y+(2 if thatch else up),xm+1),{'down':'#s','*':'#t'},rot=(0,0,-a),org=(c,y,8)))
                D=22.63; aa=math.degrees(math.atan2(rise*4,D)); LL=D/math.cos(math.radians(aa)); cy=y0+rise*2; ex=3.4 if eave else .3
                if not thatch:
                    e.append(box((5.6,cy-1,8-LL/2-.4),(10.4,cy+4,8+LL/2+ex-.8),{'*':'#t'},rot=(aa,45,0),org=(8,cy,8))); e.append(box((6.4,cy+4,8-LL/2-.4),(9.6,cy+5.4,8+LL/2+ex),{'south':'#m','*':'#t'},rot=(aa,45,0),org=(8,cy,8)))
                    if eave: e.append(box((6.6,cy-4.6,8-LL/2),(9.4,cy-1.2,8+LL/2+1.4),{'south':'#g','*':'#s'},rot=(aa,45,0),org=(8,cy,8)))
                model(f'{tex}/h{base}{rise}{eave}',e,{'t':tex,'m':tex+'_mak','s':'seokkarae','g':'dancheong'},tex)
    V={}
    for f,ry in ROT.items():
        for b in range(4):
            for r in range(7):
                for sk in range(3):
                    for ev in range(2):
                        o={'model':f'{NS}:block/{tex}/t{b}{r}{sk}{ev}'}; 
                        if ry:o['y']=ry
                        V[f'base={b},eave={"true" if ev else "false"},facing={f},rise={r},skew={sk}']=o
    wj(f'blockstates/{tex}',{'variants':V}); item(tex,f'{tex}/t0210'); reg(tex,'roof',ko)
    V={}
    for f,ry in ROT.items():
        for b in range(4):
            for r in range(7):
                for ev in range(2):
                    o={'model':f'{NS}:block/{tex}/h{b}{r}{ev}'}
                    if ry:o['y']=ry
                    V[f'base={b},eave={"true" if ev else "false"},facing={f},rise={r}']=o
    wj(f'blockstates/{tex}_chunyeo',{'variants':V}); item(tex+'_chunyeo',f'{tex}/h020'); reg(tex+'_chunyeo','hip',ko+' 추녀')
    # 용마루
    V={}
    for b in range(4):
        for end in range(3):
            y=b*4; e=[]
            if thatch: e=[box((0,y-3,0),(16,y+2,16),'#t'),box((4,y-2,0),(12,y+3,16),'#t'),box((5.5,y+3,0),(10.5,y+4.5,16),'#t')]
            else:
                e=[box((0,y-1.6,0),(16,y+.4,16),{'up':'#t','down':'#s'}),box((4.2,y-3,0),(11.8,y+3,16),'#t'),box((5,y+3,0),(11,y+6.5,16),'#t'),box((6,y+6.5,0),(10,y+8.4,16),'#t')]
                if end:   # 취두
                    zz=lambda p:p if end==1 else 16-p
                    def zb(x0,y0,z0,x1,y1,z1,t='#t'): a,c=sorted((zz(z0),zz(z1))); e.append(box((x0,y0,a),(x1,y1,c),t))
                    zb(4.6,y+3,0,11.4,y+13,5); zb(5.2,y+12,-1.4,10.8,y+16,3.2); zb(5.8,y+15,-.4,10.2,y+18.5,5.4); zb(6.4,y+17.5,3.4,9.6,y+20,7.4); zb(6.6,y+8,5,9.4,y+11,7,'#m')
            model(f'{tex}/r{b}{end}',e,{'t':tex,'m':tex+'_mak','s':'seokkarae'},tex)
            for ax,ry in (('z',0),('x',270)):
                o={'model':f'{NS}:block/{tex}/r{b}{end}'}
                if ry:o['y']=ry
                V[f'axis={ax},base={b},end={end}']=o
    wj(f'blockstates/{tex}_maru',{'variants':V}); item(tex+'_maru',f'{tex}/r01'); reg(tex+'_maru','ridge',ko+' 용마루')
roof_family('giwa','기와'); roof_family('giwa_moss','이끼 낀 기와'); roof_family('cheonggiwa','청기와'); roof_family('choga','이엉',True)
# 절병통(모임지붕 꼭대기)
prop('jeolbyeong','절병통',[box((3.4,-15,3.4),(12.6,1,12.6),'#t'),box((4.5,1,4.5),(11.5,4,11.5),'#t'),box((5,4,5),(11,9,11),'#o'),box((4.4,5.4,4.4),(11.6,7.6,11.6),'#o'),box((6,9,6),(10,11,10),'#t'),box((6.6,11,6.6),(9.4,15,9.4),'#o'),box((7.4,15,7.4),(8.6,19,8.6),'#o')],{'t':'giwa','o':'hwangdong'},shape=[4,0,4,12,16,12])

# ───────── 목조
def oct_post(x,y0,y1,tex,r):   # 팔각 기둥
    k=r*.4142*1.0; return [box((8-r,y0,8-k*1.0-1.2),(8+r,y1,8+k+1.2),tex),box((8-k-1.2,y0,8-r),(8+k+1.2,y1,8+r),tex)]
for c,ko in (('red','주칠 기둥'),('brown','나무 기둥'),('old','낡은 기둥')):
    g='dancheong_old' if c=='old' else 'dancheong'
    for kind,k2 in (('',''),('_cho',' 주춧돌'),('_gong',' 공포')):
        e=oct_post(8,0,16,'#a',4.6)
        if kind=='_cho': e=oct_post(8,4,16,'#a',4.6)+[box((1.5,0,1.5),(14.5,2.5,14.5),'#s'),box((2.8,2.5,2.8),(13.2,4.5,13.2),'#s')]
        if kind=='_gong': e=oct_post(8,0,9,'#a',4.6)+[box((3,6,3),(13,8.5,13),'#d'),box((-2,8.5,5.6),(18,11,10.4),'#d'),box((5.6,8.5,-2),(10.4,11,18),'#d'),box((-5,11,5),(-1,13.5,11),'#d'),box((17,11,5),(21,13.5,11),'#d'),box((5,11,-5),(11,13.5,-1),'#d'),box((5,11,17),(11,13.5,21),'#d'),box((-7,13.5,5.6),(23,16,10.4),'#d'),box((5.6,13.5,-7),(10.4,16,23),'#d')]
        id=f'gidung_{c}{kind}'; model(id,e,{'a':'gidung_'+c,'s':'panseok','d':g}); M=[{'apply':{'model':f'{NS}:block/{id}'}}]
        for f,y in (('north',0),('east',90),('south',180),('west',270)): M.append({'when':{f:'true'},'apply':{'model':f'{NS}:block/munseolju',**({'y':y} if y else {})}})
        wj('blockstates/'+id,{'multipart':M}); item(id); reg(id,'column',ko+k2,shape=[3,0,3,13,16,13],sound='wood')
model('munseolju',[box((5.2,0,0),(10.8,16,5),'#a')],{'a':'sal'})
def axisblk(id,ko,els,tex,shape,**k):
    model(id,els,tex); wj('blockstates/'+id,{'variants':{'axis=z':{'model':f'{NS}:block/{id}'},'axis=x':{'model':f'{NS}:block/{id}','y':90}}}); item(id); reg(id,'axis',ko,shape=shape,sound='wood',**k)
for n,ko,tx in (('changbang','단청 창방','dancheong'),('changbang_old','빛바랜 창방','dancheong_old'),('deulbo','들보','bo')):
    axisblk(n,ko,[box((3.5,5,0),(12.5,16,16),{'up':'#b','down':'#b','*':'#a'}),box((5,2,0),(11,5,16),'#b')],{'a':tx,'b':'bo'},[3,2,0,13,16,16])
def panel(id,ko,paper,light,style):
    e=[box((7.2,0,0),(8.8,16,16),{'east':'#p','west':'#p'},faces=('east','west'))]
    W=lambda y0,z0,y1,z1,t=1.5: e.append(box((8-t,y0,z0),(8+t,y1,z1),'#w'))
    W(0,0,1.4,16,1.9);W(14.6,0,16,16,1.9);W(0,0,16,1.2,1.9);W(0,14.8,16,16,1.9)
    if style=='grid':
        for v in (4.2,7.6,11): W(1,v,15,v+.8,1.3); W(v,1,v+.8,15,1.2)
    if style=='ddi':       # 띠살: 세로살 촘촘, 가로살 세 무리
        for v in (3,5.2,7.6,10,12.2): W(1,v,15,v+.7,1.3)
        for v in (3.4,5,7.4,9,11.6): W(v,1,v+.7,15,1.15)
    if style=='low':       # 머름(아래 널판)
        W(1,1,7,15,1.1)
        for v in (9,12): W(v,1,v+.8,15,1.2)
        for v in (4.2,7.6,11): W(7,v,15,v+.8,1.3)
    model(id,e,{'p':paper,'w':'sal'}); wj('blockstates/'+id,{'variants':{'axis=z':{'model':f'{NS}:block/{id}'},'axis=x':{'model':f'{NS}:block/{id}','y':90}}}); item(id); reg(id,'axis',ko,shape=[6,0,0,10,16,16],light=light,sound='wood')
panel('chang_grid','정자살창','hanji',0,'grid'); panel('chang_ddi','띠살창','hanji',0,'ddi'); panel('chang_low','머름창','hanji',0,'low'); panel('chang_grid_lit','불 켜진 정자살창','hanji_lit',10,'grid'); panel('chang_ddi_lit','불 켜진 띠살창','hanji_lit',10,'ddi')
axisblk('byeok_hoe','회벽',[box((5.5,0,0),(10.5,16,16),'#a')],{'a':'hoe'},[5,0,0,11,16,16]); axisblk('byeok_hoe_old','금 간 회벽',[box((5.5,0,0),(10.5,16,16),'#a')],{'a':'hoe_old'},[5,0,0,11,16,16]); axisblk('byeok_hwangto','황토벽',[box((5.5,0,0),(10.5,16,16),'#a')],{'a':'hwangto'},[5,0,0,11,16,16]); axisblk('byeok_panja','판자벽',[box((6,0,0),(10,16,16),'#a')],{'a':'panja'},[6,0,0,10,16,16]); axisblk('byeok_insang','인방 회벽',[box((5.5,0,0),(10.5,16,16),'#a'),box((4.8,0,0),(11.2,3,16),'#w'),box((4.8,13,0),(11.2,16,16),'#w')],{'a':'hoe','w':'sal'},[5,0,0,11,16,16])
for id,ko,tx in (('maru','마루널',None),('maru_old','삭은 마루널',None),('panja','판자',None),('panja_red','주칠 판자',None),('hoe','회칠 블록',None),('hoe_old','금 간 회칠 블록',None),('hwangto','황토 블록',None)): cube(id,ko,sound='wood' if 'ma' in id or 'pan' in id else 'stone')
cube('gidan','기단석'); cube('gidan_moss','이끼 낀 기단석'); cube('bakseok','박석'); cube('bakseok_moss','이끼 낀 박석'); cube('panseok','판석'); cube('panseok_moss','이끼 낀 판석')
def slabstairs(b,ko,snd):
    for n in ('slab','slab_top','stairs','inner_stairs','outer_stairs'): wj(f'models/block/{b}_{n}',{'parent':'minecraft:block/'+n,'textures':{k:T(b) for k in ('bottom','top','side')}})
    m=lambda n:f'{NS}:block/{b}{n}'
    wj(f'blockstates/{b}_slab',{'variants':{'type=bottom':{'model':m('_slab')},'type=top':{'model':m('_slab_top')},'type=double':{'model':m('')}}})
    V={}; ry={'east':0,'south':90,'west':180,'north':270}
    for f,y in ry.items():
        for half in ('bottom','top'):
            for sh in ('straight','inner_left','inner_right','outer_left','outer_right'):
                yy=y; 
                if half=='bottom' and sh.endswith('left'): yy-=90
                if half=='top' and sh.endswith('right'): yy+=90
                o={'model':m('_stairs' if sh=='straight' else '_'+sh.split('_')[0]+'_stairs'),'uvlock':True}
                if yy%360:o['y']=yy%360
                if half=='top':o['x']=180
                V[f'facing={f},half={half},shape={sh}']=o
    wj(f'blockstates/{b}_stairs',{'variants':V}); item(b+'_slab'); item(b+'_stairs'); reg(b+'_slab','slab',ko+' 반 블록',sound=snd); reg(b+'_stairs','stairs',ko+' 계단',sound=snd,of=b)
for b,ko,s in (('gidan','기단석','stone'),('gidan_moss','이끼 기단석','stone'),('panseok','판석','stone'),('panseok_moss','이끼 판석','stone'),('bakseok','박석','stone'),('maru','마루널','wood'),('maru_old','삭은 마루널','wood')): slabstairs(b,ko,s)
# 난간
for c,ko in (('red','주칠 난간'),('old','낡은 난간')):
    tx={'a':'gidung_'+c,'b':'bo'}
    model(f'nangan_{c}_post',[box((6,0,6),(10,14,10),'#a'),box((5.4,14,5.4),(10.6,15.4,10.6),'#a'),box((6.6,15.4,6.6),(9.4,17.6,9.4),'#b')],tx)
    model(f'nangan_{c}_side',[box((6.8,11.4,0),(9.2,13.2,8),'#a'),box((7.2,7,0),(8.8,8.2,8),'#a'),box((7.2,1.4,0),(8.8,3,8),'#a'),box((7.5,3,3),(8.5,7,4),'#a'),box((7.5,8.2,.8),(8.5,11.4,1.8),'#a'),box((7.5,8.2,4.4),(8.5,11.4,5.4),'#a')],tx)
    M=[{'apply':{'model':f'{NS}:block/nangan_{c}_post'}}]
    for f,y in (('north',0),('east',90),('south',180),('west',270)): M.append({'when':{f:'true'},'apply':{'model':f'{NS}:block/nangan_{c}_side',**({'y':y} if y else {})}})
    wj(f'blockstates/nangan_{c}',{'multipart':M}); item(f'nangan_{c}',f'nangan_{c}_post'); reg(f'nangan_{c}','fence',ko,sound='wood')
# ───────── 소품
def lantern(t,y=0,lit=True): return [box((3.4,y+3,4.6),(12.6,y+12,11.4),t),box((4.6,y+3,3.4),(11.4,y+12,12.6),t),box((4.4,y+1.6,4.4),(11.6,y+13.4,11.6),t),box((5.4,y+13.4,5.4),(10.6,y+14.6,10.6),'#g'),box((5.4,y+.4,5.4),(10.6,y+1.6,10.6),'#g'),box((7.6,y+14.6,7.6),(8.4,y+18,8.4),'#k'),box((7,y-4,7),(9,y+.4,9),'#s'),box((7.4,y-6,7.4),(8.6,y-4,8.6),'#s')]
prop('deungrong_red','붉은 등롱',lantern('#a'),{'a':'deung_red','g':'hwangdong','k':'mussoe','s':'susil'},light=13,shape=[3,0,3,13,16,13],solid=False,collide=False,sound='wool')
prop('deungrong_blue','푸른 등롱',lantern('#a'),{'a':'deung_blue','g':'hwangdong','k':'mussoe','s':'susil'},light=11,shape=[3,0,3,13,16,13],solid=False,collide=False,sound='wool')
prop('deungrong_old','찢어진 등롱',lantern('#a'),{'a':'deung_old','g':'mussoe','k':'mussoe','s':'cheon_hemp'},light=4,shape=[3,0,3,13,16,13],solid=False,collide=False,sound='wool')
prop('deungdae','등롱 걸이',[box((7,-16,7),(9,30,9),'#w'),box((7.2,27,7),(8.8,28.6,18),'#w'),box((7.4,22,8.6),(8.6,28,9.8),'#w',rot=(40,0,0),org=(8,25,9)),box((5.5,-16,5.5),(10.5,-13,10.5),'#w')]+[dict(x,**{'from':[x['from'][0],x['from'][1]+9,x['from'][2]+8],'to':[x['to'][0],x['to'][1]+9,x['to'][2]+8]}) for x in lantern('#a')],{'a':'deung_red','g':'hwangdong','k':'mussoe','s':'susil','w':'gidung_brown'},light=13,shape=[6,0,6,10,16,10],sound='wood')
ST={'s':'panseok','l':'hanji_lit','t':'giwa','g':'gidan'}
prop('seokdeung','석등',[box((2,0,2),(14,2,14),'#s'),box((3.4,2,3.4),(12.6,4,12.6),'#s'),box((6,4,6),(10,14,10),'#s'),box((4,13,4),(12,16,12),'#s'),box((3,16,3),(13,17.4,13),'#s'),box((4.6,17.4,4.6),(11.4,23,11.4),'#l')]+[box((x,17.4,z),(x+2,23,z+2),'#s') for x in(3.6,10.4) for z in(3.6,10.4)]+[box((1,23,1),(15,24.6,15),'#s'),box((2.6,24.6,2.6),(13.4,26.4,13.4),'#s'),box((4.6,26.4,4.6),(11.4,28,11.4),'#s'),box((6.4,28,6.4),(9.6,31.4,9.6),'#s')],ST,light=12,shape=[3,0,3,13,16,13])
prop('hyangro','향로',[box((3,4,3),(13,11,13),'#a'),box((2,10,2),(14,12,14),'#a'),box((3.6,12,3.6),(12.4,12.4,12.4),'#c'),box((4,2.6,4),(12,4,12),'#a')]+[box((x,0,z),(x+2.4,4,z+2.4),'#a') for x,z in((3,3),(10.6,3),(6.8,11))]+[box((.4,8,6.6),(3,14,9.4),'#a'),box((13,8,6.6),(15.6,14,9.4),'#a')]+[box((x,12,z),(x+.6,19,z+.6),'#r') for x,z in((6,7),(8,8.4),(9.6,6.6))],{'a':'hwangdong','c':'sutbul','r':'susil'},light=6,shape=[2,0,2,14,13,14],smoke=True)
prop('hwaro','화로',[box((2,0,2),(14,3,14),'#s'),box((3,3,3),(13,10,13),'#s'),box((1.6,9,1.6),(14.4,12,14.4),'#m'),box((3,11.4,3),(13,12.4,13),'#c')],{'s':'gidan','m':'mussoe','c':'sutbul'},light=14,shape=[2,0,2,14,12,14],smoke=True)
def jar(cx,cz,h,r): return [box((cx-r*.7,0,cz-r*.7),(cx+r*.7,h*.18,cz+r*.7),'#o'),box((cx-r,h*.18,cz-r*.8),(cx+r,h*.76,cz+r*.8),'#o'),box((cx-r*.8,h*.18,cz-r),(cx+r*.8,h*.76,cz+r),'#o'),box((cx-r*.76,h*.76,cz-r*.76),(cx+r*.76,h*.9,cz+r*.76),'#o'),box((cx-r*.9,h*.9,cz-r*.9),(cx+r*.9,h,cz+r*.9),'#o')]
prop('jangdok_big','장독',jar(8,8,16,6.6),{'o':'onggi'},shape=[2,0,2,14,16,14]); prop('jangdok_set','장독 셋',jar(4.6,5,11,4)+jar(11.8,6.4,8.4,3.4)+jar(7.4,12,6.4,3),{'o':'onggi'},shape=[1,0,1,15,10,15])
prop('gwejjak','나무 궤짝',[box((1,0,2),(15,11,14),'#a'),box((.6,10,1.6),(15.4,12.6,14.4),'#b'),box((2.4,0,1.7),(4,12.8,14.3),'#m'),box((12,0,1.7),(13.6,12.8,14.3),'#m'),box((6.8,7.6,13.8),(9.2,11,14.9),'#g')],{'a':'panja','b':'bo','m':'mussoe','g':'hwangdong'},shape=[1,0,2,15,12,14],sound='wood')
prop('jimjak','짐짝',[box((1,0,1),(10,8,10),'#a'),box((.6,3,.6),(10.4,4,10.4),'#r'),box((5,0,.6),(6,8.4,10.4),'#r'),box((8.6,0,8),(15.4,6,15),'#b',rot=(0,14,0)),box((2,8,2.6),(9,13,9.4),'#b',rot=(0,-9,0))],{'a':'cheon_hemp','b':'cheon_indigo','r':'panja'},shape=[1,0,1,15,10,15],sound='wool')
prop('pyeongsang','평상',[box((-4,5,-2),(20,7,18),'#a')]+[box((x,0,z),(x+2.4,5,z+2.4),'#b') for x in(-3,16.6) for z in(-1,14.6)]+[box((-4,3.6,-2),(20,5,-.6),'#b'),box((-4,3.6,16.6),(20,5,18),'#b')],{'a':'maru','b':'bo'},shape=[0,0,0,16,7,16],sound='wood')
prop('soban','소반',[box((1.6,6,1.6),(14.4,7.4,14.4),'#a'),box((1,7,1),(15,8,15),'#b',faces=('north','south','east','west')),box((3,0,3),(4.6,6,4.6),'#b'),box((11.4,0,3),(13,6,4.6),'#b'),box((3,0,11.4),(4.6,6,13),'#b'),box((11.4,0,11.4),(13,6,13),'#b'),box((4,7.4,4),(7.4,9,7.4),'#h'),box((9,7.4,8),(12,11.4,11),'#o'),box((9.8,11.4,8.8),(11.2,13,10.2),'#o'),box((5,7.4,9.6),(7,8.6,11.6),'#h')],{'a':'panja_red','b':'gidung_red','h':'hoe','o':'onggi'},shape=[1,0,1,15,8,15],sound='wood')
prop('bangseok','방석',[box((2,0,2),(14,2,14),'#a'),box((3,2,3),(13,2.6,13),'#a')],{'a':'cheon_red'},shape=[2,0,2,14,2,14],solid=False,sound='wool')
prop('yakjang','약장',[box((0,0,2),(16,16,14),'#a')]+[box((.8+x*3.7,1+y*3.8,13.8),(4+x*3.7,4+y*3.8,14.7),'#b') for x in range(4) for y in range(4)]+[box((2+x*3.7,2.1+y*3.8,14.6),(2.8+x*3.7,2.9+y*3.8,15.2),'#g') for x in range(4) for y in range(4)],{'a':'bo','b':'panja','g':'hwangdong'},shape=[0,0,2,16,16,15],sound='wood')
prop('chaekjang','서가',[box((0,0,3),(1.4,16,13),'#a'),box((14.6,0,3),(16,16,13),'#a'),box((0,0,3),(16,1.4,13),'#a'),box((0,7.4,3),(16,8.8,13),'#a'),box((0,14.8,3),(16,16,13),'#a'),box((1,1,3),(15,15,3.8),'#a'),box((2,1.4,5),(5,5.6,12),'#c'),box((5.4,1.4,5),(9,4.4,12),'#d'),box((5.4,4.4,5.4),(8.6,6.4,12),'#h'),box((10,1.4,5),(13.6,6.4,12),'#h'),box((2,8.8,5),(7,11.4,12),'#d'),box((2.4,11.4,5),(6.6,13.4,12),'#h'),box((8.6,8.8,5),(10.6,14,12),'#c'),box((11,8.8,5),(14,12.4,12),'#h')],{'a':'bo','c':'cheon_red','d':'cheon_indigo','h':'hanji'},shape=[0,0,3,16,16,13],sound='wood')
prop('geomga','병기 걸이',[box((0,0,6),(1.8,15,10),'#a'),box((14.2,0,6),(16,15,10),'#a'),box((0,4,7),(16,5.6,9),'#a'),box((0,11,7),(16,12.6,9),'#a'),box((3,1,9),(4,20,10),'#m'),box((2.4,14,8.8),(4.6,15,10.2),'#g'),box((7.4,0,9),(8.6,26,10),'#a'),box((6.6,24,8.9),(9.4,30,10.1),'#m'),box((11.6,2,9),(13.6,17,9.8),'#m'),box((12,17,9),(13.2,22,10),'#a')],{'a':'bo','m':'mussoe','g':'hwangdong'},shape=[0,0,5,16,16,11],sound='wood')
prop('moru','모루',[box((3,0,4),(13,6,12),'#w'),box((4.4,6,5),(11.6,8,11),'#m'),box((1,8,4.6),(15,11.4,11.4),'#m'),box((-2,9,6.4),(1,11,9.6),'#m'),box((9,11.4,6),(11,12.6,11),'#w',rot=(0,30,0)),box((8,11.4,5),(12,14,7.6),'#m',rot=(0,30,0))],{'w':'gidung_brown','m':'mussoe'},shape=[1,0,4,15,12,12])
prop('buk','북',[box((2,0,6),(4,14,10),'#a'),box((12,0,6),(14,14,10),'#a'),box((3,7,4),(13,17,12),'#r'),box((1.6,8.6,4),(14.4,15.4,12),'#r'),box((3.4,7.4,12),(12.6,16.6,12.6),'#h'),box((3.4,7.4,3.4),(12.6,16.6,4),'#h')],{'a':'bo','r':'gidung_red','h':'hoe'},shape=[1,0,4,15,16,12],sound='wood')
prop('umul','우물',[box((-4,0,-4),(20,9,0),'#s'),box((-4,0,16),(20,9,20),'#s'),box((-4,0,0),(0,9,16),'#s'),box((16,0,0),(20,9,16),'#s'),box((-3,9,7),(-.6,30,9.4),'#w'),box((16.6,9,7),(19,30,9.4),'#w'),box((-6,28,7),(22,30.4,9.4),'#w'),box((7.6,12,7.6),(8.4,28,8.4),'#r'),box((5.4,9,5.4),(10.6,14,10.6),'#w'),box((0,3,0),(16,4,16),'#q')],{'s':'gidan_moss','w':'gidung_brown','r':'cheon_hemp','q':'cheon_indigo'},shape=[0,0,0,16,12,16])
prop('suremae','짐수레',[box((-6,8,-2),(22,10,18),'#a'),box((-6,10,-2),(22,14,-.6),'#b'),box((-6,10,16.6),(22,14,18),'#b'),box((22,8,1),(32,9.6,2.6),'#b'),box((22,8,13.4),(32,9.6,15),'#b')]+[x for z in(-4.4,18.4) for x in (box((3,0,z),(13,16,z+2),'#b'),box((0,3,z),(16,13,z+2),'#b'),box((1.6,1.6,z+.2),(14.4,14.4,z+1.8),'#b'),box((6.4,6.4,z-.6),(9.6,9.6,z+2.6),'#m'))]+[box((-3,10,1),(6,17,9),'#c'),box((8,10,4),(18,15,14),'#d',rot=(0,10,0))],{'a':'maru','b':'bo','m':'mussoe','c':'cheon_hemp','d':'cheon_red'},shape=[0,0,0,16,16,16],sound='wood')
for k,(c,ko) in enumerate((('cheon_red','붉은 좌판'),('cheon_indigo','쪽빛 좌판'),('cheon_jade','옥색 좌판'))):
    prop('jwapan_'+c[6:],ko,[box((-6,8,0),(22,9.6,15),'#a'),box((-6,3,1),(22,4,14),'#a')]+[box((x,0,z),(x+1.6,30 if z<2 else 24,z+1.6),'#b') for x in(-5.6,20) for z in(.4,13)]+[box((-9,25.6,-3),(25,26.4,20),'#c',rot=(14,0,0),org=(8,26,8)),box((-9,22,19),(25,26,19.5),'#c',rot=(14,0,0),org=(8,26,8))]+([box((-4,9.6,2),(2,12,7),'#h'),box((4,9.6,3),(10,11.6,12),'#d'),box((13,9.6,2),(19,13,8),'#o')] if k!=1 else [box((-4,9.6,3),(3,11,12),'#e',rot=(0,8,0)),box((5,9.6,2),(11,11.4,12),'#d',rot=(0,-6,0)),box((13,9.6,3),(19,11,12),'#h')]),{'a':'maru','b':'bo','c':c,'h':'hoe','d':'cheon_hemp','o':'onggi','e':'cheon_red'},shape=[0,0,0,16,10,16],sound='wood')
prop('haetae','해태 석상',[box((1,0,0),(15,4,16),'#s'),box((3.4,4,2),(12.6,11,9),'#s'),box((3.8,4,8),(6.8,12,13),'#s'),box((9.2,4,8),(12.2,12,13),'#s'),box((4,10,6),(12,15,12),'#s'),box((3,13,7),(13,22,16),'#s'),box((4,14,15.6),(12,17.6,18.6),'#s'),box((4.6,20,15.4),(6.6,21.4,16.6),'#s'),box((9.4,20,15.4),(11.4,21.4,16.6),'#s'),box((6.8,22,10),(9.2,25,13),'#s'),box((2,16,6),(3,22,11),'#s'),box((13,16,6),(14,22,11),'#s'),box((6,9,-1.6),(10,17,2),'#s'),box((6.6,8,12.6),(9.4,10.4,14.4),'#g')],{'s':'panseok','g':'hwangdong'},shape=[1,0,0,15,16,16])
prop('jangseung','장승',[box((4,0,4),(12,30,12),'#a'),box((3.4,19,5),(12.6,21,13),'#a'),box((7,15,11.6),(9,20,14),'#a'),box((4.4,20.4,11.6),(7,23,12.8),'#h'),box((9,20.4,11.6),(11.6,23,12.8),'#h'),box((5.4,21,12.6),(6.4,22.2,13.2),'#k'),box((9.6,21,12.6),(10.6,22.2,13.2),'#k'),box((4.6,11.6,11.7),(11.4,14.4,12.7),'#h'),box((3,27,3),(13,30,13),'#b'),box((4.6,30,4.6),(11.4,32,11.4),'#b')],{'a':'gidung_old','h':'hoe','k':'mussoe','b':'bo'},shape=[4,0,4,12,16,12],sound='wood')
prop('jongi','종이 부적 줄',[box((0,13,7.7),(16,13.7,8.3),'#r')]+[box((x,6+x%3,8),(x+2.6,13,8.05),{'north':'#h','south':'#h'}) for x in(1,4.8,8.6,12.4)],{'r':'cheon_hemp','h':'hanji'},shape=[0,6,7,16,14,9],solid=False,collide=False,sound='wool')
prop('garodeung','줄등',[box((-8,14,7.8),(24,14.4,8.2),'#k')]+[x for cx in(-3,8,19) for x in(box((cx-2.4,6,5.6),(cx+2.4,12,10.4),'#a'),box((cx-1.4,12,6.6),(cx+1.4,14,9.4),'#g'),box((cx-.6,3,7.4),(cx+.6,6,8.6),'#s'))],{'k':'mussoe','a':'deung_red','g':'hwangdong','s':'susil'},light=11,shape=[0,4,6,16,14,10],solid=False,collide=False,sound='wool')
prop('bae','나룻배',[box((1,0,-14),(15,2,30),'#a'),box((-1,2,-12),(1,7,28),'#b',rot=(0,0,8),org=(1,2,8)),box((15,2,-12),(17,7,28),'#b',rot=(0,0,-8),org=(15,2,8)),box((2,2,-16),(14,8,-13),'#b'),box((2,2,29),(14,8,32),'#b'),box((0,4,0),(16,5.4,4),'#a'),box((0,4,16),(16,5.4,20),'#a'),box((17,6,8),(18.4,7.4,30),'#b',rot=(0,20,0))],{'a':'maru_old','b':'bo'},shape=[0,0,0,16,6,16],sound='wood')
prop('yongseok','용맥 비석',[box((0,0,0),(16,3,16),'#s'),box((2,3,2),(14,5,14),'#s'),box((4,5,5),(12,28,11),'#s'),box((3,26,4),(13,30,12),'#s'),box((5,30,5.6),(11,32,10.4),'#s'),box((6,9,10.8),(10,23,11.4),'#j')],{'s':'panseok','j':'cheon_jade'},light=7,shape=[1,0,1,15,16,15])
prop('gwihwan','귀환 향로',[box((-2,0,-2),(18,3,18),'#s'),box((0,3,0),(16,5,16),'#s'),box((2,8,2),(14,18,14),'#a'),box((.4,17,.4),(15.6,20,15.6),'#a'),box((2.4,19.4,2.4),(13.6,20.4,13.6),'#c'),box((3,5,3),(5.4,9,5.4),'#a'),box((10.6,5,3),(13,9,5.4),'#a'),box((3,5,10.6),(5.4,9,13),'#a'),box((10.6,5,10.6),(13,9,13),'#a'),box((-2,13,6),(2,23,10),'#a'),box((14,13,6),(18,23,10),'#a'),box((5,11,13.8),(11,16,14.8),'#j')],{'s':'gidan','a':'hwangdong','c':'sutbul','j':'cheon_jade'},light=15,shape=[0,0,0,16,16,16],smoke=True)
# ───────── 식생·채집
def leaves(id,ko,cols,s,dens=.8,**k):
    t=Tex(16,16,None,s)
    for x in range(16):
        for y in range(16):
            if t.r.random()<dens: t.p[x,y]=mix(cols[0],cols[1],t.r.random())
    for _ in range(12):
        x,y=t.r.randrange(16),t.r.randrange(16); c=t.r.choice(cols[2:]) if len(cols)>2 else mul(cols[1],1.15)
        for dx,dy in((0,0),(1,0),(0,1),(-1,0),(0,-1)): t.put((x+dx)%16,(y+dy)%16,mul(c,1-.12*(abs(dx)+abs(dy))))
    t.save('block/'+id); 
    e=[box((0,0,0),(16,16,16),'#a'),box((-3,1,8),(19,15,8.02),{'north':'#a','south':'#a'},rot=(0,45,0),uv={'north':[0,0,16,16],'south':[0,0,16,16]}),box((-3,1,8),(19,15,8.02),{'north':'#a','south':'#a'},rot=(0,-45,0),uv={'north':[0,0,16,16],'south':[0,0,16,16]}),box((1,8,-3),(15,8.02,19),{'up':'#a','down':'#a'},rot=(0,30,0),uv={'up':[0,0,16,16],'down':[0,0,16,16]})]
    model(id,e,{'a':id},ao=True); wj('blockstates/'+id,{'variants':{'':[{'model':f'{NS}:block/{id}'},{'model':f'{NS}:block/{id}','y':90},{'model':f'{NS}:block/{id}','y':180}]}}); item(id); reg(id,'leaves',ko,sound='grass',**k)
leaves('danpung_red','붉은 단풍잎',('#8f2a1c','#b53d22','#d05a2a'),1,fall='#c04526'); leaves('danpung_orange','주황 단풍잎',('#b5651f','#d08328','#e6a63c'),2,fall='#d8892c'); leaves('danpung_yellow','노란 단풍잎',('#b8932a','#d6b23c','#ead060'),3,fall='#dcb83e'); leaves('solip','솔잎',('#24442f','#33593a','#47704a'),4,.72); leaves('daeip','댓잎',('#4e7a3a','#6b9a48','#8ab85c'),5,.5,fall='#7ba650'); leaves('maehwa','매화',('#d9a6ae','#efd0d2','#fbeeee'),6,.6,fall='#f0d0d4'); leaves('beodeul','버들잎',('#6c8f45','#87a957','#a6c270'),7,.62); leaves('neutip','느티나무 잎',('#5c7a3a','#6d8b45','#4e6a33','#7c9850'),41,.84)
t=Tex(16,16,'#6f9a4c',1)
for x in range(16):
    for y in range(16): t.p[x,y]=mul('#6c9a48',.7+.45*math.sin((x+.5)/16*math.pi))
for x in range(16): t.put(x,3,'#b9c98a'); t.put(x,4,mul('#4d7435',.9)); 
t.noise(.04).save('block/wangdae')
def bam(r,x=8,z=8): return [box((x-r,0,z-r*.6),(x+r,16,z+r*.6),'#a'),box((x-r*.6,0,z-r),(x+r*.6,16,z+r),'#a'),box((x-r-.4,12,z-r*.6-.3),(x+r+.4,13,z+r*.6+.3),'#a')]
wj('blockstates/wangdae',{'variants':{'':[{'model':f'{NS}:block/wangdae','y':y} if y else {'model':f'{NS}:block/wangdae'} for y in(0,90,180,270)]}}); model('wangdae',bam(2.2),{'a':'wangdae'}); item('wangdae'); reg('wangdae','post','왕대',shape=[5,0,5,11,16,11],sound='bamboo')
def plant(id,ko,draw,h=16,item_=True,**k):
    t=Tex(16,16,None,len(id)); draw(t); t.save('block/'+id); wj('models/block/'+id,{'parent':'minecraft:block/cross','textures':{'cross':T(id)}}); wj('blockstates/'+id,{'variants':{'':{'model':f'{NS}:block/{id}'}}}); item(id); reg(id,'plant',ko,shape=[2,0,2,14,h,14],solid=False,collide=False,sound='grass',**k)
def stems(cols,n,hmin,hmax,top=None):
    def f(t):
        for i in range(n):
            x=t.r.randrange(1,15); h=t.r.randint(hmin,hmax); c=t.r.choice(cols); lean=t.r.choice((-1,0,0,1))
            for y in range(h): t.put(x+(lean if y>h*.6 else 0),15-y,mul(c,.75+.4*y/h))
            if top and i%2==0:
                for dx,dy in((0,0),(1,0),(-1,0),(0,-1),(0,1)): t.put(x+lean+dx,15-h+dy,mul(top,1.1 if dy<0 else .95))
    return f
plant('eoksae','억새',stems(('#b9a26a','#a18a52','#8d8a4a'),11,7,14,'#cdb68a'),14); plant('nakyeop','떨어진 단풍',lambda t:[t.put(t.r.randrange(16),15-t.r.randrange(3),t.r.choice(('#b53d22','#d08328','#d6b23c'))) for _ in range(26)],3)
plant('galdae','갈대',stems(('#7d8a4a','#94934f'),10,9,15,'#8b5e3a'),16)
HERB={'yakcho_dangui':('당귀',('#557a3c','#6a9148'),'#efe9d4'),'yakcho_seolcho':('설련초',('#6d8f86','#86aa9e'),'#d8eef0'),'yakcho_hongsam':('산삼',('#4d7434','#5f8a3f'),'#c8372a'),'yakcho_yeongji':('영지',('#6b4a2e','#7d5836'),'#a5482e'),'yakcho_gwihwa':('귀화초',('#3d4a55','#4e5f6b'),'#7fd6c2')}
for k,(ko,c,top) in HERB.items(): plant(k,ko,stems(c,7,5,11,top),12,node='herb',light=5 if 'gwi' in k else 0)
def ore(id,ko,gem,light=0):
    t=Tex(16,16,'#77746e',7).noise(.1); t.save('block/ore_rock'); g=Tex(16,16,gem,3).noise(.16); g.edge(0,0,16,16); g.save('block/'+id)
    prop(id,ko,[box((1,0,2),(14,7,13),'#s'),box((3,6,3),(12,12,11),'#s',rot=(0,18,0)),box((9,0,9),(16,5,16),'#s',rot=(0,30,0)),box((4,5,11),(7,13,14),'#g',rot=(18,0,12)),box((9,8,5),(12,16,8),'#g',rot=(0,20,-14)),box((1,4,4),(4,9,7),'#g',rot=(0,0,20)),box((11,3,12),(13,8,14),'#g',rot=(14,0,-16))],{'s':'ore_rock','g':id},shape=[1,0,1,15,12,15],node='ore',light=light)
ore('gwang_cheol','철광맥','#a8785a'); ore('gwang_cheongdong','청동 광맥','#4f8f7a'); ore('gwang_hanok','한옥 광맥','#a9d6cf',5); ore('gwang_heuk','흑요 광맥','#3a3548',3)
# 벽에 붙는 소품·바닥
model('dol_mudeogi',[],{'a':'panseok_moss'})
prop('doltap','돌탑',[box((2,0,2),(14,3,13),'#a',rot=(0,8,0)),box((3,3,3),(13,5.6,12),'#a',rot=(0,-12,0)),box((4,5.6,4),(12,8,12),'#b',rot=(0,20,0)),box((5,8,5),(11,10,10),'#a',rot=(0,4,0)),box((5.8,10,5.8),(10.2,12,10),'#b',rot=(0,-18,0)),box((6.6,12,6.6),(9.4,14,9),'#a')],{'a':'panseok_moss','b':'panseok'},shape=[2,0,2,14,14,14])
os.remove(os.path.join(ASSETS,'models/block/dol_mudeogi.json'))
prop('daetdol','댓돌',[box((-2,0,3),(18,5,13),'#a'),box((2,5,5),(5,6.4,11),'#c'),box((6,5,5.6),(9,6.4,11.6),'#c')],{'a':'panseok','c':'cheon_hemp'},shape=[0,0,3,16,5,13])
prop('hojeop','족자',[box((2,-6,14.8),(14,16,15.1),{'south':'#a','north':'#a'},uv={'south':[0,0,16,16],'north':[0,0,16,16]}),box((1,15.4,14.4),(15,16.6,15.6),'#w'),box((1,-6.8,14.4),(15,-5.6,15.6),'#w')],{'a':'jokja','w':'bo'},shape=[1,0,14,15,16,16],solid=False,collide=False,sound='wool')
t=Tex(32,56,'#ece2ca',3).noise(.02)
for y,(a,b,c) in enumerate(((14,20,'#8d9a94'),(22,16,'#6a7873'),(30,24,'#3f4a47'))):
    for x in range(32):
        h=int(a+6*math.sin((x+y*9)/(4+y*2))+3*math.sin(x/2.3+y)); 
        for yy in range(h,h+9): t.put(x,yy+4,mix(c,'#ece2ca',(yy-h)/9))
for y in range(36,50): t.put(8,y,'#3a3028'); t.put(9,y,'#4a3c30')
for _ in range(40): t.put(8+t.r.randint(-5,6),36+t.r.randint(-4,5),t.r.choice(('#2f4a3a','#3d5c46')))
t.rect(25,46,3,3,'#b8322a'); t.save('block/jokja')
# 물·논·불
plant('byeo','벼',stems(('#7f9a3f','#93a94a','#6c8a38'),12,8,13),13)
def lily(id,ko,flower):
    t=Tex(16,16,None,9)
    for x in range(16):
        for y in range(16):
            d=math.hypot(x-7.5,y-7.5); a=math.atan2(y-7.5,x-7.5)
            if d<7.6 and not(abs(a)<.22 and d>1): t.put(x,y,mul('#4f7d4a',1.12-.03*d-(.16 if int((a+4)*4)%2 else 0)))
    t.save('block/yeonip'); e=[box((-2,.4,0),(14,.6,16),'#a',faces=('up','down'),uv={'up':[0,0,16,16],'down':[0,0,16,16]}),box((8,.8,9),(18,1,19),'#a',faces=('up','down'),uv={'up':[0,0,16,16],'down':[0,0,16,16]},rot=(0,40,0))]
    f=Tex(16,16,'#e7a9b4',4).noise(.08)
    for y in range(16):
        for x in range(16): f.p[x,y]=mix('#d9788c','#f6e4e0',y/15)
    f.save('block/yeonkkot')
    if flower: e+=[box((6.6,1,6.6),(9.4,3,9.4),'#c')]+[box((5.8,2,3.2),(10.2,2.7,8),'#f',rot=(28,k*60,0),org=(8,2,8)) for k in range(6)]+[box((6.4,3,4.8),(9.6,3.6,8),'#f',rot=(52,k*72+20,0),org=(8,3,8)) for k in range(5)]
    prop(id,ko,e,{'a':'yeonip','f':'yeonkkot','c':'cheon_jade'},shape=[1,0,1,15,1,15],solid=False,collide=False,sound='grass')
lily('yeonip_pad','연잎',False); lily('yeonkkot_pad','연꽃',True)
t=Tex(16,16,'#2a2426',5).noise(.16)
for k in range(5):
    x,y=t.r.randrange(16),t.r.randrange(16)
    for _ in range(13):
        t.put(x%16,y%16,t.r.choice(('#ff9a3a','#f0602a','#ffc25a','#d8431f'))); x+=t.r.choice((-1,0,1)); y+=t.r.choice((0,1,1))
t.save('block/yongam'); cube('yongam','불 도는 바위',light=11)
wheel=[box((-1,6.4,2),(17,9.6,5.4),'#b',rot=(0,0,a)) for a in ()]
for k in range(8):
    a=k*45; wheel+=[box((7,8,3),(9,30,4.4),'#b',rot=(0,0,a)),box((7,8,11.6),(9,30,13),'#b',rot=(0,0,a)),box((-.6,26.6,3),(16.6,28.8,4.4),'#a',rot=(0,0,a)),box((-.6,26.6,11.6),(16.6,28.8,13),'#a',rot=(0,0,a)),box((7,22,3.6),(8.4,31.6,12.4),'#a',rot=(0,0,a+22.5))]
prop('mulle','물레방아',wheel+[box((6,6,-4),(10,10,20),'#m')],{'a':'maru_old','b':'bo','m':'mussoe'},shape=[0,0,2,16,16,14],sound='wood')
axisblk('julnangan','밧줄 난간',[box((7,0,0),(9,15,1.6),'#a'),box((7,0,14.4),(9,15,16),'#a'),box((7.3,12,1),(8.7,13.4,8),'#r',rot=(9,0,0),org=(8,13,1)),box((7.3,12,8),(8.7,13.4,15),'#r',rot=(-9,0,0),org=(8,13,15)),box((7.4,6,1),(8.6,7,15),'#r')],{'a':'bo','r':'cheon_hemp'},[6,0,0,10,16,16])
os.makedirs(os.path.join(ROOT,'mod/src/main/resources/guryong'),exist_ok=True)
json.dump(MAN,open(os.path.join(ROOT,'mod/src/main/resources/guryong/blocks.json'),'w'),ensure_ascii=False,indent=0)
json.dump(LANG,open(os.path.join(HERE,'lang_blocks.json'),'w'),ensure_ascii=False,indent=0)
print(len(MAN),'blocks')
