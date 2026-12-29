# Frutas e comidas de cada deus, 32x32, luz de cima a esquerda e detalhes proprios
import math, random, zlib
from PIL import Image, ImageDraw
from pixel import tone
def blank(): return Image.new('RGBA',(32,32))
def shade(mask,col,im,tex=0,key=''):
    w=mask.load(); px=[(x,y) for y in range(32) for x in range(32) if w[x,y]]
    xs=[p[0] for p in px]; ys=[p[1] for p in px]
    cx=(min(xs)+max(xs))/2; cy=(min(ys)+max(ys))/2; rx=max(1,(max(xs)-min(xs))/2); ry=max(1,(max(ys)-min(ys))/2)
    for x,y in px:
        d=(x-cx)/rx*.7+(y-cy)/ry*.7
        s=2 if d<-.75 else 1 if d<-.35 else 0 if d<.25 else -1 if d<.7 else -2
        if tex and zlib.crc32(f'{key}{x//2},{y//2}'.encode())%100<tex: s-=1
        edge=any(not(0<=x+a<32 and 0<=y+b<32 and w[x+a,y+b]) for a,b in((1,0),(0,1),(-1,0),(0,-1)))
        if edge: s=-3 if d>-.3 else -2
        im.putpixel((x,y),tone(col,s))
def shape(im,col,draw,tex=0,key=''):
    m=Image.new('1',(32,32)); draw(ImageDraw.Draw(m)); shade(m,col,im,tex,key)
def ell(im,col,box,**k): shape(im,col,lambda d:d.ellipse(box,fill=1),**k)
def poly(im,col,pts,**k): shape(im,col,lambda d:d.polygon(pts,fill=1),**k)
def leaf(im,x,y,dx=1,col=(72,150,60)):
    poly(im,col,[(x,y),(x+4*dx,y-3),(x+9*dx,y-3),(x+6*dx,y+1),(x+2*dx,y+2)])
    ImageDraw.Draw(im).line([x+dx,y,x+6*dx,y-2],fill=tone(col,2))
def stem(im,x=16,y=7): ImageDraw.Draw(im).line([x,y,x+1,y-4],fill=(105,70,40,255),width=2)
def shine(im,x,y):
    for p in((x,y),(x+1,y),(x,y+1),(x+3,y+3)): im.putpixel(p,(255,255,255,255))
def dots(im,col,pts):
    d=ImageDraw.Draw(im)
    for x,y in pts: d.point((x,y),fill=col+(255,))
def cluster(im,col,centers,r,key):
    for i,(x,y) in enumerate(centers):
        ell(im,col,[x-r,y-r,x+r,y+r]); im.putpixel((x-1,y-1),tone(col,3))
def fruit(g):
    im=blank(); d=ImageDraw.Draw(im)
    if g=='anubis':      # tamaras
        for i,b in enumerate([[6,11,14,27],[17,12,25,28],[11,9,20,26]]): ell(im,(120,58,48),b,tex=30,key=g+str(i))
        stem(im,15,10); leaf(im,17,8); shine(im,13,13)
    elif g=='seth':      # pimenta
        poly(im,(212,52,30),[(10,7),(19,6),(23,12),(22,19),(17,26),(8,29),(13,22),(14,16),(9,12)])
        poly(im,(80,140,50),[(10,8),(14,4),(19,7),(15,10)]); stem(im,14,6); shine(im,17,11)
    elif g=='khonshu':   # fruto crescente
        m=Image.new('1',(32,32)); dm=ImageDraw.Draw(m); dm.ellipse([4,4,27,28],fill=1); dm.ellipse([11,0,34,23],fill=0); shade(m,(190,200,236),im,20,g)
        dots(im,(255,255,255),[(24,8),(21,13),(27,16),(23,3)]); shine(im,7,15)
    elif g=='artemis':   # amoras
        cluster(im,(78,64,170),[(12,13),(19,12),(9,19),(16,19),(23,18),(12,25),(19,25)],4,g); leaf(im,15,8,-1); leaf(im,16,8); stem(im,15,9)
    elif g=='ra':        # figo solar
        poly(im,(236,150,30),[(15,6),(18,6),(20,12),(26,18),(25,25),(19,29),(12,29),(6,25),(6,18),(13,12)],tex=18,key=g)
        d.line([15,13,11,27],fill=tone((236,150,30),-1)); d.line([18,13,21,27],fill=tone((236,150,30),-1))
        dots(im,(255,240,150),[(3,12),(4,13),(28,12),(27,13),(16,2),(17,2)]); stem(im,16,7); shine(im,11,17)
    elif g=='apolo':     # louros de mel
        ell(im,(240,176,40),[9,11,23,27])
        for y in(9,14,19,24): leaf(im,8,y,-1,(150,160,50)); leaf(im,23,y,1,(150,160,50))
        shine(im,12,14)
    elif g=='poseidon':  # perola na concha
        poly(im,(64,176,180),[(3,17),(7,10),(13,7),(19,7),(25,10),(29,17),(22,27),(10,27)])
        for x in(5,10,16,22,27): d.line([x,13,16,26],fill=tone((64,176,180),-1))
        ell(im,(228,232,250),[10,13,22,25]); shine(im,13,16)
    elif g=='sobek':     # fruto do nilo
        ell(im,(96,140,52),[7,6,24,29],tex=40,key=g); dots(im,(190,210,100),[(11,12),(15,17),(20,13),(12,22),(19,24),(17,9)]); leaf(im,16,6); stem(im); shine(im,10,10)
    elif g in('zeus','thor'):  # taca de nectar / hidromel
        liq=(255,200,60) if g=='zeus' else (214,140,40); cup=(236,196,70) if g=='zeus' else (132,96,60)
        if g=='zeus':
            poly(im,cup,[(7,9),(25,9),(22,18),(18,21),(18,25),(23,28),(9,28),(14,25),(14,21),(10,18)]); ell(im,liq,[8,6,24,12]); dots(im,(255,255,220),[(12,3),(18,2),(22,5)])
        else:
            poly(im,cup,[(7,10),(21,10),(20,28),(8,28)],tex=25,key=g); poly(im,cup,[(21,13),(27,14),(27,22),(21,24),(21,21),(24,20),(24,17),(21,16)])
            for y in(13,24): d.line([8,y,20,y],fill=(170,180,196,255),width=2)
            cluster(im,(244,238,220),[(9,9),(14,7),(19,9)],3,g); d.line([15,15,12,19,16,19,13,23],fill=(150,225,255,255))
    elif g=='odin':      # maca dourada
        ell(im,(240,186,40),[5,9,19,29]); ell(im,(240,186,40),[13,9,27,29]); ell(im,(240,186,40),[8,10,24,29])
        stem(im,16,11); leaf(im,17,8); dots(im,(150,100,20),[(13,19),(13,20),(13,21),(14,22),(19,17),(20,18)]); shine(im,9,14)
    elif g=='loki':      # fruto trapaceiro
        ell(im,(60,170,70),[6,10,26,29]); poly(im,(60,170,70),[(16,11),(22,5),(27,6),(24,11)])
        poly(im,(130,60,170),[(17,12),(24,14),(26,22),(21,28),(17,28),(20,20)]); d.line([10,19,13,20],fill=(20,50,20,255),width=2); d.line([19,21,23,19],fill=(20,50,20,255),width=2)
        d.arc([10,19,22,26],20,160,fill=(20,50,20,255)); stem(im,15,11); shine(im,10,13)
    elif g=='hades':     # roma aberta
        ell(im,(150,34,56),[4,9,28,30]); poly(im,(150,34,56),[(11,10),(12,3),(15,7),(17,2),(19,7),(22,3),(21,10)])
        ell(im,(240,214,170),[9,14,24,27]); cluster(im,(208,24,60),[(13,18),(18,17),(21,21),(12,23),(17,22),(16,25)],2,g)
    elif g=='ares':      # carne de batalha
        ell(im,(166,62,40),[3,8,23,25],tex=30,key=g); poly(im,(232,224,200),[(19,20),(26,26),(24,29),(17,23)]); ell(im,(232,224,200),[23,23,29,28]); ell(im,(232,224,200),[21,25,26,30])
        for x in(8,12,16): d.line([x,11,x-3,20],fill=tone((166,62,40),-2),width=1)
        shine(im,8,11)
    elif g=='skadi':     # baga da geleira
        cluster(im,(86,170,224),[(11,15),(20,13),(16,21),(8,23),(23,22),(15,27)],4,g); leaf(im,15,9,-1,(120,170,180)); leaf(im,16,9,1,(120,170,180)); dots(im,(255,255,255),[(5,9),(27,7),(28,28)])
    elif g=='quione':    # cristal de neve doce
        for pts in([(16,2),(21,11),(16,30),(11,11)],[(6,12),(11,14),(13,27),(5,21)],[(25,10),(28,19),(19,28),(21,14)]): poly(im,(150,214,246),pts)
        d.line([16,4,16,27],fill=(255,255,255,255)); shine(im,13,9)
    elif g=='boreas':    # pessego do vento
        ell(im,(240,160,150),[6,10,26,29],tex=12,key=g); d.line([16,11,13,19,16,28],fill=tone((240,160,150),-2)); leaf(im,17,8,1,(100,170,170)); stem(im,16,11)
        for y,x0 in((6,2),(15,1),(24,0)): d.line([x0,y,x0+6,y],fill=(220,245,255,255)); d.point((x0+7,y-1),fill=(220,245,255,255))
        shine(im,19,14)
    elif g=='atena':     # azeitonas
        d.line([4,27,27,5],fill=(110,80,45,255),width=2); leaf(im,12,17,-1,(120,140,90)); leaf(im,20,10,1,(120,140,90)); leaf(im,19,13,1,(120,140,90))
        ell(im,(116,140,44),[5,6,15,18]); ell(im,(84,60,110),[15,17,25,29]); shine(im,8,9); shine(im,18,20)
    elif g=='hermes':    # uvas aladas
        cluster(im,(150,80,170),[(12,12),(17,11),(22,13),(14,17),(19,18),(16,23),(16,28)],3,g); stem(im,17,9)
        for s,x in((-1,9),(1,24)):
            for k in range(3): poly(im,(236,236,246),[(x,13+k*3),(x+s*8,7+k*4),(x+s*6,13+k*4)])
    elif g=='hefesto':   # pao da forja
        ell(im,(196,122,52),[3,11,29,28],tex=22,key=g)
        for x in(9,15,21): d.line([x,14,x+4,22],fill=(255,150,30,255),width=2); d.line([x+1,15,x+3,20],fill=(255,230,120,255))
        dots(im,(255,170,40),[(10,6),(11,7),(18,4),(23,7),(22,6)])
    elif g=='galacton':  # nucleo de um mundo
        ell(im,(96,46,150),[4,4,28,28],tex=35,key=g); d.line([9,9,15,14,13,20,19,26],fill=(255,120,255,255),width=2); d.line([15,14,23,11,26,17],fill=(255,120,255,255))
        dots(im,(255,225,255),[(15,14),(16,14),(13,20),(23,11)]); shine(im,9,8)
    else: ell(im,(200,80,80),[7,8,25,28]); stem(im); leaf(im,17,7)
    return im
