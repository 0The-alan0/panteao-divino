# 2.0.0: texturas, modelos, dimensoes e textos dos deuses Vanilla
import json, glob, shutil, random, os
from PIL import Image, ImageDraw
A='src/main/resources/assets/pantheon/'; D='src/main/resources/data/pantheon/'
IDS=['golem','blaze','enderman','steve','alex']
# cores: principal, secundaria, detalhe
C={'golem':((200,196,188),(150,145,138),(90,140,60)),'blaze':((240,190,50),(200,100,20),(255,240,130)),
   'enderman':((24,20,30),(70,30,100),(220,110,250)),'steve':((0,160,165),(58,52,150),(92,60,35)),
   'alex':((110,150,90),(40,110,200),(225,125,45))}
def tint(src,dst,g):
    im=Image.open(src).convert('RGBA'); px=im.load()
    random.seed(g)
    for y in range(im.height):
        for x in range(im.width):
            r,gg,b,a=px[x,y]
            if not a: continue
            l=(r+gg+b)/765
            c=C[g][0] if l<.45 else C[g][1] if l<.65 else C[g][2]
            if l<.2: c=tuple(int(v*.55) for v in C[g][0])
            elif l<.45: c=C[g][0]
            px[x,y]=(*c,a)
    im.save(dst)
for g in IDS:
    for folder in ['models/item','textures/item','textures/entity','textures/models/armor']:
        for f in glob.glob(A+folder+'/*anubis*'):
            n=f.replace('anubis',g)
            if f.endswith('.json'): open(n,'w').write(open(f).read().replace('anubis',g))
            else: tint(f,n,g)
    for folder in ['dimension','dimension_type']:
        s=open(D+folder+'/world_anubis.json').read().replace('anubis',g)
        open(D+folder+f'/world_{g}.json','w').write(s)
tint(A+'textures/entity/servant_anubis.png',A+'textures/entity/servant_vanilla.png','steve')

# armas 16x16
def shade(c,k): return tuple(max(0,min(255,int(v*k))) for v in c)+(255,)
def weapon(g,handle,head,pixels):
    im=Image.new('RGBA',(16,16)); px=im.load()
    for i in range(2,11): px[i,15-i]=shade(handle,1); px[i+1,15-i]=shade(handle,.7)
    for (x,y,k) in pixels: px[x,y]=shade(head,k)
    im.save(A+f'textures/item/{g}_weapon.png')
def block(x0,y0,x1,y1): return [(x,y,1.2 if x==x0 or y==y0 else .7 if x==x1 or y==y1 else 1) for x in range(x0,x1+1) for y in range(y0,y1+1)]
weapon('golem',(110,80,50),(205,200,192),block(8,1,14,7))
weapon('blaze',(230,150,30),(255,220,80),block(10,2,13,5)+[(8,1,1),(14,7,1),(15,1,1),(9,8,1),(7,3,1),(12,0,1)])
weapon('enderman',(30,24,40),(50,190,150),block(10,1,14,5)+[(12,3,1.8),(9,6,.6),(8,3,.5),(13,7,.5)])
weapon('steve',(115,80,45),(80,225,220),[(x,y,1) for x,y in [(5,2),(6,2),(7,1),(8,1),(9,1),(10,2),(11,2),(12,3),(13,4),(13,5),(14,6),(14,7),(13,8),(13,9),(6,3),(7,2),(8,2),(9,2),(10,3),(11,3),(12,4),(12,5),(13,6),(13,7),(12,8)]])
weapon('alex',(70,160,170),(120,220,235),[(x,y,1) for x,y in [(10,5),(11,4),(12,3),(13,2),(14,1),(9,2),(10,2),(11,2),(9,3),(8,1),(13,4),(13,5),(13,6),(12,6),(14,7),(15,1),(15,0),(14,0)]])

# roupa do Steve e da Alex (64x32, rosto aberto)
def box(d,u,v,w,h,dp,c,faces='tbrflk'):
    r={'t':(u+dp,v,w,dp),'b':(u+dp+w,v,w,dp),'r':(u,v+dp,dp,h),'f':(u+dp,v+dp,w,h),'l':(u+dp+w,v+dp,dp,h),'k':(u+2*dp+w,v+dp,w,h)}
    for f in faces:
        x,y,ww,hh=r[f]
        for i in range(ww):
            for j in range(hh):
                d.point((x+i,y+j),shade(c,random.choice([.94,1,1,1.06])))
def outfit(g,hair,shirt,pants,shoes,belt):
    random.seed(g)
    for tier in ['divine','captain','servant']:
        k={'divine':1,'captain':.8,'servant':.65}[tier]
        s=lambda c: tuple(int(v*k) for v in c)
        im=Image.new('RGBA',(64,32)); d=ImageDraw.Draw(im)
        box(d,0,0,8,8,8,s(hair),'tk')
        box(d,0,0,8,2 if g=='steve' else 3,8,s(hair),'rfl')
        if g=='alex': box(d,0,0,8,7,8,s(hair),'l')
        box(d,16,16,8,12,4,s(shirt)); box(d,40,16,4,12,4,s(shirt))
        box(d,40,16,4,4,4,s((190,140,110)) if tier=='servant' else s(shade(shirt,.75)[:3]))
        for y in range(20,23): d.line([(23,y),(24,y)],(0,0,0,0) if g=='steve' and y==20 else shade(s(shirt),.7))
        for y in range(28,32): d.line([(0,y),(15,y)],shade(s(shoes),1))
        im.save(A+f'textures/models/armor/{tier}_{g}_layer_1.png')
        im=Image.new('RGBA',(64,32)); d=ImageDraw.Draw(im)
        box(d,0,16,4,12,4,s(pants))
        box(d,16,16,8,12,4,s(pants))
        for y in range(16,28):   # so a cintura
            for x in range(16,40): im.putpixel((x,y),(0,0,0,0))
        d.rectangle([16,29,39,31],shade(s(belt),1)); d.rectangle([20,31,27,31],shade(s(pants),1))
        im.save(A+f'textures/models/armor/{tier}_{g}_layer_2.png')
outfit('steve',(70,45,28),(0,168,168),(62,54,155),(90,90,95),(92,60,35))
outfit('alex',(222,122,45),(128,170,110),(100,75,50),(80,80,88),(40,110,200))

# textos: pt, en, es, fr, ja, zh
G={'golem':[('Rei Golem','Golem King','Rey Gólem','Roi Golem','ゴーレム王','傀儡之王'),('Rei do Overworld','King of the Overworld','Rey del Overworld','Roi de la Surface','地上の王','主世界之王'),('Soco de Ferro','Iron Punch','Puño de Hierro','Poing de Fer','鉄拳','铁拳'),('Muita vida e força','Huge health and strength','Mucha vida y fuerza','Beaucoup de vie et de force','大きな体力と力','超高生命与力量'),('Golem Guardião','Guardian Golem','Gólem Guardián','Golem Gardien','守護ゴーレム','守卫傀儡'),('Martelo de Ferro','Iron Hammer','Martillo de Hierro','Marteau de Fer','鉄の槌','铁锤')],
 'blaze':[('Rei Blaze','Blaze King','Rey Blaze','Roi Blaze','ブレイズ王','烈焰王'),('Rei do Nether','King of the Nether','Rey del Nether','Roi du Nether','ネザーの王','下界之王'),('Chuva de Fogo','Fire Rain','Lluvia de Fuego','Pluie de Feu','炎の雨','火雨'),('Voo e imunidade ao fogo','Flight and fire immunity','Vuelo e inmunidad al fuego','Vol et immunité au feu','飛行と火炎無効','飞行与防火'),('Blaze Servo','Blaze Servant','Siervo Blaze','Serviteur Blaze','ブレイズの従者','烈焰仆从'),('Cajado de Chamas','Flame Rod','Vara de Llamas','Bâton de Flammes','炎の杖','烈焰法杖')],
 'enderman':[('Deus Enderman','Enderman God','Dios Enderman','Dieu Enderman','エンダーマン神','末影之神'),('Deus do The End','God of The End','Dios del End','Dieu de l’End','ジ・エンドの神','末地之神'),('Teleporte do Fim','End Teleport','Teletransporte del End','Téléportation de l’End','果ての瞬間移動','末地传送'),('Velocidade e visão noturna','Speed and night vision','Velocidad y visión nocturna','Vitesse et vision nocturne','速度と暗視','速度与夜视'),('Enderman Servo','Enderman Servant','Siervo Enderman','Serviteur Enderman','エンダーマンの従者','末影仆从'),('Lâmina do Fim','Blade of the End','Hoja del End','Lame de l’End','果ての刃','末地之刃')],
 'steve':[('Steve','Steve','Steve','Steve','スティーブ','史蒂夫'),('Deus da Terra','God of Earth','Dios de la Tierra','Dieu de la Terre','大地の神','大地之神'),('Terremoto','Earthquake','Terremoto','Séisme','地震','地震'),('Força, resistência e pressa','Strength, resistance and haste','Fuerza, resistencia y prisa','Force, résistance et célérité','力・耐性・採掘速度','力量、抗性与急迫'),('Minerador','Miner','Minero','Mineur','鉱夫','矿工'),('Picareta Divina','Divine Pickaxe','Pico Divino','Pioche Divine','神のツルハシ','神之镐')],
 'alex':[('Alex','Alex','Alex','Alex','アレックス','艾利克斯'),('Deusa da Água','Goddess of Water','Diosa del Agua','Déesse de l’Eau','水の女神','水之女神'),('Onda Gigante','Giant Wave','Ola Gigante','Vague Géante','大波','巨浪'),('Respira e nada veloz na água','Breathes and swims fast','Respira y nada veloz','Respire et nage vite','水中呼吸と高速水泳','水下呼吸与快速游泳'),('Exploradora','Explorer','Exploradora','Exploratrice','探検家','探险家'),('Tridente das Águas','Water Trident','Tridente de las Aguas','Trident des Eaux','水の三叉槍','水之三叉戟')]}
W=[('Capacete','Helmet','Casco','Casque','の兜','头盔'),('Peitoral','Chestplate','Pechera','Plastron','の胸当て','胸甲'),('Calças','Leggings','Grebas','Jambières','の脚甲','护腿'),('Botas','Boots','Botas','Bottes','のブーツ','靴子')]
for i,l in enumerate(['pt_br','en_us','es_es','fr_fr','ja_jp','zh_cn']):
    p=A+f'lang/{l}.json'; d=json.load(open(p))
    d['domain.pantheon.vanilla']='Vanilla'
    d['screen.pantheon.vanilla_hint']=['Zere o Minecraft (mate o Ender Dragon).','Beat Minecraft (kill the Ender Dragon).','Pásate Minecraft (mata al Ender Dragon).','Terminez Minecraft (tuez l’Ender Dragon).','エンダードラゴンを倒そう。','通关我的世界(击败末影龙)。'][i]
    for g,t in G.items():
        name,title,power,passive,servant,weap=[x[i] for x in t]
        for k,v in zip(['name','title','power','passive','servant'],[name,title,power,passive,servant]): d[f'god.pantheon.{g}.{k}']=v
        for k,v in list(d.items()):
            if k.startswith('item.pantheon.') and 'anubis' in k:
                nk=k.replace('anubis',g)
                part=k.rsplit('_',1)[1]
                prefix='captain_' if 'captain_' in k else 'servant_' if 'servant_' in k else ''
                if part=='weapon': val=weap
                elif part in ('helmet','chestplate','leggings','boots'):
                    w=W[['helmet','chestplate','leggings','boots'].index(part)][i]
                    val=name+w if i==4 else f'{name}{w}' if i==5 else f'{w} - {name}' if i!=1 else f'{name} {w}'
                else: val=['Fruta de ','Fruit of ','Fruta de ','Fruit de ','','' ][i]+name+['','','','','の実','之果'][i]
                if prefix: val+=' ('+({'captain_':['Capitão','Captain','Capitán','Capitaine','隊長','队长'],'servant_':['Servo','Servant','Siervo','Serviteur','従者','仆从']}[prefix][i])+')'
                d[nk]=val
    json.dump(d,open(p,'w'),ensure_ascii=False,indent=1)
