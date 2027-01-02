"""땅·바위·통나무·풀·물 그림. 기본 게임의 자글자글한 땅 대신 우리 팔레트로 그린 것을 덮어쓴다."""
import json
from pix import *
OUT=os.path.join(ROOT,'mod/src/main/resources/assets/minecraft/textures/block')
def save(t,n): os.makedirs(OUT,exist_ok=True); (t.im if isinstance(t,Tex) else t).save(os.path.join(OUT,n+'.png'))
import skin; skin.land()          # 흙·돌·나무껍질·풀 그림은 skin.py에 있다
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
MC=os.path.join(os.path.dirname(ASSETS),'minecraft')
src={"parent":"block/block","textures":{"particle":"block/dirt","bottom":"block/dirt","top":"block/grass_block_top","side":"block/grass_block_side","overlay":"block/grass_block_side_overlay"}}
def face(uv,t,c,tint): return {"uv":uv,"texture":t,"cullface":c,**({"tintindex":0} if tint else {})}
U=[0,0,16,16]; cube=[{"from":[0,0,0],"to":[16,16,16],"faces":{"down":face(U,"#bottom","down",0),"up":face(U,"#top","up",1),**{k:face(U,"#side",k,0) for k in("north","south","west","east")}}},{"from":[0,0,0],"to":[16,16,16],"faces":{k:face(U,"#overlay",k,1) for k in("north","south","west","east")}}]
def sheet(z,a,t): return {"from":[0,16.02,z],"to":[16,24.02,z+.01],"shade":False,"rotation":{"origin":[8,16,8],"axis":"y","angle":a},"faces":{k:face([0,8,16,16],t,"up",1) for k in("north","south")}}
for n,sh in (('a',((4,22.5,'#a'),(11,22.5,'#b'),(8,-45,'#a'))),('b',((8,45,'#b'),(5,-22.5,'#a')))):
    m=dict(src); m["textures"]={**src["textures"],"a":"block/pulip_a","b":"block/pulip_b"}; m["elements"]=cube+[sheet(*q) for q in sh]; json.dump(m,open(MC+f'/models/block/pulbat_{n}.json','w'),separators=(',',':')) if not os.makedirs(MC+'/models/block',exist_ok=True) else 0
os.makedirs(MC+'/blockstates',exist_ok=True); YS=(0,90,180,270)
def wj(p,o): json.dump(o,open(f'{MC}/{p}.json','w'),separators=(',',':'))
def ways(ms,turn=True): return [{"model":m,**({"y":y} if y else {})} for m in ms for y in(YS if turn else(0,))]
for v in (1,2): wj(f'models/block/grass_block_{v}',{"parent":"block/grass_block","textures":{"top":f"block/grass_block_top_{v}"}})
wj('blockstates/grass_block',{"variants":{"snowy=false":ways(["minecraft:block/"+m for m in('grass_block_1','pulbat_a','pulbat_b')]),"snowy=true":{"model":"minecraft:block/grass_block_snow"}}})
# 같은 흙과 바위가 바둑판처럼 되풀이되지 않게 세 벌을 섞는다. 바위는 결이 이어지도록 돌리지 않는다
for n,turn in (('dirt',1),('coarse_dirt',1),('packed_mud',1),('moss_block',1),('stone',0),('andesite',0),('tuff',0),('granite',0),('diorite',0),('cobblestone',0),('mossy_cobblestone',0),('gravel',0),('blackstone',0)):
    for v in (1,2): wj(f'models/block/{n}_{v}',{"parent":"block/cube_all","textures":{"all":f"block/{n}_{v}"}})
    wj('blockstates/'+n,{"variants":{"":ways([f"minecraft:block/{n}{s}" for s in('','_1','_2')],turn)}})
for v in (1,2): wj(f'models/block/dirt_path_{v}',{"parent":"block/dirt_path","textures":{"top":f"block/dirt_path_top_{v}"}})
wj('blockstates/dirt_path',{"variants":{"":ways([f"minecraft:block/dirt_path{s}" for s in('','_1','_2')])}})
# 빗방울 튀는 점도 푸르지 않게
os.makedirs(MC+'/textures/particle',exist_ok=True)
for i,pts in enumerate((((3,5),(4,5),(3,6),(4,6)),((2,5),(5,5),(3,6),(4,6)),((1,4),(6,4),(3,6),(4,6)),((3,6),(4,6)))):
    im=Image.new('RGBA',(8,8)); [im.putpixel(q,(222,232,240,210)) for q in pts]; im.save(MC+f'/textures/particle/splash_{i}.png')
