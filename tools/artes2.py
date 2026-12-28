exec(open('tools/artes.py').read())
import colorsys, glob, sys
sys.path.insert(0,'tools')
from pixel import tone, cloth as fold, blob, polish
lang=json.load(open(R+'lang/pt_br.json'))
def hd(name,base,trim,gem,seed):
    rnd=random.Random(seed)
    def paint(kind,f,u,v,w,h):  # u,v em meio-texel
        W,H=w*2,h*2
        light={'top':1.18,'front':1.0,'back':.9,'left':.8,'right':.8,'bot':.6}[f]
        lv=fold(name+kind,u,v,W,H,f)
        def c(col,k=1.0):
            extra=-3 if k<.65 else -2 if k<.82 else -1 if k<.95 else 0 if k<1.08 else 1 if k<1.2 else 2
            return tone(col,extra+lv)
        edge=u==0 or u==W-1 or v==0 or v==H-1
        grad=1.0
        if kind=='head':
            if f=='front' and v>=7 and 3<=u<=12: 
                if u in(3,12) or v==7: return c(trim,.9)
                return None
            if v in(5,6): return c(gem,1.2) if f=='front' and 6<=u<=9 else c(trim,1.15 if v==5 else .85)
        if kind=='chest':
            if v>=H-4: return c(trim,.7 if u%4==0 else 1.0) if v!=H-4 else c(base,.5)
            if f=='front':
                d=abs(u-(W-1)/2)+abs(v-8)
                if d<=2: return c(gem,1.3-.12*d)
                if d<=4: return c(trim,1.1)
                if v<3 or abs(u-(W-1)/2)>6: return c(trim,grad)
                if v in(13,16): return c(base,.55)
                if u in(7,8): return c(trim,.9)
        if kind=='arm':
            if v<7: return c(base,.55) if v in(3,6) else c(trim,grad) if v<3 else c(base,grad*1.1)
            if v<14: return None
            if v in(14,H-1): return c(trim,1.1)
            if u in(3,4) and f in('front','left','right'): return c(gem,1.0) if v<19 else c(trim,.8)
        if kind=='boot':
            if f=='top' or v<12: return None
            if v in(12,13): return c(trim,1.15)
            if v>=H-3: return c(base,.45)
        if kind=='waist':
            if v<14: return None
            if v<18: return c(gem,1.2) if f=='front' and 6<=u<=9 else c(trim,1.0 if v%2 else .8)
        if kind=='leg':
            if v>=19: return None
            if f=='front' and 11<=v<=15: return c(gem) if (u in(3,4) and v==13) else c(trim,grad)
            if f=='front' and u in(3,4): return c(trim,.85)
        if edge: return c(base,.75) if (u==0 or v==0) else c(base,.6)
        if u==2 and v in(2,H-4): return c(trim,1.2)   # rebites
        return c(base)
    def cube2(im,u0,v0,w,h,d,kind):
        faces={'top':(u0+d,v0,w,d),'bot':(u0+d+w,v0,w,d),'right':(u0,v0+d,d,h),'front':(u0+d,v0+d,w,h),'left':(u0+d+w,v0+d,d,h),'back':(u0+d+w+d,v0+d,w,h)}
        for f,(x,y,fw,fh) in faces.items():
            for i in range(fw*2):
                for j in range(fh*2):
                    col=paint(kind,f,i,j,fw,fh)
                    if col: im.putpixel((x*2+i,y*2+j),col)
    a=Image.new('RGBA',(128,64)); cube2(a,0,0,8,8,8,'head'); cube2(a,16,16,8,12,4,'chest'); cube2(a,40,16,4,12,4,'arm'); cube2(a,0,16,4,12,4,'boot')
    b=Image.new('RGBA',(128,64)); cube2(b,16,16,8,12,4,'waist'); cube2(b,0,16,4,12,4,'leg')
    save(a,f'textures/models/armor/{name}_layer_1.png'); save(b,f'textures/models/armor/{name}_layer_2.png')
def solid(name,col):
    im=Image.new('RGBA',(64,64))
    for y in range(64):
        for x in range(64):
            k=y%8; lv=1 if k<2 else -1 if k>5 else 0
            if blob(name,x,y,4)<12: lv-=1
            im.putpixel((x,y),tone(col,lv))
    save(im,f'textures/models/armor/acc_{name}.png')
def rot(c,deg,dv=1.0):
    h,l,s=colorsys.rgb_to_hls(*[x/255 for x in c]); return tuple(int(x*255) for x in colorsys.hls_to_rgb((h+deg/360)%1,min(1,l*dv),s))
ICONS=ICON
food={'anubis':'Tâmaras do Além','seth':'Pimenta das Dunas','khonshu':'Fruto do Crescente','artemis':'Amoras da Caçada','ra':'Figo Solar','apolo':'Louros de Mel',
 'poseidon':'Pérola Comestível','sobek':'Fruto do Nilo','zeus':'Néctar do Olimpo','thor':'Hidromel do Trovão','odin':'Maçã de Idunn','loki':'Fruto da Trapaça',
 'hades':'Romã do Submundo','ares':'Carne de Batalha','skadi':'Baga da Geleira','quione':'Cristal de Neve Doce','boreas':'Pêssego do Vento Norte','atena':'Azeitona da Sabedoria','hermes':'Uvas Aladas','hefesto':'Pão da Forja'}
kinds=['sword','spear','axe','hammer','staff']
nomes={'helmet':'Elmo','chestplate':'Peitoral','leggings':'Calças','boots':'Botas'}
for i,(g,(base,trim,gem,helm,nome)) in enumerate(G.items()):
    hd('divine_'+g,base,trim,gem,g)
    cb,ct=sh(trim,.75)[:3],sh(base,1.15)[:3]
    if g=='khonshu': cb,ct=(208,212,226),(90,100,140)
    hd('captain_'+g,cb,ct,rot(gem,150),g+'c')
    sb=tuple((x+105)//2 for x in base); st=tuple((x+150)//2 for x in trim)
    hd('servant_'+g,sb,st,gem,g+'s')
    solid(g,trim); solid('c_'+g,ct); solid('s_'+g,st)
    if g in food:
        k=kinds[(i+2)%5]
        save(weapon(sb,st,gem,k),f'textures/item/servant_{g}_weapon.png')
        js(f'models/item/servant_{g}_weapon.json',{"parent":"minecraft:item/handheld","textures":{"layer0":f"pantheon:item/servant_{g}_weapon"}})
        kn={'sword':'Espada','spear':'Lança','axe':'Machado','hammer':'Martelo','staff':'Cajado'}[k]
        lang[f'item.pantheon.servant_{g}_weapon']=f'{kn} dos Servos de {nome}'
        for piece,rows in ICONS.items():
            im=Image.new('RGBA',(16,16)); col={'O':sh(sb,.35),'B':sh(sb,1),'T':sh(st,1),'G':sh(gem,1)}
            for y,row in enumerate(rows):
                for x,ch in enumerate(row):
                    if ch!='.': im.putpixel((x+2,y+4),col[ch])
            save(im,f'textures/item/servant_{g}_{piece}.png')
            js(f'models/item/servant_{g}_{piece}.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"pantheon:item/servant_{g}_{piece}"}})
            lang[f'item.pantheon.servant_{g}_{piece}']=f'{nomes[piece]} de Servo de {nome}'
        fr=Image.new('RGBA',(16,16)); d=ImageDraw.Draw(fr)
        fc=rot(gem,(i*47)%70-35)
        shape=i%3
        if shape==0: d.ellipse([3,5,12,14],fill=sh(fc,1),outline=sh(fc,.4))
        elif shape==1:
            for cx,cy in((6,7),(10,7),(8,10),(5,11),(11,11),(8,13)): d.ellipse([cx-2,cy-2,cx+2,cy+2],fill=sh(fc,1),outline=sh(fc,.4))
        else: d.polygon([(8,3),(13,9),(8,14),(3,9)],fill=sh(fc,1),outline=sh(fc,.4))
        d.point([(6,8),(7,7)],fill=(255,255,255,255)); d.line([8,5,10,1],fill=sh(trim,1)); d.point((11,3),fill=(90,170,70,255))
        save(fr,f'textures/item/food_{g}.png'); js(f'models/item/food_{g}.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"pantheon:item/food_{g}"}})
        lang[f'item.pantheon.food_{g}']=food[g]
    # moradores: 3 variacoes de roupa por deus
    for n in range(3):
        rr=random.Random(f'{g}{n}'); s=Image.new('RGBA',(64,64)); d=ImageDraw.Draw(s)
        skin=rr.choice([(232,190,150),(198,142,102),(150,100,70),(240,204,170)])
        cloth=[base,rot(base,25,1.2),rot(trim,-20,.8)][n]; hair=rr.choice([(40,28,20),(120,70,30),(200,170,90),(150,150,155)])
        d.rectangle([0,0,31,15],fill=sh(skin,1)); d.rectangle([0,0,31,9],fill=sh(hair,1)); d.rectangle([8,0,15,7],fill=sh(hair,1.1))
        d.rectangle([9,10,14,15],fill=sh(skin,1)); d.rectangle([9,11,10,11],fill=(60,70,120,255)); d.rectangle([13,11,14,11],fill=(60,70,120,255)); d.rectangle([11,13,12,13],fill=sh(skin,.7))
        for x,y,w,h,part in((16,16,24,16,'body'),(40,16,16,16,'arm'),(32,48,16,16,'arm'),(0,16,16,16,'leg'),(16,48,16,16,'leg')):
            for yy in range(h):
                for xx in range(w):
                    col=cloth
                    if part=='arm' and yy>=12: col=skin
                    elif part=='leg': col=sh(cloth,.6)[:3] if yy<13 else (80,55,35)
                    if part=='body' and yy in(11,12): col=trim
                    if part=='body' and yy>=4 and (xx==7 or xx==8) and n==1: col=trim
                    if part!='leg' and yy==4: col=trim
                    s.putpixel((x+xx,y+yy),tone(col,fold(f'{g}{n}{part}',xx%4,yy,4,h,'front' if xx%8<4 else 'left')))
        save(s,f'textures/entity/citizen_{g}_{n}.png')
hd('divine_guard',(170,140,70),(225,230,240),(60,140,255),'guard'); solid('guard',(225,230,240))
lang['item.pantheon.ambrosia']='Amrita'
lang['item.pantheon.heart']='Coração do Vazio'
lang['entity.pantheon.citizen']='Morador'
js('lang/pt_br.json',lang)
en=json.load(open(R+'lang/en_us.json')); [en.setdefault(k,v) for k,v in lang.items()]; js('lang/en_us.json',en)
js('models/item/heart.json',{"parent":"minecraft:item/generated","textures":{"layer0":"pantheon:item/heart"}})

# acabamento dos icones
for f in glob.glob(R+'textures/item/*.png'):
    if not f.endswith('_3d.png') and not f.endswith('heart.png'): polish(f)
