# 등장인물과 몬스터. gen_rigs.py가 읽어 들인다.
def dots(c,n):
    """얼룩: 엇갈린 자리에 둥근 덩이. 위쪽 한 줄만 밝다."""
    def f(im,d,w,h,face):
        q=max(5,int(math.sqrt(n)*1.6)); R=ramp(c)
        for j,y in enumerate(range(2,h-2,q)):
            for x in range(2+(j%2)*(q//2),w-2,q): d.rectangle((x,y,x+2,y+1),fill=R[2]); d.rectangle((x+(j%2),y+2,x+1+(j%2),y+2),fill=R[1])
    return f
def stripe(c):
    """줄무늬: 위가 굵고 끝이 가는 갈고리 무늬."""
    def f(im,d,w,h,face):
        for n,x in enumerate(range(2,w,6)):
            y0=(n*3)%max(1,h//4+1); L=max(3,h*2//3)
            for y in range(y0,min(h,y0+L)):
                q=x+int(1.6*math.sin((y-y0)*.45)); W=2 if y<y0+L*.55 else 1
                for a in range(W):
                    if 0<=q+a<w: im.putpixel((q+a,y),hx(c))
    return f
def bujeok(im,d,w,h):
    d.rectangle((w//2-2,3,w//2+2,h-1),fill=hx('#d9b85a')); 
    for y in range(4,h-1): 
        if y%3!=2: im.putpixel((w//2-1+(y%3),y),hx('#8e1f18')); im.putpixel((w//2,y),hx('#a82a20'))
# ───────── 우두머리
human('gwakchil',robe='#5b3a2a',trim='#241a16',sash='#b0852f',pants='#3a322a',style='wild',hair='#1c1512',beard='#1c1512',weapon='mace',scar=True,scale=1.35,belly=4,skirt=10,shoulder='#5a5f64',skin='#bf8a62',brow=None if False else None) if False else human('gwakchil',robe='#5b3a2a',trim='#241a16',sash='#b0852f',pants='#3a322a',style='wild',hair='#1c1512',beard='#1c1512',weapon='mace',scar=True,scale=1.35,belly=4,skirt=10,shoulder='#5a5f64',skin='#bf8a62',extra=lambda r:r.cube('chest',(-10,43,-6),(20,6,13),Mat('#6b5038','fur','#3f2e20'),.5))
def snakehead(c,c2,horn=None,eye='#f0d060',big=1.0,whisk=None):
    def f(r,y0,z):
        w=int(22*big); m=Mat(c,'scale',c2); r.cube('head',(-w/2,y0-3,z-w*.9),(w,int(11*big),int(w*.95)),m); r.cube('head',(-w/2+3,y0-2,z-w*1.55),(w-6,int(8*big),int(w*.7)),m); r.cube('jaw',(-w/2+3,y0-7,z-w*1.5),(w-6,5,int(w*1.4)),Mat(mix(c,'#d8cfa4',.5),'scale'))
        for x in(-w/2-.6,w/2-1.4): r.cube('head',(x,y0+3*big,z-w*.75),(2,4,5),Mat(eye,'paper'),0,True)
        for x in(-w/2+4,w/2-6): r.cube('head',(x,y0-7,z-w*1.5),(2,6,2),Mat('#efe6cf','paper')); r.cube('head',(x+(-1 if x<0 else 1),y0+7*big,z-w*.7),(3,4,int(w*.5)),Mat(c2,'scale'))
        if horn:
            for s in(-1,1): r.cube('head',(s*w*.3-1.5,y0+9*big,z-w*.35),(3,4,14),Mat(horn,'wood')); r.cube('head',(s*w*.3-1.5,y0+12*big,z-w*.35+11),(3,10,3),Mat(horn,'wood'))
        if whisk:
            for s in(-1,1): r.bone('wh'+('R' if s<0 else 'L'),'head',(s*(w/2-3),y0,z-w*1.5)); r.cube('wh'+('R' if s<0 else 'L'),(s*(w/2-3)+(0 if s>0 else -24),y0,z-w*1.5),(24,1,1),whisk)
    return f
def bamboo(r):
    for i in range(1,9): 
        b=f's{i}'; z=i*14-28; y=10+9-max(0,i-6)
        for s in(-1,1): r.cube(b,(s*6-1,y-1,z+3+(s>0)*4),(2,int(12-i*.6),2),Mat('#7ea04a','wood')); r.cube(b,(s*6-4,y+int(10-i*.6)-1,z+3+(s>0)*4),(8,1,4),Mat('#93b85c','hair'))
serpent('jukmang','#5d7a3c','#8aa04e','#cfc58a',1.5,14,20,snakehead('#5d7a3c','#8aa04e')); bamboo(RIGS['jukmang'])
beast('sangun','#c8702c','#3a1d14',1.75,body=(22,21,46),leg=22,head=(20,17,15),snout=(12,9,8),ear=(6,5,2),tail=(6,6,42),eye='#f6d560',belly='#ead9b8',stripes=stripe('#35190f'),extra=lambda r,g:([r.cube('chest',((i%4)*6-12,g['cy']+g['bh']-3,-g['bd']/2-2+(i//4)*4),(6,6,5),Mat(('#a83a20','#d08328','#c4572c')[i%3],'hair')) for i in range(12)],r.cube('head',(-3,g['hy']+g['hh']-3,g['hz']-.3),(6,3,1),'#35190f')))
WOOD='#7a5a3a'
def manyarms(r):
    m=lambda:Mat(WOOD,'wood')
    for i,(a,y) in enumerate(((52,41),(20,40),(-14,36))):
        for x,s in((-1,'R'),(1,'L')):
            b=f'ex{s}{i}'; r.bone(b,'chest',(x*8,y,4),(0,0,x*a)); r.cube(b,(8 if x>0 else -24,y-2.5,2),(16,5,5),m()); r.bone(b+'2',b,(x*23,y,4),(0,0,x*46)); r.cube(b+'2',(23 if x>0 else -37,y-2,2.5),(14,4,4),m()); r.cube(b+'2',(36 if x>0 else -41,y-3,1),(5,6,6),Mat('#8a6844','wood'))
    r.cube('head',(-7,61,-6),(14,3,13),Mat('#3a2a1e','stone','#2a1c14')); r.cube('head',(-3,64,-2),(6,4,6),Mat('#3a2a1e','stone','#2a1c14')); r.cube('head',(-1,57,-8.2),(2,2,1),Mat('#e0903a','paper'),0,True); r.cube('chest',(-14,34,9),(28,28,1),Mat('#6a4a2c','wood',hem='#8c6a35')); [r.cube('chest',(x,y,8.4),(2,2,1),'#b88a3a') for x,y in((-12,58),(10,58),(-13,46),(11,46))]
human('muyeong',skin=WOOD,robe='#6b3a28',trim='#a57f35',sash='#a57f35',pants='#4a2e20',style='bald',eyes='narrow',glow='#f0a040',scale=1.6,under=WOOD,extra=manyarms); RIGS['muyeong'].anims={**HUM,'idle':A(1,70,chest=[(0,0,0,0),(35,3,0,0),(70,0,0,0)],armR=[(0,-52,0,-10),(70,-52,0,-10)],armL=[(0,-52,0,10),(70,-52,0,10)],foreR=[(0,-70,0,0),(70,-70,0,0)],foreL=[(0,-70,0,0),(70,-70,0,0)],**{f'ex{s}{i}':[(0,0,0,0),(35,0,8 if s=='R' else -8,6),(70,0,0,0)] for i in range(3) for s in 'RL'})}
RIGS['muyeong'].anims['fan']=A(0,2,armR=[(0,-52,0,-10),(1,-120,0,30),(1.15,-70,0,-20),(2,-52,0,-10)],armL=[(0,-52,0,10),(1,-120,0,-30),(1.15,-70,0,20),(2,-52,0,10)],**{f'ex{s}{i}':[(0,0,0,0),(1,0,(-40 if s=='R' else 40),0),(1.12+i*.08,0,(70 if s=='R' else -70),0),(2,0,0,0)] for i in range(3) for s in 'RL'})
def toad(r,g):
    hy,hz,hh=g['hy'],g['hz'],g['hh']; r.cube('jaw',(-20,hy-5,hz-3),(40,8,24),Mat('#c8b98a','fur','#a8976a')); r.cube('head',(-19,hy+4,hz-3),(38,1,4),'#3a3020')
    for x in(-15,7): r.cube('head',(x,hy+hh-1,hz+2),(9,8,9),Mat('#7a6a3c','stone','#5a4e2c')); r.cube('head',(x+2,hy+hh+1,hz+1),(5,5,2),Mat('#e6b03a','paper',front=lambda im,d,w,h:d.rectangle((0,h//2,w,h//2),fill=hx('#1c1512'))),0,True)
    r.cube('head',(-4,hy+hh,hz+3),(8,8,8),Mat('#7a6a3c','stone','#5a4e2c')); r.cube('head',(-3,hy+hh+1,hz+2),(6,6,2),Mat('#c8402a','paper',front=lambda im,d,w,h:d.rectangle((w//2-1,0,w//2,h),fill=hx('#1c1512'))),0,True); r.cube('jaw',(-13,hy-9,hz),(26,8,16),Mat('#d8c99a','fur','#b8a87a'))
    rr=random.Random(5)
    for i in range(16): q=rr.choice((4,5,6)); r.cube('chest' if i%2 else 'hip',(rr.uniform(-17,12),g['cy']+g['bh']-2,rr.uniform(-20,0) if i%2 else rr.uniform(0,16)),(q,3,q),Mat('#9a7a3e','stone','#6a4e2a'))
beast('dukkeobi','#7a6a3c','#4e4526',1.9,body=(36,22,42),leg=10,head=(36,17,16),snout=(4,4,3),ear=(2,2,2),tail=(3,3,4),kind='stone',eye='#7a6a3c',belly='#c8b98a',extra=toad)
RIGS['dukkeobi'].anims['tongue']=A(0,2,head=[(0,0,0,0),(1,-20,0,0),(1.1,8,0,0),(2,0,0,0)],jaw=[(0,0,0,0),(1,16,0,0),(1.1,40,0,0),(1.6,36,0,0),(2,0,0,0)])
human('baek',robe='#e3dccb',trim='#33424a',sash='#33424a',pants='#59636a',hair='#8b8a86',style='topknot',hat='gat',beard='#9b9a96',age=1,weapon='sword',cape='#3d5058',scale=1.2,skirt=17,eyes='narrow',long_beard=5,slim=1)
def mg(r):
    for x in(-9,5): r.cube('head',(x,55,-9),(4,10,2),Mat('#a8862f','metal'))
    r.cube('head',(-9,58,-9),(18,8,18),Mat('#4a4038','metal')); r.cube('head',(-3,66,-3),(6,8,6),Mat('#a8322a','hair')); r.cube('chest',(-9,27,-6.5),(18,18,3),Mat('#54483c','scale','#a8862f')); r.cube('hip',(-9,8,-6.5),(18,16,2),Mat('#54483c','scale','#a8862f'))
human('munjigi',skin='#6f7f78',robe='#3b4038',trim='#a8862f',sash='#a8322a',pants='#2f332d',style='bald',eyes='narrow',glow='#7fe0c0',beard='#1d211e',weapon='halberd',shoulder='#54483c',scale=1.9,skirt=16,cape='#5a2620',extra=mg)
serpent('imugi','#2f4a4e','#6f9a86','#b8b488',2.3,16,24,snakehead('#2f4a4e','#6f9a86','#8a7350','#ff9a4a',1.12,'#c9b88a'),'#3a2a24')
# ───────── 마을 사람
P=lambda n,**k:human('npc_'+n,**k)
P('dallae',robe='#b8674e',trim='#e8ddc6',sash='#5f8f7a',pants='#e2d8c2',style='braid',female=1,skirt=20,slim=2,blush=True,scale=.88,weapon=None)
P('seohaeng',robe='#7c8a86',trim='#39464a',sash='#39464a',hair='#3a332c',hat='gat',weapon='brush',skirt=18,slim=1,under='#f0e8d4')
P('makdong',robe='#a88f5e',trim='#6e5a36',sash='#7a3b22',pants='#6e5a36',hat='towel',skirt=6,scale=.8,slim=2,blush=True)
P('geumok',robe='#8e5a68',trim='#d9c08a',sash='#d9c08a',pants='#e2d8c2',style='bun',skirt=22,belly=2,apron='#e2d8c2',weapon='ladle')
P('okbun',robe='#7f8c62',trim='#4d5638',sash='#4d5638',pants='#d9cdb4',hair='#cfcac0',style='bun',age=2,skirt=22,scale=.9,weapon='cane',slim=1)
P('pilsu',robe='#5a4a3e',trim='#2e2620',sash='#a0522d',pants='#3d342c',hat='band',beard='#2a201a',weapon='hammer',apron='#4a3426',skirt=6,wide=0,skin='#c08c66',belly=1)
P('cheonga',robe='#4f6f78',trim='#dfe4da',sash='#dfe4da',pants='#dfe4da',style='bun',skirt=22,slim=2,back='basket')
P('chunbae',robe='#c2ab7c',trim='#7a6236',sash='#7a6236',pants='#8a7a58',hat='satgat',beard='#4a4038',back='pack',skirt=8)
P('bokdol',robe='#8a7452',trim='#574730',sash='#574730',pants='#6a5a40',hat='towel',skirt=5,wide=0,weapon='sickle',skin='#c8966c')
P('yeokdo',robe='#4a5a66',trim='#22292e',sash='#a83a2a',pants='#2e363c',hair='#6b655c',beard='#6b655c',age=1,style='topknot',weapon='do',skirt=10)
P('eobu',robe='#6f8a92',trim='#41555c',sash='#41555c',pants='#5a5244',hat='satgat',beard='#d6d2c8',hair='#d6d2c8',age=2,skirt=6,long_beard=4,wide=0,weapon='cane')
P('jukheon',robe='#dfe0cc',trim='#6f8a52',sash='#6f8a52',pants='#a8a88a',hair='#e2dfd4',beard='#e2dfd4',age=2,long_beard=12,style='topknot',skirt=19,weapon='cane')
P('danhong',robe='#a83a2a',trim='#3a1d18',sash='#d9a040',pants='#3a2a26',style='long',skirt=20,slim=2,weapon='fan')
P('hyegwang',robe='#a89a7e',trim='#6b5b40',sash='#7a3b22',pants='#8a7c62',style='bald',age=1,skirt=19,extra=lambda r:[r.cube('chest',(-7+i*2,38-abs(3-i),-6.6),(2,2,2),'#4a2a1a') for i in range(8)])
P('mansu',robe='#54604a',trim='#2f3828',sash='#8a6a3a',pants='#3d3a30',hat='satgat',beard='#3a332c',weapon='spear',skirt=8,back='basket')
P('yeonhwa',robe='#8a7fa8',trim='#e6dcc8',sash='#c06a6a',pants='#e2d8c2',style='long',skirt=22,slim=2,blush=True)
P('yongwang',robe='#3e5a66',trim='#c0a050',sash='#c0a050',pants='#2f4148',hat='crown',beard='#e2dfd4',hair='#e2dfd4',age=2,long_beard=10,skirt=20,cape='#2f4a55')
P('dohyang',robe='#c9b89a',trim='#8a5a3a',sash='#8a5a3a',pants='#e2d8c2',style='braid',skirt=20,slim=2,scale=.92,weapon='sickle',back='basket')
P('noin',robe='#a8a294',trim='#6a655a',sash='#6a655a',pants='#8a8578',hair='#efece2',beard='#efece2',age=2,long_beard=8,skirt=17,weapon='cane',scale=.92)
P('tapjigi',robe='#33333a',trim='#8a7a4a',sash='#8a7a4a',pants='#28282e',hat='satgat',eyes='closed',age=1,skirt=18,weapon='cane',slim=1)
P('jangin',robe='#6e5a48',trim='#3d3026',sash='#3d3026',pants='#4a3e32',hat='towel',beard='#8b857a',hair='#8b857a',age=1,apron='#8a6b46',weapon='hammer',skirt=6,wide=0)
P('gwanri',robe='#7a2f2a',trim='#d0b060',sash='#d0b060',pants='#e2d8c2',hat='gat',beard='#231c18',skirt=19,belly=2,weapon='fan')
P('daesang',robe='#a8803a',trim='#5e2a1c',sash='#5e2a1c',pants='#6e5a36',hat='gat',beard='#3a332c',skirt=18,belly=5)
P('yeomin',robe='#9aa088',trim='#5e6450',sash='#5e6450',pants='#d9cdb4',style='bun',skirt=21,slim=1,back='basket')
P('jang_cheongsong',robe='#4f8a74',trim='#e4e0d0',sash='#24463c',pants='#2f4a42',hair='#4a463e',beard='#4a463e',age=1,style='topknot',weapon='sword',skirt=18,cape='#3a6a58')
P('jang_heukcheol',robe='#33302e',trim='#a8562a',sash='#a8562a',pants='#2a2624',style='wild',beard='#2a201a',weapon='greatdo',shoulder='#5a5f64',skirt=10,scale=1.12,belly=2,skin='#b8825c')
P('jang_baekryeon',robe='#d8c28a',trim='#8a4a2a',sash='#8a4a2a',pants='#a89060',style='bald',age=2,beard='#e8e4d8',long_beard=6,skirt=19)
P('jang_biyeon',robe='#4a5878',trim='#c8ccd8',sash='#c8ccd8',pants='#2c344a',style='tail',eyes='narrow',skirt=12,slim=2)
P('jang_hyeoneum',robe='#70508a',trim='#dccfe2',sash='#dccfe2',pants='#4a365c',style='long',skirt=22,slim=2,weapon='lute')
P('baekn',robe='#e3dccb',trim='#33424a',sash='#33424a',pants='#59636a',hair='#8b8a86',style='topknot',hat='gat',beard='#9b9a96',age=1,cape='#3d5058',skirt=17,long_beard=5,slim=1)
P('seomun',robe='#6f7d84',trim='#39464a',sash='#8e2f23',pants='#4a4038',hair='#5a544a',beard='#5a544a',age=1,skirt=10,cape='#6b5038',weapon=None)
for i,(rb,tr,st_,ht,bd,fm) in enumerate((('#8f8468','#5a5038','topknot','towel',None,0),('#6f7c80','#3e484c','topknot','satgat','#3a332c',0),('#a8746a','#e2d8c2','bun',None,None,1),('#7a8c74','#e2d8c2','braid',None,None,1),('#a39672','#6e6040','topknot','band','#6b655c',0),('#8c7a96','#e2d8c2','bun',None,None,1))): P(f'town{i}',robe=rb,trim=tr,sash=tr,style=st_,hat=ht,beard=bd,skirt=21 if fm else 9,slim=2 if fm else 0,wide=2 if fm else 1,pants='#d9cdb4',back='pack' if i==1 else None)
# ───────── 무림인(플레이어). 처음 복색과 다섯 문파 복색
human('p_none',robe='#8f8468',trim='#4e4632',sash='#7a3b22',pants='#5a5040',style='topknot',skirt=8,wide=1,weapon='club')
human('p_cheongsong',robe='#4f8a74',trim='#e4e0d0',sash='#24463c',pants='#2f4a42',style='tail',weapon='sword',skirt=16,slim=1)
human('p_heukcheol',robe='#3a3634',trim='#a8562a',sash='#a8562a',pants='#2a2624',style='topknot',hat='band',weapon='greatdo',shoulder='#5a5f64',skirt=10)
def fists(r):
    for s,x in(('R',-1),('L',1)): r.cube('fore'+s,(x*11-4,20,-4),(8,8,8),Mat('#a8803a','metal','#6b4a2a'))
human('p_baekryeon',robe='#d8c28a',trim='#8a4a2a',sash='#8a4a2a',pants='#a89060',style='topknot',skirt=16,extra=fists)
def daggers(r):
    for s,x in(('R',-1),('L',1)):
        if s=='L': r.bone('weaponL','foreL',(10,22,0))
        b='weapon' if s=='R' else 'weaponL'; r.cube(b,(x*10-1,21,-5),(2,2,8),Mat('#3a2a20','wood')); r.cube(b,(x*10-.5,20.5,-21),(1,4,16),Mat('#c2c8cc','metal'))
human('p_biyeon',robe='#4a5878',trim='#c8ccd8',sash='#c8ccd8',pants='#2c344a',style='tail',skirt=9,slim=1,wide=0,extra=daggers)
def geum(r): r.bone('geum','chest',(0,30,-10),(0,0,0)); r.cube('geum',(-18,28,-17),(36,3,9),Mat('#6e3a22','wood')); [r.cube('geum',(-15,31,-16+i*1.5),(30,1,1),'#e8ddc6') for i in range(5)]
human('p_hyeoneum',robe='#70508a',trim='#dccfe2',sash='#dccfe2',pants='#4a365c',style='long',skirt=20,slim=1,extra=geum)
# 무기만 따로(1인칭, 장비 그림)
if __name__=='__main__':
    for n,r in RIGS.items():
        if n.startswith('p_'):
            r.anims={**r.anims,**PLAY}
            for a in PLAY.values(): assert all(b in r.bones or b in('weapon','weaponL','geum') for b in a['b']),n
        r.save()
    if len(sys.argv)>2 and sys.argv[1]=='pose':          # python3 gen_rigs.py pose 골격 : 동작마다 첫 타격 앞뒤 자세를 그려 본다
        r=RIGS[sys.argv[2]]; ks=[k for k in PLAY if k not in('run','jump')]; S=170; sh=Image.new('RGB',(S*9,S*((len(ks)*3+8)//9)),(216,207,186)); d=ImageDraw.Draw(sh)
        def at(a,t):
            o={}
            for b,k in a['b'].items():
                for i in range(len(k)-1):
                    if k[i][0]<=t<=k[i+1][0]: q=(t-k[i][0])/max(1e-6,k[i+1][0]-k[i][0]); A=(k[i]+[0]*6)[:7]; B=(k[i+1]+[0]*6)[:7]; o[b]=[A[j]+(B[j]-A[j])*q for j in range(1,7)]; break
            return {b:v for b,v in o.items() if b in r.bones}
        for i,k in enumerate(ks):
            for j,t in enumerate((.95,1.12,1.6)): n=i*3+j; sh.paste(r.view(S,yaw=40,pose=at(PLAY[k],t),unit=2.1),(n%9*S,n//9*S)); d.text((n%9*S+3,n//9*S+3),'%s %.2f'%(k,t),fill=(40,30,20))
        sh.save('/tmp/claude-0/s/927748019075/scratchpad/shots/poses.jpg',quality=88); sys.exit()
    names=[n for n in sys.argv[1:] if n in RIGS] or list(RIGS)
    if names:
        W=8; S=200; sh=Image.new('RGB',(W*S,((len(names)+W-1)//W)*(S+14)),(216,207,186)); d=ImageDraw.Draw(sh)
        for i,n in enumerate(names): x,y=i%W*S,i//W*(S+14); sh.paste(RIGS[n].view(S),(x,y)); d.text((x+4,y+S),n,fill=(40,30,20))
        sh.save('/tmp/claude-0/s/927748019075/scratchpad/shots/rigs.jpg',quality=88)
    print(len(RIGS),'골격')
