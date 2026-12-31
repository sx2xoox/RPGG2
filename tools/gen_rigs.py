"""몬스터·우두머리·사람 골격, 텍스처, 동작."""
import sys, shutil
from rig import *
from moves import PLAY
for d in ('textures/entity','rigs'): shutil.rmtree(os.path.join(ASSETS,d),ignore_errors=True)
SKIN='#d9ab84'; RIGS={}
from gen_human import *
def human(name,skin=SKIN,robe='#6d7f86',trim='#2f3a40',sash='#8e2f23',pants='#4a4038',hair='#231c18',style='topknot',hat=None,age=0,beard=None,weapon=None,scale=1.0,skirt=14,belly=0,apron=None,wide=3,scar=False,mask=None,eyes='open',blush=False,cape=None,shoulder=None,glow=None,long_beard=0,back=None,under='#e8ddc6',anims=HUM,extra=None,female=False,slim=0):
    r=Rig(name,scale); sk=Mat(skin,'paper'); rb=Mat(robe,'cloth',hem=trim); pt=Mat(pants,'cloth'); hr=Mat(hair,'hair'); sh=Mat('#2c2622','cloth',hem='#d9cdb4')
    r.bone('root',None,(0,0,0)).bone('hip','root',(0,24,0)).bone('chest','hip',(0,26,0)).bone('head','chest',(0,46,0))
    W=16-2*slim
    r.cube('hip',(-W/2,22,-5),(W,5,10),Mat(robe,'cloth'),.2); r.cube('chest',(-W/2,26,-5),(W,20,10),Mat(robe,'cloth',front=lapel(trim,under,sash),back=lapel(robe,robe,sash)),.3+belly*.2)
    if belly: r.cube('chest',(-W/2+1,27,-6-belly),(W-2,12,belly+2),Mat(robe,'cloth'),.2)
    r.cube('head',(-7.5,46,-7.5),(15,16,15),Mat(skin,'paper',front=face(skin,mul(hair,.9),age=age,beard=beard,scar=scar,mask=mask,eyes=eyes,blush=blush,glow=glow)))
    r.cube('head',(-7.5,49,1.5),(15,14,7),hr,.6); r.cube('head',(-7.5,58,-7.5),(15,5,10),hr,.6)   # 뒷머리, 윗머리
    for s in(-1,1): r.cube('head',(-8.3 if s<0 else 6.3,52,-5),(2,8,7),hr,.1)
    if style=='topknot': r.cube('head',(-2.5,63,-1),(5,5,5),hr); r.cube('head',(-3,63,-1.5),(6,1,6),sash,.1)
    if style=='bun': r.cube('head',(-4,50,8),(8,8,5),hr); r.cube('head',(-7,53.5,10),(14,1,1),'#c9a24a')
    if style=='long': r.cube('head',(-6.5,32,6),(13,20,3),hr,.2); r.cube('head',(-2.5,63,-1),(5,4,5),hr)
    if style=='tail': r.cube('head',(-2,38,8.4),(4,22,3),hr); r.cube('head',(-2.6,57,8),(5,2,4),sash,.2)
    if style=='braid': r.cube('head',(-1.8,34,8.2),(4,26,3),Mat(hair,'hair',hem=sash))
    if style=='wild': 
        for i,(x,y,z,w,h,d) in enumerate(((-9,56,-6,5,8,12),(4,57,-7,6,8,13),(-5,61,-6,11,5,12),(-8,46,5,16,14,5))): r.cube('head',(x,y,z),(w,h,d),hr)
    if style=='bald': r.bones['head']['cubes']=r.bones['head']['cubes'][:1]
    if long_beard: r.cube('head',(-4,46-long_beard,-8.6),(8,long_beard+4,3),Mat(beard or hair,'hair'))
    if hat=='satgat':
        for i in range(5): q=26-i*5; r.cube('head',(-q/2,58+i*2.2,-q/2),(q,2,q),Mat('#b39a5e','wood'),.1)
    if hat=='gat': r.cube('head',(-13,60,-13),(26,1,26),Mat('#1d1b1c','cloth')); r.cube('head',(-6,61,-6),(12,8,12),Mat('#232021','cloth'))
    if hat=='band': r.cube('head',(-7.5,56,-7.5),(15,3,15),Mat(sash,'cloth'),.9); r.cube('head',(4,46,8),(2,11,1),Mat(sash,'cloth'))
    if hat=='towel': r.cube('head',(-7.5,57,-7.5),(15,6,15),Mat('#e2d8c2','cloth',hem='#b9ac90'),1)
    if hat=='fur': r.cube('head',(-7.5,56,-7.5),(15,7,15),Mat('#6b5038','fur','#3f2e20'),1.4); [r.cube('head',(x,46,-4),(3,11,8),Mat('#6b5038','fur','#3f2e20')) for x in(-10,7)]
    if hat=='crown': r.cube('head',(-4,63,-3),(8,6,6),Mat('#c9a24a','metal')); r.cube('head',(-9,65,-.5),(18,1,1),'#7fb8a4')
    if hat=='monk': r.cube('head',(-7.5,61.4,-7.5),(15,1,15),Mat(skin,'paper'),.1)
    for s,a,f,x in((1,'armR','foreR',-1),(-1,'armL','foreL',1)):
        cx=x*(W/2+3); r.bone(a,'chest',(x*(W/2+1.5),43,0)).bone(f,a,(cx,33,0)); r.cube(a,(cx-3,33,-3.5),(6,12,7),Mat(robe,'cloth'),.3); r.cube(f,(cx-3,21,-3),(6,12,6),sk,-.35); r.cube(f,(cx-3-wide/2,24.5,-3.5-wide/2),(6+wide,9,7+wide),rb,.1)
        if shoulder: r.cube(a,(cx-4.5,40,-5),(9,7,10),Mat(shoulder,'metal',c2='#3a3a40'),.4); r.cube(a,(cx-3.5,46,-4),(7,2,8),Mat(shoulder,'metal'))
        l,sn=('legR','shinR') if s>0 else ('legL','shinL'); lx=x*4; r.bone(l,'hip',(lx,23,0)).bone(sn,l,(lx,12,0)); r.cube(l,(lx-3.5,11,-4),(7,12,8),pt); r.cube(sn,(lx-3.5,3,-4),(7,9,8),pt,-.3); r.cube(sn,(lx-3.5,0,-6),(7,3,10),sh,.2); r.cube(sn,(lx-3.5,4,-4),(7,6,8),Mat('#d6cbb2' if age<9 else pants,'cloth'),.1)
        if skirt: r.cube(l,(lx-4.6 if x<0 else lx-4.4,23-skirt,-5),(9,skirt,10),rb,.35)
    if apron: r.cube('chest',(-7,27,-6),(14,14,1),Mat(apron,'cloth')); r.cube('hip',(-7,12,-6.2),(14,15,1),Mat(apron,'cloth',hem=mul(apron,.7)))
    if cape: r.bone('cape','chest',(0,45,5.5),(6,0,0)); r.cube('cape',(-10,10,5.5),(20,35,1),Mat(cape,'cloth',hem=trim)); r.cube('chest',(-10,42,-5.5),(20,5,12),Mat(cape,'cloth'),.5)
    if back=='pack': r.cube('chest',(-7,28,5.5),(14,16,8),Mat('#8a6b46','wood')); r.cube('chest',(-8,43,5),(16,3,9),Mat('#c2b08a','cloth'))
    if back=='basket': r.cube('chest',(-7,28,5.5),(14,14,9),Mat('#b39a5e','wood')); [r.cube('chest',(x,41,z),(3,6,3),Mat('#6a8a48','fur','#4f6d36')) for x,z in((-5,7),(0,9),(3,7))]
    wx=-(W/2+3); r.bone('weapon','foreR',(wx,22,0))
    def w(at,size,m,g=False): r.cube('weapon',(wx+at[0],at[1],at[2]),size,m,0,g)
    if weapon in("do",'sword','greatdo','club','spear','hammer','mace','cane','sickle','ladle','brush','fan','halberd'):
        st=Mat('#b9bfc2','metal','#7d868a'); wd=Mat('#5a3c26','wood')
        if weapon=='sword': w((-1,21,-8),(2,2,12),wd); w((-2.5,20.5,-9.5),(5,3,2),Mat('#c9a24a','metal')); w((-.5,20.5,-43),(1,3,34),st)
        if weapon=='do': w((-1,21,-7),(2,2,11),wd); w((-2.5,20,-8.5),(5,4,2),Mat('#6a5030','metal')); w((-.5,19.5,-34),(1,5,26),st); w((-.5,18.5,-36),(1,5,6),st)
        if weapon=='greatdo': w((-1,21,-8),(2,2,20),wd); w((-3,19,-10),(6,6,3),Mat('#3a3a40','metal')); w((-1,17,-44),(2,9,34),Mat('#7e868c','metal')); w((-1,15,-48),(2,9,8),Mat('#7e868c','metal'))
        if weapon=='club': w((-1.5,20.5,-22),(3,3,30),wd); w((-3,19,-36),(6,6,16),Mat('#6e4a2e','wood')); [w((-4,20.5,z),(8,2,2),Mat('#8a8f94','metal')) for z in(-34,-29,-24)]
        if weapon=='mace': w((-1.5,20.5,-24),(3,3,36),wd); w((-6,16,-38),(12,12,14),Mat('#50555a','metal')); [w((x,y,z),(3,3,3),Mat('#9aa0a4','metal')) for x,y,z in((-8,20,-33),(5,20,-33),(-1.5,27,-33),(-1.5,13,-33),(-1.5,20,-41))]
        if weapon in('spear','halberd'): w((-1,21,-46),(2,2,70),wd); w((-1,20,-58),(2,4,12),st); w((-2,19.5,-47),(4,5,4),Mat('#8e2f23','fur','#5e1c14'))
        if weapon=='halberd': w((-.5,22,-58),(1,12,12),Mat('#aeb4b8','metal')); w((-.5,30,-62),(1,5,6),Mat('#aeb4b8','metal'))
        if weapon=='hammer': w((-1,21,-14),(2,2,20),wd); w((-3.5,18,-20),(7,8,7),Mat('#5a5f64','metal'))
        if weapon=='cane': w((-1,0,-2),(2,40,2),wd); w((-2.5,38,-3),(5,5,5),Mat('#7a5a38','wood'))
        if weapon=='ladle': w((-.6,21,-16),(1,1,20),wd); w((-2.5,19.5,-21),(5,4,5),Mat('#9a7048','wood'))
        if weapon=='brush': w((-.6,18,-1),(1,12,1),wd); w((-1,15,-1.5),(2,4,2),'#241f1c')
        if weapon=='fan': w((-.5,21,-9),(1,3,10),wd); w((-.5,20,-22),(1,12,14),Mat('#ece2ca','paper'))
        if weapon=='sickle': w((-1,21,-10),(2,2,14),wd); w((-.5,21,-14),(1,10,3),st)
    if weapon=='bow':
        lx=W/2+3; r.bone('bow','foreL',(lx,22,0)); b=Mat('#6e4a2e','wood'); [r.cube('bow',(lx-1,y,z),(2,h,2),b) for y,h,z in((14,17,-3),(4,11,-1),(30,11,-1),(-2,7,2),(40,7,2))]; r.cube('bow',(lx-.3,2,4),(1,40,1),'#d9cdb4')
    if weapon=='lute':
        r.cube('chest',(-9,30,-12),(18,9,4),Mat('#7a3d24','wood')); r.cube('chest',(6,33,-11),(18,4,2),Mat('#4a2a1a','wood'))
    if extra: extra(r)
    r.anims=anims; RIGS[name]=r; return r
# ───────── 짐승
# ───────── 뱀·용
exec(open(os.path.join(HERE,'cast.py')).read()) if __name__=='__main__' else None
import bosses                                                # 우두머리 열넷
for r in bosses.build(bosses.NAMES).values(): r.save()
print(len(bosses.RIGS),'우두머리')
import bestiary                                              # 열두 고을의 적 아흔여섯
for r in bestiary.RIGS.values(): r.save()
print(len(bestiary.RIGS),'적')
