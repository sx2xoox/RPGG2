"""소리와 배경 음악을 직접 합성한다. 줄 튕기는 소리는 카플러스-스트롱, 대금은 배음과 숨소리."""
import json, os, subprocess, sys, tempfile, concurrent.futures as cf
import numpy as np
SR=44100; O=os.path.dirname(os.path.abspath(__file__))+'/../mod/src/main/resources/assets/guryong/'; rng=np.random.default_rng(5)
T=lambda s: np.arange(int(SR*s))/SR
def noise(n): return rng.uniform(-1,1,n)
def bp(x,lo,hi,soft=.25):
    f=np.fft.rfft(x); w=np.fft.rfftfreq(len(x),1/SR); g=1/(1+(lo/np.maximum(w,1))**(4/soft/4))/(1+(w/hi)**(4/soft/4)); return np.fft.irfft(f*g,len(x))
def env(t,a,d,p=1): return np.minimum(1,t/a)*np.exp(-t/d*p)
def pluck(f,s,dec=.996,bright=.5,bend=0):
    n=int(SR/f); b=bp(noise(n*4),60,2000+6000*bright)[:n]; b-=b.mean(); N=int(SR*s); y=np.zeros(N+n); y[:n]=b; k=n
    while k<N:   # 한 주기씩 묶어 계산
        m=min(n-1,N-k); p=y[k-n:k-n+m]; q=y[k-n+1:k-n+m+1]; y[k:k+m]=dec*(.5*p+.5*q); k+=m
    y=y[:N]; t=T(s)[:N]
    if bend: y=np.interp(t+bend/6.28/5*np.sin(6.28*5*t)*np.clip(t*3-.4,0,1)/100,t,y)
    return y*np.minimum(1,(s-t)*12)/max(.01,np.abs(y).max())
def flute(f,s,v=1):
    t=T(s); vib=1+.006*np.sin(6.28*5.2*t)*np.clip(t*2-.5,0,1); ph=np.cumsum(f*vib*(1-.03*np.exp(-t*18)))/SR*6.283; y=np.sin(ph)+.34*np.sin(2*ph)+.12*np.sin(3*ph)+.05*np.sin(4*ph); br=bp(noise(len(t)),f*1.5,f*5)*.35; return (y*.6+br)*np.minimum(1,t*9)*np.minimum(1,(s-t)*7)*v
def drum(f=70,s=.6,p=1): t=T(s); return np.sin(6.283*np.cumsum(f*(1+1.6*np.exp(-t*34)))/SR)*np.exp(-t*7*p)+bp(noise(len(t)),200,2600)*np.exp(-t*55)*.5
def metal(fs,s,d): t=T(s); return sum(a*np.sin(6.283*f*t+i)*np.exp(-t/d*(1+i*.35)) for i,(f,a) in enumerate(fs))*np.minimum(1,t*2000)
def gong(f,s=2.6): return metal([(f*r,a) for r,a in((1,1),(1.51,.6),(2.03,.5),(2.74,.4),(3.4,.25),(4.6,.15))],s,s*.33)
def whoosh(s,lo,hi,peak=.4,d=1):
    t=T(s); n=noise(len(t)); y=np.zeros(len(t)); k=8; q=t/s; c=np.exp(-((q-peak)/.2)**2)
    for i in range(k): f=lo*(hi/lo)**(i/(k-1)); y+=bp(n,f*.8,f*1.25)*np.exp(-((q-peak*(.5+i/k))/.17)**2)
    return y/np.abs(y).max()*d
def mix(*a):
    n=max(int(o*SR)+len(x) for o,x in a); y=np.zeros(n)
    for o,x in a: i=int(o*SR); y[i:i+len(x)]+=x
    return y
def verb(x,s=.9,w=.2):
    n=int(SR*s); ir=bp(noise(n),200,5000)*np.exp(-T(s)[:n]/s*5); m=len(x)+n; z=np.fft.irfft(np.fft.rfft(x,m)*np.fft.rfft(ir,m),m); z/=max(.001,np.abs(z).max()); y=np.zeros(m); y[:len(x)]=x/max(.001,np.abs(x).max()); return y+z*w
thud=lambda f,s=.25: drum(f,s,1.6); crack=lambda s=.09,lo=900,hi=7000: bp(noise(int(SR*s)),lo,hi)*np.exp(-T(s)[:int(SR*s)]*60)
CL=[(2310,1),(3170,.8),(4480,.6),(6120,.4)]
def growl(f,s,r=28): t=T(s); ph=np.cumsum(f*(1+.25*np.sin(6.28*1.3*t)))/SR*6.283; y=np.sign(np.sin(ph))*.4+np.sin(ph*.5); y=bp(y+noise(len(t))*.7,f*.7,f*9)*(.65+.35*np.sin(6.28*r*t)); return y*np.minimum(1,t*10)*np.minimum(1,(s-t)*5)
SFX={
 'swing':lambda:whoosh(.22,900,5200,.4),'swing2':lambda:whoosh(.2,1200,6400,.35),'swing_heavy':lambda:whoosh(.42,260,2600,.45),'swing_fast':lambda:whoosh(.14,1700,8000,.35),'fist':lambda:whoosh(.18,300,2200,.35),
 'hit':lambda:mix((0,thud(120)*.9),(0,crack()*1.4),(.008,whoosh(.12,1500,7000,.1,.35))),'hit_blade':lambda:mix((0,thud(105)*.7),(0,crack(.07,2200,9500)*1.6),(.012,crack(.12,1200,5200)*.7)),'hit_heavy':lambda:mix((0,drum(58,.5,1.2)*1.2),(0,crack(.14,500,5000)*1.5),(.03,crack(.18,300,2400)*.6)),'hit_crit':lambda:mix((0,drum(66,.45)*1.1),(0,crack(.1,1800,9000)*1.7),(.01,metal([(1960,.35),(3920,.2),(5230,.12)],.4,.09))),
 'block':lambda:mix((0,metal([(820,1),(1370,.7),(2210,.4)],.35,.06)),(0,thud(150)*.6)),'parry':lambda:verb(mix((0,metal(CL,.9,.2)),(0,crack(.05,3000,9000))),.7,.12),'dash':lambda:whoosh(.26,380,3000,.3),'airjump':lambda:whoosh(.3,500,3600,.6),'evade':lambda:mix((0,whoosh(.3,700,4200,.3)),(.03,metal([(1318,.25),(1976,.2)],.5,.14))),
 'boom':lambda:mix((0,drum(44,.9,.8)*1.3),(0,bp(noise(int(SR*.8)),60,900)*np.exp(-T(.8)*7))),'fire':lambda:bp(noise(int(SR*.6)),180,2600)*env(T(.6),.05,.18)*(1+.6*np.sin(6.28*17*T(.6))),'lotus':lambda:verb(mix((0,metal([(523,.6),(784,.4),(1046,.3)],1,.3)),(0,thud(90)*.8)),.9,.25),'heal':lambda:verb(mix(*[(i*.09,metal([(f,.6),(f*2,.25)],.8,.25)) for i,f in enumerate((523,659,784,1046))]),.8,.25),'smoke':lambda:whoosh(.5,150,1500,.25),
 'pluck1':lambda:pluck(220,1.0,.994),'pluck2':lambda:pluck(293.7,1.0,.994),'pluck3':lambda:pluck(330,1.0,.994),'pluck4':lambda:pluck(440,.9,.993),'strum':lambda:verb(mix(*[(i*.035,pluck(f,1.2,.995)*.6) for i,f in enumerate((110,165,220,293.7,330))]),.7,.18),
 'warn':lambda:mix((0,metal([(660,.5),(990,.3)],.3,.08)),(.0,thud(180,.12)*.3)),'break':lambda:verb(mix((0,gong(180,1.6)),(0,crack(.2,1500,8000)*1.4)),.8,.2),'hurt':lambda:mix((0,thud(85,.3)*1.2),(0,crack(.12,400,2600)*.9)),'down':lambda:mix((0,drum(50,.8,.8)),(.35,drum(46,.8,.8)*.8)),
 'gather':lambda:mix((0,crack(.12,700,3600)),(.1,crack(.1,1200,5000)*.7)),'mine':lambda:mix((0,metal([(1480,.6),(2660,.4)],.25,.05)),(0,thud(170,.12))),'cast_line':lambda:whoosh(.4,1200,4800,.3,.6),'bite':lambda:mix((0,bp(noise(int(SR*.3)),300,1800)*env(T(.3),.01,.07)),(.05,metal([(1046,.5)],.3,.08))),'eat':lambda:mix(*[(i*.11,crack(.07,500,2600)) for i in range(3)]),
 'loot':lambda:mix((0,pluck(587.3,.5,.985)*.7),(.06,pluck(880,.5,.985)*.6)),'loot_rare':lambda:verb(mix((0,pluck(440,1.0,.994)),(.09,pluck(587.3,1.0,.994)),(.18,pluck(880,1.2,.994))),.9,.25),'coin':lambda:mix((0,metal([(3140,.6),(4710,.4)],.22,.05)),(.05,metal([(3520,.6),(5280,.4)],.25,.06))),'forge':lambda:verb(mix((0,metal([(990,.8),(1740,.6),(2900,.4)],.6,.13)),(0,thud(140)*.8),(.22,metal([(990,.8),(1740,.6),(2900,.4)],.6,.13)*.8)),.5,.12),
 'click':lambda:mix((0,metal([(1240,.7),(1980,.3)],.08,.014)),(0,crack(.02,800,4000)*.4)),'page':lambda:whoosh(.24,1400,6000,.3,.5)*(1+.4*np.sin(6.28*31*T(.24))),'open':lambda:mix((0,whoosh(.3,900,4600,.3,.5)),(.02,thud(200,.1)*.4)),'levelup':lambda:verb(mix((0,gong(196)*.6),*[(i*.12,pluck(f,1.6,.995)*.7) for i,f in enumerate((293.7,330,440,587.3,659.3))]),1.4,.3),'quest':lambda:verb(mix((0,drum(80,.5)*.6),*[(i*.14,pluck(f,1.3,.995)*.7) for i,f in enumerate((293.7,440,587.3))]),1.1,.25),'region':lambda:verb(gong(130,3)*.8,1.4,.25),
 'beast':lambda:growl(105,.8),'beast_small':lambda:growl(210,.45,36),'ghost':lambda:verb(flute(311,.9,.7)*np.linspace(1,.3,int(SR*.9))+whoosh(.9,300,1800,.4,.4),1,.35),'bug':lambda:bp(noise(int(SR*.4)),2500,8000)*(np.sin(6.28*44*T(.4))>0)*env(T(.4),.03,.16),'stone':lambda:mix(*[(i*.05,crack(.16,120,1300)*(1-i*.15)) for i in range(4)]),'wet':lambda:bp(noise(int(SR*.4)),120,900)*env(T(.4),.05,.12)*(1+np.sin(6.28*13*T(.4))),'man':lambda:growl(150,.22,60)*.8,'roar':lambda:verb(mix((0,growl(62,1.7,21)),(0,growl(93,1.6,33)*.7)),1.2,.3)}
A3=220.; NOTE={'라':0,'도':3,'레':5,'미':7,'솔':10}
def hz(n,o=0): return A3*2**((NOTE[n]+12*o)/12)
def tune(bpm,mel,bass,fl=(),dr=(),loops=2):
    """mel: 'rest는 ·, 음 뒤 숫자는 박, 위첨자 ' 는 한 옥타브 위'."""
    b=60/bpm; parts=[]; L=0
    def lay(s,play,off):
        t=off
        for w in s.split():
            n=w[0]; o=w.count("'")-w.count(','); d=float(''.join(c for c in w[1:] if c.isdigit() or c=='.') or 1)
            if n in NOTE: parts.append((t*b,play(hz(n,o),d*b)))
            t+=d
        return t-off
    for k in range(loops):
        e=max(lay(mel,lambda f,d:pluck(f,min(3.2,d+1.4),.9965,.42,1.1)*.55,L),lay(bass,lambda f,d:pluck(f/2,min(3.6,d+1.8),.9975,.25)*.5,L))
        if fl and k%2==fl[1]: lay(fl[0],lambda f,d:flute(f,d*1.04,.26),L)
        for bt,f,v,*_ in dr:
            for q in np.arange(bt,e,dr[0][3] if len(dr[0])>3 else 4): parts.append(((L+q)*b,drum(f,.7)*v))
        L+=e
    return verb(mix(*[(o+.02*rng.random(),x) for o,x in parts]),1.9,.22)
MUS={
 'field':lambda:tune(66,"라1 도1 레2 미1.5 레.5 도2 레1 미1 솔2 미1 레1 도1 라1 도2 레1 도1 라4 미1 솔1 라'2 솔1 미1 레2 도1 레.5 도.5 라2 솔,2 라6 ·2","라,4 레,4 라,4 미,4 라,4 레,4 미,4 라,4 라,4 라,4",("·8 미4 레2 도2 라6 ·2 라'4 솔2 미2 레3 도1 라4",1)),
 'town':lambda:tune(88,"레1 미1 솔1 미1 레1 도1 레2 미1 솔1 라'1 솔1 미4 라'1 솔1 미1 레1 도1 레1 미2 레1 도1 라1 도1 레4 솔1 라'1 도'1 라'1 솔1 미1 솔2 미1 레1 도1 라1 도4 레1 레1 미1 솔1 미1 레1 도1 라1 솔,1 라1 도1 라1 레4","레,2 라,2 레,2 라,2 도,2 솔,2 미,4 라,2 미,2 도,2 솔,2 레,2 라,2 레,4 솔,2 레,2 도,2 솔,2 라,2 미,2 도,4 레,2 라,2 도,2 라,2 솔,2 라,2 레,4",("·16 라'3 솔1 미2 레2 도3 라1 도4",1),((0,78,.35,4),(2.5,110,.2),(3,110,.2))),
 'danger':lambda:tune(58,"라,3 ·1 도3 라,1 솔,4 ·4 라,2 도1 레1 도3 ·1 미4 레2 도2 라,6 ·2","라,8 솔,8 라,8 도,8 라,8",("·4 미6 레2 도4 라8 ·4 솔4",0),((0,48,.5,8),(1.5,48,.3),(5,55,.25))),
 'boss':lambda:tune(126,"라1 라.5 도.5 레1 미1 레.5 도.5 라1 솔,1 라1 라1 도.5 레.5 미1 솔1 미1 레1 도1 라1 라'1 솔.5 미.5 솔1 미1 레.5 도.5 레1 미2 레1 도1 레.5 도.5 라1 솔,1 라1 라4","라,1 라,1 ·1 라,1 라,1 라,1 솔,1 솔,1 라,1 라,1 ·1 라,1 도,1 도,1 솔,1 솔,1 라,1 라,1 ·1 라,1 레,1 레,1 미,1 미,1 도,1 도,1 솔,1 솔,1 라,1 라,1 라,1 라,1",("미4 레2 도2 라6 ·2 라'4 솔2 미2 레4 라4",1),((0,62,.8,4),(1,95,.35),(1.5,95,.3),(2,62,.7),(3,95,.4),(3.5,95,.35)),3)}
def save(name,y,mus):
    y=y/np.abs(y).max()*(.6 if mus else .8); y[-min(len(y),40000 if mus else 900):]*=np.linspace(1,0,min(len(y),40000 if mus else 900)); f=tempfile.mktemp('.raw'); (y*32000).astype('<i2').tofile(f); p=O+'sounds/'+name+'.ogg'; os.makedirs(os.path.dirname(p),exist_ok=True)
    subprocess.run(['ffmpeg','-y','-loglevel','error','-f','s16le','-ar',str(SR),'-ac','1','-i',f,'-c:a','libvorbis','-q:a','4' if mus else '3','-bitexact',p],check=True); os.remove(f); return name,len(y)/SR
if __name__=='__main__':
    js={k:{'sounds':['guryong:'+k]} for k in SFX}; js.update({'music.'+k:{'sounds':[{'name':'guryong:music/'+k,'stream':True}]} for k in MUS}); json.dump(js,open(O+'sounds.json','w'),indent=0)
    for k,f in SFX.items(): save(k,f(),False)
    for k,f in MUS.items(): print(save('music/'+k,f(),True))
    print('소리',len(SFX))
