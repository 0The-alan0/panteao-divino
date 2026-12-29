# Textos em 6 idiomas: menus, grimorio, deuses, dominios, itens.
import json,re
R='src/main/resources/assets/pantheon/lang/'
L=['pt_br','en_us','es_es','fr_fr','ja_jp','zh_cn']
T={}
def t(key,*v): T[key]=v
t('screen.pantheon.gods','✦ Panteão Divino ✦','✦ Divine Pantheon ✦','✦ Panteón Divino ✦','✦ Panthéon Divin ✦','✦ 神々の万神殿 ✦','✦ 神圣万神殿 ✦')
t('screen.pantheon.conquered','Reinos conquistados: %s','Kingdoms conquered: %s','Reinos conquistados: %s','Royaumes conquis : %s','征服した王国: %s','已征服王国:%s')
t('screen.pantheon.locked','Cosmos bloqueado','Cosmos locked','Cosmos bloqueado','Cosmos verrouillé','コスモスは未解放','宇宙未解锁')
t('screen.pantheon.locked_hint','Leve 3 deuses ao nível 10 (%s/3)','Get 3 gods to level 10 (%s/3)','Sube 3 dioses al nivel 10 (%s/3)','Montez 3 dieux au niveau 10 (%s/3)','神を3柱レベル10に (%s/3)','将3位神升到10级 (%s/3)')
t('screen.pantheon.level','Nível %s','Level %s','Nivel %s','Niveau %s','レベル %s','等级 %s')
t('screen.pantheon.power','Poder [X]: %s','Power [X]: %s','Poder [X]: %s','Pouvoir [X] : %s','能力 [X]: %s','能力 [X]:%s')
t('screen.pantheon.power2','Poder 2 [G]: arremessa os planetas','Power 2 [G]: hurls the planets','Poder 2 [G]: lanza los planetas','Pouvoir 2 [G] : lance les planètes','能力2 [G]: 惑星を放つ','能力2 [G]:投掷行星')
t('screen.pantheon.passive','Passiva: %s','Passive: %s','Pasiva: %s','Passif : %s','パッシブ: %s','被动:%s')
t('screen.pantheon.servant','Servo: %s','Servant: %s','Siervo: %s','Serviteur : %s','従者: %s','仆从:%s')
t('screen.pantheon.become','Tornar-se %s','Become %s','Convertirse en %s','Devenir %s','%sになる','成为%s')
t('screen.pantheon.orders','Ordens','Orders','Órdenes','Ordres','命令','指令')
t('screen.pantheon.preferences','Preferências','Preferences','Preferencias','Préférences','設定','偏好')
t('screen.pantheon.preferences.hint','Escolha o seu olho (vale para Eternidade e Galacton)','Pick your eye (Eternity and Galacton)','Elige tu ojo (Eternidad y Galacton)','Choisissez votre œil (Éternité et Galacton)','目を選択 (エタニティとギャラクトン)','选择你的眼睛(永恒与Galacton)')
t('eye.pantheon.style0','Pequeno','Small','Pequeño','Petit','小','小')
t('eye.pantheon.style1','Largo','Wide','Ancho','Large','横長','宽')
t('eye.pantheon.style2','Grande','Big','Grande','Grand','大','大')
t('eye.pantheon.left','esquerdo','left','izquierdo','gauche','左','左')
t('eye.pantheon.right','direito','right','derecho','droit','右','右')
menu={'tab_orders':('Comandos','Commands','Comandos','Commandes','コマンド','命令'),'tab_players':('Jogadores','Players','Jugadores','Joueurs','プレイヤー','玩家'),
'dismiss_one':('Dispensar','Dismiss','Despedir','Renvoyer','解雇','解散'),'no_players':('Nenhum jogador é seu servo ainda.','No player serves you yet.','Ningún jugador te sirve aún.','Aucun joueur ne vous sert.','従者のプレイヤーはいません','还没有玩家为你效力'),
'summon':('Invocar 3 servos','Summon 3 servants','Invocar 3 siervos','Invoquer 3 serviteurs','従者を3体召喚','召唤3个仆从'),'power':('Usar poder','Use power','Usar poder','Utiliser le pouvoir','能力を使う','使用能力'),
'throne':('Construir trono','Build throne','Construir trono','Construire le trône','玉座を建てる','建造王座'),'castle':('Construir castelo','Build castle','Construir castillo','Construire le château','城を建てる','建造城堡'),
'attack':('Atacar reino inimigo','Attack enemy kingdom','Atacar reino enemigo','Attaquer un royaume','敵の王国を攻撃','进攻敌国'),'tp_battle':('Ir para a batalha','Go to battle','Ir a la batalla','Aller au combat','戦場へ','前往战场'),
'realm':('Ir ao seu reino','Go to your realm','Ir a tu reino','Aller à votre royaume','自分の世界へ','前往你的领域'),'home':('Voltar ao mundo normal','Return to the Overworld','Volver al mundo normal','Retour au monde normal','通常世界へ戻る','返回主世界'),
'follow':('Seguir você','Follow me','Seguirte','Me suivre','ついて来い','跟随'),'guard':('Proteger este local','Guard this place','Proteger este lugar','Garder ce lieu','ここを守れ','守卫此地'),
'gather':('Trabalhar / coletar','Work / gather','Trabajar / recoger','Travailler / récolter','働く・収集','工作/采集'),'captain':('Invocar capitão','Summon captain','Invocar capitán','Invoquer le capitaine','隊長を召喚','召唤队长'),
'renounce':('Renunciar ao poder','Renounce power','Renunciar al poder','Renoncer au pouvoir','力を手放す','放弃神力'),
'renounce_confirm':('Voltar a ser um humano normal? Armas, armadura e servos somem.','Become a normal human again? Weapons, armor and servants vanish.','¿Volver a ser humano? Armas, armadura y siervos desaparecen.','Redevenir humain ? Armes, armure et serviteurs disparaissent.','普通の人間に戻りますか？武器・防具・従者は消えます。','变回普通人类？武器、盔甲和仆从都会消失。'),
'dismiss_n':('Dispensar %s servo(s)','Dismiss %s servant(s)','Despedir %s siervo(s)','Renvoyer %s serviteur(s)','従者を%s体解雇','解散%s个仆从')}
for k,v in menu.items(): t('menu.pantheon.'+k,*v)
t('msg.pantheon.dismissed','%s servo(s) dispensado(s).','%s servant(s) dismissed.','%s siervo(s) despedido(s).','%s serviteur(s) renvoyé(s).','従者を%s体解雇しました','已解散%s个仆从')
t('msg.pantheon.mortal','✦ Você é um humano normal. Coma um Coração do Vazio para escolher um deus.','✦ You are a normal human. Eat a Void Heart to choose a god.','✦ Eres un humano normal. Come un Corazón del Vacío para elegir un dios.','✦ Vous êtes un humain normal. Mangez un Cœur du Vide pour choisir un dieu.','✦ あなたは普通の人間です。虚空の心臓を食べて神を選びましょう。','✦ 你是普通人类。吃下虚空之心来选择神明。')
t('msg.pantheon.renounced','✦ Você renunciou ao poder e voltou a ser humano.','✦ You renounced your power and are human again.','✦ Renunciaste al poder y vuelves a ser humano.','✦ Vous avez renoncé au pouvoir et êtes redevenu humain.','✦ 力を手放し、人間に戻りました。','✦ 你放弃了神力，重新成为人类。')
t('duel.pantheon.start_god','%s aceitou a comida: lute!','%s took the food: fight!','%s aceptó la comida: ¡lucha!','%s a pris la nourriture : combattez !','%sが食べ物を受け取った。戦え!','%s收下了食物:开战!')
t('duel.pantheon.start_mortal','Desafie %s! Metade da vida: servo. Quase derrotar: capitão. (90s)','Fight %s! Half health: servant. Near defeat: captain. (90s)','¡Lucha contra %s! Media vida: siervo. Casi vencer: capitán. (90s)','Combattez %s ! Moitié de vie : serviteur. Presque vaincu : capitaine. (90s)','%sに挑め!半分削れば従者、瀕死にすれば隊長 (90秒)','挑战%s!打掉一半生命:仆从;濒死:队长(90秒)')
t('duel.pantheon.challenger','Desafiante','Challenger','Retador','Challenger','挑戦者','挑战者')
t('duel.pantheon.failed','O desafiante não foi digno.','The challenger was not worthy.','El retador no fue digno.','Le challenger n’était pas digne.','挑戦者は資格がなかった','挑战者不够格')
t('duel.pantheon.servant','servo','servant','siervo','serviteur','従者','仆从')
t('duel.pantheon.captain','capitão','captain','capitán','capitaine','隊長','队长')
t('duel.pantheon.you_are','Agora você é %s de %s.','You are now the %s of %s.','Ahora eres %s de %s.','Vous êtes désormais %s de %s.','あなたは%sになった (主: %s)','你现在是%s(主人:%s)')
t('duel.pantheon.now_is','%s agora é seu %s.','%s is now your %s.','%s ahora es tu %s.','%s est désormais votre %s.','%sはあなたの%sになった','%s现在是你的%s')
t('item.pantheon.pantheon_tome','Grimório do Panteão','Pantheon Grimoire','Grimorio del Panteón','Grimoire du Panthéon','万神殿の魔導書','万神殿魔典')
t('item.pantheon.pantheon_tome.tip','Clique direito: tudo sobre o mod','Right-click: everything about the mod','Clic derecho: todo sobre el mod','Clic droit : tout sur le mod','右クリック: MODのすべて','右键:模组全部说明')
t('item.pantheon.heart','Coração do Vazio','Void Heart','Corazón del Vacío','Cœur du Vide','虚空の心臓','虚空之心')
t('item.pantheon.ambrosia','Amrita','Amrita','Amrita','Amrita','アムリタ','甘露')
t('key.pantheon.second_power','Segundo poder','Second power','Segundo poder','Second pouvoir','第2の能力','第二能力')
t('key.pantheon.open_commands','Ordens','Orders','Órdenes','Ordres','命令','指令')
t('key.pantheon.summon_servants','Invocar servos','Summon servants','Invocar siervos','Invoquer des serviteurs','従者召喚','召唤仆从')
t('key.pantheon.use_power','Usar poder','Use power','Usar poder','Utiliser le pouvoir','能力を使う','使用能力')
t('key.categories.pantheon','Panteão Divino','Divine Pantheon','Panteón Divino','Panthéon Divin','神々の万神殿','神圣万神殿')
t('itemGroup.pantheon.main','Panteão Divino','Divine Pantheon','Panteón Divino','Panthéon Divin','神々の万神殿','神圣万神殿')
G={}
def g(i,*v): G[i]=v
g('start','Começo|Você nasce com o Coração do Vazio e este Grimório.\nComa o coração para visitar a Eternidade.\nReceita: 2 carnes podres, 1 fragmento de ametista, 1 bloco de redstone.','Getting started|You start with the Void Heart and this Grimoire.\nEat the heart to visit Eternity.\nRecipe: 2 rotten flesh, 1 amethyst shard, 1 redstone block.','Inicio|Empiezas con el Corazón del Vacío y este Grimorio.\nCómelo para visitar a la Eternidad.\nReceta: 2 carnes podridas, 1 fragmento de amatista, 1 bloque de redstone.','Débuter|Vous commencez avec le Cœur du Vide et ce Grimoire.\nMangez le cœur pour visiter l’Éternité.\nRecette : 2 chairs putréfiées, 1 éclat d’améthyste, 1 bloc de redstone.','はじめに|虚空の心臓とこの魔導書を持って始まります。\n心臓を食べるとエタニティに会えます。\nレシピ: 腐肉2、アメジストの欠片1、レッドストーンブロック1','入门|开局获得虚空之心和本魔典。\n吃下心脏即可拜访永恒。\n配方:腐肉×2、紫水晶碎片×1、红石块×1。')
g('choose','Escolher um deus|Na Eternidade, clique com o botão direito nela.\nEscolha a área, o deus e confirme.\nVocê recebe arma e armadura.','Choosing a god|In Eternity’s realm, right-click Eternity.\nPick a domain and a god, then confirm.\nYou receive weapon and armor.','Elegir un dios|En su reino, haz clic derecho en la Eternidad.\nElige dominio y dios.\nRecibes arma y armadura.','Choisir un dieu|Dans son royaume, clic droit sur l’Éternité.\nChoisissez un domaine et un dieu.\nVous recevez arme et armure.','神を選ぶ|エタニティの世界で右クリック。\n領域と神を選んで決定。\n武器と防具がもらえます。','选择神祇|在永恒领域右键点击永恒。\n选择领域与神祇并确认。\n获得武器和盔甲。')
g('levels','Níveis|Derrote inimigos para subir o deus atual até o nível 20.\nPoderes ficam maiores a cada nível.','Levels|Defeat enemies to level your god up to 20.\nPowers grow with each level.','Niveles|Derrota enemigos para subir tu dios hasta 20.\nLos poderes crecen.','Niveaux|Battez des ennemis pour monter votre dieu jusqu’à 20.\nLes pouvoirs grandissent.','レベル|敵を倒すと神のレベルが上がります(最大20)。\n能力も強くなります。','等级|击败敌人提升当前神祇,最高20级。\n能力随之增强。')
g('cosmos','Cosmos|Leve 3 deuses ao nível 10 para abrir o cadeado.\nIsso libera a Eternidade e Galacton.\nGalacton é o Devorador de Mundos: gigante e voa.','Cosmos|Get 3 gods to level 10 to open the lock.\nThis unlocks Eternity and Galacton.\nGalacton is the Devourer of Worlds: giant and flying.','Cosmos|Sube 3 dioses al nivel 10 para abrir el candado.\nDesbloqueas Eternidad y Galacton.\nGalacton es el Devorador de Mundos.','Cosmos|Montez 3 dieux au niveau 10 pour ouvrir le cadenas.\nCela débloque Éternité et Galacton.\nGalacton est le Dévoreur de Mondes.','コスモス|神3柱をレベル10にすると解放。\nエタニティとギャラクトンが選べます。\nギャラクトンは世界を喰らう巨人です。','宇宙|将3位神升到10级即可解锁。\n可选择永恒与Galacton。\nGalacton是吞噬世界者:巨大且能飞行。')
g('eternity','Eternidade|Corpo feito de Vazio, um único olho branco.\nX: Big Bang. G: planetas em sequência.\nEm Preferências, escolha o olho.\nSua fruta é a Amrita.','Eternity|A body made of Void with a single white eye.\nX: Big Bang. G: planets one after another.\nPick the eye under Preferences.\nIts fruit is Amrita.','Eternidad|Cuerpo de Vacío con un solo ojo blanco.\nX: Big Bang. G: planetas seguidos.\nElige el ojo en Preferencias.\nSu fruta es Amrita.','Éternité|Un corps de Vide avec un seul œil blanc.\nX : Big Bang. G : planètes à la suite.\nChoisissez l’œil dans Préférences.\nSon fruit : Amrita.','エタニティ|虚空の体と白い一つ目。\nX: ビッグバン G: 惑星の連射\n目は設定で選べます。\n果実はアムリタ。','永恒|虚空之躯,只有一只白眼。\nX:大爆炸。G:连续投掷行星。\n在偏好中选择眼睛。\n它的果实是甘露。')
g('powers','Poderes|X usa o poder do deus, com tempo de recarga.\nCada área tem efeitos próprios.','Powers|X casts your god’s power, with a cooldown.\nEach domain has its own effects.','Poderes|X usa el poder, con recarga.\nCada dominio tiene sus efectos.','Pouvoirs|X lance le pouvoir, avec un délai.\nChaque domaine a ses effets.','能力|Xで神の能力を使用(クールダウンあり)。\n領域ごとに効果が違います。','能力|按X施放神力,有冷却时间。\n各领域效果不同。')
g('weapons','Armas|Segure o botão direito para mirar e arremessar.\nThor: Shift + botão direito para voar.\nEternidade: botão direito é um arco sem munição; Shift + botão direito joga a espada.','Weapons|Hold right-click to aim and throw.\nThor: Shift + right-click to fly.\nEternity: right-click is a bow with endless arrows; Shift + right-click throws the sword.','Armas|Mantén clic derecho para lanzar.\nThor: Shift + clic derecho para volar.\nEternidad: arco sin munición; Shift lanza la espada.','Armes|Maintenez le clic droit pour lancer.\nThor : Maj + clic droit pour voler.\nÉternité : arc sans munitions ; Maj lance l’épée.','武器|右クリック長押しで狙って投げます。\nトール: Shift+右クリックで飛行。\nエタニティ: 右クリックは矢が無限の弓、Shift+右クリックで剣を投げる。','武器|按住右键瞄准投掷。\n托尔:Shift+右键飞行。\n永恒:右键为无限箭矢的弓;Shift+右键掷剑。')
g('food','Comidas|Cada deus tem a sua. Um mortal fica forte ao comer e vira servo.\nDê a um morador, ou a um jogador, para desafiá-lo.','Food|Each god has one. Mortals who eat it grow strong and serve.\nGive it to a villager or player to challenge them.','Comidas|Cada dios tiene la suya.\nDásela a un aldeano o jugador para retarlo.','Nourriture|Chaque dieu a la sienne.\nDonnez-la à un villageois ou un joueur pour le défier.','食べ物|神ごとに専用の食べ物があります。\n村人やプレイヤーに与えると決闘になります。','食物|每位神有专属食物。\n交给村民或玩家即可发起挑战。')
g('servants','Servos e duelos|Depois de comer, o desafiante luta com você por 90s.\nTirou metade da sua vida: servo. Quase derrotou: capitão.\nPara jogadores: entregue a comida e deixe que comam perto de você.\nNo menu H você muda o cargo ou dispensa.','Servants|After eating, the challenger fights you for 90s.\nTakes half your health: servant. Nearly beats you: captain.\nPlayers: hand them the food and let them eat near you.\nPress H to change rank or dismiss.','Siervos|El retador lucha contigo 90s.\nMitad de vida: siervo. Casi vencerte: capitán.\nJugadores: que coman cerca de ti.\nCon H cambias el rango.','Serviteurs|Le challenger vous affronte 90s.\nMoitié de vie : serviteur. Presque vaincu : capitaine.\nJoueurs : qu’ils mangent près de vous.\nH pour changer le rang.','従者と決闘|食べた挑戦者と90秒戦います。\n体力を半分削られると従者、瀕死で隊長。\nプレイヤーは近くで食べてもらいます。\nHで役職変更や解雇。','仆从与决斗|挑战者与你战斗90秒。\n打掉一半生命成为仆从,濒死成为队长。\n玩家需在你附近进食。\n按H更改职位或解散。')
g('build','Construir e guerra|No menu H: construa trono e castelo, declare guerra e vá à batalha.\nVencer dá itens e níveis.','Building and war|Press H to build, declare war and travel to battle.\nWinning gives items and levels.','Obras y guerra|Con H construyes y declaras guerra.\nGanar da premios.','Bâtir et guerre|H pour construire et faire la guerre.\nGagner donne des récompenses.','玉座・城・戦争|Hメニューで建築や宣戦ができます。\n勝つと報酬があります。','王座、城堡与战争|按H建造、宣战并参战。\n胜利获得奖励。')
g('realms','Reinos|Cada deus tem um reino; Thor, Odin e Loki dividem Asgard.\nDeuses da lua vivem na Lua.\nIr e voltar pelo menu H.','Realms|Each god has a realm; Thor, Odin and Loki share Asgard.\nMoon gods live on the Moon.\nTravel from the H menu.','Reinos|Cada dios tiene su reino; Thor, Odín y Loki comparten Asgard.\nViaja desde H.','Royaumes|Chaque dieu a son royaume ; Thor, Odin et Loki partagent Asgard.\nVoyagez via H.','世界|神ごとに世界があり、トール・オーディン・ロキはアスガルドを共有。\nHから移動します。','领域|每位神有自己的领域;托尔、奥丁、洛基共享阿斯加德。\n从H菜单往返。')
g('keys','Teclas|X: poder\nG: planetas (Eternidade)\nH: ordens\nR: invocar servos','Keys|X: power\nG: planets (Eternity)\nH: orders\nR: summon servants','Teclas|X: poder\nG: planetas\nH: órdenes\nR: invocar','Touches|X : pouvoir\nG : planètes\nH : ordres\nR : invoquer','キー|X: 能力\nG: 惑星(エタニティ)\nH: 命令\nR: 従者召喚','按键|X:能力\nG:行星(永恒)\nH:指令\nR:召唤仆从')
for k,v in G.items():
    t(f'guide.pantheon.{k}.title',*[x.split('|')[0] for x in v]); t(f'guide.pantheon.{k}.text',*[x.split('|')[1] for x in v])
dom={'desert':('Deserto','Desert','Desierto','Désert','砂漠','沙漠'),'moon':('Lua','Moon','Luna','Lune','月','月亮'),'sun':('Sol','Sun','Sol','Soleil','太陽','太阳'),'ocean':('Oceano','Ocean','Océano','Océan','海','海洋'),'sky':('Céu e Trovão','Sky','Cielo','Ciel','天空','天空'),'underworld':('Submundo','Underworld','Inframundo','Enfers','冥界','冥界'),'winter':('Inverno','Winter','Invierno','Hiver','冬','寒冬'),'asgard':('Asgard','Asgard','Asgard','Asgard','アスガルド','阿斯加德'),'cosmic':('Cosmos','Cosmos','Cosmos','Cosmos','コスモス','宇宙')}
for k,v in dom.items(): t('domain.pantheon.'+k,*v)
exec(open('tools/deuses_idiomas.py').read())
for i,lang in enumerate(L):
    try: d=json.load(open(R+lang+'.json'))
    except FileNotFoundError: d={}
    for k,v in T.items(): d[k]=v[i]
    for k in [k for k in d if 'divine_scepter' in k or 'command_banner' in k or k=='key.pantheon.open_gods']: del d[k]
    json.dump(d,open(R+lang+'.json','w'),ensure_ascii=False,indent=1)
# nomes de itens nos idiomas novos
pt=json.load(open(R+'pt_br.json')); en=json.load(open(R+'en_us.json'))
W={'helmet':('Casco de {}','Casque de {}','{}の兜','{}头盔'),'chestplate':('Peto de {}','Plastron de {}','{}の胸当て','{}胸甲'),'leggings':('Grebas de {}','Jambières de {}','{}の脚甲','{}护腿'),'boots':('Botas de {}','Bottes de {}','{}のブーツ','{}靴子'),'weapon':('Arma de {}','Arme de {}','{}の武器','{}的武器')}
ids=[k.split('.')[2] for k in T if k.startswith('god.') and k.endswith('.name')]
for n,lang in enumerate(['es_es','fr_fr','ja_jp','zh_cn']):
    d=json.load(open(R+lang+'.json'))
    for k,v in en.items(): d.setdefault(k,v)
    for i in ids:
        name=T[f'god.pantheon.{i}.name'][n+2]
        for part,w in W.items():
            for pre,tag in (('',''),('captain_',' ★'),('servant_',' ◆')):
                key=f'item.pantheon.{pre}{i}_{part}'
                if key in en: d[key]=w[n].format(name)+tag
        key=f'item.pantheon.food_{i}'
        if key in en: d[key]=('Comida de {}','Mets de {}','{}の供物','{}的供品')[n].format(name)
    json.dump(d,open(R+lang+'.json','w'),ensure_ascii=False,indent=1)
