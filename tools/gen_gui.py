"""마인크래프트 기본 화면(설정, 세계 고르기, 알림, 도움말)의 단추와 판을 먹판과 한지로 바꾼다."""
import json, math, os
import numpy as np
from PIL import Image, ImageDraw
from gen_ui import wave
ROOT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../mod/src/main/resources/assets/minecraft/textures/gui'); K=4
INK=(34,30,28); DEEP=(20,18,17); GOLD=(190,158,98); PALE=(238,224,192); RED=(168,46,36); PAPER=(232,219,188); WOOD=(58,46,38)
def save(im,name,meta=None):
    f=os.path.join(ROOT,name+'.png'); os.makedirs(os.path.dirname(f),exist_ok=True); im.save(f); g=f+'.mcmeta'
    if meta: json.dump(meta,open(g,'w'),separators=(',',':'))
    elif os.path.exists(g): os.remove(g)
def nine(w,h,b,**k): return {'gui':{'scaling':{'type':'nine_slice','width':w,'height':h,'border':b,**k}}}
def plate(w,h,fill,line,alpha=.94,edge=DEEP,rag=.5,seed=1,corner=True,low=.16,inset=1.5,glow=0.):
    """가장자리가 살짝 우는 판. 아래쪽이 조금 짙고, 안쪽에 선 하나와 모서리 꺾쇠."""
    W,H=w*K,h*K; yy,xx=np.mgrid[0:H,0:W]; d=np.minimum.reduce([xx-(1+wave(H,seed))[:,None]*rag*K*.5,W-1-xx-(1+wave(H,seed+1))[:,None]*rag*K*.5,yy-(1+wave(W,seed+2,((3,1.),(7,.6))))[None]*rag*K*.5,H-1-yy-(1+wave(W,seed+3,((3,1.),(7,.6))))[None]*rag*K*.5])
    a=np.zeros((H,W,4)); c=np.array(fill,float)*(1+low*(.5-yy/H))[...,None]+np.array(line or fill,float)*glow*np.exp(-((yy/H-.5)*2.4)**2)[...,None]; e=np.clip(1-d/(1.1*K),0,1)[...,None]; a[...,:3]=np.clip(c*(1-e)+np.array(edge)*e,0,255); a[...,3]=np.clip(d+1,0,1)*255*alpha
    im=Image.fromarray(a.astype('uint8')); D=ImageDraw.Draw(im); q=inset*K
    if line and inset:
        D.rectangle((q,q,W-1-q,H-1-q),outline=tuple(line)+(150,),width=max(1,K//3))
        if corner:
            l=min(W,H)*.20
            for sx,sy in((0,0),(1,0),(0,1),(1,1)): x=q if not sx else W-1-q; y=q if not sy else H-1-q; dx,dy=(1,-1)[sx],(1,-1)[sy]; D.line([(x+dx*l,y),(x,y),(x,y+dy*l)],fill=tuple(line)+(255,),width=max(2,K//2))
    return im
def icon(w,h,draw,S=4):
    """네 배로 그려 줄인다."""
    im=Image.new('RGBA',(w*K*S,h*K*S)); draw(ImageDraw.Draw(im),w*K*S,h*K*S); return im.resize((w*K,h*K),Image.LANCZOS)
def over(a,b): a=a.copy(); a.alpha_composite(b); return a
def brush(D,pts,c,w):
    """굵기가 변하는 붓질."""
    n=len(pts)
    for i in range(n-1):
        for q in range(24): t=q/24; x=pts[i][0]+(pts[i+1][0]-pts[i][0])*t; y=pts[i][1]+(pts[i+1][1]-pts[i][1])*t; r=w*(1-.55*((i+t)/(n-1))**2); D.ellipse((x-r,y-r,x+r,y+r),fill=c)
def widgets():
    for n,f,l,g,a in(('button',WOOD,GOLD,0,.95),('button_highlighted',(96,44,34),(236,206,140),.10,.98),('button_disabled',(44,42,40),(96,90,80),0,.72)):
        for p in('','realms_'): save(plate(200,20,f,l,a,glow=g,seed=5),f'sprites/widget/{p}{n}',nine(200,20,5))
    for n,l,f in(('slider',(120,102,70),(26,23,21)),('slider_highlighted',(206,176,112),(34,28,25))): save(plate(200,20,f,l,.92,seed=9,corner=False),f'sprites/widget/{n}',nine(200,20,4))
    for n,f,l in(('slider_handle',(156,48,36),PALE),('slider_handle_highlighted',(190,62,44),(255,240,206))): save(plate(8,20,f,l,1,seed=3,rag=.3,corner=False),f'sprites/widget/{n}',nine(8,20,{'left':3,'top':3,'right':3,'bottom':3}))
    for n,l in(('text_field',(120,102,70)),('text_field_highlighted',(222,192,126)),('preedit',(120,102,70))): save(plate(200,20,(22,20,19),l,.95,seed=12,corner=False,inset=.8,rag=.25),f'sprites/widget/{n}',nine(200,20,3))
    tick=lambda D,w,h: brush(D,[(w*.24,h*.50),(w*.44,h*.72),(w*.82,h*.20)],RED+(255,),w*.075)
    for s in('','_highlighted'):
        box=plate(20,20,PAPER if not s else (246,234,204),(92,74,54) if not s else RED,1,edge=(150,126,88),seed=6,corner=False); save(box,f'sprites/widget/checkbox{s}'); save(over(box,icon(20,20,tick)),f'sprites/widget/checkbox_selected{s}')
        c=(206,180,130,255) if not s else (255,236,190,255)
        save(icon(14,14,lambda D,w,h:(brush(D,[(w*.2,h*.2),(w*.8,h*.8)],c,w*.07),brush(D,[(w*.8,h*.2),(w*.2,h*.8)],c,w*.07))),f'sprites/widget/cross_button{s}')
        for d,f in(('forward',0),('backward',1)):
            a=icon(23,13,lambda D,w,h:(brush(D,[(w*.12,h*.5),(w*.84,h*.5)],c[:3]+(255,),h*.075),brush(D,[(w*.88,h*.5),(w*.62,h*.16)],c,h*.085),brush(D,[(w*.88,h*.5),(w*.62,h*.84)],c,h*.085))); save(a.transpose(Image.FLIP_LEFT_RIGHT) if f else a,f'sprites/widget/page_{d}{s}')
    for lock in(0,1):
        for s,f,l in(('',WOOD,GOLD),('_highlighted',(96,44,34),(236,206,140)),('_disabled',(44,42,40),(96,90,80))):
            def key(D,w,h): D.rounded_rectangle((w*.27,h*.46,w*.73,h*.80),w*.04,fill=l+(255,)); x=0 if lock else w*.20; D.arc((w*.34+x,h*.20,w*.66+x,h*.68),180,360,fill=l+(255,),width=int(w*.07)); D.ellipse((w*.45,h*.56,w*.55,h*.66),fill=f+(255,))
            save(over(plate(20,20,f,l,.95,seed=5,corner=False),icon(20,20,key)),f'sprites/widget/{"" if lock else "un"}locked_button{s}')
    save(plate(6,32,(178,146,88),PALE,1,edge=(92,70,40),seed=2,rag=.3,corner=False,inset=0),'sprites/widget/scroller',nine(6,32,2)); save(plate(6,32,(20,18,17),None,.7,seed=2,rag=.2,corner=False,inset=0),'sprites/widget/scroller_background',nine(6,32,2))
    for n,f,l,a in(('tab',(34,30,28),(104,90,64),.82),('tab_highlighted',(70,40,33),(222,192,126),.92),('tab_selected',(96,44,34),(236,206,140),.96),('tab_selected_highlighted',(112,52,40),(255,228,166),.98)): save(plate(130,26,f,l,a,seed=4,corner=False).crop((0,0,130*K,24*K)),f'sprites/widget/{n}',nine(130,24,{'left':4,'top':4,'right':4,'bottom':0}))
def boards():
    save(plate(100,100,(28,25,24),None,.95,seed=8,rag=.6,corner=False,inset=0,low=.1).resize((400,400)),'sprites/tooltip/background',nine(100,100,9))
    f=Image.new('RGBA',(400,400)); D=ImageDraw.Draw(f); D.rectangle((14,14,385,385),outline=GOLD+(190,),width=2)
    for x,y,a,b in((14,14,1,1),(385,14,-1,1),(14,385,1,-1),(385,385,-1,-1)): D.line([(x+a*22,y),(x,y),(x,y+b*22)],fill=(226,194,128,255),width=4)
    save(f,'sprites/tooltip/frame',nine(100,100,10,stretch_inner=True))
    save(plate(236,34,(34,30,28),GOLD,.97,seed=7),'sprites/popup/background',nine(236,34,7))
    for n,w,h,b in(('advancement',160,32,0),('recipe',160,32,0),('now_playing',160,32,6),('tutorial',160,32,6)):
        light=n in('recipe','tutorial'); save(plate(w,h,PAPER if light else (34,30,28),(92,74,54) if light else GOLD,.98,edge=(150,126,88) if light else DEEP,seed=10),'sprites/toast/'+n,nine(w,h,b) if b else None)
    t=plate(160,64,(34,30,28),GOLD,.98,seed=10); D=ImageDraw.Draw(t); D.rounded_rectangle((5*K,7*K,13*K,15*K),K,fill=RED+(255,)); D.rectangle((8.5*K,8.5*K,9.5*K,11.7*K),fill=PALE+(255,)); D.rectangle((8.5*K,12.5*K,9.5*K,13.5*K),fill=PALE+(255,)); save(t,'sprites/toast/system',nine(160,64,{'left':17,'top':30,'right':5,'bottom':5}))
    for n,c,a in(('menu_background',(26,23,22),150),('inworld_menu_background',(22,19,18),168),('menu_list_background',(14,12,12),120),('inworld_menu_list_background',(14,12,12),110),('tab_header_background',(20,17,16),170)): save(Image.new('RGBA',(16,16),c+(a,)),n)
    for n,up in(('header_separator',0),('footer_separator',1),('inworld_header_separator',0),('inworld_footer_separator',1)):
        im=Image.new('RGBA',(32,2)); [im.putpixel((x,y),(GOLD+(200,)) if y==(1 if not up else 0) else DEEP+(200,)) for x in range(32) for y in range(2)]; save(im,n)
def arrows():
    """목록에서 고르고 옮기는 화살표."""
    def play(D,w,h,c): D.polygon([(w*.30,h*.20),(w*.78,h*.50),(w*.30,h*.80)],fill=c)
    def chev(D,w,h,c,pts): brush(D,pts[:2],c,w*.05); brush(D,[pts[2],pts[1]],c,w*.05)
    for s,c in(('',(226,204,160,255)),('_highlighted',(228,84,58,255))):
        for d in('world_list/join','server_list/join','transferable_list/select'): save(icon(32,32,lambda D,w,h:play(D,w,h,c)),f'sprites/{d}{s}')
        save(icon(32,32,lambda D,w,h:D.polygon([(w*.70,h*.20),(w*.22,h*.50),(w*.70,h*.80)],fill=c)),f'sprites/transferable_list/unselect{s}')
        for g in('transferable_list','server_list'):       # 왼쪽 위 반은 올리기, 아래 반은 내리기
            x0=.5 if g[0]=='t' else 0
            for d,y in(('up',.25),('down',.75)): k=-1 if d=='up' else 1; save(icon(32,32,lambda D,w,h:chev(D,w,h,c,[((x0+.10)*w,(y-.08*k)*h),((x0+.25)*w,(y+.09*k)*h),((x0+.40)*w,(y-.08*k)*h)])),f'sprites/{g}/move_{d}{s}')
def panorama(n=1024):
    """첫 화면 뒤로 도는 그림: 겹겹이 안개 낀 산을 둥글게 둘렀다."""
    v,u=np.mgrid[0:n,0:n]; x=(u+.5)/n*2-1; y=1-(v+.5)/n*2; o=np.ones_like(x); F=[(x,y,o),(o,y,-x),(-x,y,-o),(-o,y,x),(x,o,-y),(x,-o,y)]
    for i,(X,Y,Z) in enumerate(F):
        r=np.sqrt(X*X+Y*Y+Z*Z); el=np.arcsin(Y/r); az=np.arctan2(X,Z); t=np.clip(el/.9,0,1)[...,None]; c=np.array((226,214,186.))*(1-t)+np.array((126,150,158.))*t
        d=np.hypot((az-.5),(el-.34)*1.05); c=np.where((d<.085)[...,None],np.array((196,78,52.)),c+np.exp(-(d/.35)**2)[...,None]*np.array((26,8,-10.)))
        for k in range(7):
            f=.30-.085*k; h=f+.10*(1-k*.08)*(np.sin(az*(3+k)+k*1.7)*.5+.32*np.sin(az*(7+2*k)+k*2.3)+.18*np.sin(az*(17+3*k)+k)+.07*np.abs(np.sin(az*(41+5*k)))); m=np.clip((h-el)*n*.5,0,1)[...,None]; fade=np.clip((h-el)/(.11+.02*k),0,1)[...,None]
            ink=np.array((150,164,160.))*(1-k/6)+np.array((44,58,58.))*(k/6); c=c*(1-m)+(ink*(1-.72*fade)+np.array((222,214,192.))*.72*fade)*m
        w=np.clip((-.30-el)*n*.02,0,1)[...,None]; c=c*(1-w)+np.array((92,110,108.))*w
        Image.fromarray(np.clip(c,0,255).astype('uint8')).save(os.path.join(ROOT,f'title/background/panorama_{i}.png'))
    Image.new('RGBA',(16,128),(0,0,0,0)).save(os.path.join(ROOT,'title/background/panorama_overlay.png'))
if __name__=='__main__':
    os.makedirs(os.path.join(ROOT,'title/background'),exist_ok=True); widgets(); boards(); arrows(); panorama(); print(sum(len(f) for _,_,f in os.walk(ROOT)),'장')
