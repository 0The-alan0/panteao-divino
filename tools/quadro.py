# quadro do Eternity a partir da captura enviada (sem HUD nem mira)
import sys
from PIL import Image
im=Image.open(sys.argv[1]).convert('RGB')
for y in range(376,410):   # apaga a mira
    for x in range(226,262):
        if (228<=x<=259 and 389<=y<=395) or (240<=x<=247 and 377<=y<=408): im.putpixel((x,y),im.getpixel((x-22,y+(0))))
im=im.crop((10,100,595,685)).resize((256,256),Image.LANCZOS)
d='src/main/resources/assets/pantheon/textures/painting/'
import os; os.makedirs(d,exist_ok=True); im.save(d+'eternity.png')
