"""화면(한지·먹·낙관), 무공 그림, 물건 그림, 글꼴을 만든다."""
import json, math, os, random, re, sys
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
R=os.path.dirname(os.path.abspath(__file__)); A=R+'/../mod/src/main/resources/assets/guryong/'; J=R+'/../mod/src/main/java/kr/guryong/core/'
def out(im,p,blur=True):
    f=A+'textures/'+p+'.png'; os.makedirs(os.path.dirname(f),exist_ok=True); im.save(f)
    if blur: open(f+'.mcmeta','w').write('{"texture":{"blur":true,"clamp":true}}')
def wave(n,seed,oct=((1,1.0),(2,.5),(5,.25))):
    """이음매가 없는 부드러운 물결."""
    r=random.Random(seed); t=np.arange(n)/n*2*math.pi; y=np.zeros(n)
    for k,a in oct: y+=a*np.sin(k*t+r.random()*6.28)
    return y/sum(a for _,a in oct)
def smooth(a,r): return np.asarray(Image.fromarray((np.clip(a,0,1)*255).astype('uint8')).filter(ImageFilter.GaussianBlur(r)))/255.
def stroke(w,h,seed,dry=.35,pad=.16,ends=.04):
    """붓으로 한 번 그은 획. 끝으로 갈수록 갈라진다."""
    x=np.linspace(0,1,w); y=np.linspace(-1,1,h)[:,None]; top=1-pad+pad*wave(w,seed); bot=1-pad+pad*wave(w,seed+1)
    edge=np.where(y<0,-y/top,y/bot); a=np.clip((1-edge)*h*.22,0,1); a*=np.clip(x/ends,0,1)**.5
    r=random.Random(seed+2); s=np.zeros((h,w))
    for i in range(int(h*.5)):
        yy=r.randrange(h); st=1-dry*(.35+.65*r.random()); s[max(0,yy-1):yy+1+r.randrange(2)]+=np.clip((x-st)/.12,0,1)
    a=a*np.clip(1-s,0,1); return smooth(a,.7)
def mask(a,c=(255,255,255)):
    im=np.zeros(a.shape+(4,),'uint8'); im[...,:3]=c; im[...,3]=(np.clip(a,0,1)*255).astype('uint8'); return Image.fromarray(im)
def panel(name,base,edge,ink,size=192,alpha=1,seed=3,rag=.02):
    """아홉 조각으로 늘려 쓰는 종이. 가장자리가 살짝 울고, 안쪽에 먹선 한 줄."""
    n=size; yy,xx=np.mgrid[0:n,0:n]/(n-1); w=[wave(n,seed+i)*rag for i in range(4)]
    d=np.minimum.reduce([xx-w[0][:,None]*1-rag,1-xx-w[1][:,None]-rag,yy-w[2][None,:]-rag,1-yy-w[3][None,:]-rag]); a=np.clip(d*n/1.5+1,0,1)
    im=np.zeros((n,n,4)); im[...,:3]=base; k=np.clip(1-d/.10,0,1)**2*.55; im[...,:3]=im[...,:3]*(1-k[...,None])+np.array(edge)*k[...,None]
    im[...,3]=a*255*alpha; I=Image.fromarray(im.astype('uint8')); D=ImageDraw.Draw(I)
    if ink:
        m=14; D.rectangle((m,m,n-1-m,n-1-m),outline=ink+(210,),width=2); D.rectangle((m+5,m+5,n-6-m,n-6-m),outline=ink+(70,),width=1)
        for cx,cy in((m,m),(n-1-m,m),(m,n-1-m),(n-1-m,n-1-m)): D.rectangle((cx-3,cy-3,cx+3,cy+3),fill=ink+(230,))
    out(I,'ui/'+name)
def fibers(n=512,seed=9):
    """한지 결: 긴 섬유 몇 가닥만 아주 옅게."""
    im=Image.new('RGBA',(n,n),(0,0,0,0)); r=random.Random(seed)
    for i in range(70):
        x,y=r.random()*n,r.random()*n; t=r.random()*6.28; pts=[]
        for k in range(26): pts.append((x,y)); x+=math.cos(t)*5; y+=math.sin(t)*5; t+=(r.random()-.5)*.35
        c=(255,250,232,46) if i%2 else (120,96,60,30)
        for ox in(-n,0,n):
            for oy in(-n,0,n): L=Image.new('RGBA',(1,1)); ImageDraw.Draw(im).line([(a+ox,b+oy) for a,b in pts],fill=c,width=2)
    out(im.filter(ImageFilter.GaussianBlur(.6)),'ui/fiber')
def seal(name,txt,n=128,c=(168,46,36)):
    im=Image.new('RGBA',(n,n),(0,0,0,0)); D=ImageDraw.Draw(im); D.rounded_rectangle((4,4,n-5,n-5),10,fill=c+(255,)); D.rounded_rectangle((11,11,n-12,n-12),6,outline=(244,232,206,255),width=4)
    f=ImageFont.truetype(R+'/fonts/ukai_subset.ttf',int(n*(.40 if len(txt)>1 else .74)))
    if len(txt)==4: pos=[(1,0),(1,1),(0,0),(0,1)]; k=.40
    elif len(txt)==2: pos=[(.5,0),(.5,1)]; k=.40
    else: pos=[(.5,.5)]; k=0
    for ch,(px,py) in zip(txt,pos): cx,cy=(n*(.30+px*.40),n*(.30+py*.40)) if len(txt)>1 else (n/2,n/2); D.text((cx,cy),ch,font=f,fill=(248,238,214,255),anchor='mm')
    out(im,'ui/'+name)
def glyphs():
    from fontTools.ttLib import TTFont; f=TTFont(R+'/fonts/ukai_subset.ttf'); return set(map(chr,f.getBestCmap()))
def ui():
    panel('paper',(236,224,196),(176,146,98),(52,42,34),seed=3); panel('paper_low',(226,212,180),(186,160,114),None,seed=11,rag=.012); panel('ink',(30,28,27),(12,11,11),(150,128,88),seed=5,alpha=.93); panel('ink_soft',(22,21,21),(8,8,8),None,seed=17,alpha=.72); panel('btn',(58,50,43),(26,22,19),None,seed=23,rag=.03); panel('slot',(206,190,156),(120,98,66),None,seed=29,rag=.03); panel('slot_dark',(40,36,33),(14,13,12),None,seed=31,rag=.03); fibers()
    out(mask(stroke(768,72,41,.22,.12)),'ui/brush'); out(mask(stroke(768,24,47,.5,.5)),'ui/line'); out(mask(stroke(512,160,53,.5,.2)),'ui/wash')
    n=192; yy,xx=np.mgrid[0:n,0:n]-n/2+.5; r=np.hypot(xx,yy)/(n/2); t=(np.arctan2(yy,xx)+math.pi)/(2*math.pi); w=wave(720,61); rr=.86+.02*w[(t*719).astype(int)]; th=.035+.075*((t+.28)%1)
    out(mask(smooth(np.clip((th-np.abs(r-rr))*n*.4,0,1),.7)),'ui/enso'); out(mask(np.clip((.86-r)*n*.5,0,1)),'ui/disc'); out(mask(np.clip(1-r,0,1)**1.6),'ui/soft')
    m=Image.new('L',(128,128),0); D=ImageDraw.Draw(m); D.polygon([(64,8),(112,56),(80,56),(80,120),(48,120),(48,56),(16,56)],fill=255); out(mask(np.asarray(m.filter(ImageFilter.GaussianBlur(1)))/255.),'ui/arrow')
    D=ImageDraw.Draw(m); D.rectangle((0,0,128,128),fill=0); D.polygon([(64,10),(118,64),(64,118),(10,64)],fill=255); D.polygon([(64,34),(94,64),(64,94),(34,64)],fill=90); out(mask(np.asarray(m.filter(ImageFilter.GaussianBlur(1)))/255.),'ui/mark')
    print('낙관에 쓸 수 있는 글자',''.join(sorted(c for c in glyphs() if c>'\u4e00')))
SEAL={'seal':'九龍江湖','seal_cheongsong':'靑松','seal_heukcheol':'黑鐵','seal_baekryeon':'白蓮','seal_biyeon':'飛燕','seal_hyeoneum':'玄音'}

# ── 무공 그림: 먹 바탕에 문파 색 붓질 ──────────────────────────────
COL={'cheongsong':(120,196,168),'heukcheol':(226,132,72),'baekryeon':(236,204,122),'biyeon':(150,170,220),'hyeoneum':(188,142,206)}
class Pen:
    def __init__(s,c): s.n=256; s.im=Image.new('RGBA',(s.n,s.n),(0,0,0,0)); s.d=ImageDraw.Draw(s.im); s.c=c+(255,); s.w=(248,242,226,255); s.k=tuple(int(v*.5) for v in c)+(255,)
    def arc(s,cx,cy,r,a0,a1,w,col=None,taper=True):
        pts=[]; k=48
        for i in range(k+1):
            q=i/k; t=math.radians(a0+(a1-a0)*q); h=w*(math.sin(q*math.pi)**.7 if taper else 1)/2; pts.append((q,t,h))
        s.d.polygon([(cx+(r+h)*math.cos(t),cy+(r+h)*math.sin(t)) for _,t,h in pts]+[(cx+(r-h)*math.cos(t),cy+(r-h)*math.sin(t)) for _,t,h in reversed(pts)],fill=col or s.c)
    def cut(s,x0,y0,x1,y1,w,col=None):
        dx,dy=x1-x0,y1-y0; l=math.hypot(dx,dy); nx,ny=-dy/l*w/2,dx/l*w/2; mx,my=x0+dx*.42,y0+dy*.42; s.d.polygon([(x0,y0),(mx+nx,my+ny),(x1,y1),(mx-nx,my-ny)],fill=col or s.c)
    def petal(s,cx,cy,a,l,w,col=None):
        t=math.radians(a); ux,uy=math.cos(t),math.sin(t); p=[]
        for q in np.linspace(0,1,14): p.append((cx+ux*l*q-uy*w/2*math.sin(q*math.pi)**.8,cy+uy*l*q+ux*w/2*math.sin(q*math.pi)**.8))
        for q in np.linspace(1,0,14): p.append((cx+ux*l*q+uy*w/2*math.sin(q*math.pi)**.8,cy+uy*l*q-ux*w/2*math.sin(q*math.pi)**.8))
        s.d.polygon(p,fill=col or s.c)
    def dot(s,x,y,r,col=None): s.d.ellipse((x-r,y-r,x+r,y+r),fill=col or s.c)
    def sword(s,x,y,a,l,col=None):
        t=math.radians(a); ux,uy=math.cos(t),math.sin(t); s.cut(x-ux*l*.5,y-uy*l*.5,x+ux*l*.6,y+uy*l*.6,l*.17,col or s.w); s.d.line((x-ux*l*.28-uy*l*.16,y-uy*l*.28+ux*l*.16,x-ux*l*.28+uy*l*.16,y-uy*l*.28-ux*l*.16),fill=s.c,width=int(l*.07)); s.d.line((x-ux*l*.3,y-uy*l*.3,x-ux*l*.52,y-uy*l*.52),fill=s.c,width=int(l*.07))
    def lotus(s,cx,cy,r,n=8):
        for i in range(n): s.petal(cx,cy,360/n*i+360/n/2,r,r*.62,s.k)
        for i in range(n): s.petal(cx,cy,360/n*i,r*.86,r*.5,s.c)
        for i in range(n): s.petal(cx,cy,360/n*i,r*.5,r*.26,s.w)
        s.dot(cx,cy,r*.14,s.k)
    def fist(s,x,y,k=1.0,col=None):
        c=col or s.w
        for i in range(4): s.d.rounded_rectangle((x-44*k+i*22*k,y-34*k,x-25*k+i*22*k,y+10*k),int(8*k),fill=c)
        s.d.rounded_rectangle((x-46*k,y-6*k,x+44*k,y+40*k),int(14*k),fill=c); s.d.rounded_rectangle((x-52*k,y-4*k,x+8*k,y+16*k),int(9*k),fill=s.c)
    def hand(s,x,y,k=1.0,col=None):
        c=col or s.w
        for i,(dx,h) in enumerate(((-30,52),(-10,64),(10,60),(29,44))): s.d.rounded_rectangle((x+(dx-8)*k,y-h*k,x+(dx+8)*k,y+10*k),int(8*k),fill=c)
        s.d.rounded_rectangle((x-39*k,y-8*k,x+38*k,y+48*k),int(18*k),fill=c); s.d.line((x+34*k,y+26*k,x+60*k,y-4*k),fill=c,width=int(17*k))
    def bird(s,x,y,k=1.0,a=0,col=None):
        c=col or s.w; t=math.radians(a); P=lambda u,v:(x+(u*math.cos(t)-v*math.sin(t))*k,y+(u*math.sin(t)+v*math.cos(t))*k)
        s.d.polygon([P(60,0),P(34,-10),P(0,-12),P(-22,-70),P(-26,-12),P(-74,-30),P(-46,0),P(-74,30),P(-26,12),P(-22,70),P(0,12),P(34,10)],fill=c)
    def note(s,x,y,k=1.0,col=None): c=col or s.w; s.d.ellipse((x-20*k,y+20*k,x+12*k,y+44*k),fill=c); s.d.rectangle((x+5*k,y-46*k,x+12*k,y+32*k),fill=c); s.d.polygon([(x+12*k,y-46*k),(x+44*k,y-22*k),(x+38*k,y),(x+12*k,y-20*k)],fill=c)
    def string(s,y,amp,w,col=None): s.d.line([(x,y+amp*math.sin((x-20)/216*math.pi*3)*math.sin((x-20)/216*math.pi)) for x in range(20,237,3)],fill=col or s.c,width=w,joint='curve')
def icon(sect,sid):
    p=Pen(COL[sect]); d=p.d
    if sid=='songpung': [p.cut(20,150+o,226,96+o*.5,18 if o else 34,p.k if o else p.c) for o in(-46,46,0)]; p.sword(140,118,-15,190)
    elif sid=='nakyeop': p.arc(128,128,84,20,330,44); p.arc(128,128,50,200,520,20,p.k); [p.petal(128+104*math.cos(t),128+104*math.sin(t),math.degrees(t)+80,38,17,p.w) for t in(.3,1.7,3.2,4.7)]
    elif sid=='banwol': p.arc(70,128,110,-68,68,74); p.arc(62,128,112,-58,58,26,p.w)
    elif sid=='songrim': [p.cut(40+i*8,30+i*42,226-i*6,62+i*42,22,(p.c,p.k)[i%2]) for i in range(5)]; p.cut(210,20,60,236,26,p.w)
    elif sid=='mansong':
        for i in range(5): p.sword(40+i*44,104+abs(i-2)*20,90,150-abs(i-2)*18)
        p.arc(128,196,96,200,340,16)
    elif sid=='soemilgi': d.polygon([(40,60),(170,40),(226,128),(170,216),(40,196),(90,128)],fill=p.c); d.polygon([(74,92),(150,80),(190,128),(150,176),(74,164),(104,128)],fill=p.w)
    elif sid=='beotigi': d.polygon([(128,20),(218,56),(206,150),(128,236),(50,150),(38,56)],fill=p.k); d.polygon([(128,42),(196,70),(186,144),(128,210),(70,144),(60,70)],fill=p.c); p.sword(128,126,-90,170)
    elif sid=='ttanggareugi': d.line([(20,206),(70,170),(100,196),(140,140),(172,160),(236,84)],fill=p.c,width=30,joint='curve'); d.line([(20,206),(70,170),(100,196),(140,140),(172,160),(236,84)],fill=p.w,width=9,joint='curve'); [d.polygon([(x,y),(x+20,y-44),(x+38,y+4)],fill=p.k) for x,y in((50,146),(110,118),(158,206))]
    elif sid=='bulssi':
        for r,c in((92,p.k),(68,p.c),(40,p.w)): d.polygon([(128,128-r*1.15),(128+r*.45,128-r*.2),(128+r*.8,128+r*.1),(128+r*.7,128+r*.8),(128,128+r*1.1),(128-r*.7,128+r*.8),(128-r*.8,128),(128-r*.35,128-r*.3)],fill=c)
        [p.dot(x,y,7) for x,y in((44,70),(214,60),(226,150))]
    elif sid=='nakhwa': p.cut(128,10,128,196,70,p.c); p.sword(128,104,90,190); p.arc(128,176,84,10,170,30,p.k); [p.cut(128,206,x,y,14) for x,y in((30,170),(226,170),(60,240),(196,240))]
    elif sid=='yeonkkotjang': p.lotus(128,128,112); p.hand(128,134,1.05)
    elif sid=='jeongsim': [p.arc(128,128,r,0,360,w,c,False) for r,w,c in((100,12,p.k),(76,14,p.c))]; p.lotus(128,128,58,6)
    elif sid=='baekbo': [p.arc(40+i*34,128,64,-54,54,18,(p.k,p.k,p.c)[i]) for i in range(3)]; p.fist(160,126,1.15)
    elif sid=='yeonhwajin': p.arc(128,128,104,0,360,10,p.c,False); [p.petal(128+76*math.cos(i*1.047),128+76*math.sin(i*1.047),i*60+180,44,30) for i in range(6)]; p.lotus(128,128,46,6)
    elif sid=='cheonsu': [p.hand(128+86*math.cos(math.radians(a)),124+72*math.sin(math.radians(a)),.62,c) for a,c in((200,p.k),(245,p.c),(295,p.c),(340,p.k),(150,p.k),(30,p.k))]; p.hand(128,140,1.0)
    elif sid=='jebi': p.cut(14,196,236,70,30,p.k); p.bird(140,120,1.25,-30); p.cut(20,228,150,170,16)
    elif sid=='bido': [(p.cut(40,206,220,60+o,10,p.k),p.sword(150,120+o*.55,-40+o*.32,120)) for o in(-70,0,80)]
    elif sid=='geurimja': [p.dot(x,y,r,p.k) for x,y,r in((80,170,50),(150,186,54),(196,150,36),(60,120,30))]; p.bird(136,104,1.1,-60,p.c); d.ellipse((108,80,126,92),fill=p.w)
    elif sid=='nanmu': [p.cut(*c,22,k) for c,k in(((30,60,226,120),p.c),((226,40,40,150),p.k),((30,130,230,180),p.c),((220,100,50,226),p.k),((90,20,150,236),p.w),((180,24,96,232),p.w))]
    elif sid=='ilseom': [p.bird(x,y,k,70,c) for x,y,k,c in((60,70,.6,p.k),(196,66,.6,p.k),(92,128,.6,p.c),(176,126,.6,p.c))]; p.cut(128,14,128,244,30,p.c); p.bird(128,150,1.05,90)
    elif sid=='paeum': [p.arc(20,128,60+i*46,-46,46,24,(p.w,p.c,p.k)[i]) for i in range(3)]; p.dot(44,128,18,p.w)
    elif sid=='gyeoreum': [p.string(60+i*34,14,9,(p.c,p.k)[i%2]) for i in range(5)]; p.arc(128,128,70,0,360,14,p.w,False)
    elif sid=='sanjo': [p.note(*a) for a in((56,60,.8,p.k),(120,120,.9,p.c),(192,80,.8,p.c),(74,178,.8,p.c),(180,176,1.0,p.w))]
    elif sid=='heungchwi': [p.petal(128,150,a,120,34,c) for a,c in((-150,p.k),(-120,p.c),(-90,p.w),(-60,p.c),(-30,p.k))]; p.arc(128,150,40,0,180,26)
    elif sid=='nagan': [p.bird(x,y,k,100,c) for x,y,k,c in((64,60,.55,p.k),(128,44,.6,p.c),(192,60,.55,p.k))]; [p.arc(128,214,r,200,340,w,c) for r,w,c in((120,18,p.k),(88,18,p.c),(54,20,p.w))]
    elif sid=='dash': [p.cut(16,y,200+o,y-10,14,c) for y,o,c in((84,-20,p.k),(128,30,p.c),(172,-10,p.k))]; d.polygon([(150,70),(236,128),(150,186),(178,128)],fill=p.w)
    else:   # 기본 공격
        {'cheongsong':lambda:(p.arc(100,170,110,-100,10,40),p.sword(136,118,-45,190)),'heukcheol':lambda:(p.arc(90,190,130,-90,0,60),p.sword(140,112,-45,210)),'baekryeon':lambda:(p.arc(128,128,96,150,390,24,p.k),p.fist(128,128,1.4)),'biyeon':lambda:(p.sword(100,128,-55,170),p.sword(156,128,-125,170)),'hyeoneum':lambda:([p.string(70+i*28,16-i*2,8,(p.c,p.w)[i%2]) for i in range(5)])}[sect]()
    # 그림자 한 겹을 깔아 또렷하게
    a=np.asarray(p.im)[...,3]; sh=Image.fromarray(a).filter(ImageFilter.MaxFilter(9)); im=Image.new('RGBA',p.im.size,(20,18,17,0)); im.putalpha(sh); im.alpha_composite(p.im); return im.resize((96,96),Image.LANCZOS)
def skills():
    src=open(J+'Skills.java').read(); cur=''; n=0
    for m in re.finditer(r'Sect\.([A-Z]+);|add\(s, (\d), "(\w+)"',src):
        if m[1]: cur=m[1].lower(); continue
        if m[3] in('b2','b3'): continue
        out(icon(cur,m[3]),f'skill/{cur}_{m[3]}'); n+=1
    print('무공 그림',n)

# ── 물건 그림: 32칸 도트, 네 단계 명암 ───────────────────────────────
sys.path.insert(0,R)
from pix import ramp
def hx(v): return (v>>16&255,v>>8&255,v&255)
class Dot:
    def __init__(s): s.im=Image.new('RGBA',(32,32),(0,0,0,0)); s.d=ImageDraw.Draw(s.im)
    def poly(s,p,c): s.d.polygon(p,fill=c)
    def line(s,p,c,w=1): s.d.line(p,fill=c,width=w)
    def rect(s,b,c): s.d.rectangle(b,fill=c)
    def oval(s,b,c): s.d.ellipse(b,fill=c)
    def done(s):
        a=np.asarray(s.im).copy(); m=a[...,3]>0; g=np.zeros_like(m); g[1:]|=m[:-1]; g[:-1]|=m[1:]; g[:,1:]|=m[:,:-1]; g[:,:-1]|=m[:,1:]; g&=~m; a[g]=(38,30,26,255); return Image.fromarray(a)
W=lambda c:tuple(ramp('#%02x%02x%02x'%c if not isinstance(c,str) else c))
WOOD,IRON,LEAF,PAPER=(122,84,50),(142,146,152),(104,138,72),(226,214,182)
def item(k,c):
    t=Dot(); a,b,m,h=W(c); L=W(LEAF); O=W(WOOD); I=W(IRON); P=W(PAPER)
    if k=='herb': t.line((16,29,16,13),L[1],2); [t.poly(p,q) for p,q in(([(16,20),(5,17),(9,11),(15,16)],m),([(17,22),(27,19),(24,13),(17,18)],b),([(16,14),(10,6),(16,2),(21,7)],m),([(16,13),(13,7),(16,3)],h))]
    elif k=='mush': t.rect((13,16,18,28),P[2]); t.rect((13,16,14,28),P[1]); t.poly([(3,17),(6,8),(13,4),(21,5),(28,12),(29,17)],m); t.poly([(3,17),(29,17),(27,14),(6,14)],b); t.poly([(8,10),(13,6),(17,6),(12,11)],h)
    elif k=='root': t.poly([(12,8),(20,8),(21,17),(17,30),(15,30),(11,17)],m); t.poly([(17,9),(20,8),(21,17),(17,29)],b); t.line((12,18,6,25),b,2); t.line((20,18,26,24),b,2); t.line((13,10,13,16),h); t.poly([(16,8),(9,2),(15,4),(17,0),(19,4),(24,3),(18,8)],L[2])
    elif k=='flower': t.line((16,30,16,16),L[1],2); t.poly([(16,25),(8,23),(12,19)],L[2]); [t.oval((x,y,x+8,y+8),q) for x,y,q in((12,2,h),(5,7,m),(19,7,m),(8,14,b),(16,14,b))]; t.oval((13,9,18,14),W((226,190,96))[2])
    elif k=='ore': t.poly([(4,22),(8,10),(16,5),(25,9),(29,20),(24,28),(9,28)],b); t.poly([(8,10),(16,5),(18,14),(10,18)],m); t.poly([(18,14),(25,9),(29,20),(20,22)],a); t.poly([(10,13),(15,8),(15,12)],h); t.poly([(12,23),(17,19),(19,25)],m)
    elif k=='gem': t.poly([(16,2),(27,12),(22,28),(10,28),(5,12)],m); t.poly([(16,2),(27,12),(18,13)],h); t.poly([(18,13),(27,12),(22,28)],b); t.poly([(5,12),(18,13),(10,28)],m); t.poly([(16,2),(5,12),(18,13)],h); t.line((18,13,16,28),b)
    elif k=='wood': [(t.poly([(x,4+o),(x+6,2+o),(x+6,28-o),(x,30-o)],m),t.rect((x,14,x+6,15),a),t.line((x+1,5+o,x+1,28-o),h)) for x,o in((4,2),(13,0),(22,2))]
    elif k=='hide': t.poly([(6,5),(12,8),(20,8),(26,5),(25,13),(28,24),(20,23),(16,28),(12,23),(4,24),(7,13)],m); t.poly([(20,8),(26,5),(25,13),(28,24),(20,23)],b); t.poly([(11,11),(17,11),(15,19),(11,18)],h)
    elif k=='fang': t.poly([(6,5),(15,4),(18,14),(16,29),(9,17)],m); t.poly([(12,4),(15,4),(18,14),(16,29)],b); t.poly([(19,7),(26,6),(27,13),(23,24),(20,15)],m); t.line((8,7,11,16),h,2)
    elif k=='tail': t.poly([(6,29),(4,20),(9,9),(19,3),(28,4),(24,12),(17,21)],m); t.poly([(6,29),(10,21),(18,13),(24,12),(17,21)],b); t.poly([(19,3),(28,4),(24,10),(20,8)],P[3])
    elif k=='cloth': t.poly([(4,10),(22,5),(28,9),(28,22),(10,28),(4,23)],m); t.poly([(4,10),(10,14),(10,28),(4,23)],b); t.poly([(4,10),(22,5),(28,9),(10,14)],h); t.line((10,19,28,14),b); t.line((10,24,28,18),b)
    elif k=='paper': t.poly([(7,4),(24,3),(25,28),(8,29)],m); t.poly([(21,3),(24,3),(25,28),(22,28)],b); [t.line((11,y,19,y),W((170,60,44))[2] if y==8 else a) for y in(8,13,17,21)]
    elif k=='dust': t.poly([(3,27),(9,17),(16,11),(23,18),(29,27)],m); t.poly([(16,11),(23,18),(29,27),(18,27)],b); t.poly([(12,17),(16,12),(17,18)],h)
    elif k=='shell': t.poly([(5,22),(6,11),(15,4),(25,8),(28,20),(22,27),(11,28)],m); t.poly([(15,4),(25,8),(28,20),(22,27),(18,16)],b); t.line((6,14,17,12,27,16),a); t.line((6,20,17,19,27,22),a); t.line((9,10,14,6),h,2)
    elif k=='scale': t.poly([(16,2),(27,10),(25,22),(16,30),(7,22),(5,10)],m); t.poly([(16,2),(27,10),(25,22),(16,30)],b); t.poly([(16,8),(21,12),(20,19),(16,23),(12,19),(11,12)],h)
    elif k=='flame': t.poly([(16,1),(21,10),(26,17),(23,26),(16,30),(9,26),(6,17),(12,11)],m); t.poly([(16,12),(21,19),(19,27),(13,27),(11,19)],h); t.poly([(21,10),(26,17),(23,26),(19,27),(22,19)],b)
    elif k=='sac': t.poly([(12,4),(20,4),(18,9),(26,17),(25,26),(16,30),(7,26),(6,17),(14,9)],m); t.poly([(18,9),(26,17),(25,26),(16,30),(20,19)],b); t.rect((12,8,20,9),a); t.oval((10,16,14,21),h)
    elif k=='ingot': t.poly([(3,22),(8,13),(27,11),(30,19),(12,24)],m); t.poly([(8,13),(27,11),(24,8),(11,9)],h); t.poly([(3,22),(12,24),(30,19),(29,22),(12,28),(4,25)],b)
    elif k=='stone': t.poly([(3,20),(20,9),(29,13),(29,18),(13,28),(3,24)],m); t.poly([(3,20),(20,9),(29,13),(12,23)],h); t.poly([(12,23),(29,13),(29,18),(13,28)],b); t.line((9,19,20,12),m)
    elif k=='fish': t.poly([(2,16),(8,9),(17,8),(24,14),(30,8),(29,24),(24,18),(17,24),(8,23)],m); t.poly([(3,17),(24,17),(17,24),(8,23)],h); t.poly([(24,14),(30,8),(29,24),(24,18)],b); t.poly([(11,9),(17,4),(18,8)],b); t.rect((7,13,8,14),(30,26,24)); t.line((12,12,12,20),b)
    elif k=='pill': [(t.oval((x,y,x+11,y+11),m),t.oval((x+4,y+5,x+11,y+11),b),t.oval((x+2,y+2,x+5,y+5),h)) for x,y in((10,4),(4,14),(16,15))]
    elif k=='incense': t.rect((7,22,25,27),W((150,112,70))[2]); t.rect((7,25,25,27),W((150,112,70))[1]); [(t.line((x,21,x+o,9),m,2),t.rect((x+o,7,x+o+1,8),W((230,120,60))[3])) for x,o in((11,-1),(16,0),(20,2))]; t.line((16,5,18,3,16,1),P[2])
    elif k=='rice': t.poly([(16,4),(28,24),(24,28),(8,28),(4,24)],m); t.poly([(16,4),(28,24),(24,28),(19,28)],b); t.poly([(11,17),(21,17),(22,28),(10,28)],W((56,66,56))[1]); t.line((14,9,9,18),h,2)
    elif k=='bowl': t.poly([(3,14),(29,14),(25,25),(20,28),(12,28),(7,25)],W((196,190,176))[2]); t.poly([(18,14),(29,14),(25,25),(20,28)],W((196,190,176))[1]); t.oval((3,10,29,18),a); t.oval((5,11,27,17),m); t.poly([(10,13),(15,11),(17,14),(12,15)],h); t.line((19,13,23,14),b,2); t.line((11,8,12,4),P[2]); t.line((18,8,20,3),P[2])
    elif k=='seal': t.poly([(10,4),(21,4),(22,12),(9,12)],W((150,146,130))[2]); t.rect((7,13,24,24),W((150,146,130))[1]); t.rect((7,25,24,28),m)
    elif k=='book': t.poly([(6,5),(23,3),(26,26),(9,29)],m); t.poly([(6,5),(9,5),(12,28),(9,29)],a); t.rect((14,8,20,15),P[3]); t.line((16,10,18,13),a)
    elif k=='plaque': t.line((16,1,16,6),W((168,46,36))[2],2); t.poly([(10,6),(22,6),(25,10),(25,27),(7,27),(7,10)],m); t.poly([(20,6),(22,6),(25,10),(25,27),(21,27)],b); t.rect((12,12,19,22),b); t.line((14,14,17,17,14,20),h)
    elif k=='key': t.oval((3,9,14,20),m); t.oval((6,12,11,17),(0,0,0,0)); t.rect((13,13,28,16),m); t.rect((13,16,28,16),b); t.rect((22,16,23,21),m); t.rect((26,16,27,20),m)
    elif k=='sack': t.poly([(6,14),(12,10),(21,10),(27,15),(28,26),(22,29),(9,29),(4,25)],m); t.poly([(18,10),(21,10),(27,15),(28,26),(22,29),(19,20)],b); t.poly([(11,3),(16,8),(22,4),(20,11),(12,11)],h); t.line((5,19,18,17,27,19),W((150,60,46))[2],2)
    return t.done()
TIER=[(148,140,128),(150,166,176),(82,90,104),(132,190,190),(92,150,140)]; CT=[(170,152,120),(108,124,150),(120,82,56),(196,200,206),(70,118,108)]
def gear(slot,sect,t):
    d=Dot(); a,b,m,h=W(TIER[t]); O=W((104,64,42)); G=W((196,158,86)); C=W(CT[t]); red=W((168,46,36))
    if slot=='MUGI':
        if sect==0: d.poly([(27,2),(29,4),(12,22),(9,20)],m); d.line((27,3,11,20),h,1); d.poly([(6,19),(8,17),(15,24),(13,26)],G[2]); d.line((8,24,3,29),O[2],3); d.line((3,29,2,31),red[2],1)
        elif sect==1: d.poly([(20,1),(28,2),(30,9),(14,23),(9,19)],m); d.poly([(28,2),(30,9),(14,23),(12,21)],h); d.line((20,3,10,18),a); d.poly([(6,18),(8,16),(17,24),(15,26)],G[1]); d.line((9,23,3,29),O[2],3)
        elif sect==2: d.poly([(7,6),(23,5),(27,12),(26,20),(20,22),(20,29),(9,29),(8,19),(5,13)],m); d.poly([(20,6),(23,5),(27,12),(26,20),(20,22),(20,29),(17,29)],b); [d.rect((x,8,x+2,13),h) for x in(9,13,17,21)]; d.rect((9,24,19,26),red[2])
        elif sect==3: [(d.poly(p,m),d.line(q,h),d.line(r,G[2],3),d.line(s,O[2],3)) for p,q,r,s in(([(27,2),(29,5),(15,19),(12,17)],(27,3,14,17),(10,16,16,21),(12,20,7,26)),([(4,2),(2,5),(13,16),(16,14)],(4,4,14,14),(20,17,14,21),(19,20,25,27)))]
        else: d.poly([(2,20),(24,5),(30,9),(29,13),(9,28),(2,25)],O[2]); d.poly([(2,20),(24,5),(30,9),(9,24)],O[3]); [d.line((5+i*2,20+i,26+i,7+i),P,1) for i,P in enumerate((m,h,m,h))]; d.line((12,14,16,20),G[2],1)
    elif slot=='OT': d.poly([(10,3),(22,3),(30,11),(26,16),(23,13),(25,29),(7,29),(9,13),(6,16),(2,11)],C[2]); d.poly([(18,3),(22,3),(30,11),(26,16),(23,13),(25,29),(19,29)],C[1]); d.poly([(11,3),(16,12),(21,3),(18,3),(16,6),(14,3)],PAPER+(255,)); d.rect((9,17,23,19),G[2] if t>1 else red[2]); d.line((13,21,12,28),C[1]); d.line((9,8,6,12),C[3])
    elif slot=='JANGGAP': [(d.poly([(x,6),(x+9,5),(x+11,20),(x+9,28),(x+2,28),(x,20)],C[2]),d.poly([(x+7,5),(x+9,5),(x+11,20),(x+9,28),(x+7,28)],C[1]),d.rect((x+1,9,x+9,11),m),d.rect((x+1,14,x+10,16),m),d.line((x+1,9,x+6,9),h)) for x in(4,17)]
    elif slot=='SIN': [(d.poly([(x+2,y),(x+9,y),(x+10,y+6),(x+17,y+9),(x+18,y+13),(x+1,y+13)],C[2]),d.poly([(x+2,y),(x+5,y),(x+6,y+12),(x+1,y+13)],C[1]),d.rect((x+1,y+13,x+18,y+14),C[0]),d.rect((x+2,y-1,x+9,y+1),PAPER+(255,)),d.line((x+10,y+7,x+16,y+10),m)) for x,y in((9,3),(2,15))]
    else: d.line((16,1,11,8),red[2],2); d.line((16,1,21,8),red[2],2); d.poly([(8,8),(24,8),(26,12),(24,22),(16,26),(8,22),(6,12)],m); d.poly([(20,8),(24,8),(26,12),(24,22),(16,26),(20,16)],b); d.oval((12,12,20,20),G[2]); d.oval((14,14,18,18),b); d.line((9,10,8,14),h); d.line((14,26,13,31),red[2],2); d.line((18,26,19,31),red[1],2)
    return d.done()
def items():
    src=open(J+'Items.java').read(); n=0
    for m in re.finditer(r'a\("(\w+)", "[^"]*", \w, \d+, \d+, "[^"]*", "(\w+)", 0x(\w+)\)',src): out(item(m[2],hx(int(m[3],16))),'item/'+m[1],False); n+=1
    for t in range(5):
        for s in('OT','JANGGAP','SIN','PAE'): out(gear(s,0,t),f'gear/{s.lower()}_{t}',False)
        for s in range(5): out(gear('MUGI',s,t),f'gear/mugi{s}_{t}',False)
    w=Dot(); w.line((4,28,27,5),W(WOOD)[2],3); w.line((4,27,26,5),W(WOOD)[3]); w.line((25,4,29,7),W(WOOD)[1],2); out(w.done(),'gear/stick',False); print('물건',n)
def fonts():
    from fontTools import subset; from fontTools.ttLib import TTFont
    st=open(R+'/../mod/src/main/resources/guryong/story.json').read(); ks=''.join(bytes((a,b)).decode('euc-kr',errors='ignore') for a in range(0xb0,0xc9) for b in range(0xa1,0xff)); ex=''.join(map(chr,range(32,127)))+'·…“”‘’×→←↑↓▲▼◆◇○●—–~％℃、。「」『』'+ks+st+''.join(open(os.path.join(d,f)).read() for d,_,fs in os.walk(R+'/../mod/src') for f in fs if f.endswith('.java'))
    os.makedirs(A+'font',exist_ok=True); cr=[]
    # 함렛(Hahmlet): 붓끝이 살아 있는 명조. 본문은 사람 이름까지 나오도록 한글 전체를, 나머지는 쓰는 글자만 담는다.
    from fontTools.varLib import instancer; src=os.path.join(os.path.dirname(os.path.abspath(__file__)),'fonts/Hahmlet.ttf'); every=ex+''.join(map(chr,range(0xAC00,0xD7A4)))
    for name,w,text in(('medium',500,every),('bold',700,every),('title',900,ex)):
        o=subset.Options(); o.layout_features=[]; o.name_IDs=['*']; o.hinting=False; f=instancer.instantiateVariableFont(TTFont(src),{'wght':w}); s=subset.Subsetter(o); s.populate(text=text); s.subset(f); f.save(A+'font/'+name+'.ttf'); have=set(f.getBestCmap()); cr=f['name'].getDebugName(0)
    print('글꼴에 없는 글자',''.join(sorted({c for c in st if ord(c)>126 and ord(c) not in have})))
    for k,file,size,sh in(('body','medium',10,1.0),('bold','bold',10,1.0),('small','medium',8,.4),('head','bold',15,2.2),('brush','title',19,9),('huge','title',34,18)):
        json.dump({'providers':[{'type':'space','advances':{' ':size*.32}},{'type':'ttf','file':f'guryong:{file}.ttf','size':size,'oversample':4,'shift':[0,sh]},{'type':'reference','id':'minecraft:include/unifont'}]},open(A+f'font/{k}.json','w'),ensure_ascii=False)
    ofl=open(A+'font/ofl.txt').read(); i=ofl.index('This Font Software is licensed'); open(A+'font/ofl.txt','w').write(cr+'\n\n'+ofl[i:])
if __name__=='__main__':
    w=sys.argv[1:] or['ui','skills','items','fonts']
    if 'ui' in w: ui(); g=glyphs(); [seal(k,v) for k,v in SEAL.items() if set(v)<=g or print('글자 없음',k,set(v)-g)]
    if 'skills' in w: skills()
    if 'items' in w: items()
    if 'fonts' in w: fonts()

def masks():
    """물들여 쓰는 밝은 단추와 번짐 바탕. 어두운 원본의 모양만 따온다."""
    import numpy as np
    from PIL import Image
    U=A+'textures/ui/'
    for src,out,edge in(('btn','btn_light',True),('ink_soft','tint',False)):
        a=np.asarray(Image.open(U+src+'.png').convert('RGBA')).astype(float); al=a[...,3]/max(1,a[...,3].max()); v=np.ones_like(al)
        if edge:
            e=np.zeros_like(al)
            for d in range(1,6):
                for ax in(0,1):
                    for s in(-d,d): e=np.maximum(e,(al>.5)&(np.roll(al,s,ax)<.5))
            v=np.where(e>0,.72,1.0)
        o=np.dstack([v*255]*3+[al*255]).round().astype('uint8'); Image.fromarray(o,'RGBA').save(U+out+'.png')
if __name__=='__main__': masks()
