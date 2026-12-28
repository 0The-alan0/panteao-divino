from PIL import Image,ImageDraw,ImageFilter,ImageChops
import random,math
S=1024; r=random.Random(11)
def bez(p,n=60):
    out=[]
    for i in range(n+1):
        t=i/n; q=list(p)
        while len(q)>1: q=[((1-t)*a[0]+t*b[0],(1-t)*a[1]+t*b[1]) for a,b in zip(q,q[1:])]
        out.append(q[0])
    return out
def mask(draw):
    m=Image.new('L',(S,S)); draw(ImageDraw.Draw(m)); return m
def tube(d,pts,w0,w1):
    path=bez(pts)
    for i,(x,y) in enumerate(path):
        w=w0+(w1-w0)*i/len(path); d.ellipse([x-w,y-w,x+w,y+w],fill=255)
def poly(d,segs):
    pts=[]
    for s in segs: pts+=bez(s)
    d.polygon(pts,fill=255)
body=[[(330,420),(250,450),(220,580),(300,700)],[(300,700),(380,820),(520,900),(640,915)],[(640,915),(720,880),(800,720),(800,580)],[(800,580),(800,460),(730,380),(640,390)],[(640,390),(560,360),(420,370),(330,420)]]
parts=[ # de tras para frente
 ('veia',lambda d:tube(d,[(370,130),(350,250),(360,380),(380,480)],52,62)),
 ('veia',lambda d:tube(d,[(330,740),(250,760),(230,830),(235,900)],36,30)),
 ('arteria',lambda d:(tube(d,[(530,450),(540,230),(590,140),(690,200)],68,56),tube(d,[(690,200),(760,260),(745,350),(735,420)],56,46),tube(d,[(560,210),(540,150),(535,100),(530,60)],24,22),tube(d,[(625,180),(640,120),(655,90),(670,55)],22,20),tube(d,[(690,205),(740,160),(760,130),(785,95)],21,19))),
 ('corpo',lambda d:poly(d,body)),
 ('atrio',lambda d:poly(d,[[(300,420),(220,460),(230,600),(330,590)],[(330,590),(420,580),(450,470),(410,420)],[(410,420),(380,390),(340,400),(300,420)]])),
 ('atrio',lambda d:poly(d,[[(680,400),(780,370),(850,470),(790,540)],[(790,540),(720,560),(660,500),(680,400)]])),
 ('pulmonar',lambda d:(tube(d,[(590,520),(540,400),(500,330),(420,300)],70,50),tube(d,[(520,340),(600,270),(670,280),(760,275)],44,34))),
]
# textura do vazio (estrelas do portal)
void=Image.new('RGB',(S,S),(6,14,22)); vd=ImageDraw.Draw(void)
for _ in range(140):
    x,y,w=r.randrange(S),r.randrange(S),r.randrange(30,120)
    vd.ellipse([x-w,y-w//2,x+w,y+w//2],fill=r.choice([(10,48,58),(28,14,56),(8,34,48),(40,20,70)]))
void=void.filter(ImageFilter.GaussianBlur(28)); vd=ImageDraw.Draw(void)
for _ in range(1500):
    x,y=r.randrange(S),r.randrange(S); w=r.choice([2,2,3,3,4,6])
    vd.rectangle([x,y,x+w,y+w],fill=r.choice([(90,220,190),(70,160,220),(180,130,255),(230,250,255),(40,120,110)]))
heart=Image.new('RGBA',(S,S))
def shaded(m,tint):
    blur=m.filter(ImageFilter.GaussianBlur(26))
    light=ImageChops.subtract(blur,ImageChops.offset(blur,34,34),0.45)   # borda iluminada
    dark=ImageChops.subtract(blur,ImageChops.offset(blur,-40,-40),0.5)
    c=ImageChops.add(void,Image.new('RGB',(S,S),tint))
    c=Image.composite(Image.new('RGB',(S,S),(1,2,6)),c,dark)
    c=Image.composite(Image.new('RGB',(S,S),(120,215,235)),c,light.point(lambda v:int(v*.8)))
    edge=ImageChops.subtract(m,m.filter(ImageFilter.MinFilter(9)))
    c.paste((1,3,8),(0,0),edge)
    out=c.convert('RGBA'); out.putalpha(m); return out
tint={'veia':(0,6,34),'arteria':(34,4,40),'corpo':(8,4,14),'atrio':(20,0,30),'pulmonar':(0,16,34)}
for kind,f in parts:
    m=mask(f)
    sh=m.filter(ImageFilter.GaussianBlur(14))
    heart.alpha_composite(Image.composite(Image.new('RGBA',(S,S),(0,0,0,150)),Image.new('RGBA',(S,S)),ImageChops.multiply(sh,heart.getchannel('A'))),(0,0))
    heart.alpha_composite(shaded(m,tint[kind]))
    d=ImageDraw.Draw(heart)
    if kind=='corpo':  # coronarias
        def vessel(x,y,a,w,n):
            for i in range(n):
                a+=r.uniform(-.45,.45); nx,ny=x+math.cos(a)*22,y+math.sin(a)*22
                d.line([x,y,nx,ny],fill=(70,200,210,255),width=max(2,int(w))); x,y=nx,ny; w*=.91
                if i%4==3 and w>4: vessel(x,y,a+r.choice([-1,1])*.9,w*.6,n//2)
        vessel(545,450,1.25,15,19); vessel(380,520,1.0,11,12); vessel(720,480,1.9,10,11)
bg=Image.new('RGBA',(S,S),(8,6,18,255))
glow=Image.new('RGBA',(S,S),(90,60,220,0)); glow.putalpha(heart.getchannel('A').filter(ImageFilter.GaussianBlur(45)))
bg.alpha_composite(glow); bg.alpha_composite(heart)
for _ in range(260):
    x,y=r.randrange(S),r.randrange(S)
    if heart.getpixel((x,y))[3]==0: ImageDraw.Draw(bg).rectangle([x,y,x+2,y+2],fill=(200,210,255,255))
bg.convert('RGB').resize((512,512),Image.LANCZOS).save('icone-coracao.png')
bg.convert('RGB').resize((128,128),Image.LANCZOS).save('src/main/resources/assets/pantheon/icon.png')
heart.crop((180,30,880,930)).resize((32,40),Image.LANCZOS).save('/tmp/coracao-item.png')
it=Image.new('RGBA',(32,32)); it.paste(heart.crop((100,20,960,940)).resize((30,32),Image.LANCZOS),(1,0))
it.putalpha(it.getchannel('A').point(lambda v:255 if v>110 else 0))
it.save('src/main/resources/assets/pantheon/textures/item/heart.png')
