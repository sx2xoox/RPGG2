"""땅·바위·통나무·풀·물 그림. 기본 게임의 자글자글한 땅 대신 우리 팔레트로 그린 것을 덮어쓴다."""
import json
from pix import *
OUT=os.path.join(ROOT,'mod/src/main/resources/assets/minecraft/textures/block')
def save(t,n): os.makedirs(OUT,exist_ok=True); (t.im if isinstance(t,Tex) else t).save(os.path.join(OUT,n+'.png'))
def soil(n,c,marks=(),pal=None,soft=.55,keep=False):
    """고른 바탕 위에 뜻 있는 무늬 몇 개만."""
    R=ramp(c,soft); t=Tex(16,16,c); P={'a':R[3],'b':R[1],'c':R[0],'o':R[2]}; P.update(pal or {})
    for x,y,A in marks: t.art(x,y,A,P)
    if not keep: save(t,n)
    return t
TUFT=['a.a','bab']; CLOD=['.aa.','abbb','.cc.']; DASH=['bbb']; DASH2=['.bbb','bb..']; PEB=['aa.','oob','.bb']; PEB2=['.aaa','aoob','.bbb']
G='#b4b4b4'                                     # 풀은 생물군계 색이 곱해지므로 잿빛으로 그린다
BLADE=['.aa','bb.']; grass=((1,3,BLADE),(9,6,BLADE),(4,12,BLADE)); soil('grass_block_top',G,grass,soft=.3)
D='#85603f'; dirt=((2,3,DASH2),(10,2,PEB),(6,8,DASH),(12,10,DASH2),(3,13,PEB)); soil('dirt',D,dirt)
def side(n,base,top,cut,overlay=None,c=D,marks=dirt):
    t=soil('',c,marks,keep=True); R=ramp(top,.6); Z=[3,3,4,4,3,2,3,4,5,4,3,3,2,3,4,4]
    o=Tex(16,16,None)
    for x in range(16):
        for y in range(Z[x]):
            k=R[3 if y==0 else 1 if y==Z[x]-1 else 2]; t.p[x,y]=k; o.p[x,y]=k
    save(t,n); 
    if overlay: save(o,overlay)
side('grass_block_side',D,'#6f8f45',4); 
t=Tex(16,16,None); R=ramp(G,.6); Z=[3,3,4,4,3,2,3,4,5,4,3,3,2,3,4,4]
for x in range(16):
    for y in range(Z[x]): t.p[x,y]=R[3 if y==0 else 1 if y==Z[x]-1 else 2]
save(t,'grass_block_side_overlay'); side('grass_block_snow',D,'#eef2f4',4)
soil('coarse_dirt','#7b5a3e',((1,2,PEB2),(9,5,PEB),(4,10,PEB),(11,12,PEB2)),{'a':'#a08a72','o':'#8f7a63','b':'#5f4631'})
soil('podzol_top','#6b4c2e',((1,3,['.aa','bb.']),(8,1,['aa.','.bb']),(11,8,['.aa','bb.']),(4,9,['aa.','.bb']),(9,13,['aaa']),(1,13,['bbb'])),{'a':'#9a6a34','b':'#4f3722'}); side('podzol_side',D,'#6b4c2e',4)
P='#a88a5c'; soil('dirt_path_top',P,((2,3,DASH),(9,6,DASH2),(4,11,DASH),(12,13,DASH))); side('dirt_path_side',D,P,4)
soil('sand','#dcc99a',((1,4,['..aaa','bbb..']),(9,9,['..aaa','bbb..']),(3,14,['aaa'])),soft=.35); soil('mud','#4b4340',((2,3,['.aaaa.','bbbbbb']),(9,10,['.aaa.','bbbbb']))); soil('packed_mud','#8a6a50',((0,0,DASH),(6,5,DASH2),(11,11,DASH)))
soil('clay','#9aa2ab',((2,4,['aaaa']),(9,8,['bbbb']),(3,12,['aaa'])),soft=.4); soil('snow','#eef2f5',((3,4,['bbb']),(10,9,['bbbb']),(5,13,['bb'])),{'b':'#dbe4ec'})
soil('moss_block','#64783a',tuple((x,y,['.aa.','aooa','bbbb']) for x,y in ((1,1),(9,3),(5,8),(13,9),(1,13)))); soil('pale_moss_block','#8e958a',tuple((x,y,['.aa.','aooa','bbbb']) for x,y in ((2,2),(10,4),(5,10),(12,12))))
def cobble(n,c,step,seed,moss=None,mortar=0):
    R=ramp(c,.75); I,at=cells(16,16,step,seed); t=Tex(16,16,c); Q=ramp(moss,.7) if moss else None
    for x in range(16):
        for y in range(16):
            m=I[x][y]; S=Q if Q and m%3==0 else R; t.p[x,y]=R[mortar] if at(x+1,y)!=m or at(x,y+1)!=m else S[3] if at(x,y-1)!=m or at(x-1,y)!=m and at(x-1,y-1)!=m else S[2-(m%3==1)]
    save(t,n)
cobble('gravel','#8d8880',4.4,3,mortar=1); cobble('cobblestone','#8a8883',5.4,5); cobble('mossy_cobblestone','#83827a',5.4,5,'#6b7c40')
def rock(n,c,seed=0,soft=.6,veins=None):
    """바위 면: 가로로 갈라진 결과 짧은 금. 흩뿌린 점은 없다."""
    R=ramp(c,soft); t=Tex(16,16,c)
    for k,(x,y,w) in enumerate(((0,3,6),(9,5,7),(3,9,8),(12,12,6),(1,14,5))):
        for i in range(w): t.wput(x+i+seed,y,R[1]); t.wput(x+i+seed,y+1,R[3]) if 0<i<w-1 else None
    for x,y in ((6,3),(6,4),(9,6),(11,9),(11,10),(12,11)): t.wput(x+seed,y,R[1])
    for x,y,A in veins or (): t.art(x,y,A,{'a':R[3],'b':R[1],'c':R[0]})
    save(t,n)
rock('stone','#858582'); rock('andesite','#8b8d8b',4); rock('diorite','#bcbcb8',7,.45); rock('granite','#9a6b57',2); rock('tuff','#6c6e67',9)
def column(n,c,cols,joints=()):
    R=ramp(c,.8); t=Tex(16,16,c)
    for x in range(16): t.rect(x,0,1,16,R[cols[x]])
    for x,y,w in joints: t.rect(x,y,w,1,R[0]); t.rect(x,(y+1)%16,w,1,R[3])
    save(t,n)
column('basalt_side','#55555b',[0,2,2,3,1,0,2,3,2,2,1,0,2,3,2,1],((1,4,4),(6,10,5),(12,2,4))); cobble('basalt_top','#5c5c62',5.6,8); column('deepslate','#54545a',[1,2,2,2,3,2,1,2,2,2,2,1,3,2,2,2],((0,5,7),(7,11,9))); cobble('deepslate_top','#54545a',7.5,2)
rock('blackstone','#332d33',3,.9); rock('blackstone_top','#332d33',8,.9)
for n,c in (('terracotta','#985e43'),('red_terracotta','#8f3d2e'),('orange_terracotta','#a15325'),('yellow_terracotta','#ba8523'),('brown_terracotta','#4d3323'),('white_terracotta','#d1b1a1'),('light_gray_terracotta','#876a61')): soil(n,c,((0,5,['bbbbbb']),(8,10,['bbbbbbb']),(3,14,['aaaa'])),soft=.4)
for n in ('red_sandstone','red_sandstone_top','red_sandstone_bottom','sandstone','sandstone_top','sandstone_bottom'):
    c='#b8642a' if 'red' in n else '#d8c596'; R=ramp(c,.5); t=Tex(16,16,c)
    if n.endswith('stone'):
        for y,k in ((0,3),(4,1),(5,3),(9,1),(10,1),(11,3),(15,0)): t.rect(0,y,16,1,R[k])
    else: t.rect(2,5,7,1,R[1]); t.rect(8,11,6,1,R[1])
    save(t,n)
# 통나무: 세로로 갈라진 껍질, 나이테
def log(n,bark,wood,plates=False):
    R=ramp(bark,.85); t=Tex(16,16,bark); cols=[2,3,2,1,0,2,3,2,2,1,0,2,3,2,1,0]
    for x in range(16): t.rect(x,0,1,16,R[cols[x]])
    for x,y,w in ((0,4,4),(5,9,5),(11,2,4),(11,12,4)): t.rect(x,y,w,1,R[0]); t.rect(x,y+1,w-1,1,R[3])
    save(t,n+'_log'); W=ramp(wood,.7); t=Tex(16,16,R[1])
    for k,c in ((1,W[2]),(3,W[1]),(4,W[2]),(6,W[1]),(7,W[2])): t.rect(k,k,16-2*k,16-2*k,c)
    save(t,n+'_log_top')
log('oak','#6b5236','#b08e58'); log('dark_oak','#57432f','#6b4a2c'); log('spruce','#754e38','#8a6840'); log('pale_oak','#6f6660','#d8cbbd'); log('birch','#cfc9ba','#c9b27c')
# 풀(잿빛, 색은 생물군계가 곱한다)과 들꽃
def sprig(n,xs,c=G,extra=()):
    t=Tex(16,16,None); R=ramp(c,.8)
    for x,h,l in xs:
        for y in range(h):
            q=x+(l if y>h*.55 else 0); c0=R[1] if y<h*.4 else R[2]; t.put(q,15-y,R[3] if y>=h*.6 else c0); t.put(q+1,15-y,c0) if y<h-2 else None
    for x,y,A,P in extra: t.art(x,y,A,P,wrap=False)
    save(t,n)
sprig('short_grass',((1,6,-1),(4,10,0),(7,7,0),(10,11,0),(13,7,1)),'#bcbcbc'); sprig('dead_bush',((4,7,-1),(7,11,0),(10,8,1)),'#8a6438')
t=Tex(16,16,None); R=ramp('#a0a0a0',.8)
t.rect(7,2,2,14,R[1])                             # 고사리: 마주난 갈래 네 쌍
for y,w in ((3,3),(6,5),(9,6),(12,5)):
    for i in range(w): k=y+i//2; c=R[3 if i>=w-2 else 2]; t.rect(6-i,k,1,2,c); t.rect(9+i,k,1,2,c)
save(t,'fern'); Y=ramp('#e6c23c'); sprig('dandelion',((7,8,0),),'#5f8a3c',((4,13,['aa.','bbb'],{'a':'#7ea653','b':'#5f8a3c'}),(9,13,['.aa','bbb'],{'a':'#7ea653','b':'#5f8a3c'}),(6,6,['.aa.','aaaa','bbbb','.bb.'],{'a':Y[3],'b':Y[2],'c':Y[1]}),))
def hang(n,h):
    t=Tex(16,16,None); R=ramp('#8e958a',.7)
    for i,x in enumerate(range(1,16,2)): L=[16,13,16,11,16,14,16,12][i] if h else [9,6,12,7,10,5,11,8][i]; t.rect(x,0,1,L,R[2 if i%2 else 1]); t.rect(x+1 if x<15 else x,0,1,max(1,L-4),R[3])
    save(t,n)
hang('pale_hanging_moss',True); hang('pale_hanging_moss_tip',False)
# 물과 용암: 큰 물결 몇 줄이 느리게 흐른다
def anim(n,frames,time):
    w=frames[0].w; im=Image.new('RGBA',(w,w*len(frames)))
    for i,f in enumerate(frames): im.paste(f.im,(0,i*w))
    save(im,n); json.dump({'animation':{'frametime':time}},open(os.path.join(OUT,n+'.png.mcmeta'),'w'))
def water(w,flow):
    F=[]
    for f in range(16):
        t=Tex(w,w,(150,150,150,178)); m=w//16
        for k in range(3*m):
            y0=k*w/(3*m)+(f*w/16 if flow else 0); L=[7,5,8][k%3]; x0=(k*11+(0 if flow else f))%w
            for i in range(L):
                y=int(y0+(1.2 if flow else .9)*math.sin((i/L)*math.pi+(0 if flow else f/16*2*math.pi)+k)); t.wput(x0+i,y,(196,196,196,196)); t.wput(x0+i,y+1,(128,128,128,184))
        F.append(t)
    return F
anim('water_still',water(16,False),5); anim('water_flow',water(32,True),2)
def lava(w,flow):
    F=[]; I,at=cells(w,w,6.4,7)
    for f in range(16):
        t=Tex(w,w,'#d8501f'); dy=f*w//16 if flow else 0
        for x in range(w):
            for y in range(w):
                n=at(x,y-dy); g=(n+f//4)%4; edge=at(x+1,y-dy)!=n or at(x,y+1-dy)!=n; t.p[x,y]=hx('#ffd06a' if edge and g<2 else '#f79a3c' if edge else ('#e0602a','#d4501f','#e87030','#d4501f')[n%4])
        F.append(t)
    return F
anim('lava_still',lava(16,False),6); anim('lava_flow',lava(32,True),3)
print(len([f for f in os.listdir(OUT) if f.endswith('.png')]),'장')

# ── 풀 블록 윗면에 돋은 짧은 풀잎. 세 가지 무늬를 섞고 셋에 하나는 비워 둔다
import json
MC=os.path.join(os.path.dirname(ASSETS),'minecraft')
def blade(n,xs):
    im=Image.new('RGBA',(16,16)); p=im.load()
    for x,h,l in xs:
        h=max(4,h); [p.__setitem__(((x+(l if y>=h//2 else 0))%16,15-y),(200,)*3+(255,) if y>=h//2 else (160,)*3+(255,)) for y in range(h)]
    im.save(MC+f'/textures/block/pulip_{n}.png')
blade('a',((0,4,1),(1,6,0),(2,3,0),(4,5,-1),(5,3,0),(8,6,1),(9,4,0),(10,3,0),(12,4,0),(13,7,0),(14,4,1)))
blade('b',((1,3,0),(2,5,0),(3,3,1),(6,4,0),(7,7,-1),(8,5,0),(9,3,0),(12,5,1),(13,3,0),(15,4,0)))
src={"parent":"block/block","textures":{"particle":"block/dirt","bottom":"block/dirt","top":"block/grass_block_top","side":"block/grass_block_side","overlay":"block/grass_block_side_overlay"}}
def face(uv,t,c,tint): return {"uv":uv,"texture":t,"cullface":c,**({"tintindex":0} if tint else {})}
U=[0,0,16,16]; cube=[{"from":[0,0,0],"to":[16,16,16],"faces":{"down":face(U,"#bottom","down",0),"up":face(U,"#top","up",1),**{k:face(U,"#side",k,0) for k in("north","south","west","east")}}},{"from":[0,0,0],"to":[16,16,16],"faces":{k:face(U,"#overlay",k,1) for k in("north","south","west","east")}}]
def sheet(z,a,t): return {"from":[0,16.02,z],"to":[16,24.02,z+.01],"shade":False,"rotation":{"origin":[8,16,8],"axis":"y","angle":a},"faces":{k:face([0,8,16,16],t,"up",1) for k in("north","south")}}
for n,sh in (('a',((4,22.5,'#a'),(11,22.5,'#b'),(8,-45,'#a'))),('b',((8,45,'#b'),(5,-22.5,'#a')))):
    m=dict(src); m["textures"]={**src["textures"],"a":"block/pulip_a","b":"block/pulip_b"}; m["elements"]=cube+[sheet(*q) for q in sh]; json.dump(m,open(MC+f'/models/block/pulbat_{n}.json','w'),separators=(',',':')) if not os.makedirs(MC+'/models/block',exist_ok=True) else 0
os.makedirs(MC+'/blockstates',exist_ok=True); V=[{"model":"minecraft:block/"+m,**({"y":y} if y else {})} for m in('grass_block','pulbat_a','pulbat_b') for y in(0,90,180,270)]
json.dump({"variants":{"snowy=false":V,"snowy=true":{"model":"minecraft:block/grass_block_snow"}}},open(MC+'/blockstates/grass_block.json','w'),separators=(',',':'))
# 빗방울 튀는 점도 푸르지 않게
os.makedirs(MC+'/textures/particle',exist_ok=True)
for i,pts in enumerate((((3,5),(4,5),(3,6),(4,6)),((2,5),(5,5),(3,6),(4,6)),((1,4),(6,4),(3,6),(4,6)),((3,6),(4,6)))):
    im=Image.new('RGBA',(8,8)); [im.putpixel(q,(222,232,240,210)) for q in pts]; im.save(MC+f'/textures/particle/splash_{i}.png')
