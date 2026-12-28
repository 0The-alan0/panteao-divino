# Regras de pixel art: rampas curtas com leve troca de matiz, luz de cima/esquerda,
# manchas em grupos (sem ruido de pixel solto) e contorno mais escuro embaixo/direita.
import colorsys, zlib
from PIL import Image
def _to(h,t,a):
    d=((t-h+.5)%1)-.5
    return (h+max(-a,min(a,d)))%1
def tone(c,s):
    s=max(-3,min(3,s))
    h,sat,v=colorsys.rgb_to_hsv(*[x/255 for x in c[:3]])
    if s<0:
        h=_to(h,.69,.022*-s); sat=min(1,sat+.05*-s) if sat>.08 else sat+.02*-s; v*=(1,.84,.69,.55)[-s]
    elif s>0:
        h=_to(h,.14,.018*s); sat*=1-.11*s; v=v+(1-v)*.2*s+.035*s
    return tuple(int(round(x*255)) for x in colorsys.hsv_to_rgb(h,max(0,min(1,sat)),max(0,min(1,v))))+(255,)
def blob(key,u,v,size=3):   # 0..99, igual para um grupo de pixels vizinhos
    return zlib.crc32(f'{key}:{(u+(v//2)%2)//size}:{v//2}'.encode())%100
def cloth(key,u,v,w,h,face):
    s={'top':1,'front':0,'back':-1,'left':-1,'right':-1,'bot':-2}[face]
    drip=1+zlib.crc32(f'{key}:{face}:{u//2}'.encode())%3   # sombra irregular na borda de baixo
    if v>=h-drip: s-=2
    elif v>=h-drip-2: s-=1
    elif u+v<5 or (v<2 and blob(key,u,v)<50): s+=1
    elif u>=w-2: s-=1
    else:
        b=blob(key+face,u,v)
        if b<9: s-=1
        elif b>93: s+=1
    return s
def polish(path):   # icones de item
    im=Image.open(path).convert('RGBA'); w,h=im.size; src=im.copy()
    def a(x,y): return 0<=x<w and 0<=y<h and src.getpixel((x,y))[3]>0
    for y in range(h):
        for x in range(w):
            p=src.getpixel((x,y))
            if not p[3]: continue
            if not a(x+1,y) or not a(x,y+1): s=-2
            elif not a(x-1,y) or not a(x,y-1): s=-1
            elif not a(x-2,y) or not a(x,y-2) or not a(x-1,y-1): s=1
            elif not a(x+2,y) or not a(x,y+2): s=-1
            else: continue
            im.putpixel((x,y),tone(p,s))
    im.save(path)
