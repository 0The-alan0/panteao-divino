from PIL import Image,ImageDraw
import json,os,math,random,sys
sys.path.insert(0,'tools')
from pixel import tone
R='src/main/resources/assets/pantheon/'
def sh(c,f): return tuple(max(0,min(255,int(x*f))) for x in c[:3])+(255,)
def save(im,p):
    os.makedirs(os.path.dirname(R+p),exist_ok=True); im.save(R+p)
def js(p,o):
    os.makedirs(os.path.dirname(R+p),exist_ok=True); json.dump(o,open(R+p,'w'),indent=1,ensure_ascii=False)
# base, detalhe, joia, elmo, nome
G={'anubis':((40,36,52),(226,176,48),(150,70,220),'ears','Anúbis'),
'seth':((150,45,35),(235,140,40),(255,220,90),'ears','Seth'),
'khonshu':((226,228,236),(130,150,200),(90,150,255),'hood','Khonshu'),
'artemis':((60,105,90),(200,214,226),(90,230,190),'circlet','Ártemis'),
'ra':((230,170,40),(190,40,30),(255,120,20),'disc','Rá'),
'apolo':((240,236,214),(236,190,60),(255,110,60),'laurel','Apolo'),
'poseidon':((30,140,150),(230,190,70),(50,120,255),'crown','Poseidon'),
'sobek':((60,115,55),(190,160,60),(255,200,40),'scales','Sobek'),
'zeus':((236,240,250),(240,196,50),(90,190,255),'laurel','Zeus'),
'thor':((66,72,92),(176,184,200),(70,170,255),'wings','Thor'),
'odin':((120,100,70),(235,196,80),(70,130,255),'wings','Odin'),
'loki':((34,110,58),(218,180,60),(110,255,140),'horns','Loki'),
'hades':((34,30,44),(100,80,140),(80,235,200),'crown','Hades'),
'ares':((140,30,30),(120,122,134),(255,60,40),'crest','Ares'),
'guard':((170,140,70),(225,230,240),(60,140,255),'crest','Guarda de Asgard'),
'galacton':((92,40,140),(70,80,180),(255,110,255),'crest','Galacton'),
'eternity':((24,16,58),(120,110,220),(255,255,255),'halo','Eternidade'),
'skadi':((96,128,160),(232,240,248),(130,220,255),'hood','Skadi'),
'quione':((180,224,244),(250,252,255),(90,170,255),'crown','Quione'),
'boreas':((70,90,130),(170,210,235),(200,240,255),'wings','Bóreas'),
'atena':((214,208,196),(200,160,60),(70,190,200),'crest','Atena'),
'hermes':((230,226,214),(196,140,70),(255,200,60),'wings','Hermes'),
'hefesto':((78,62,54),(224,120,40),(255,170,40),'crown','Hefesto')}
def cube(im,u,v,w,h,d,paint):
    faces={'top':(u+d,v,w,d),'bot':(u+d+w,v,w,d),'right':(u,v+d,d,h),'front':(u+d,v+d,w,h),'left':(u+d+w,v+d,d,h),'back':(u+d+w+d,v+d,w,h)}
    for f,(x,y,fw,fh) in faces.items():
        for i in range(fw):
            for j in range(fh):
                c=paint(f,i,j,fw,fh)
                if c: im.putpixel((x+i,y+j),c)
def armor(g,base,trim,gem,helm,captain):
    rnd=random.Random(g+str(captain))
    if captain: base,trim=sh(trim,.8)[:3] if g!='khonshu' else (176,184,204),base
    def cloth(f,i,j,w,h):
        c=sh(base,rnd.uniform(.9,1.08)*(1.1 if f=='top' else .8 if f in('right','left') else 1))
        if g=='eternity' and rnd.random()<.09: c=(255,255,255,255)
        if g=='sobek' and (i+j*2)%4==0: c=sh(base,.72)
        return c
    def chest(f,i,j,w,h):
        if j==0 or j==h-1 or j==h-3: return sh(trim,1)
        if f=='front':
            if (i,j) in((3,3),(4,3),(3,4),(4,4)): return sh(gem,1)
            if abs(i-3.5)==abs(j-3.5)+1 or (captain and i==j-1): return sh(trim,1.1)
        if f=='back' and i in(3,4) and j>1: return sh(trim,.85)
        return cloth(f,i,j,w,h)
    def arm(f,i,j,w,h):
        if j>7 and f!='top': return sh(trim,.9) if j in(8,11) else None
        if j in(0,3) or f=='top': return sh(trim,1)
        return cloth(f,i,j,w,h)
    def boot(f,i,j,w,h):
        if f=='top' or j<h-5: return None
        if j==h-5 or j==h-1: return sh(trim,.9)
        return cloth(f,i,j,w,h)
    def head(f,i,j,w,h):
        face=f=='front'
        if helm in('circlet','laurel'):
            if f=='top': return None
            if j in(1,2): 
                if face and i in(3,4): return sh(gem,1)
                return sh(trim,1.1 if (i+j)%2 else .8) if helm=='laurel' else (sh(trim,1) if j==2 else None)
            return None
        if face and j>=3 and 1<=i<=6 and helm!='eternity': return None
        if face and j>=4 and helm!='hood': return None if 1<=i<=6 else cloth(f,i,j,w,h)
        if helm=='hood': return sh(trim,1) if face and (j==2 or i in(0,7)) else cloth(f,i,j,w,h)
        if helm=='crown':
            if f=='top': return None
            if j==0: return sh(trim,1) if i%2==0 else None
            if j==2: return sh(gem,1) if face and i in(3,4) else sh(trim,1)
            return cloth(f,i,j,w,h) if f=='back' else None
        if helm=='ears' and f!='top' and j<3 and i in(1,6): return sh(trim,1)
        if helm=='horns' and ((face and ((i in(1,6) and j<3) or (i in(2,5) and j==0))) or (f=='top' and i in(1,6))): return sh(trim,1.15)
        if helm=='wings' and f in('left','right') and j<5 and i+j<8 and (i+j)%2==0: return (240,244,250,255)
        if helm in('crest','disc') and f=='top' and i in(3,4): return sh(gem,1)
        if helm=='disc' and face and (i-3.5)**2+(j-1)**2<3: return sh(gem,1.1)
        if helm=='halo' and j==0: return (255,255,255,255)
        if helm=='scales' and face and j==0 and i%2==0: return sh(gem,1)
        if j==2: return sh(trim,1)
        if captain and face and j==1: return sh(gem,1)
        return cloth(f,i,j,w,h)
    a=Image.new('RGBA',(64,32))
    cube(a,0,0,8,8,8,head)
    if helm in('horns','ears','disc','halo'):
        def hat(f,i,j,w,h):
            if f in('front','back'):
                if helm in('horns','ears') and i in(0,7) and j<3: return sh(trim,1.2)
                if helm=='disc' and f=='back' and 8<(i-3.5)**2+(j-3.5)**2<16: return sh(trim,1.2)
                if helm=='halo' and j==0 and i%2==0: return (255,255,255,255)
        cube(a,32,0,8,8,8,hat)
    cube(a,16,16,8,12,4,chest); cube(a,40,16,4,12,4,arm); cube(a,0,16,4,12,4,boot)
    b=Image.new('RGBA',(64,32))
    cube(b,16,16,8,12,4,lambda f,i,j,w,h: None if j<8 else sh(gem,1) if f=='front' and j==9 and i in(3,4) else sh(trim,1) if j==9 else cloth(f,i,j,w,h))
    cube(b,0,16,4,12,4,lambda f,i,j,w,h: None if j>9 else sh(trim,1) if j in(0,6) or (f=='front' and i==1) else cloth(f,i,j,w,h))
    n=('captain_' if captain else 'divine_')+g
    save(a,f'textures/models/armor/{n}_layer_1.png'); save(b,f'textures/models/armor/{n}_layer_2.png')
ICON={'helmet':["..OOOOOOOO..",".OBBBBBBBBO.",".OTTTTTTTTO.",".OBBBGGBBBO.",".OBOOOOOOBO.",".OBO....OBO.",".OOO....OOO."],
'chestplate':["OOOO....OOOO","OTTBO..OBTTO","OBBBBOOBBBBO",".OOBTGGTBOO.","..OBBTTBBO..","..OBBBBBBO..","..OTTTTTTO..","..OOOOOOOO.."],
'leggings':["..OOOOOOOO..","..OTTGGTTO..","..OBBBBBBO..","..OBBOOBBO..","..OBBOOBBO..","..OTTOOTTO..","..OBBOOBBO..","..OOOOOOOO.."],
'boots':[".OOOO..OOOO.",".OTTO..OTTO.",".OBBO..OBBO.",".OBGO..OGBO.","OBBBO..OBBBO","OTTTO..OTTTO","OOOOO..OOOOO"]}
lang=json.load(open(R+'lang/pt_br.json'))
for k in list(lang):
    if any(k.startswith(f'item.pantheon.{d}_') and k.split('_')[-1] in ICON for d in ('desert','moon','sun','ocean','sky','underworld')): del lang[k]
nomes={'helmet':'Elmo','chestplate':'Peitoral','leggings':'Calças','boots':'Botas'}
for g,(base,trim,gem,helm,nome) in G.items():
    for cap in(False,True):
        armor(g,base,trim,gem,helm,cap)
        b,t=(sh(trim,.8),sh(base,1)) if cap else (sh(base,1),sh(trim,1))
        for piece,rows in ICON.items():
            im=Image.new('RGBA',(16,16)); col={'O':sh(b,.35),'B':b,'T':t,'G':sh(gem,1)}
            for y,r in enumerate(rows):
                for x,ch in enumerate(r):
                    if ch!='.': im.putpixel((x+2,y+4),col[ch])
            n=f"{'captain_' if cap else ''}{g}_{piece}"
            save(im,f'textures/item/{n}.png')
            js(f'models/item/{n}.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"pantheon:item/{n}"}})
            lang[f'item.pantheon.{n}']=f"{nomes[piece]} {'do Capitão de' if cap else 'de'} {nome}"
# armas dos capitaes
kinds=['spear','axe','sword','hammer','staff']
capn={'anubis':('Cajado do Embalsamador','staff'),'seth':('Machado das Dunas','axe'),'khonshu':('Lâminas do Crescente','sword'),'artemis':('Lança da Caçadora','spear'),
'ra':('Martelo Solar','hammer'),'apolo':('Cajado da Aurora','staff'),'poseidon':('Lança de Coral','spear'),'sobek':('Machado de Presas','axe'),'zeus':('Cajado do Olimpo','staff'),
'thor':('Machado da Tempestade','axe'),'odin':('Espada dos Einherjar','sword'),'loki':('Cetro da Ilusão','staff'),'hades':('Lança das Almas','spear'),'ares':('Martelo de Guerra','hammer'),'eternity':('Lâmina das Estrelas','sword'),'skadi':('Machado da Geleira','axe'),'quione':('Cajado da Nevasca','staff'),'boreas':('Lança do Vento Norte','spear'),
'atena':('Espada da Estratégia','sword'),'galacton':('Lâmina do Arauto','spear'),'hermes':('Cajado do Mensageiro','staff'),'hefesto':('Machado da Forja','axe')}
def weapon(base,trim,gem,kind):
    im=Image.new('RGBA',(32,32)); d=ImageDraw.Draw(im); o=sh(base,.3)
    def line(a,b,c,w): d.line([a,b],fill=o,width=w+2); d.line([a,b],fill=c,width=w)
    def poly(p,c): d.polygon(p,fill=c,outline=o)
    line((4,27),(21,10),sh((120,85,55),1) if kind!='staff' else sh(trim,.8),2)
    if kind=='spear': poly([(19,9),(30,1),(23,13),(20,12)],sh(base,1.2))
    if kind=='sword': poly([(10,19),(27,3),(30,1),(29,5),(13,22)],sh(base,1.25)); line((7,18),(15,26),sh(trim,1),2)
    if kind=='axe': poly([(17,8),(24,1),(31,9),(28,17),(24,11),(21,14)],sh(base,1.15))
    if kind=='hammer': poly([(17,6),(23,1),(30,10),(24,15)],sh(base,1.1))
    if kind=='staff': d.ellipse([18,2,29,13],fill=sh(trim,1),outline=o); d.ellipse([21,5,26,10],fill=sh(gem,1.1))
    else: d.rectangle([20,9,22,11],fill=sh(gem,1.2))
    for p in((6,25),(9,22),(12,19)): d.point(p,fill=sh(gem,1))
    return im
for g,(n,k) in capn.items():
    base,trim,gem=G[g][:3]
    save(weapon(base,trim,gem,k),f'textures/item/captain_{g}_weapon.png')
    js(f'models/item/captain_{g}_weapon.json',{"parent":"minecraft:item/handheld","textures":{"layer0":f"pantheon:item/captain_{g}_weapon"}})
    lang[f'item.pantheon.captain_{g}_weapon']=n
save(weapon((90,80,200),(240,240,255),(255,255,255),'staff'),'textures/item/eternity_weapon.png')
js('models/item/eternity_weapon.json',{"parent":"minecraft:item/handheld","textures":{"layer0":"pantheon:item/eternity_weapon"}})
lang['item.pantheon.eternity_weapon']='Cetro da Eternidade'
lang['entity.pantheon.eternity']='Eternidade'
for g,(n,k) in {'skadi':('Lança de Gelo de Skadi','spear'),'quione':('Cetro da Neve','staff'),'boreas':('Lâmina do Vento Gélido','sword'),
 'galacton':('Devorador','staff'),
 'atena':('Lança de Atena','spear'),'hermes':('Caduceu','staff'),'hefesto':('Martelo da Forja','hammer')}.items():
    base,trim,gem=G[g][:3]
    save(weapon(base if g!='atena' else (210,200,170),trim,gem,k),f'textures/item/{g}_weapon.png')
    js(f'models/item/{g}_weapon.json',{"parent":"minecraft:item/handheld","textures":{"layer0":f"pantheon:item/{g}_weapon"}})
    lang[f'item.pantheon.{g}_weapon']=n
save(weapon((200,205,220),(220,180,70),(60,140,255),'sword'),'textures/item/guard_sword.png')
js('models/item/guard_sword.json',{"parent":"minecraft:item/handheld","textures":{"layer0":"pantheon:item/guard_sword"}})
js('models/item/eternity_weapon.json',{"parent":"minecraft:builtin/entity","gui_light":"front","textures":{"particle":"pantheon:item/eternity_weapon"},"display":{
 "thirdperson_righthand":{"translation":[0,4,0]},"thirdperson_lefthand":{"translation":[0,4,0]},"firstperson_righthand":{"translation":[2,3,0],"scale":[0.7,0.7,0.7]},
 "firstperson_lefthand":{"translation":[2,3,0],"scale":[0.7,0.7,0.7]},"gui":{"rotation":[0,0,-45],"scale":[0.7,0.7,0.7]},"ground":{"scale":[0.5,0.5,0.5]}}})
lang['item.pantheon.guard_sword']='Espada da Guarda de Asgard'
lang['item.pantheon.ambrosia']='Ambrosia da Eternidade'
save(weapon((250,210,90),(255,240,180),(255,255,255),'staff'),'textures/item/ambrosia.png')
js('models/item/ambrosia.json',{"parent":"minecraft:item/generated","textures":{"layer0":"pantheon:item/ambrosia"}})
amb=Image.new('RGBA',(16,16)); dd=ImageDraw.Draw(amb); dd.ellipse([3,4,12,13],fill=(255,205,80),outline=(130,80,10)); dd.point((6,6),fill=(255,255,255)); dd.line([8,4,10,1],fill=(90,160,70))
save(amb,'textures/item/ambrosia.png')
js('lang/pt_br.json',lang)
en=json.load(open(R+'lang/en_us.json')); [en.setdefault(k,v) for k,v in lang.items()]; js('lang/en_us.json',en)
# modelos 3D (atlas 4x4 de cores)
def model(name,cols,boxes,scale=1.0):
    tex=Image.new('RGBA',(16,16))
    for i,c in enumerate(cols):
        for x in range(4):
            for y in range(4): tex.putpixel((i*4+x,y),tone(c,1 if x+y<2 else -1 if x+y>4 else 0))
    save(tex,f'textures/item/{name}_3d.png')
    els=[]
    for (f,t,c,*rot) in boxes:
        e={"from":f,"to":t,"faces":{s:{"uv":[c*4,0,c*4+4,4],"texture":"#0"} for s in('north','south','east','west','up','down')}}
        if rot: e["rotation"]={"origin":rot[0],"axis":"z","angle":rot[1]}
        els.append(e)
    def tr(r,t,s): return {"rotation":r,"translation":t,"scale":[s*scale]*3}
    js(f'models/item/{name}.json',{"textures":{"0":f"pantheon:item/{name}_3d","particle":f"pantheon:item/{name}_3d"},"elements":els,"display":{
      "thirdperson_righthand":tr([0,0,0],[0,3,1],.85),"thirdperson_lefthand":tr([0,0,0],[0,3,1],.85),
      "firstperson_righthand":tr([0,-20,10],[1.5,2,0],.68),"firstperson_lefthand":tr([0,20,-10],[1.5,2,0],.68),
      "gui":tr([0,0,-45],[0,0,0],.66),"ground":tr([0,0,0],[0,2,0],.6),"fixed":tr([0,0,-45],[0,0,0],.7)}})
model('thor_weapon',[(160,166,180),(110,70,40),(70,170,255),(95,100,115)],[
 ([7,-4,7],[9,9,9],1),([6.5,-5,6.5],[9.5,-4,9.5],3),([3,9,5],[13,16,11],0),([2,10,5.5],[3,15,10.5],3),([13,10,5.5],[14,15,10.5],3),([6.5,11,4.7],[9.5,14,11.3],2)])
model('poseidon_weapon',[(50,200,195),(230,190,60),(50,110,255),(25,130,140)],[
 ([7.25,-12,7.25],[8.75,15,8.75],3),([3,15,7],[13,17,9],0),([3,17,7.25],[4.5,25,8.75],0),([11.5,17,7.25],[13,25,8.75],0),([7,17,7.25],[9,28,8.75],0),
 ([3.25,25,7.5],[4.25,27,8.5],1),([11.75,25,7.5],[12.75,27,8.5],1),([7.5,28,7.5],[8.5,30,8.5],1),([6.5,14.5,6.5],[9.5,17.5,9.5],2),([6.75,0,6.75],[9.25,2,9.25],1)],.8)
model('odin_weapon',[(215,225,240),(125,85,45),(70,140,255),(235,195,70)],[
 ([7.25,-12,7.25],[8.75,17,8.75],1),([5,17,7],[11,19,9],3),([6,19,7.5],[10,25,8.5],0),([7,25,7.5],[9,29,8.5],0),([7.5,29,7.75],[8.5,31,8.25],0),([7.25,20,7.25],[8.75,24,8.75],2),([6.75,-12,6.75],[9.25,-10,9.25],3)],.8)
model('zeus_weapon',[(255,222,60),(255,250,200),(240,180,30),(255,255,255)],[
 ([6,-8,7],[9,4,9],0),([5,2,7.2],[12,5,8.8],2),([8,3,7],[11,15,9],0),([4,13,7.2],[11,16,8.8],2),([6,14,7],[9,25,9],0),([7,25,7.3],[8,29,8.7],1),([7,-6,6.8],[8,24,9.2],1)],.85)
moon=[([7,-6,7],[9,8,9],1),([6.5,-7,6.5],[9.5,-6,9.5],3),([6.5,8,6.5],[9.5,11,9.5],2),([5,11,7.25],[11,13,8.75],0),([2.5,13,7.25],[5,19,8.75],0),([11,13,7.25],[13.5,19,8.75],0),([3.5,19,7.5],[4.5,23,8.5],0),([11.5,19,7.5],[12.5,23,8.5],0)]
model('khonshu_weapon',[(232,236,248),(130,138,170),(90,150,255),(200,205,225)],moon)
# icone do mod
r=random.Random(7); ic=Image.new('RGBA',(128,128),(14,10,34,255)); d=ImageDraw.Draw(ic)
for _ in range(160): d.point((r.randrange(128),r.randrange(128)),fill=(255,255,255,r.randrange(90,255)))
d.ellipse([14,14,113,113],outline=(240,196,60),width=5)
d.polygon([(30,86),(24,40),(47,62),(64,28),(81,62),(104,40),(98,86)],fill=(240,196,60),outline=(120,80,10))
d.rectangle([30,88,98,98],fill=(240,196,60),outline=(120,80,10))
for x,c in((45,(150,70,220)),(64,(70,170,255)),(83,(80,235,160))): d.ellipse([x-5,70,x+5,80],fill=c)
ic.save(R+'icon.png')
# Eternidade: ser cosmico original, ceu estrelado
e=Image.new('RGBA',(64,64))
for y in range(64):
    for x in range(64):
        n=math.sin(x*.23+y*.11)+math.sin(y*.29-x*.07)
        c=(int(24+22*max(0,n)),int(12+6*n%20),int(56+30*abs(n)))
        e.putpixel((x,y),c+(255,))
for _ in range(330): e.putpixel((r.randrange(64),r.randrange(64)),r.choice([(255,255,255,255),(180,200,255,255),(255,200,240,255)]))
for x,y in((10,11),(13,11),(10,12),(13,12)): e.putpixel((x,y),(255,255,255,255))
for y in range(0,16):
    for x in range(32,64): e.putpixel((x,y),(0,0,0,0))
for x in range(32,64,2): e.putpixel((x,9),(255,236,150,255))
save(e,'textures/entity/eternity.png')
# texturas dos servos (pele) por deus
for g,(base,trim,gem,helm,nome) in G.items():
    s=Image.new('RGBA',(64,64))
    skin={'anubis':(36,32,40),'sobek':(80,130,70),'seth':(170,100,70),'hades':(150,150,175),'eternity':(40,30,90)}.get(g,(208,160,120))
    d=ImageDraw.Draw(s)
    d.rectangle([0,0,31,15],fill=sh(skin,1))
    for x,y,w,h in((16,16,24,16),(40,16,16,16),(0,16,16,16),(16,48,16,16),(32,48,16,16)):
        d.rectangle([x,y,x+w-1,y+h-1],fill=sh(base,.75)); d.rectangle([x,y+8,x+w-1,y+8],fill=sh(trim,1))
    for x in(9,13): d.rectangle([x,11,x+1,12],fill=sh(gem,1.2))
    save(s,f'textures/entity/servant_{g}.png')
