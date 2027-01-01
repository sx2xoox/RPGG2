"""지역 곡과 환경음. gen_sound.py의 악기에 해금·편경·목탁·생황을 더해 쓴다. 혼자 돌리면 이것만 다시 만든다."""
import concurrent.futures as cf, json, sys, zlib
import gen_sound as G
from gen_sound import *
def haegeum(f,d):
    s=d+.12; t=T(s); sl=1-.055*np.exp(-t*14); vib=1+.011*np.sin(6.28*5.6*t)*np.clip(t*2.4-.5,0,1); ph=np.cumsum(f*sl*vib)/SR*6.283
    y=sum(np.sin(k*ph)/k**1.05*(1.5 if 700<k*f<1700 else 1) for k in range(1,12)); return (y*.5+bp(noise(len(t)),1500,6000)*.06)*np.minimum(1,t*11)*np.minimum(1,(s-t)*9)*(.8+.2*np.sin(6.28*.5*t+1))
def chime(f,d): return metal([(f*2,.55),(f*5.42,.16),(f*8.9,.06)],min(3.4,d+2),.9)
def saeng(f,d): s=d+.3; t=T(s); return sum(np.sin(6.283*f*m*t*(1+.0015*i))*a for i,(m,a) in enumerate(((1,.5),(1.5,.3),(2,.34),(3,.1),(4,.06))))*np.minimum(1,t*2.2)*np.minimum(1,(s-t)*3)*(1+.1*np.sin(6.28*3.1*t))
def wood(f,d): t=T(.22); return (np.sin(6.283*f*3*t)+.5*np.sin(6.283*f*7.1*t))*np.exp(-t*42)
def jing(f,d): return gong(f/2,3.4)
I={'가야금':lambda f,d:pluck(f,min(3.2,d+1.4),.9965,.42,1.1),'거문고':lambda f,d:pluck(f/2,min(3.6,d+1.8),.9975,.25),'대금':flute,'해금':haegeum,'편경':chime,'생황':saeng,'목탁':wood,'징':jing,'북':lambda f,d:drum(f/3.4,.8),'장구':lambda f,d:drum(f/1.9,.35,1.5)}
def piece(bpm,tr,loops=2,room=1.9,wet=.24):
    """tr: (악기, 악보, 크기, 나오는 회차들)."""
    b=60/bpm; parts=[]; L=0; rng=np.random.default_rng(zlib.crc32(tr[0][1].encode())); P=[]
    for n,s,v,when in tr:
        t=0; ev=[]
        for w in s.split():
            d=float(''.join(x for x in w[1:] if x.isdigit() or x=='.') or 1)
            if w[0] in NOTE: ev.append((t,w[0],w.count("'")-w.count(','),d))
            t+=d
        P.append((n,ev,-(-t//4)*4,v,when))      # 마디를 네 박으로 채운다
    E=max(p[2] for p in P)
    for k in range(loops):
        for n,ev,t,v,when in P:
            c={}
            if k not in when: continue
            for r in range(int(-(-E//t))):       # 짧은 반주는 되풀이한다
                for q,a,o,d in ev:
                    if r*t+q>=E: break
                    if (a,o,d) not in c: y=I[n](hz(a,o),d*b); c[a,o,d]=y/max(.01,np.abs(y).max())
                    parts.append(((L+r*t+q)*b+.022*rng.random(),c[a,o,d]*v*(.88+.24*rng.random())))
        L+=E
    return verb(mix(*parts),room,wet)
MUS={
 # 대숲: 대금이 이끌고 가야금이 잔물결처럼 받친다
 'jukrim':lambda:piece(70,[('대금',"라6 도2 레4 미4 솔3 미1 레4 도2 라2 ·4 미'.5 레'.5 도'1 라'4 솔2 미6 레2 도2 라4 ·4",.5,(0,1)),('가야금',"라,1 미1 라1 미1 라,1 미1 도'1 미1 레,1 라1 레1 라1 도1 솔1 미1 솔1 솔,1 레1 솔1 레1 라,1 미1 라1 도1 라,1 미1 라1 미1 도1 솔1 미1 솔1 레1 라1 레'1 라1 라,1 미1 라1 미1 라,2 미2",.34,(0,1)),('거문고',"라,8 레8 솔,8 라,8 레8 라,4",.4,(1,))]),
 # 단풍 골짜기: 빠르고 마른 산길
 'hongyeop':lambda:piece(104,[('해금',"라3 도1 레3 미1 솔2 미2 레4 도1.5 레.5 미2 레1 도1 라6 ·2 라'3 솔1 미3 레1 미2 솔2 라'4 솔1 미1 레2 도1 레1 라6 ·2",.38,(1,)),('가야금',"라1 미1 도'1 미1 레1 라'1 미1 라'1 솔1 레'1 미1 라'1 레1 라1 레1 미1 도1 솔1 미1 솔1 레1 라1 도1 미1 라,1 미1 라1 미1 라2 ·2 라1 미1 라'1 미1 솔1 미1 레1 미1 미1 라'1 솔1 도'1 라'1 미1 도1 미1 솔1 미1 레1 도1 레1 도1 라1 미1 라,1 미1 라1 미1 라2 ·2",.42,(0,1)),('거문고',"라,4 레4 솔,4 레4 도4 레4 라,8 라,4 솔,4 미,4 라,4 도4 레4 라,8",.42,(0,1)),('장구',"라2 미1 미1 "*16,.13,(1,))]),
 # 늪: 음이 드문드문 가라앉는다
 'unmong':lambda:piece(52,[('생황',"라,8 솔,8 라,8 도8 레8 라,8",.3,(0,1)),('거문고',"라,3 도1 ·4 솔,3 라,1 ·4 미3 레1 ·4 도2 라,2 ·4 레3 미1 솔4 미2 레2 라,4",.46,(0,1)),('대금',"·8 미6 레2 ·4 도2 라2 ·8 솔4 미4 라8",.3,(1,)),('편경',"·6 미2 ·6 라2 ·6 솔2 ·6 미2 ·6 레2 ·6 라2",.1,(0,1))]),
 # 폐사: 목탁과 범종
 'muyeong':lambda:piece(56,[('징',"라12 ·4 라12 ·4",.3,(0,1)),('목탁',"라1 라1 라1 라.5 라.5 ·4 ·8 라1 라1 라1 라.5 라.5 ·4 ·8",.11,(0,1)),('생황',"라8 미8 레8 라8",.2,(0,1)),('대금',"·4 라'4 솔2 미6 레4 미2 도2 라8",.36,(1,)),('가야금',"·2 라2 미4 ·2 솔2 레4 ·2 레2 라4 ·2 도2 라4",.34,(0,1))],3),
 # 눈 고개: 편경과 높은 대금, 넓은 빈자리
 'bukseol':lambda:piece(60,[('편경',"라4 미'4 레'4 도'2 라2 솔4 도'4 라8 ·4 레'4 미'4 솔'2 미'2 레'4 도'4 라8",.2,(0,1)),('생황',"라,8 레8 솔,8 라,8 라,8 도8 레8 라,8",.24,(0,1)),('대금',"·16 라'6 솔2 미8 ·4 솔4 라'6 도'2 라'12 ·4",.32,(1,)),('거문고',"라,8 레8 솔,8 라,8 라,8 도8 레8 라,8",.36,(0,1))]),
 # 불 끓는 못: 낮은 북과 해금의 긴 소리
 'heukryong':lambda:piece(76,[('북',"라,3 라,1 ·2 라,2 "*8,.42,(0,1)),('거문고',"라,,2 라,1 라,1 솔,2 라,2 라,,2 라,1 도1 레2 도2 라,,2 라,1 라,1 솔,2 미,2 솔,2 라,2 라,,4 라,,2 라,1 라,1 도2 레2 미2 레1 도1 라,4 솔,2 솔,1 라,1 도2 솔,2 라,,8",.5,(0,1)),('해금',"·16 미8 레4 도4 라6 도2 레4 솔4 미8 라8",.34,(1,)),('징',"라,16 ·16 라,16 ·16",.24,(0,1))]),
 # 탑골: 탑을 올려다보는 느린 오름
 'tapgol':lambda:piece(64,[('가야금',"라,1 미,1 라,1 도1 미2 ·2 솔,1 레1 솔1 라1 도'2 ·2 도1 솔1 도'1 레'1 미'2 레'2 라1 도'1 라1 미1 라,4",.46,(0,1)),('생황',"라,8 솔,8 도8 라,8",.24,(0,1)),('대금',"미'6 레'2 도'4 레'2 미'2 솔'6 미'2 라'8",.26,(1,)),('편경',"·7 라'1 ·7 솔'1 ·7 도'1 ·7 미'1",.1,(0,1)),('목탁',"라4 라4 "*4,.06,(1,2))],3),
 # 큰 성: 북적이는 저자
 'nakan':lambda:piece(108,[('해금',"레1 미1 솔1 라'1 솔2 미1 솔1 라'1 도'1 라'1 솔1 미2 레2 도1 레1 미1 솔1 미1 레1 도1 라1 도2 레2 레4 라'1 솔1 미1 솔1 라'2 도'2 레'1 도'1 라'1 솔1 라'4 솔1 미1 레1 미1 솔1 미1 레1 도1 레3 도1 레4",.34,(1,2)),('가야금',"레1 라1 레'1 라1 솔1 레'1 미1 라1 라1 미1 라1 미1 레1 라1 레'1 라1 도1 솔1 도'1 솔1 미1 라1 도'1 라1 솔1 레1 솔1 레1 레1 라1 레'2 라1 미1 라1 도'1 레1 라1 레'1 라1 도1 솔1 도'1 솔1 라1 미1 라2 솔1 레1 솔1 레1 도1 솔1 미1 솔1 레1 라1 레'1 라1 레2 ·2",.44,(0,1,2)),('거문고',"레,4 솔,4 라,4 레,4 도4 라,4 솔,4 레,4 라,4 레,4 도4 라,4 솔,4 도4 레,4 레,4",.42,(0,1,2)),('장구',"라2 미1 라.5 미.5 라1 미1 라1 미1 "*8,.16,(0,1,2))],3),
 # 밤길: 거문고 한 대
 'night':lambda:piece(54,[('거문고',"라,3 도1 레4 미3 레1 도4 라,2 솔,2 라,4 ·4 도4 레3 미1 솔4 미2 레2 도4 라,2 도2 라,,4 ·8",.52,(0,1)),('대금',"·12 미'4 레'2 도'2 라'4 ·12 솔4 라'8 ·8",.2,(1,)),('생황',"라,,8 레,8 솔,,8 라,,8 도,8 라,,8 라,,8",.14,(0,1))]),
 # 귀문혈: 구덩이 가장자리
 'gwihyeol':lambda:piece(50,[('징',"미,16 ·16",.26,(0,1,2)),('생황',"라,,8 미,,8 솔,,8 라,,8",.3,(0,1,2)),('해금',"·8 라4 도2 라2 ·4 솔,4 라,8",.24,(1,)),('거문고',"라,,6 도,2 ·8 미,,6 솔,,2 라,,8",.44,(0,1,2))],3),
 # 마지막 막
 'boss2':lambda:piece(144,[('해금',"라'2 라'1 솔1 미2 솔2 라'2 도'1 라'1 솔2 미2 레2 미1 솔1 라'2 솔1 미1 레1 미1 도1 레1 라4 미'2 레'1 도'1 라'2 도'2 레'1 도'1 라'1 솔1 라'4 솔1 라'1 솔1 미1 레1 미1 도1 레1 라2 솔,1 라1 라4",.36,(0,1,2)),('가야금',"라1 라'1 라1 미1 라1 도'1 라1 미1 라1 라'1 라1 솔1 미1 라'1 미1 솔1 레1 라'1 레1 솔1 미1 라'1 미1 솔1 레1 솔1 레1 미1 라1 미1 라1 미1 "*2,.4,(0,1,2)),('거문고',"라,1 라,.5 라,.5 라,1 솔,1 라,1 라,.5 라,.5 도1 레1 라,1 라,.5 라,.5 라,1 솔,1 미,1 미,.5 미,.5 솔,1 솔,1 레1 레.5 레.5 레1 도1 미1 미.5 미.5 레1 도1 레1 레.5 레.5 도1 솔,1 라,1 라,.5 라,.5 라,1 라,1 "*2,.5,(0,1,2)),('북',"라,1 ·1 미,.5 미,.5 라,1 라,1 ·.5 라,.5 미,1 미,1 "*8,.5,(0,1,2)),('징',"라,32 라,32",.22,(0,1,2))],3,1.4,.18)}
# ── 환경음: 이음매 없이 도는 20초 ──
N=int(SR*23)
def sway(lo,hi,seed):
    r=np.random.default_rng(seed); t=np.arange(N)/SR; y=sum(np.sin(6.283*t*f+r.uniform(0,6.28)) for f in(.07,.13,.21,.34)); y=(y-y.min())/(y.max()-y.min()); return lo+(hi-lo)*y
def bed(lo,hi,a=.4,b=1,seed=1): return bp(noise(N),lo,hi)*sway(a,b,seed)
def sow(y,n,f,seed,gap=.3):
    r=np.random.default_rng(seed); last=-9
    for s in np.sort(r.uniform(.2,20,n)):
        if s-last<gap: continue
        x=f(r)*r.uniform(.4,1); i=int(s*SR); x=x[:N-i]; y[i:i+len(x)]+=x; last=s
    return y
def bird(r):
    k=r.integers(2,6); f=r.uniform(2300,4200); out=[]
    for i in range(k): d=r.uniform(.05,.13); t=T(d); out.append((i*r.uniform(.11,.17),np.sin(6.283*np.cumsum(f*(1+r.uniform(-.22,.3)*t/d+.03*np.sin(6.28*38*t)))/SR)*np.sin(np.pi*t/d)**1.5))
    return mix(*out)
def cricket(f,rate,amp,seed): t=np.arange(N)/SR; g=(np.sin(6.283*rate*t)>.1)*(np.sin(6.283*.43*t+seed)>-.35); g=np.convolve(g.astype(float),np.ones(160)/160,'same'); return np.sin(6.283*f*t)*g*amp*sway(.4,1,int(seed*10))
def frog(r): f=r.uniform(190,420); return mix(*[(i*.16,np.sin(6.283*f*T(.11))*(.5+.5*np.sin(6.283*46*T(.11)))*np.sin(np.pi*T(.11)/.11)) for i in range(r.integers(2,5))])
def drip(r): f=r.uniform(900,1900); t=T(.16); return verb(np.sin(6.283*np.cumsum(f*(1+.5*t/.16))/SR)*np.exp(-t*34),1.4,.5)
def pop(r): return crack(r.uniform(.02,.07),700,5200)*r.uniform(.4,1)
def bell(r): return metal([(r.choice([1568,1760,2093]),.6),(4210,.15)],1.6,.45)
def tink(r): return metal([(1180,.5),(2510,.3)],.3,.06)
def owl(r): return mix((0,flute(330,.35)),(.5,flute(330,.22)),(.78,flute(311,.7)))
AMB={'wind':lambda:bed(120,900,.3,1,2),'bamboo':lambda:sow(bed(160,1000,.3,.8,3)+bed(2200,7500,.02,.3,4),16,lambda r:metal([(r.uniform(420,760),.5),(1480,.15)],.2,.03)*.28,5,.5),'birds':lambda:sow(bed(140,800,.15,.45,6),15,lambda r:bird(r)*.22,7,.7),
 'insects':lambda:bed(120,600,.1,.3,8)+cricket(4300,17,.05,1)+cricket(3650,11,.04,2.4),'swamp':lambda:sow(bed(90,500,.3,.6,9)+cricket(5100,23,.03,3),16,lambda r:frog(r)*.2,10,.6),'snow':lambda:bed(260,1700,.1,1,11)+bed(90,300,.3,.8,12)*.7,'ember':lambda:sow(bed(40,210,.6,1,13)*1.5,70,lambda r:pop(r)*.5,14,.05),
 'cave':lambda:sow(bed(50,260,.4,.8,15),9,lambda r:drip(r)*.4,16,1.1),'temple':lambda:sow(bed(130,800,.2,.7,17),8,lambda r:bell(r)*.16,18,1.2),'market':lambda:sow(sow(bed(180,900,.35,.6,19)*(.7+.3*np.sin(6.28*3.3*np.arange(N)/SR)),9,lambda r:tink(r)*.12,20,.8),9,lambda r:bird(r)*.07,21,1),'nightwood':lambda:sow(bed(120,700,.2,.5,22)+cricket(3900,13,.035,4),3,lambda r:owl(r)*.16,23,4)}
ONE={'enter':lambda:verb(mix((0,gong(62,3.2)),*[(i*.085,drum(58+i*2,.5)*(.25+i*.07)) for i in range(9)],(.82,drum(44,1.1,.7)*1.5),(.82,haegeum(220,.9)*.25)),1.6,.3),'fell':lambda:verb(mix((0,drum(40,1.2,.7)*1.5),(0,crack(.2,300,3000)*1.2),(.05,gong(98,3.4)*.9),*[(.5+i*.05,pluck(f,2.2,.996)*.55) for i,f in enumerate((110,165,220,330,440))],(1.25,drum(40,1,.7)*.8)),1.9,.34),'wisp':lambda:verb(mix((0,metal([(880,.4),(1320,.25),(2637,.1)],1.1,.3)),(.12,metal([(1174,.3),(1760,.15)],1,.3))),1.4,.4),'good':lambda:verb(mix(*[(i*.13,pluck(f,1.4,.995)*.7) for i,f in enumerate((220,293.7,330,440))],(.52,drum(80,.5)*.5)),1.2,.25)}
def loop(y):
    c=int(SR*2.5); n=int(SR*20); z=y[:n].copy(); q=np.linspace(0,1,c); z[:c]=y[:c]*np.sqrt(q)+y[n:n+c]*np.sqrt(1-q); return z
def save_loop(k,y):
    y=loop(y); y=y/np.abs(y).max()*.6; f=tempfile.mktemp('.raw'); (y*32000).astype('<i2').tofile(f); p=O+'sounds/amb/'+k+'.ogg'; os.makedirs(os.path.dirname(p),exist_ok=True)
    subprocess.run(['ffmpeg','-y','-loglevel','error','-f','s16le','-ar',str(SR),'-ac','1','-i',f,'-c:a','libvorbis','-q:a','2','-bitexact',p],check=True); os.remove(f); return k,float(np.sqrt((y**2).mean()))
def job(a):
    kind,k=a; G.rng=np.random.default_rng(zlib.crc32(k.encode())); return save('music/'+k,MUS[k](),True) if kind=='m' else save(k,ONE[k](),False) if kind=='o' else save_loop(k,AMB[k]())
if __name__=='__main__':
    want=sys.argv[1:]; js=json.load(open(O+'sounds.json')); js.update({'music.'+k:{'sounds':[{'name':'guryong:music/'+k,'stream':True}]} for k in MUS}); js.update({'amb.'+k:{'sounds':[{'name':'guryong:amb/'+k,'stream':True}]} for k in AMB}); js.update({k:{'sounds':['guryong:'+k]} for k in ONE}); json.dump(js,open(O+'sounds.json','w'),indent=0)
    with cf.ProcessPoolExecutor(3) as ex:
        for r in ex.map(job,[a for a in [('m',k) for k in MUS]+[('a',k) for k in AMB]+[('o',k) for k in ONE] if not want or a[1] in want]): print(r,flush=True)
