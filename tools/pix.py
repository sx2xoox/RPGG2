"""픽셀 텍스처 공용 도구. 전부 결정적 시드라 다시 돌려도 같은 결과가 나온다."""
import random, math, os
from PIL import Image, ImageDraw, ImageFont
HERE=os.path.dirname(os.path.abspath(__file__)); ROOT=os.path.dirname(HERE)
ASSETS=os.path.join(ROOT,'mod/src/main/resources/assets/guryong')
def hx(c,a=255):
    if isinstance(c,tuple): return c if len(c)==4 else c+(a,)
    c=c.lstrip('#'); return tuple(int(c[i:i+2],16) for i in (0,2,4))+(a,)
def mul(c,f):
    c=hx(c); return tuple(max(0,min(255,int(v*f))) for v in c[:3])+(c[3],)
def mix(a,b,t):
    a=hx(a);b=hx(b); return tuple(int(a[i]+(b[i]-a[i])*t) for i in range(4))
class Tex:
    def __init__(s,w=16,h=16,fill=None,seed=0):
        s.w,s.h=w,h; s.im=Image.new('RGBA',(w,h),hx(fill) if fill else (0,0,0,0)); s.p=s.im.load(); s.r=random.Random(seed); s.d=ImageDraw.Draw(s.im)
    def put(s,x,y,c):
        if 0<=x<s.w and 0<=y<s.h: s.p[x,y]=hx(c)
    def rect(s,x,y,w,h,c):
        for j in range(y,y+h):
            for i in range(x,x+w): s.put(i,j,c)
    def noise(s,amt=.08,x=0,y=0,w=None,h=None):
        for j in range(y,y+(h or s.h)):
            for i in range(x,x+(w or s.w)):
                if s.p[i,j][3]: s.p[i,j]=mul(s.p[i,j],1+s.r.uniform(-amt,amt))
        return s
    def grain(s,amt=.12,vert=False):
        for a in range(s.w if vert else s.h):
            f=1+s.r.uniform(-amt,amt)
            for b in range(s.h if vert else s.w):
                i,j=(a,b) if vert else (b,a)
                if s.r.random()<.08: f=1+s.r.uniform(-amt,amt)
                if s.p[i,j][3]: s.p[i,j]=mul(s.p[i,j],f)
        return s
    def edge(s,x,y,w,h,hi=1.18,lo=.78):
        for i in range(x,x+w): s.p[i,y]=mul(s.p[i,y],hi); s.p[i,y+h-1]=mul(s.p[i,y+h-1],lo)
        for j in range(y,y+h): s.p[x,j]=mul(s.p[x,j],(1+hi)/2); s.p[x+w-1,j]=mul(s.p[x+w-1,j],(1+lo)/2)
        return s
    def text(s,t,x,y,size,c,font='nanummyeongjo_NanumMyeongjo-Bold.ttf',anchor='mm'):
        f=ImageFont.truetype(os.path.join(HERE,'fonts',font),size); s.d.text((x,y),t,fill=hx(c),font=f,anchor=anchor); s.p=s.im.load()
    def save(s,rel):
        p=os.path.join(ASSETS,'textures',rel+'.png'); os.makedirs(os.path.dirname(p),exist_ok=True); s.im.save(p)
