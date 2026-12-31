"""지형 계산값(Dump)으로 강호 지도를 그린다. python3 gen_map.py dump.bin"""
import sys, os, numpy as np
from PIL import Image, ImageFilter
N=1024; d=np.fromfile(sys.argv[1],'<f4').reshape(N,N,5); h,rg,rv,rd,sh=[d[...,i] for i in range(5)]
def bl(a,r):
    k=np.exp(-.5*(np.arange(-int(r*3),int(r*3)+1)/r)**2); k/=k.sum(); m=len(k)//2; f=lambda v: np.convolve(np.pad(v,m,'edge'),k,'valid'); return np.apply_along_axis(f,0,np.apply_along_axis(f,1,a.astype('f4')))
def mix(a,b,k): return a+(np.array(b)-a)*np.clip(k,0,1)[...,None]
sea=(sh<0)|(h<62.4)&(sh<30); wat=(rv<7)|(h<62)|sea
im=np.ones((N,N,3))*np.array((226,210,172.)); T={2:(150,170,118),3:(206,128,84),4:(146,164,140),5:(178,172,160),6:(236,236,230),7:(120,96,92),1:(206,196,136)}
for k,c in T.items(): im=mix(im,c,bl((rg==k)*1.,9)*(.62 if k!=6 else .85))
g=bl(h,1.6); gx=np.gradient(g,axis=1); gz=np.gradient(g,axis=0); s=(gx+gz)*.62
for lo,k in((.35,.16),(.9,.2),(1.7,.22)): im=mix(im,(70,56,46),(s>lo)*k)        # 산그늘은 세 단계로 끊는다
for lo,k in((.45,.28),(1.2,.3)): im=mix(im,(250,242,218),(-s>lo)*k)
e=h//14; ed=(np.abs(np.diff(e,axis=0,prepend=e[:1]))+np.abs(np.diff(e,axis=1,prepend=e[:,:1])))>0; im=mix(im,(74,58,46),ed*(h>84)*.34)
im=mix(im,(134,96,60),(rd<1.9)*.85)
coast=bl(sea*1.,1)>.5; im=mix(im,(112,150,150),wat*1.); im=mix(im,(86,128,134),coast*1.)
dist=np.zeros((N,N)); c=coast.copy()
for i in range(1,30): c=np.asarray(Image.fromarray((c*255).astype('uint8')).filter(ImageFilter.MinFilter(3)))>0; dist+=c
for r in(5,11,18): im=mix(im,(196,212,200),(coast&(dist==r))*(.7-r*.025))
im=mix(im,(70,110,120),(dist>=24)*.35)
w=np.asarray(Image.fromarray((wat*255).astype('uint8')).filter(ImageFilter.MaxFilter(3)))>0; im=mix(im,(60,54,48),(w&~wat)*.75)
out=os.path.dirname(os.path.abspath(__file__))+'/../mod/src/main/resources/assets/guryong/textures/ui/map.png'; Image.fromarray(im.clip(0,255).astype('uint8')).quantize(128).save(out); open(out+'.mcmeta','w').write('{"texture":{"blur":true,"clamp":true}}')
