"""픽셀 텍스처 공용 도구.
색은 재질마다 정한 네 단계(그늘·어둠·바탕·밝음)에서만 고른다. 픽셀마다 밝기를 흔드는 함수는 일부러 두지 않았다."""
import random, math, os, colorsys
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
def ramp(c,soft=1.0):
    """네 단계 팔레트. 그늘은 푸른 쪽, 밝은 데는 누런 쪽으로 색이 조금 돈다. soft가 작을수록 단계 차이가 옅다."""
    c=hx(c); cool,warm=(38,40,66),(255,232,178); k=soft
    return [mix(mul(c,1-.44*k),cool,.12*k),mix(mul(c,1-.21*k),cool,.05*k),c,mix(mul(c,1+.13*k),warm,.10*k)]
def cells(w,h,step,seed,wrap=True):
    """고르게 흩은 점으로 나눈 덩어리. 돌 금과 숯 조각에 쓴다. (덩어리 번호, 가장자리인가)"""
    r=random.Random(seed); P=[]
    for j in range(max(1,round(h/step))):
        for i in range(max(1,round(w/step))): P.append(((i+.5+r.uniform(-.3,.3))*w/max(1,round(w/step)),(j+.5+r.uniform(-.3,.3))*h/max(1,round(h/step))))
    def near(x,y):
        best=(1e9,0)
        for n,(a,b) in enumerate(P):
            dx,dy=abs(x-a),abs(y-b)
            if wrap: dx,dy=min(dx,w-dx),min(dy,h-dy)
            best=min(best,(dx*dx+dy*dy,n))
        return best[1]
    I=[[near(x+.5,y+.5) for y in range(h)] for x in range(w)]
    def at(x,y): return I[x%w][y%h] if wrap else I[min(w-1,max(0,x))][min(h-1,max(0,y))]
    return I,at
class Tex:
    def __init__(s,w=16,h=16,fill=None,seed=0):
        s.w,s.h=w,h; s.im=Image.new('RGBA',(w,h),hx(fill) if fill else (0,0,0,0)); s.p=s.im.load(); s.r=random.Random(seed); s.d=ImageDraw.Draw(s.im)
    def put(s,x,y,c):
        if 0<=x<s.w and 0<=y<s.h: s.p[x,y]=hx(c)
    def wput(s,x,y,c): s.p[x%s.w,y%s.h]=hx(c)
    def rect(s,x,y,w,h,c):
        for j in range(y,y+h):
            for i in range(x,x+w): s.put(i,j,c)
    def art(s,x,y,rows,pal,wrap=True,flip=False):
        """글자 그림을 찍는다. 점은 비워 둔다."""
        for j,row in enumerate(rows):
            for i,ch in enumerate(row[::-1] if flip else row):
                if ch!='.': (s.wput if wrap else s.put)(x+i,y+j,pal[ch])
    def block(s,x,y,w,h,R,base=2):
        """돌·판 하나: 바탕, 위·왼쪽은 밝게, 아래·오른쪽은 그늘."""
        s.rect(x,y,w,h,R[base]); s.rect(x,y,w,1,R[min(3,base+1)]); s.rect(x,y,1,h-1,R[min(3,base+1)]); s.rect(x,y+h-1,w,1,R[0]); s.rect(x+w-1,y,1,h,R[max(0,base-1)]); s.put(x+w-1,y+h-1,R[0])
    def text(s,t,x,y,size,c,font='ukai_subset.ttf',anchor='mm',bold=1):
        f=ImageFont.truetype(os.path.join(HERE,'fonts',font),size); m=Image.new('L',(s.w,s.h),0); ImageDraw.Draw(m).text((x,y),t,fill=255,font=f,anchor=anchor,stroke_width=0); q=m.load(); s.p=s.im.load()
        assert m.getbbox(),'글꼴에 없는 글자: '+t
        for j in range(s.h):
            for i in range(s.w):
                if q[i,j]>(96 if bold else 128): s.p[i,j]=hx(c)
    def save(s,rel):
        p=os.path.join(ASSETS,'textures',rel+'.png'); os.makedirs(os.path.dirname(p),exist_ok=True); s.im.save(p)
