base=json.load(open(D+'dimension_type/eternity_realm.json'))
void={"type":"minecraft:flat","settings":{"biome":"minecraft:the_void","layers":[],"structure_overrides":[],"features":False,"lakes":False}}
water=json.load(open(D+'dimension/eternity_realm.json'))['generator']
worlds={'anubis':13000,'seth':12500,'khonshu':18000,'artemis':15000,'ra':6000,'apolo':1000,'poseidon':6000,'sobek':12000,'zeus':3000,'hades':18000,'ares':12800,
 'skadi':23500,'quione':6000,'boreas':14000,'atena':8000,'hermes':23200,'hefesto':18000,'asgard':13800,'cosmic':18000}
for n,time in worlds.items():
    t=dict(base,fixed_time=time,ambient_light=0.7,height=384,logical_height=384)
    if n in('hades','hefesto'): t.update(effects='minecraft:the_nether',has_skylight=False,ambient_light=0.6)
    json.dump(t,open(D+f'dimension_type/world_{n}.json','w'),indent=1)
    json.dump({"type":f"pantheon:world_{n}","generator":water if n=='cosmic' else void},open(D+f'dimension/world_{n}.json','w'),indent=1)
