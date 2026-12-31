"""의뢰를 적는 데 쓰는 짧은 말들."""
Q=[]; N={}
def npc(id,name,role,pose,idle,serv='',walk=False): N[id]=dict(name=name,role=role,pose=pose,idle=[x if isinstance(x,list) else [x] for x in idle],serv=serv,walk=walk)
def talk(n,*say,hint=''): return dict(t='talk',id=n,say=list(say),hint=hint)
def give(n,item,k,*say,hint=''): return dict(t='give',id=n,item=item,n=k,say=list(say),hint=hint)
def kill(m,k,hint=''): return dict(t='kill',id=m,n=k,hint=hint)
def get(i,k,hint=''): return dict(t='get',id=i,n=k,hint=hint)
def go(mark,hint,*say,r=8): return dict(t='go',id=mark,r=r,hint=hint,say=list(say))
def boss(b,hint=''): return dict(t='boss',id=b,n=1,hint=hint)
def do(what,k,hint): return dict(t='do',id=what,n=k,hint=hint)
def q(id,kind,ch,title,giver,lv,need,accept,steps,xp=.9,won=0,items=None,gear='',sect='',later=''): Q.append(dict(id=id,kind=kind,ch=ch,title=title,giver=giver,lv=lv,need=need if isinstance(need,list) else [need] if need else [],accept=accept,steps=steps,xp=xp,won=won,items=items or {},gear=gear,sect=sect,later=later or '다음에 할게요.'))
