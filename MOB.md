# MOB.md — Mobs de Mob Invasion !

> **Rappel permanent.** Aucune mécanique d'invasion à long terme sans demande explicite. Le futur mode invasion (style Fungal Infection: Spore) est une **note de vision**, jamais une tâche. L'emprise des parasites reste locale à l'Entre-Monde.

Cible : Fabric 1.21.1, Yarn, GeckoLib 4.9.6, Blockbench (`.geo.json` + `.animation.json`), package `net.melvunx.mobinvasion`, namespace `mob-invasion` (`mob-invasion:<snake_case>`, sans accent). Statuts **fait** / **à faire** avec la phase (2 troupes D et C, 3 lieutenants B et A et rituel, 5 parasites, 6 souverains et boss, 7 faune). **Aucun mob n'est codé à ce jour** ; seul le portail zombie est fait (voir `PORTAL.md`).

## Sommaire

1. [Conventions communes](#1-conventions-communes)
2. [Zombies — horde de Morvak](#2-zombies)
3. [Squelettes — les Rallumés d'Ossyra](#3-squelettes)
4. [Creepers — les démolisseurs de Pyrrax](#4-creepers)
5. [Endermen — les Portiers de Vaëth](#5-endermen)
6. [Nether — les Rallumés d'Ignar, Ossignar](#6-nether)
7. [Parasites](#7-parasites)
8. [Faune et flore natives de l'Entre-Monde](#8-faune-et-flore-natives)
9. [Entités annexes](#9-entités-annexes)
10. [Tableau d'état](#10-tableau-détat)
11. [Points incertains](#11-points-incertains)

---

## 1. Conventions communes

- **Hiérarchie d'os** : `root > body > head, left_arm, right_arm, left_leg, right_leg` + **un os par pièce d'équipement**, en `snake_case`, pour animer chaque pièce seule. Les listes ci-dessous donnent les os **en plus** de ces 5 membres, sauf mention.
- **Creepers** : `root, body, head, leg_front_left, leg_front_right, leg_back_left, leg_back_right` : **4 pattes, aucun bras**. Tout se monte sur harnais, dos, museau ou pattes.
- **Lumineux** : calque `_glowmask` (auto-lumière GeckoLib, à confirmer dans sa doc). Marque `(glow)`.
- **Textures** : 64×64 (D, C), 128×128 (B, A), 256×256 (S et boss) + glowmask.
- **Taille** (grade) : D ≈ zombie normal (1,95 bloc) ; C et B un peu plus massifs ; A grands ; S très grand ; hitbox proportionnelle. Les hauteurs et noms d'os sont des bases à régler dans Blockbench.
- **Animations de base** : `idle, walk, attack, hurt, death` + capacités propres du mob. Une téléportation enderman = particules + `blink_out` puis `blink_in`.
- **Grades** : D troupe, C spécialiste, B élite d'escorte, A lieutenant (tiré au rituel), S souverain/boss.
- **Couleurs** : cyan = technologie ; vert #7FA82E / #C8E65A = parasites uniquement (nodule, greffe, portail corrompu) ; orange fusion #FF7A18 = creepers (verre et métal) ; braise #D9782D / #F0B060 = Nether ; bleu d'âme #4D86C9 / #A8C8F0 = Ossyra et Rallumés ; noir et éclats pâles = Vaëth. Jamais de vert hors parasites (un exilé de portail corrompu fait exception).
- **Lieutenants** : tirage 60 % courant / 30 % rare / 10 % très rare à chaque rituel ; la Reine-ruche en est exclue.
- **Marqueur A/S** : greffe de nuque pour zombies, creepers, endermen ; os-relais bleu d'âme (squelettes) et braise-sceau (Nether) pour les Rallumés, libres et sans greffe.
- Butin de chaque mob : voir `ITEM.md`.

---

## 2. Zombies

**Faction** : horde de Morvak, ouvriers de carrière et de chantier. Matériel de ferraille arrachée aux foreuses mortes ; plus le grade monte, plus la machine est greffée. B, C et D n'ont pas de vert, sauf s'ils sortent d'un portail corrompu.

| Id | Nom | Gr. | Taille | Os en plus | Animations clés | Tex. | Lieutenant | État | Phase |
|---|---|---|---|---|---|---|---|---|---|
| `morvak` | Morvak, Maître de la Horde | S | 4,5 (large 2,2) | chest_core (glow), neck_graft (vert), crane_shoulder, crane_upper, crane_fore, claw_1 à 3 | idle, walk, summon (relève les morts), slam (onde de choc), phase_2, death | 256+glow | — | à faire | 6 |
| `gravedigger` | Le Fossoyeur | A | 2,5 | hod, shovel, hook | idle, walk, dig, unearth, hurt, death | 128 | 60 % courant | à faire | 3 |
| `nurse` | La Nourrice | A | 2,4 | harness, baby_1 à 3, bottle, gauge (glow) | idle (berce), walk, release, rage, death | 128 | 30 % rare | à faire | 3 |
| `grafted_colossus` | Le Colosse greffé | A | 3,2 | giant_arm, piston (glow), plate | idle, walk lent, windup, slam, death | 128 | 10 % très rare | à faire | 3 |
| `gatekeeper` | Le Garde-porte | B | 2,2 | door_shield, crack (glow) | idle, walk, shield_bash, shield_break, death | 128 | — | à faire | 3 |
| `bellringer` | Le Sonneur | B | 2,1 | bell_frame, bell, clapper, ring_glow | idle, walk, ring (relève un mort), death | 128 | — | à faire | 3 |
| `shoveler` | Le Pelleteur | C | 2,1 | drill_pick, drill_bit, coil (glow) | idle, walk, mine, drill_spin, death | 64 | — | à faire | 2 |
| `diver` | Le Plongeur | C | 2,0 | diving_helmet, porthole (glow), hose_l_1 à 3, hose_r_1 à 3 | idle, walk, suck, panic, death | 64 | — | à faire | 2 |
| `castoff` | Le Rebut | D | 1,95 | shoulder_plate, lamp, rags | idle, walk (traînant), attack, death | 64 | — | à faire | 2 |
| `woodlouse` | Le Cloporte | D | 0,95 (bébé) | bucket_helmet, strap | idle, run (penché), attack (saute), death | 64 | — | à faire | 2 |

Comportements et silhouettes (source board Zombies) :

- **Morvak** : torse énorme et voûté, bras gauche de zombie, **bras droit remplacé par un bras-grue** plus grand que le corps, greffe vive à la nuque (il ne la voit pas). Phase 1 : il relève ses morts autour de l'arène ; phase 2 : le bras-grue frappe le sol et la greffe de nuque s'allume, la **Fendeuse** peut l'y sectionner.
- **Fossoyeur** : plante sa pelle et déterre des D autour du joueur, puis se couvre derrière les tas de terre.
- **Nourrice** : lâche ses bébés en grappe ; si on les tue, elle entre en **rage**.
- **Colosse greffé** : avance lentement, frappe le sol, le vérin s'allume en cyan avant l'onde de choc.
- **Garde-porte** : marche en tête, bouclier levé ; faible dans le dos et au feu ; bouclier brisé, il charge.
- **Sonneur** : reste derrière la troupe, chaque coup de cloche relève un zombie tombé (anneau cyan) : à tuer en premier.
- **Pelleteur** : fore les blocs de la défense du joueur ; son outil crisse avant chaque coup.
- **Plongeur** : vient des portails Drowned ; son tuyau aspire le joueur vers le vortex ; casque brisé = panique.
- **Rebut** : lent, en troupeau ; la plaque absorbe le premier coup.
- **Cloporte** : rapide et fragile, sort des portails zombie en grappes (et de la Nourrice).

Pool de portail : D Rebut, Cloporte ; C Pelleteur (et Plongeur au portail Drowned) ; B Garde-porte, Sonneur.

---

## 3. Squelettes

**Faction** : les Rallumés (ex-Veilleurs de Cendre), squelettes et piglins forgerons du Nether, libres, sans greffe ; vert jamais. Base squelette : membres fins de 2 px de section, torse étroit, **crâne à part** pour animer la mâchoire (`jaw`).

| Id | Nom | Gr. | Taille | Os en plus | Animations clés | Tex. | État | Phase |
|---|---|---|---|---|---|---|---|---|
| `ossyra` | Ossyra, l'Archiviste des mondes | S | 4,6 (large 1,6) | soul_node (glow bleu d'âme), jaw, bow, bow_string, antenna_root, antenna_1 à 7 (glow), memory_bone | idle (antennes oscillent), walk, aim (salve guidée), summon_turret, soul_flame, phase_2 (fusion), hurt, death | 256+glow cyan et bleu d'âme | à faire | 6 |
| `lookout` | Le Guetteur | A | 2,6 | neck, long_bow, bow_string, spyglass, spyglass_lens (glow) | idle (scrute), walk, draw, snipe, retreat, death | 128 | à faire | 3 |
| `scribe` | La Scribe | A | 2,3 | quill, ledger, ledger_glyph (glow), scrolls | idle (écrit), walk, write (marque le joueur), turn_page, hurt, death | 128 | à faire | 3 |
| `ossuary` | L'Ossuaire | A | 3,0 (large 1,8) | cage, skull_1 à 3, cage_core (glow), cable_l, cable_r | idle (cage cliquette), walk lent, plant_turret, reel_cable, rage, death | 128 | à faire | 3 |
| `rampart` | Le Rempart | B | 2,3 | armor_chest, armor_shoulder_l, armor_shoulder_r, shield, slit_glow (glow), shield_spike | idle, walk, plant_shield, brace, shield_break, death | 128 | à faire | 3 |
| `relayer` | Le Relayeur | B | 2,2 (2,8 avec le mât) | mast, dish, pulse_ring_1 à 3 (glow) | idle (parabole tourne), walk, pulse, panic, death | 128 | à faire | 3 |
| `surveyor` | L'Arpenteur | C | 2,1 | tripod, mortar, dial (glow), sight (glow), ruler | idle, walk, deploy, measure, fire (cloche), death | 64 | à faire | 2 |
| `froster` | Le Givreur | C | 2,0 | tank, gauge (glow), hose_1 à 3, nozzle | idle, run, spray (cône de givre), tank_break, death | 64 | à faire | 2 |
| `cadet` | Le Cadet | D | 1,95 | jaw, short_bow, quiver | idle, walk, shoot (volée), dodge, death | 64 | à faire | 2 |
| `picker` | Le Ramasseur | D | 1,2 | basket, arrows, tag (glow), strap | idle, run (penché), pickup, flee, death | 64 | à faire | 2 |

Comportements (Modboard et board Squelettes) :

- **Ossyra** : très haut et fin, gerbe de 7 antennes d'os, os-relais à la nuque, arc-lecteur plus haut que l'épaule. Aux combats, soutient Ignar du fond de l'arène (flammes d'âme, tourelles d'os) ; fusion avec Ignar sous 50 % de vie d'Ignar.
- **Ossuaire** : plante des **tourelles d'os** (entités séparées), alterne lenteur, faiblesse, fatigue minière (une pointe colorée par effet).
- **Relayeur** : accélère les tirs des alliés ; à tuer en premier. **Arpenteur** : mortier en cloche. **Givreur** : cône de givre ; les parasites craignent le froid.
- **Ramasseur** : ne combat pas, ravitaille ; ramasse les flèches tombées et les rend aux archers. **Cadet** : tire des volées, flèches à effet léger (lenteur ou faiblesse, 4 s).
- **Guetteur** : tir unique après l'allumage de sa longue-vue ; la lueur rend le joueur visible aux autres archers.

---

## 4. Creepers

**Faction** : les démolisseurs de Pyrrax. Peau de mousse sombre noircie de suie (#44503A, ombres #2F3A2B) ; orange fusion #FF7A18 / #FF8A1F, cœur #FFE2B0 **seulement dans le verre et le métal, avec pulsation**. Vert vif seulement sur le nodule des A et S ou sur un portail corrompu. D : une explosion puis il disparaît ; C et B : le matériel est leur arme, ils survivent ; A et S : réacteur qui se recharge (explosions répétées et annoncées). Le D qui explose seul ne laisse rien.

Les 4 pattes (`leg_front_left`, `leg_front_right`, `leg_back_left`, `leg_back_right`) remplacent bras et jambes dans toutes les lignes.

| Id | Nom | Gr. | Taille | Os en plus | Animations clés | Tex. | État | Phase |
|---|---|---|---|---|---|---|---|---|
| `pyrrax` | Pyrrax | S | 5 (large 3) | plate_1 à 3, reactor_core (glow), neck_graft (vert), snout_cell (glow) | idle, walk, charge (pulse), blast (anneau), cooldown (plaques ouvertes), phase_2, death | 256+glow | à faire | 6 |
| `artificer` | L'Artificier | A | 3 | cannon, cell_l, cell_r (glow), mouth_charge, neck_graft | idle, walk, aim, lob (cloche), reload, death | 128 | à faire | 3 |
| `sapper` | Le Sapeur | A | 3 | helmet, lamp (glow), drill_l, drill_r, neck_graft | idle, walk, drill_spin, burrow, emerge, death | 128 | à faire | 3 |
| `reactor` | Le Réacteur | A | 3,2 | plate, reactor_core (glow), antenna_1 à 4, radiator, valve_1 à 3, neck_graft | idle (pulse), walk, charge, blast, vent, death | 128 | à faire | 3 |
| `bastion` | Le Bastion | B | 2,3 | front_plate, back_plate_1, back_plate_2, seam (glow) | idle, walk, brace, shield_bash, shatter, death | 128 | à faire | 3 |
| `winder` | Le Bobineur | B | 2,3 | coil, winding (glow), terminal_l, terminal_r, cable (glow) | idle, walk, link (câble vers un A), recharge, death | 128 | à faire | 3 |
| `sticker` | Le Colleur | C | 2,2 | rack, charge_1 à 4 (glow) | idle, walk, stick (colle une charge), death | 64 | à faire | 2 |
| `sower` | Le Semeur | C | 2,2 | satchel, powder_trail (particules) | idle, run_zigzag, sow, death | 64 | à faire | 2 |
| `firecracker` | Le Pétard | D | 1,95 | belt, cell_1 à 3 (glow) | idle, walk, fuse (siffle), explode, death | 64 | à faire | 2 |
| `lantern` | Le Lampion | D | 1,95 | lantern_handle, lantern, lantern_cell (glow) | idle, walk, beacon (lueur), explode, death | 64 | à faire | 2 |

---

## 5. Endermen

**Faction** : les Portiers de Vaëth (nom validé), anciens passeurs des cités. **Tous les endermen D à S sont agressifs en permanence** (validé). Base : enderman vanilla mis à l'échelle du grade. Cyan = `_glowmask` ; vert seulement sur le nodule de Vaëth et des A. Seul le **Déménageur** prend encore des blocs. Proposé (validé par défaut) : l'eau blesse les D et C ; B, A, S seulement ralentis.

| Id | Nom | Gr. | Taille | Os en plus | Animations clés | Tex. | Lieutenant | État | Phase |
|---|---|---|---|---|---|---|---|---|---|
| `vaeth` | Vaëth, Seigneur des portes | S | 5,5 (large 3,4) | halo, halo_arc_1 à 3, bracer_l, bracer_r, thread_1 à 4, anchor, neck_graft (vert) ; membres enfants de root (flottants) | idle_float, walk, blink_out, blink_in, halo_close, bracers_strike, swap_cast, hurt, death | 256+glow | — | à faire | 6 |
| `ferryman` | Le Passeur | A | 2,8 | ring, tags_1 à 5, neck_graft | idle, walk, ring_charge, blink_out, blink_in, strike | 128 | 60 % | à faire | 3 |
| `thief` | Le Voleur | A | 2,6 | winch, hook, cable_1 à 3, neck_graft | idle, walk, hook_throw, reel_in, cable_cut | 128 | 30 % | à faire | 3 |
| `mirror` | Le Miroir | A | 3,0 | lens, plate_1 à 3, neck_graft | idle, walk, plates_orbit, clone_split, plate_break | 128 | 10 % | à faire | 3 |
| `frame_guard` | Le Garde-cadre | B | 2,2 | frame, glass, shoulder_l, shoulder_r | idle, walk, shield_up, absorb, glass_break, charge | 128 | — | à faire | 3 |
| `lighthouse` | Le Phare | B | 2,1 | mast, lens, strap | idle, walk, beam_on, beam_off, lens_break | 128 | — | à faire | 3 |
| `mover` | Le Déménageur | C | 2,1 | claw_jaw_l, claw_jaw_r, piston, coil | idle, walk, claw_snap, grab_block, carry | 64 | — | à faire | 2 |
| `swapper` | L'Échangeur | C | 2,0 | key_a, key_b, thread | idle, walk, mark, swap_cast, blink_out, blink_in | 64 | — | à faire | 2 |
| `shard` | Le Tesson | D | 1,95 | shard, rags | idle, walk, blink_out, blink_in, stab, retreat | 64 | — | à faire | 2 |
| `minnow` | Le Fretin | D | 0,95 | jar | idle, zigzag_blink, dodge, jar_flicker | 64 | — | à faire | 2 |

Danger : téléportations forcées (Voleur, Échangeur, Vaëth). Parade : **Pierre ancrée**. Phase 2 de Vaëth : échange la place du joueur avec un mob.

---

## 6. Nether

**Faction** : les Rallumés d'Ignar, piglins et piglins bruts forgerons de la faction d'Ossyra, libres, sans greffe ; **braise-sceau à la nuque** (rappelle l'origine Nether). Braise #D9782D / #F0B060, bleu d'âme #4D86C9 / #A8C8F0, **jamais de vert**. Base du peuple de la forge : épaules larges, membres de 4 px, tête carrée aux courtes défenses, torse en tonneau. Les listes d'os utilisent la hiérarchie commune (`left_arm`, `right_arm`, `left_leg`, `right_leg`) à la place de « bras, jambes » du board.

| Id | Nom | Gr. | Taille | Os en plus | Animations clés | Tex. | Lieutenant | État | Phase |
|---|---|---|---|---|---|---|---|---|---|
| `ignar` | Ignar, le Roi brisé | S | 4,2 (large 2,4) | crown, sword, back_plates, seal, glowmask | idle, walk, frappe d'épée, appel, rage | 256+glow | — | à faire | 6 |
| `ossignar` | Ossignar (fusion) | S | 6,0 (large 3,2) | sword, bow_arm, antennas ×7, core, glowmask | naissance, épée, salve guidée, colonnes, mort | 256 | — | à faire | 6 |
| `keeper` | Le Gardien | A | 2,8 | halberd, bell, glowmask | idle, walk, coup de hast, sonnerie | 128 | courant | à faire | 3 |
| `brazier` | La Braisière | A | 2,4 | censer, chain, beads, glowmask | idle, walk, balancement, soin | 128 | rare | à faire | 3 |
| `fallen_smith` | Le Forgeron déchu | A | 3,1 (large 2,0) | hammer, anvil, tongs, glowmask | idle, walk, frappe, forge | 128 | très rare | à faire | 3 |
| `bastion_guard` | Le Bastionnaire | B | 2,4 | portcullis, spikes | idle, walk, plantage, charge | 128 | — | à faire | 3 |
| `blower` | Le Souffleur | B | 2,3 | bellows, nozzle, hose | idle, walk, soufflage, effondrement | 128 | — | à faire | 3 |
| `smelter` | Le Fondeur | C | 2,1 | ladle, crucible | idle, walk, lancer, remplissage | 64 | — | à faire | 2 |
| `breaker` | Le Briseur | C | 2,2 | pick | idle, course, frappe, pic coincé | 64 | — | à faire | 2 |
| `torchbearer` | Le Brandonnier | D | 1,95 | torch, buckler, glowmask | idle, marche, charge, brandon lâché | 64 | — | à faire | 2 |
| `stoker` | Le Chauffeur | D | 1,2 | hod, poker | idle, trot, rechargement, fuite | 64 | — | à faire | 2 |

Comportements (source board Ignar) :

- **Ignar** : colosse bas sur jambes, couronne brisée, plastron fendu de braise, épée légendaire (inspirée de l'épée de Surtur, forgée par le Forgeron déchu). Coulées de lave, onde de feu, appel de sa faction. Phase 1 (corps à corps), fusion sous 50 % de vie.
- **Ossignar** (boss optionnel, nom validé) : bas massif d'Ignar, haut élancé d'Ossyra, couronne de 7 antennes, cœur-mémoire dans le plastron. Épée d'une main, salves guidées enflammées, colonnes de basalte, vagues de flammes d'âme. **Faiblesse** : briser une antenne désactive une salve guidée ; toutes brisées ouvrent le cœur-mémoire. Activation par le Foyer (voir `PORTAL.md`).
- **Gardien** : barre le passage, sonne sa cloche (les troupes proches accourent, armes enflammées) ; un tir sur la corde l'en empêche.
- **Braisière** : encensoir qui tournoie, anneau de braises au sol, allume les alliés ; l'eau éteint l'anneau.
- **Forgeron déchu** : plante son enclume, forge une coulée de lave en ligne droite, frappe le sol en onde ; l'enclume brisée, il perd son rythme.
- **Bastionnaire** : plante sa herse, charge en poussant ; fragile de dos. **Souffleur** : souffle sur les alliés (coups plus brûlants) ; à tuer en premier ; **Fondeur** : lance des louches de fonte ; **Briseur** : perce les murs en deux coups, étourdi quand son pic reste coincé.
- **Brandonnier** : charge en groupe, enflamme à chaque coup. **Chauffeur** : nourrit les braises, fuit si on l'approche.

---

## 7. Parasites

Un seul organisme réparti en colonie, d'origine inconnue, technologie avancée. **Pas de grades D à S** : seulement Reine-ruche (A+) et Hôte (S+). Vert #7FA82E (veines, larves) et #C8E65A (lueurs, spores). Faibles au **froid** (veines et greffes se rétractent, larves ralenties) ; **feu** : dégâts doublés. La Fendeuse détache la greffe sans tuer le porteur.

| Id | Nom | Gr. | Description | Taille / os / animations | État | Phase |
|---|---|---|---|---|---|---|
| `larva` | Larve | — | 4 PV, taille d'un bloc ; pondue par la Reine-ruche, attaque la nuque d'un porteur isolé ; visible dès les carrières | à définir | à faire | 5 |
| `grafted_worker` | Ouvrier greffé | — | exilé porteur d'une greffe : obéit à la Reine-ruche, repère les intrus, nuque verte | modèle de la faction d'origine + `neck_graft` | à faire | 5 |
| `hive_queen` | Reine-ruche | A+ | poche de ponte vivante, **seule lieutenante de l'Hôte**, hors tirage ; invoque des larves ; faible au feu, ancrée au sol | à définir | à faire | 5 |
| `host` | L'Hôte | S+ | boss final cousu des trois souverains tombés (Morvak, Pyrrax, Vaëth) ; phases liées aux souverains vaincus ; utile contre lui : Ossignar | à définir | à faire | 6 |
| `parasite_core` (bloc/entité) | Noyau | — | cerveau de la colonie au cœur du Nid, distinct du cœur de l'Hôte ; faible au froid et à la Fendeuse ; le détruire finit l'invasion locale | à définir | à faire | 5 |

Étapes de la greffe : larve → nodule (bloc, voir `BLOCK.md`) → greffe nucale → Reine-ruche → Hôte → Noyau. À la chute d'un souverain, son corps est recousu pour l'Hôte. Arène : `between_worlds:the_nest`.

---

## 8. Faune et flore natives

Natifs de `between_worlds`, **sans grades**, modèles à faire en phase 7, textures 64, animations `idle, walk, hurt, death`.

| Id | Nom | Biomes | Comportement | Drops | État |
|---|---|---|---|---|---|
| `watcher` | Veilleur | temple, ciel fracturé, cimetière | sentinelle de pierre et de verre, neutre, alerte les mobs voisins | éclat de faille, poussière de verre | à faire |
| `gleaner` | Glaneur | carrières, plaines, citadelles | petit charognard voleur, signale les gisements de cristal d'ancrage | ferraille, gemmes brutes | à faire |
| `bearer` | Porteur | plaines, citadelles | bête de somme massive, neutre | cuir de scorie, gravats | à faire |
| `weaver` | Tisseur | marais, forêt de câbles | arthropode qui tend des fils-pièges (lenteur), hostile s'il est dérangé | fil conducteur, cuivre-nerf | à faire |
| `ember_folk` | Peuple des Braises | profondeurs, Second Foyer | forgerons et gardiens alliés, neutres, troc de minerais contre plans, hostiles aux parasites | aucun | à faire (valider en phase 7) |

Mobs exilés présents par biome : temple (creepers D, zombies D) ; ciel fracturé (endermen B à S, creepers C) ; plaines (creepers D à A, zombies) ; carrières (zombies C et B, creepers C) ; marais (zombies D à B, creepers D) ; forêt de câbles (endermen C à A, squelettes C) ; cimetière (zombies D à A, squelettes B) ; citadelles (troupes C à S, tirage 60/30/10) ; profondeurs (faction d'Ignar C à S) ; Nid (Hôte, Reine-ruche, larves, ouvriers).

Le **Sceau du banni** calme les soldats libres de la faction des frères dans les profondeurs.

## 9. Entités annexes

| Entité | Origine | État | Phase |
|---|---|---|---|
| Tourelles d'os, colonnes d'os | Ossuaire, portail squelette | à faire | 3 |
| Gouttes de lave, herses | portail Nether, combats | à faire | 3 |
| Halo, ancre | Vaëth | à faire | 6 |
| Foyer des frères, colonnes de basalte | Ossignar | à faire | 6 |
| Charges collantes | Colleur | à faire | 3 |

## 10. Tableau d'état

| Groupe | Mobs | Fait | À faire | Phase |
|---|---|---|---|---|
| Zombies | 10 | — | 10 | 2 à 6 |
| Squelettes | 10 | — | 10 | 2 à 6 |
| Creepers | 10 | — | 10 | 2 à 6 |
| Endermen | 10 | — | 10 | 2 à 6 |
| Nether | 10 + Ossignar | — | 11 | 2 à 6 |
| Parasites | 5 | — | 5 | 5 à 6 |
| Natifs | 5 | — | 5 | 7 |
| Souverains S (Morvak, Ossyra, Pyrrax, Vaëth, Ignar) | 5 | — | 5 | 6 |
| Boss (Ossignar, Hôte) | 2 | — | 2 | 6 |

## 11. Points incertains

1. Comportements détaillés des squelettes, creepers et endermen : seules les animations et rôles du Modboard sont transcrits ; les fiches complètes sont dans leurs boards sources.
2. Lieutenants des squelettes et des creepers : l'ordre courant/rare/très rare (60/30/10) n'est pas transcrit.
3. Stats (PV, dégâts, vitesse), IA précise et sons : non définis.
4. Parasites, Noyau, natifs et Hôte : modèles, os et animations à définir.
5. Os des mobs Nether : le board écrit « bras, jambes » ; interprété comme la hiérarchie commune.
6. Taille du Rebut = 1,95 (zombie vanilla) : à confirmer à l'échelle Blockbench.
7. `_glowmask` : nommage de l'auto-lumière GeckoLib à confirmer dans sa documentation.
8. Vert parasite sur les creepers : peau sombre (mousse noircie) pour ne pas confondre avec le vert vif parasite ; à valider visuellement.
9. Aucune « phase en cours » n'est indiquée dans ce fichier : Melvin a lancé le travail par le `rebut` (phase 2) le 2026-12-10.
10. `rebut` : `hurt` est **validé** (2026-12-10) alors que sa ligne et le board ne listent que `idle, walk, attack, death`.
11. `rebut` (**tranché le 2026-12-10**) : lampe éteinte sur le bras gauche, donc pas de glowmask ; au premier coup la plaque d'épaule tombe (os `shoulder_plate`).
12. Hiérarchie : les jambes sont sous `root` et non sous `body`, pour que le torse puisse pencher sans les entraîner.

## Journal de passation

Une ligne par livraison. La session qui livre la remplit, la session code la lit, intègre, puis passe l'état à « fait ».

| Date | Session | Livré | Chemins | À brancher par la session code |
|---|---|---|---|---|
| 2026-12-10 | Mob | **En cours, rien à intégrer** : `rebut`, étape 1/3 (modèle 10 os / 14 cubes, UV 64×64, texture provisoire). Restent la texture puis les animations `idle`, `walk`, `attack`, `hurt`, `death` | source : `Documents\projet-blockbench\mob_Invasion\mobs\zombies\rebut\` ; aucun fichier dans le mod | Rien pour l'instant. À prévoir lors de l'intégration : masquer l'os `shoulder_plate` après le premier coup absorbé |

## Demandes inter-sessions

Demandes d'une session à une autre (changement d'id, info manquante, dépendance). Rien n'est modifié avant la validation de Melvin.

| Date | De | Vers | Demande | Statut |
|---|---|---|---|---|
| 2026-12-10 | Mob | Code | `MOB.md` avait été écrasé par une copie d'`ITEM.md` dans `97c780e` (restauré depuis `0c622dc`, à committer). Vérifier les autres markdowns touchés par ce commit | à traiter |