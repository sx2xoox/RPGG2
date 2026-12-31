"""문파 무공 동작. 시각 0→1은 첫 타격까지, 1→2는 그 뒤 마무리."""
R0=dict(chest=(2,0,0),head=(0,0,0),armR=(-4,0,5),armL=(-4,0,-5),foreR=(-14,0,0),foreL=(-14,0,0),legR=(0,0,0),legL=(0,0,0),shinR=(0,0,0),shinL=(0,0,0),hip=(0,0,0,0,0,0),root=(0,0,0,0,0,0),weapon=(0,0,0),weaponL=(0,0,0),geum=(0,0,0))
def M(*f,loop=0,ln=2,rest=True):
    """그림 콘티처럼 (시각, {뼈: 각도})를 적는다. 적지 않은 뼈는 앞 자세를 잇는다."""
    if rest: f=((0,{}),)+f+((2,{}),)
    bones=sorted({b for _,d in f for b in d}); out={b:[] for b in bones}
    for n,(t,d) in enumerate(f):
        for b in bones:
            if b in d: v=d[b]
            elif rest and n in(0,len(f)-1) or not rest and not out[b]: v=R0[b]
            else: continue
            out[b].append([t,*v])
    return dict(loop=loop,len=ln,b=out)
def lunge(k=1): return dict(legL=(-38*k,0,0),shinL=(42*k,0,0),legR=(30*k,0,0),shinR=(10,0,0),hip=(0,0,0,0,-4*k,0))
def brace(k=1): return dict(legL=(-14*k,0,-8),shinL=(22*k,0,0),legR=(14*k,0,8),shinR=(18*k,0,0),hip=(0,0,0,0,-2.5*k,0))
J=lambda *d:{k:v for x in d for k,v in x.items()}
def jabs(t0,t1,n,a,b):
    """빠른 연타: 두 자세를 번갈아."""
    return [(t0+(t1-t0)*i/(n-1),a if i%2==0 else b) for i in range(n)]
SL_A=dict(weapon=(0,0,0),chest=(-4,44,0),armR=(-150,-20,34),foreR=(-46,0,0),armL=(-40,0,-22)); SL_B=dict(chest=(14,-40,0),armR=(-46,34,-24),foreR=(-6,0,0),armL=(22,0,-38),weapon=(38,0,0))
BK_A=dict(weapon=(0,0,0),chest=(2,-46,0),armR=(-72,60,-40),foreR=(-70,0,0),armL=(-30,0,-14)); BK_B=dict(chest=(8,46,0),armR=(-72,-50,42),foreR=(-8,0,0),armL=(10,0,-44),weapon=(56,0,0))
TH_A=dict(weapon=(0,0,0),chest=(-8,38,0),armR=(12,0,22),foreR=(-104,0,0),armL=(-72,0,-10)); TH_B=dict(chest=(20,-16,0),armR=(-92,0,0),foreR=(0,0,0),armL=(40,0,-20),weapon=(82,0,0))
UP=dict(weapon=(0,0,0),chest=(-22,0,0),armR=(-192,0,10),foreR=(-46,0,0),armL=(-186,0,-14),foreL=(-46,0,0)); DN=dict(weapon=(30,0,0),chest=(42,0,0),armR=(-52,0,-8),foreR=(-4,0,0),armL=(-50,0,16),foreL=(-10,0,0))
P1=dict(chest=(8,-30,0),armR=(-90,0,0),foreR=(0,0,0),armL=(-20,0,-14),foreL=(-100,0,0)); P2=dict(chest=(8,30,0),armL=(-90,0,0),foreL=(0,0,0),armR=(-20,0,14),foreR=(-100,0,0))
D1=dict(weapon=(50,0,0),weaponL=(0,0,0),chest=(14,-36,0),armR=(-60,34,-20),foreR=(-10,0,0),armL=(20,0,-40),foreL=(-60,0,0)); D2=dict(weapon=(0,0,0),weaponL=(50,0,0),chest=(14,36,0),armL=(-60,-34,20),foreL=(-10,0,0),armR=(20,0,40),foreR=(-60,0,0))
G0=dict(armR=(-46,-14,6),foreR=(-40,0,0),armL=(-46,14,-6),foreL=(-40,0,0),geum=(6,0,0)); G1=dict(armR=(-58,10,-6),foreR=(-22,0,0),armL=(-44,14,-6),foreL=(-44,0,0),chest=(10,-10,0),geum=(10,0,0)); G2=dict(armL=(-58,-10,6),foreL=(-22,0,0),armR=(-44,-14,6),foreR=(-44,0,0),chest=(10,10,0),geum=(10,0,0))
PLAY=dict(
 slash1=M((.7,J(SL_A,brace())),(1,J(SL_A,brace())),(1.12,J(SL_B,lunge(.6))),(1.6,SL_B)),
 slash2=M((.7,J(BK_A,brace())),(1,BK_A),(1.12,J(BK_B,lunge(.5))),(1.6,BK_B)),
 thrust=M((.8,J(TH_A,brace())),(1,TH_A),(1.1,J(TH_B,lunge())),(1.6,J(TH_B,lunge()))),
 spin=M((.8,dict(root=(0,-50,0,0,0,0),chest=(12,30,0),armR=(-60,0,30),armL=(-40,0,-30))),(1,dict(armR=(-20,0,88),armL=(-10,0,-80),hip=(0,0,0,0,-3,0))),(1.5,dict(root=(0,560,0,0,0,0),armR=(-20,0,88),armL=(-10,0,-80))),(1.75,dict(root=(0,720,0,0,0,0))),(2,dict(root=(0,720,0,0,0,0)))),
 flurry=M((.9,J(SL_A,brace())),*jabs(1,1.8,9,J(TH_B,lunge(.7)),J(SL_A,lunge(.4)))),
 heavy1=M((.8,J(SL_A,brace(1.3),dict(armL=(-120,30,10),foreL=(-60,0,0)))),(1,dict(chest=(-8,56,0))),(1.14,J(SL_B,lunge(.8),dict(armL=(-46,30,20)))),(1.65,dict(chest=(18,-46,0)))),
 heavy2=M((.8,J(BK_A,brace(1.3),dict(armL=(-70,40,-10)))),(1,dict(chest=(4,-58,0))),(1.14,J(BK_B,lunge(.8),dict(armL=(-60,-40,0)))),(1.65,dict(chest=(10,54,0)))),
 slam=M((.75,J(UP,dict(hip=(0,0,0,0,3,0),legR=(-30,0,0),shinR=(50,0,0)))),(1,dict(chest=(-28,0,0))),(1.1,J(DN,lunge(1.1))),(1.7,DN)),
 charge=M((.8,dict(chest=(30,34,0),armR=(-30,-30,20),foreR=(-90,0,0),armL=(-70,30,0),foreL=(-80,0,0),legR=(30,0,0),legL=(-40,0,0),shinL=(50,0,0))),(1.1,dict(chest=(40,30,0),legR=(-40,0,0),shinR=(50,0,0),legL=(36,0,0))),(1.4,dict(legR=(36,0,0),shinR=(10,0,0),legL=(-40,0,0))),(1.7,dict(chest=(20,-20,0)))),
 guard=M((.3,J(brace(1.5),dict(chest=(12,24,0),armR=(-76,-34,0),foreR=(-54,0,0),armL=(-80,24,0),foreL=(-60,0,0),weapon=(-70,0,0),head=(8,-16,0)))),(1.7,dict(chest=(14,24,0)))),
 punch1=M((.6,J(P2,brace())),(1,J(P1,lunge(.6))),(1.5,P1)), punch2=M((.6,J(P1,brace())),(1,J(P2,lunge(.6))),(1.5,P2)),
 palm=M((.75,J(brace(1.3),dict(chest=(-8,40,0),armR=(20,0,24),foreR=(-116,0,0),armL=(-80,0,0),foreL=(-20,0,0)))),(1,dict(chest=(-10,44,0))),(1.1,J(lunge(),dict(chest=(22,-24,0),armR=(-94,0,0),foreR=(0,0,0),armL=(-94,0,0),foreL=(0,0,0)))),(1.6,dict(chest=(20,-22,0)))),
 pray=M((.6,dict(chest=(10,0,0),head=(16,0,0),armR=(-62,-34,0),foreR=(-60,0,0),armL=(-62,34,0),foreL=(-60,0,0))),(1,dict(chest=(12,0,0))),(1.2,dict(chest=(-14,0,0),head=(-20,0,0),armR=(-130,0,50),foreR=(-10,0,0),armL=(-130,0,-50),foreL=(-10,0,0),hip=(0,0,0,0,1.5,0))),(1.7,dict(armR=(-110,0,60),armL=(-110,0,-60)))),
 dual1=M((.6,J(D2,brace())),(1,J(D1,lunge(.7))),(1.6,D1)), dual2=M((.6,J(D1,brace())),(1,J(D2,lunge(.7))),(1.6,D2)),
 cross=M((.8,J(brace(1.4),dict(chest=(-10,0,0),armR=(-120,0,60),foreR=(-40,0,0),armL=(-120,0,-60),foreL=(-40,0,0)))),(1.1,J(lunge(),dict(chest=(30,0,0),armR=(-56,40,-24),foreR=(-4,0,0),armL=(-56,-40,24),foreL=(-4,0,0)))),(1.6,dict(chest=(28,0,0)))),
 dash_cut=M((.6,dict(chest=(44,20,0),armR=(40,0,40),armL=(40,0,-40),legL=(-50,0,0),shinL=(60,0,0),legR=(40,0,0),hip=(0,0,0,0,-5,0))),(1.1,J(D1,dict(chest=(40,-50,0),legR=(-50,0,0),shinR=(60,0,0),legL=(40,0,0)))),(1.6,dict(chest=(24,-40,0)))),
 throw=M((.8,dict(chest=(-6,50,0),armR=(-80,50,-30),foreR=(-100,0,0),armL=(-80,0,0))),(1.1,J(lunge(.7),dict(chest=(16,-46,0),armR=(-86,-40,40),foreR=(0,0,0),armL=(20,0,-30)))),(1.6,dict(chest=(12,-40,0)))),
 vanish=M((.5,dict(hip=(0,0,0,0,-9,0),chest=(46,0,0),armR=(-60,-40,0),armL=(-60,40,0),legR=(-70,0,0),shinR=(100,0,0),legL=(-60,0,0),shinL=(100,0,0))),(1.4,dict(chest=(40,0,0)))),
 pluck1=M((.5,G0),(1,G1),(1.6,G0)), pluck2=M((.5,G0),(1,G2),(1.6,G0)),
 strum=M((.6,J(G0,dict(armR=(-100,0,30),foreR=(-30,0,0),chest=(-8,14,0)))),(1.05,J(G1,lunge(.5),dict(chest=(24,-24,0),geum=(20,0,0)))),(1.6,dict(chest=(18,-18,0)))),
 flurry_pluck=M((.8,G0),*jabs(1,1.85,10,G1,G2)),
 ult_sword=M((.4,J(TH_A,brace(1.4))),(.9,dict(hip=(0,0,0,0,10,0),armR=(-186,0,10),foreR=(0,0,0),armL=(-30,0,-50),legR=(-30,0,0),shinR=(70,0,0),chest=(-10,0,0))),*jabs(1,1.5,8,SL_B,SL_A),(1.62,J(UP,dict(hip=(0,0,0,0,12,0)))),(1.72,J(DN,lunge(1.2))),(1.9,DN)),
 ult_blade=M((.5,J(SL_A,brace(1.5))),(.95,J(UP,dict(hip=(0,0,0,0,8,0)))),(1.05,J(DN,lunge(1.2))),(1.3,J(SL_A,brace())),(1.4,J(SL_B,lunge())),(1.6,J(UP,dict(hip=(0,0,0,0,12,0)))),(1.72,J(DN,lunge(1.3))),(1.92,DN)),
 ult_palm=M((.5,dict(armR=(-62,-34,0),foreR=(-60,0,0),armL=(-62,34,0),foreL=(-60,0,0),hip=(0,0,0,0,4,0))),*jabs(1,1.55,8,J(P1,lunge(.5)),J(P2,brace())),(1.65,dict(chest=(-20,0,0),armR=(-150,0,60),armL=(-150,0,-60),hip=(0,0,0,0,8,0))),(1.75,J(lunge(1.2),dict(chest=(30,0,0),armR=(-90,0,0),foreR=(0,0,0),armL=(-90,0,0),foreL=(0,0,0)))),(1.93,dict(chest=(28,0,0)))),
 ult_dagger=M((.7,dict(hip=(0,0,0,0,-8,0),chest=(46,30,0),armR=(40,0,50),armL=(40,0,-50))),*jabs(1,1.7,10,J(D1,lunge()),J(D2,lunge(.6))),(1.8,J(brace(1.4),dict(chest=(20,0,0),armR=(20,0,70),armL=(20,0,-70)))),(1.95,dict(chest=(16,0,0)))),
 ult_music=M((.8,J(G0,dict(hip=(0,0,0,0,6,0),head=(14,0,0)))),*jabs(1,1.7,12,G1,G2),(1.78,J(G0,dict(armR=(-140,0,40),armL=(-140,0,-40),chest=(-20,0,0),hip=(0,0,0,0,10,0)))),(1.86,J(G1,dict(chest=(30,0,0),geum=(24,0,0)))),(1.96,dict(chest=(26,0,0)))),
 dash=M((.4,dict(root=(34,0,0,0,-2,0),chest=(14,0,0),head=(-30,0,0),armR=(56,0,20),armL=(56,0,-20),foreR=(-6,0,0),foreL=(-6,0,0),legL=(-60,0,0),shinL=(50,0,0),legR=(44,0,0),shinR=(30,0,0))),(1.4,dict(root=(26,0,0,0,-2,0)))),
 run=dict(loop=1,len=14,b=dict(legR=[[0,-48,0,0],[7,42,0,0],[14,-48,0,0]],legL=[[0,42,0,0],[7,-48,0,0],[14,42,0,0]],shinR=[[0,12,0,0],[4,10,0,0],[10,84,0,0],[14,12,0,0]],shinL=[[0,60,0,0],[3,84,0,0],[7,12,0,0],[11,10,0,0],[14,60,0,0]],armR=[[0,34,0,16],[7,14,0,18],[14,34,0,16]],armL=[[0,14,0,-18],[7,34,0,-16],[14,14,0,-18]],foreR=[[0,-20,0,0],[14,-20,0,0]],foreL=[[0,-20,0,0],[14,-20,0,0]],chest=[[0,16,-8,0],[7,16,8,0],[14,16,-8,0]],head=[[0,-14,0,0],[14,-14,0,0]],hip=[[0,8,0,0,0,-1,0],[3,8,0,0,0,1.4,0],[7,8,0,0,0,-1,0],[10,8,0,0,0,1.4,0],[14,8,0,0,0,-1,0]])),
 jump=dict(loop=1,len=20,b=dict(legR=[[0,-40,0,0],[20,-40,0,0]],shinR=[[0,70,0,0],[20,70,0,0]],legL=[[0,16,0,0],[20,16,0,0]],shinL=[[0,26,0,0],[20,26,0,0]],armR=[[0,-20,0,40],[10,-26,0,46],[20,-20,0,40]],armL=[[0,-20,0,-40],[10,-26,0,-46],[20,-20,0,-40]],chest=[[0,8,0,0],[20,8,0,0]])),
)
