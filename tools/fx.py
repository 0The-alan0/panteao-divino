from PIL import Image,ImageDraw
import math,random
R='src/main/resources/assets/pantheon/textures/'
import os; os.makedirs(R+'fx',exist_ok=True); r=random.Random(3)
beam=Image.new('RGBA',(64,64))
for x in range(64):
    s=r.uniform(.45,1)
    for y in range(64): beam.putpixel((x,y),(255,255,255,int(255*s*(.75+.25*math.sin(y/64*math.tau*3+x)))))
beam.save(R+'fx/beam.png')
S=256
def ring():
    im=Image.new('RGBA',(S,S)); 
    for y in range(S):
        for x in range(S):
            d=math.hypot(x-127.5,y-127.5)/127.5
            a=max(0,1-abs(d-.85)/.14)
            im.putpixel((x,y),(255,255,255,int(255*a)))
    return im
ring().save(R+'fx/ring.png')
m=Image.new('RGBA',(S,S)); d=ImageDraw.Draw(m); c=128
for rad,w in((124,5),(108,2),(72,4),(30,3)): d.ellipse([c-rad,c-rad,c+rad,c+rad],outline=(255,255,255,235),width=w)
for k in range(8):
    a=math.tau*k/8; b=math.tau*(k+3)/8
    d.line([(c+72*math.cos(a),c+72*math.sin(a)),(c+72*math.cos(b),c+72*math.sin(b))],fill=(255,255,255,235),width=4)
for k in range(24):
    a=math.tau*k/24; px,py=c+90*math.cos(a),c+90*math.sin(a)
    pts=[(px+r.randint(-7,7),py+r.randint(-7,7)) for _ in range(4)]
    d.line(pts,fill=(255,255,255,220),width=2)
m.save(R+'fx/mark.png')
for i,(a,b) in enumerate([((60,120,220),(70,180,90)),((200,110,60),(235,190,130)),((150,90,200),(230,170,240)),((90,200,200),(240,250,255))]):
    p=Image.new('RGBA',(64,32))
    for y in range(32):
        for x in range(64):
            n=math.sin(x*.31+i)+math.sin(y*.7+x*.12)
            p.putpixel((x,y),(a if n<.3 else b)+(255,))
    p.save(R+f'fx/planet{i}.png')
