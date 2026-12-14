# MOB.md — Mobs de Mob Invasion !

> **Rappel permanent.** Aucune mécanique d'invasion à long terme sans demande explicite. Le futur mode invasion (style Fungal Infection: Spore) est une **note de vision**, jamais une tâche. L'emprise des parasites reste locale à l'Entre-Monde.

Cible : Fabric 1.21.1, Yarn, GeckoLib 4.9.6, Blockbench (`.geo.json` + `.animation.json`), package `net.melvunx.mobinvasion`, namespace `mob-invasion` (`mob-invasion:<snake_case>`, sans accent). Statuts **fait** / **à faire** avec la phase (2 troupes D et C, 3 lieutenants B et A et rituel, 5 parasites, 6 souverains et boss, 7 faune). Seul le `castoff` est codé à ce jour (testé en jeu) ; les portails sont suivis dans `PORTAL.md`.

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
- **Variantes** (décision de Melvin, 2026-12-11) : **3 variantes** `_a`, `_b`, `_c` de chaque animation, sauf `idle`, tirées par le serveur. Les variantes d'une même action ont le même instant clé (coup, fin de la mort) et les variantes de marche la même vitesse.
- **Textures multiples** (décision de Melvin, 2026-12-11) : **2 ou 3 textures** par mob (`<id>.png`, `<id>_b.png`, `<id>_c.png`), mêmes UV. Côté code : tirage au spawn par le serveur, choix synchronisé et sauvegardé avec le mob.
- **Grades** : D troupe, C spécialiste, B élite d'escorte, A lieutenant (tiré au rituel), S souverain/boss.
- **Couleurs** : cyan = technologie ; vert #7FA82E / #C8E65A = parasites uniquement (nodule, greffe, portail corrompu) ; orange fusion #FF7A18 = creepers (verre et métal) ; braise #D9782D / #F0B060 = Nether ; bleu d'âme #4D86C9 / #A8C8F0 = Ossyra et Rallumés ; noir et éclats pâles = Vaëth. Jamais de vert hors parasites (un exilé de portail corrompu fait exception).
- **Lieutenants** : tirage 60 % courant / 30 % rare / 10 % très rare à chaque rituel ; la Reine-ruche en est exclue.
- **Marqueur A/S** : greffe de nuque pour zombies, creepers, endermen ; os-relais bleu d'âme (squelettes) et braise-sceau (Nether) pour les Rallumés, libres et sans greffe.
- Butin de chaque mob : voir `ITEM.md`.


### Statistiques, armure et butin : règles

- **PV et armure** : identiques à toutes les difficultés. **Dégâts** : colonne « F / N / D » (facile / normal / difficile), par coup avant l'armure du joueur. Formule vanilla : normal = valeur de base, difficile = ×1,5, facile = moitié + 1 (plafonné à la valeur de base). Les mobs vanilla des portails gardent leurs stats vanilla.
- **Creepers** : dégâts de l'explosion au contact = (14 × puissance + 1) × 0,85 (**réduction de 15 % validée**). Explosion sans dégâts de blocs pour les creepers de portail.
- **Plafond d'équipement (validé, valeur proposée)** : l'équipement du `MobEquipper` s'ajoute à l'armure du tableau, avec une armure totale ≤ armure du tableau + 4 et jamais plus de 20. Réglage `mob_equipment_armor_cap` (défaut 4) à ajouter dans `ModConfig`, Mod Menu et README.
- **Pillage unique** : +1 au maximum des quantités et +5 points sur les chances par niveau ; armes uniques exclues.
- **Fragment de portail** : 10 % pour un mob invoqué par un portail (D à S) tué par un joueur ; les taux des creepers (colonne ci-dessous) s'ajoutent. Les mobs de l'Entre-Monde n'en lâchent pas.
- **Nodule de greffe** : 100 % à la Fendeuse sur tous les A et S greffés. **Os-relais** (A squelettes) et **braise-sceau** (A du Nether) : garantis. Armes uniques des boss : une seule fois par joueur.
- **Boss** : barre de boss pour S, S+, Ossignar. Fusion des frères : Ignar 450 PV, fusion sous 50 % ; Ossignar reprend le reste d'Ignar + les PV d'Ossyra, **605 PV maximum (validé)**.
- Les ids d'objets sont ceux de `ITEM.md`. Les quantités « ×a–b » sont par mort ; les pourcentages sont des chances.

---

## 2. Zombies

**Faction** : horde de Morvak, ouvriers de carrière et de chantier. Matériel de ferraille arrachée aux foreuses mortes ; plus le grade monte, plus la machine est greffée. B, C et D n'ont pas de vert, sauf s'ils sortent d'un portail corrompu.

| Id | Nom | Gr. | Taille | Os en plus | Animations clés | Tex. | Lieutenant | État | Phase |
|---|---|---|---|---|---|---|---|---|---|
| `morvak` | Morvak, Maître de la Horde | S | 4,5 (large 2,2) | chest_core (glow), neck_graft (vert), crane_shoulder, crane_upper, crane_fore, claw_1 à 3 | idle, walk, summon (relève les morts), slam (onde de choc), phase_2, death | 256+glow | — | à faire | 6 |
| `gravedigger` | Le Fossoyeur | A | 2,5 | hod, shovel, hook | idle, walk, dig, unearth, hurt, death | 128 | 60 % courant | à faire | 3 |
| `nurse` | La Nourrice | A | 2,4 | harness, baby_1 à 3, bottle, gauge (glow) | idle (berce), walk, release, rage, death | 128 | 30 % rare | à faire | 3 |
| `grafted_colossus` | Le Colosse greffé | A | 3,2 | giant_arm, piston (glow), plate | idle, walk lent, windup, slam, death | 128 | 10 % très rare | à faire | 3 |
| `gatekeeper` | Le Garde-porte | B | 2,1 | door_shield (+ door_top, door_mid, door_bottom), beacon_light, crack (glow) | idle, walk, shield_bash, shield_break, run, attack, hurt, death | 128 | — | fait (codé le 2026-12-14, à tester en jeu) | 3 |
| `bellringer` | Le Sonneur | B | 2,1 | bell_frame, bell, clapper, ring_glow | idle, walk, ring (relève un mort), death | 128 | — | à faire | 3 |
| `shoveler` | Le Pelleteur | C | 2,1 | drill_pick, drill_bit, coil (glow) | idle, walk, attack, hurt, mine, drill_spin, death | 64 | — | fait (codé le 2026-12-11) | 2 |
| `diver` | Le Plongeur | C | 2,0 | diving_helmet, porthole (glow), helmet_crack, vortex (+ vortex_1 à 3), hose_l_1 à 3, hose_r_1 à 3 | idle, walk, attack, hurt, suck_start, suck, suck_end, helmet_break, panic, death | 64 | — | fait | 2 |
| `castoff` | Le Rebut | D | 1,95 | shoulder_plate, lamp, rags | idle, walk (traînant), attack, death | 64 | — | fait | 2 |
| `woodlouse` | Le Cloporte | D | 0,95 (bébé) | bucket_helmet, strap | idle, run (penché), attack (saute), death | 64 | — | fait | 2 |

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

#### Mécanique du Plongeur (validée par Melvin le 2026-12-12, testée en jeu)

Valeurs de départ, à mettre en config ou dans les données, pas en dur.

- **Aspiration** (casque intact) : joueur à 4–10 blocs et visible, recharge ~8 s. `suck_start` ~0,75 s (annonce), puis `suck` 2,5 s au maximum avec une traction plus faible qu'un sprint, arrêt à 2 blocs, puis `suck_end`.
- **`suck_end`** est joué quelle que soit la cause de l'arrêt : durée écoulée, joueur arrivé, joueur qui fuit, se cache, meurt ou se déconnecte, Plongeur frappé. Le code gère l'état, l'animation suit.
- **Contres** : frapper le Plongeur, se mettre à couvert, porter le `diving_helmet` (traction réduite). Plusieurs Plongeurs ne cumulent pas leur traction.
- **Panique** : sous 50 % des PV. `helmet_break` une fois, puis il court vers le joueur (`panic`), n'aspire plus, frappe plus vite et moins fort (normale : 3 dégâts toutes les 12 ticks au lieu de 4 toutes les 20 ; jamais sous 10 ticks). Le casque reste fêlé (l'os `helmet_crack` est affiché par le code). Seuil réglable.
- **Dernier souffle** (à chaque mort) : il se gonfle, puis une rafale type wind charge repousse toutes les entités autour, sans dégâts. S'il a des effets de potion, ils se transmettent comme avec un creeper (nuage). La mort n'est donc pas instantanée : gonflement, rafale, chute. Les entités à 3 blocs ou moins reçoivent ces effets avant d'être repoussées.

### Statistiques et butin (proposition du Modboard, à régler en test)

| Id | Gr. | PV | Armure | Dégâts F / N / D | Attaque principale | Butin sûr | Butin possible |
|---|---|---|---|---|---|---|---|
| `morvak` | S | 400 | 12 | 8 / 14 / 21 | bras-grue et slam ; onde de choc en zone ; phase 2 | `horde_heart` ×1 (validé) ; `rusty_scrap` ×8–12 ; `cyan_coil` ×3–5 ; beaucoup d'XP | `dimensional_beacon` 10 % ; `horde_standard` 25 % ; `morvak_graft` 100 % si sectionnée à la Fendeuse en phase 2 |
| `gravedigger` | A | 90 | 6 | 5 / 8 / 12 | coup de pelle ; déterre | `minecraft:rotten_flesh` ×2–4 ; `slag_plate` ×1–2 ; `cyan_coil` ×1 | `gravedigger_shovel` 6 % ; `graft_nodule` 100 % à la Fendeuse |
| `nurse` | A | 70 | 4 | 4 / 6 / 9 | biberon ; libère les Cloportes | `minecraft:rotten_flesh` ×2–4 ; `slag_plate` ×1–2 ; `cyan_serum` ×1–2 | `pressure_bottle` 10 % ; `graft_nodule` 100 % à la Fendeuse |
| `grafted_colossus` | A | 130 | 8 | 7 / 12 / 18 | slam du bras géant, lent à armer | `minecraft:rotten_flesh` ×2–4 ; `slag_plate` ×2–3 ; `cyan_coil` ×2 | `shockwave_piston` 15 % ; `graft_nodule` 100 % à la Fendeuse |
| `gatekeeper` | B | 55 | 8 | 4 / 6 / 9 | charge de porte ; porte brisée : armure −4 | `minecraft:rotten_flesh` ×1–2 ; `slag_plate` ×1–2 | `cyan_coil` 25 % ; `door_shield` 5 % |
| `bellringer` | B | 40 | 3 | 3,5 / 5 / 7,5 | cloche ; relève un mort | `minecraft:rotten_flesh` ×1–2 ; `slag_plate` ×1 | `cyan_coil` 25 % ; `cracked_bell` 5 % |
| `shoveler` | C | 30 | 2 | 3,5 / 5 / 7,5 | foreuse | `minecraft:rotten_flesh` ×1 ; `quarry_cable` ×1–2 | `cyan_coil` 20 % ; `drill_pickaxe` 3 % |
| `diver` | C | 26 | 3 | 3 / 4 / 6 | tuyaux (succion) ; panique | `minecraft:rotten_flesh` ×1 ; `air_pipe` ×1–2 | `quarry_cable` 30 % ; `diving_helmet` 5 % |
| `castoff` | D | 20 | 1 | 2,5 / 3 / 4,5 | mêlée (comme le zombie vanilla) | `minecraft:rotten_flesh` ×0–2 | `rusty_scrap` 40 % ; `unlit_cyan_lamp` 10 % |
| `woodlouse` | D | 12 | 0 | 2,5 / 3 / 4,5 | saut ; bébé rapide | `minecraft:rotten_flesh` ×0–1 | `rusty_scrap` 25 % ; `bucket_helmet` 3 % |
 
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

### Statistiques et butin (proposition du Modboard, à régler en test)

| Id | Gr. | PV | Armure | Dégâts F / N / D | Attaque principale | Butin sûr | Butin possible |
|---|---|---|---|---|---|---|---|
| `ossyra` | S | 380 | 8 | 6 / 10 / 15 | flèches guidées par salves ; flammes d'âme ; tourelles | aucun butin propre : le seul butin du combat des frères est celui d'Ossignar | l'arc d'Ossyra se brise et tombe brisé (symbole de la défaite, pas un drop) |
| `lookout` | A | 60 | 3 | 6,5 / 11 / 16,5 | tir de précision à longue portée | `minecraft:bone` ; `relay_bone` (garanti) | `lookout_longbow` 8 % ; `lookout_spyglass` 10 % |
| `scribe` | A | 70 | 4 | 3,5 / 5 / 7,5 | plume (mêlée) ; marque le joueur | `minecraft:bone` ; `relay_bone` (garanti) ; `archive_scroll` 60 % | `clasp_ledger` 6 % |
| `ossuary` | A | 120 | 8 | 5 / 8 / 12 | câble ; tourelles d'os (4 PV chacune) | `minecraft:bone` ; `relay_bone` (garanti) ; `named_skull` 50 % | `portable_bone_turret` 6 % ; `ossuary_cage` 3 % |
| `rampart` | B | 55 | 8 | 4 / 6 / 9 | coup de bouclier ; pavois planté | `minecraft:bone` ; `ceramic_plate` 60 % | `loophole_shield` 3 % |
| `relayer` | B | 35 | 2 | 3 / 4 / 6 | pulse en zone | `minecraft:bone` ; `relay_wire` 60 % | `relay_ring` 6 % |
| `surveyor` | C | 28 | 2 | 5 / 8 / 12 | mortier en cloche, en zone | `minecraft:bone` ; `ceramic_plate` 40 % | `surveyor_dial` 5 % |
| `froster` | C | 26 | 1 | 2,5 / 3 / 4,5 | cône de givre + lenteur | `minecraft:bone` ; `frost_crystal` 50 % | `frost_canister` 8 % |
| `cadet` | D | 16 | 0 | 3 / 4 / 6 | volée de flèches | `minecraft:bone` ×0–2 ; `minecraft:arrow` ×0–2 | `relay_wire` 10 % ; `relay_arrow` 5 % |
| `picker` | D | 10 | 0 | 2 / 2 / 3 | fuit ; ramasse les flèches | `minecraft:arrow` ×1–4 ; `minecraft:bone` ×0–1 | `ceramic_tag` 8 % ; `cable_basket` 3 % (aussi craftable) |
 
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

### Statistiques et butin (proposition du Modboard, à régler en test)

| Id | Gr. | PV | Armure | Dégâts F / N / D | Attaque principale | Butin sûr | Butin possible |
|---|---|---|---|---|---|---|---|
| `pyrrax` | S | 400 | 12 | 8 / 14 / 21 | charge (pulse) 7 ; blast en anneau 14 ; sans dégâts de blocs | `unstable_cell` ×1 (garanti, validé) ; `minecraft:gunpowder` ×8–16 ; `scrap` ×6–10 ; `shrapnel_plate` ×2–3 | `portal_shard` ×1–2 (60 %) |
| `artificer` | A | 70 | 4 | 16,5 / 31 / 46,5 | tir en cloche (explosion de puissance 2,5, dégâts joueur ×0,85, au contact, avant armure) | `minecraft:gunpowder` ×3–6 ; `scrap` ×2–4 ; `spent_cell` ×1–2 (50 %) | `cell_launcher` 12 % ; `portal_shard` 25 % |
| `sapper` | A | 80 | 5 | 19,5 / 37 / 55,5 | explose après forage (explosion de puissance 3, dégâts joueur ×0,85, au contact, avant armure) | `minecraft:gunpowder` ×3–6 ; `scrap` ×2–4 ; `spent_cell` ×1 (40 %) | `sapper_drill` 12 % ; `portal_shard` 25 % |
| `reactor` | A | 90 | 6 | 22,5 / 43 / 64,5 | blast ; vent de soupape (explosion de puissance 3,5, dégâts joueur ×0,85, au contact, avant armure) | `minecraft:gunpowder` ×4–8 ; `scrap` ×2–4 ; `spent_cell` ×2–3 (60 %) | `valve_radiator` 15 % ; `portal_shard` 35 % |
| `bastion` | B | 50 | 8 | 13,5 / 25 / 37,5 | résiste aux explosions (explosion de puissance 2, dégâts joueur ×0,85, au contact, avant armure) | `minecraft:gunpowder` ×1–2 ; `scrap` ×1–3 ; `shrapnel_plate` ×1 (50 %) | `shrapnel_plate` ×2 (10 %) |
| `winder` | B | 40 | 2 | 13,5 / 25 / 37,5 | câble vers un A (explosion de puissance 2, dégâts joueur ×0,85, au contact, avant armure) | `minecraft:gunpowder` ×1–2 ; `scrap` ×1–2 ; `charge_coil` ×1 (35 %) | `charge_coil` ×2 (8 %) |
| `sticker` | C | 28 | 2 | 13,5 / 25 / 37,5 | charge collante, explose après 3 s (explosion de puissance 2, dégâts joueur ×0,85, au contact, avant armure) | `minecraft:gunpowder` ×1–3 ; `sticky_charge` ×1–2 (50 %) | `sticky_charge` ×3 (8 %) |
| `sower` | C | 26 | 1 | 10,5 / 19 / 28,5 | sème la poudre (explosion de puissance 1,5, dégâts joueur ×0,85, au contact, avant armure) | `minecraft:gunpowder` ×2–4 ; `scrap` ×0–1 | `powder_pouch` 8 % |
| `firecracker` | D | 18 | 0 | 10,5 / 19 / 28,5 | fusible qui siffle (explosion de puissance 1,5, dégâts joueur ×0,85, au contact, avant armure) | `minecraft:gunpowder` ×0–2 ; `scrap` ×0–1 (35 %) | `spent_cell` 8 % |
| `lantern` | D | 18 | 0 | 10,5 / 19 / 28,5 | lueur ; explose (explosion de puissance 1,5, dégâts joueur ×0,85, au contact, avant armure) | `minecraft:gunpowder` ×0–2 ; `scrap` ×0–1 (35 %) | `lantern_cell` 10 % |
 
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

### Statistiques et butin (proposition du Modboard, à régler en test)

| Id | Gr. | PV | Armure | Dégâts F / N / D | Attaque principale | Butin sûr | Butin possible |
|---|---|---|---|---|---|---|---|
| `vaeth` | S | 420 | 10 | 8,5 / 15 / 22,5 | bracelets ; échange de place ; halo se referme | `void_anchor` ×1 ; `halo_shard` ×3–5 | `live_graft_nodule` 25 % |
| `ferryman` | A | 80 | 4 | 5,5 / 9 / 13,5 | frappe après téléportation | `coordinates_tablet` ×1–2 | `ferryman_ring` 15 % ; `graft_nodule` 10 % |
| `thief` | A | 70 | 3 | 5 / 8 / 12 | grappin ; coupe le câble | `cyan_wire` ×2–3 | `thief_grapple` 15 % ; `graft_nodule` 10 % |
| `mirror` | A | 60 | 2 | 4,5 / 7 / 10,5 | les doubles font 3 de dégâts | `mirror_shard` ×2–4 | `front_lens` 12 % ; `graft_nodule` 10 % |
| `frame_guard` | B | 55 | 8 | 4 / 6 / 9 | charge ; la vitre absorbe puis casse | `portal_glass` ×1–2 | `frame_shield` 8 % |
| `lighthouse` | B | 40 | 3 | 3,5 / 5 / 7,5 | rayon continu (par seconde) | `cyan_lens` ×1 | `lighthouse_mast` 8 % |
| `mover` | C | 34 | 3 | 4,5 / 7 / 10,5 | pince | `cyan_wire` ×1–2 | `crane_claw` 10 % |
| `swapper` | C | 28 | 1 | 3 / 4 / 6 | marque et échange | `cyan_wire` ×1 | `twin_key` 10 % |
| `shard` | D | 20 | 0 | 3,5 / 5 / 7,5 | coup de tesson | `glass_shard` ×0–2 | `chipped_shard` 4 % ; `minecraft:ender_pearl` ×0–1 |
| `minnow` | D | 8 | 0 | 2 / 2 / 3 | essaim ; esquive | `glass_shard` ×0–1 | `glow_jar` 5 % ; `minecraft:ender_pearl` ×0–1 |
 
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

### Statistiques et butin (proposition du Modboard, à régler en test)

| Id | Gr. | PV | Armure | Dégâts F / N / D | Attaque principale | Butin sûr | Butin possible |
|---|---|---|---|---|---|---|---|
| `ignar` | S | 450 | 14 | 10 / 18 / 27 | épée ; appel ; rage ; fusion à 50 % de ses PV (225) | aucun butin propre : Ignar ne meurt pas seul, le butin est celui d'Ossignar | — |
| `ossignar` | S | 605 | 12 | 11 / 20 / 30 | épée 20 ; salve guidée 10 ; PV = reste d'Ignar + PV d'Ossyra (605 max) | `black_cast_iron` ×6–10 ; `forge_ember` ×8–16 ; `ember_core` ×2–4 ; `portal_shard` ×1–2 ; `outcast_seal` 100 % ; `bone_memory` 100 % | `ignar_sword` et `splitter_plans` (une seule fois par joueur) ; ensuite `blade_shard` ×1–2 |
| `keeper` | A | 100 | 8 | 6 / 10 / 15 | coup de hast ; sonnerie | `black_cast_iron` ×2–3 ; `basalt_plate` ×1–2 ; `seal_ember` (garanti) | `alarm_bell` 15 % ; `keeper_halberd` 3 % |
| `brazier` | A | 70 | 4 | 4 / 6 / 9 | balancement ; soigne ses alliés | `black_cast_iron` ×1–2 ; `forge_ember` ×3–5 ; `seal_ember` (garanti) | `ember_core` 25 % ; `ember_rosary` 8 % ; `ember_censer` 3 % |
| `fallen_smith` | A | 120 | 9 | 7 / 12 / 18 | marteau ; forge | `black_cast_iron` ×3–5 ; `basalt_plate` ×1–3 ; `seal_ember` (garanti) | `tongs` 12 % ; `fallen_smith_hammer` : 1 chance sur 3 jusqu'au premier exemplaire, puis plus jamais |
| `bastion_guard` | B | 60 | 9 | 4,5 / 7 / 10,5 | plantage de herse ; charge | `black_cast_iron` ×1–2 ; `blackstone_shard` ×1–2 | `basalt_plate` ×1–2 (60 %) ; `portcullis_shield` 3 % |
| `blower` | B | 45 | 3 | 3 / 4 / 6 | souffle + feu (brûlure) | `black_cast_iron` ×1–2 ; `forge_ember` ×1–3 | `blackened_leather` ×1–2 (60 %) ; `back_bellows` 3 % |
| `smelter` | C | 32 | 3 | 3,5 / 5 / 7,5 | louche de métal en fusion | `black_cast_iron` ×0–2 ; `forge_ember` ×0–1 | `cracked_crucible` 25 % ; `crucible_ladle` 4 % |
| `breaker` | C | 30 | 2 | 4 / 6 / 9 | pic ; peut rester coincé | `blackstone_shard` ×1–3 ; `black_cast_iron` ×0–1 | `basalt_plate` 30 % ; `basalt_pick` 4 % |
| `torchbearer` | D | 20 | 1 | 3 / 4 / 6 | charge ; brandon lâché | `forge_ember` ×0–2 ; `blackstone_shard` ×0–1 | `pitch_torch` 40 % ; `basalt_buckler` 3 % |
| `stoker` | D | 12 | 0 | 2 / 2 / 3 | tisonnier ; fuit | `forge_ember` ×2–4 ; `ashes` ×0–2 | `poker` 8 % ; `ember_hood` 3 % |
 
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

### Statistiques et butin (proposition du Modboard, à régler en test)

| Id | Gr. | PV | Armure | Dégâts F / N / D | Attaque principale | Butin sûr | Butin possible |
|---|---|---|---|---|---|---|---|
| `hive_queen` | A+ | 200 | 8 | 6 / 10 / 15 | ancrée au sol ; invoque des larves ; dégâts de feu ×2 | à définir | à définir |
| `host` | S+ | 900 | 14 | 11 / 20 / 30 | phases liées aux souverains tombés ; dégâts de feu ×2 | à définir | à définir |
| `parasite_core` | — | 500 | 6 | — | ne frappe pas : œufs et ouvriers ; faible au froid et à la Fendeuse | à définir | — |
| `grafted_worker` | — | 30 | 2 | 3,5 / 5 / 7,5 | mêlée ; repère les intrus | à définir (`graft_resin` possible) | — |
| `larva` | — | 4 | 0 | 2 / 2 / 3 | morsure à la nuque (4 PV validés) | — | — |
 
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

### Statistiques et butin (proposition du Modboard, à régler en test)

| Id | Gr. | PV | Armure | Dégâts F / N / D | Attaque principale | Butin sûr | Butin possible |
|---|---|---|---|---|---|---|---|
| `watcher` | — | 40 | 6 | 3,5 / 5 / 7,5 | neutre ; alerte les mobs voisins | `rift_shard`, poussière de verre | — |
| `gleaner` | — | 10 | 0 | 2 / 2 / 3 | neutre ; fuit avec un objet | `scrap`, gemmes brutes | — |
| `bearer` | — | 60 | 4 | 5 / 8 / 12 | neutre ; coup de patte si attaqué | cuir de scorie, gravats | — |
| `weaver` | — | 24 | 2 | 3 / 4 / 6 | hostile si dérangé ; fil-piège (lenteur) | fil conducteur, `nerve_copper` | — |
| `ember_folk` | — | 30 | 4 | 3,5 / 5 / 7,5 | neutre ; hostile aux parasites | aucun | — |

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
| Zombies | 10 | 5 | 5 | 2 à 6 |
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
9. **Perle d'Ender** : le board Modboard la limite aux D enderman (Tesson, Fretin), `ITEM.md` dit « D et C ». Ce fichier suit le board ; à confirmer.
10. **Braise-sceau** : le tableau Nether du board indique 30 % pour les A, mais le conflit n° 4, validé, la rend garantie ; ce fichier applique « garantie ».
11. **Butin de la Reine-ruche, de l'Hôte, du Noyau et de l'Ouvrier greffé** : non défini. **Natifs** : drops listés sans taux.
12. **Plafond d'équipement** : valeur +4 / 20 proposée, nom de réglage `mob_equipment_armor_cap` à valider.
13. **Stats** : valeurs de départ à régler en test ; l'armure ne change pas avec la difficulté, seuls les dégâts changent.
14. Aucune « phase en cours » n'est indiquée dans ce fichier : Melvin a lancé le travail par le `castoff` (phase 2) le 2026-12-10.
15. `castoff` : `hurt` est **validé** (2026-12-10) alors que sa ligne et le board ne listent que `idle, walk, attack, death`.
16. `castoff` (**tranché le 2026-12-10**) : lampe éteinte sur le bras gauche, donc pas de glowmask ; au premier coup la plaque d'épaule tombe (os `shoulder_plate`).
17. Hiérarchie : les jambes sont sous `root` et non sous `body`, pour que le torse puisse pencher sans les entraîner.
18. `castoff` : vitesse de déplacement non définie. Les trois `walk_*` sont calées sur une marche lente d'environ 0,6 bloc/s (estimation) ; plus vite, les pieds glisseront.
19. `woodlouse` : vitesse non chiffrée (« bébé rapide ») ; proposition : celle d'un bébé zombie vanilla. `hurt` ajouté et validé le 2026-12-11 alors que sa ligne ne le liste pas.
20. `shoveler` : vitesse non définie (walk calé sur une marche lente, comme le `castoff`). `attack` et `hurt` ajoutés et validés le 2026-12-11 alors que sa ligne ne les listait pas. Un glowmask par texture (3 fichiers). `death_b` : la pointe du foret passe brièvement sous le sol à l'impact (~0,1 s) ; `death_a` : la bobine s'enfonce d'environ 2 px.
21. `diver` : vitesse non définie (walk calé sur une marche lente, comme le `castoff`). `attack` et `hurt` ajoutés et validés le 2026-12-11 alors que sa ligne ne les listait pas. Un glowmask par texture (3 fichiers).
22. `diver` : **résolu le 2026-12-12** : casque brisé sous 50 % des PV (voir « Mécanique du Plongeur »). Il n'y a pas de cube de crâne : le visage est peint sur la vitre du hublot.
23. `diver` (**exception validée par Melvin le 2026-12-11**) : la texture C est un scaphandre de marais, avec de la mousse et des lianes **vertes** olive terne (`#56602E`, `#3E4A22`, `#6F7A3A`), alors que le vert est réservé aux parasites. La vitre y est teal sombre `#1B6A73` pour ne pas ressembler au verre des parasites. Ne pas « corriger ».
24. `diver`, dernier souffle avec potion : **résolu le 2026-12-12** : les entités à 3 blocs ou moins reçoivent les effets au moment de la rafale, avant d'être repoussées, et un petit nuage reste sur le corps.
25. `gatekeeper` (**tranché par Melvin le 2026-12-12**) : porte de cabine de foreuse ; le bouclier se brise sous des **dégâts cumulés reçus de face**, la hache comptant double (**seuil non chiffré**, à régler) ; la porte éclate et tombe, puis il court (`run`) et frappe à mains nues (`attack`) ; `crack` est une fissure cyan sur la porte qui annonce la casse, **affichée à partir de la moitié des dégâts encaissés par la porte** (validé le 2026-12-14).
26. Textures 128×128 (B, A), **tranché par Melvin le 2026-12-12** : même taille de pixels que les D et C, la feuille plus grande sert à avoir plus de détails en volume.

## Journal de passation

Une ligne par livraison. La session qui livre la remplit, la session code la lit, intègre, puis passe l'état à « fait ».

| Date | Session | Livré | Chemins | À brancher par la session code |
|---|---|---|---|---|
| 2026-12-11 | Mob | `castoff` (Le Rebut) **livré et validé par Melvin dans Blockbench** (non testé en jeu) : modèle 10 os / 14 cubes, texture 64×64 sans glowmask, 13 animations : `idle` (3 s, boucle) et variantes `_a`/`_b`/`_c` de `walk` (2 s, 1,7 s, 2 s, boucle), `attack` (0,8 s, coup à 0,45 s), `hurt` (0,5 s), `death` (1,5 s, reste au sol) | copiés dans `assets/mob-invasion/` : `geo/entity/castoff.geo.json`, `animations/entity/castoff.animation.json`, `textures/entity/castoff.png` ; source : `Documents\projet-blockbench\mob_Invasion\mobs\zombies\castoff\` | Id `mob-invasion:castoff`. Préfixe `animation.castoff.` ; rendu cutout. 1) `death` : `getDeathMaxRotation` à 0 et retirer l'entité après 30 ticks (vanilla : 20). 2) `attack` : dégâts au tick 9. 3) Suivi du regard sur `head` : **ajouter** la rotation à celle de l'animation, ne pas la remplacer (à vérifier dans GeckoLib 4.9.6). 4) Après le premier coup absorbé, masquer `shoulder_plate`. 5) Hitbox proposée : 0,6 × 1,95. 6) Variantes tirées par le serveur : `walk` une fois par mob (au spawn), `attack`, `hurt` et `death` à chaque fois. Stats non définies |
| 2026-12-11 | Code | `castoff` intégré : entité `mob-invasion:castoff` (hérite du zombie), plaque qui absorbe le premier coup d'un être vivant, dégâts au tick 9, mort sur 30 ticks, variantes tirées par le serveur, tags `undead` et `zombies`. **Provisoire** : 20 PV, 3 dégâts, 2 d'armure, vitesse 0,18, aucun butin propre. **Pas dans les vagues des portails.** Vérifié sur serveur dédié ; rendu et animations **pas vérifiés en jeu** | `mob/CastoffEntity`, `client/render/Castoff*` | Testé en jeu par Melvin (OK quand il cible le joueur). Stats et butin du tableau §2 pas encore tous codés |
| 2026-12-11 | Mob | `castoff` : 2 textures de plus (non testées en jeu) | `assets/mob-invasion/textures/entity/castoff_b.png`, `castoff_c.png` (mêmes UV que `castoff.png`) | Tirer 1 des 3 textures au spawn côté serveur, la synchroniser (`DataTracker`) et la sauvegarder en NBT |
| 2026-12-11 | Mob | `woodlouse` (Le Cloporte) **livré, validé par Melvin dans Blockbench** (non testé en jeu) : modèle 9 os / 14 cubes, 3 textures 64×64 sans glowmask, 13 animations : `idle` (2 s) et `_a`/`_b`/`_c` de `run` (0,4 s, boucle), `attack` (0,8 s, saut, coup à 0,4 s), `hurt` (0,5 s), `death` (1,5 s, reste au sol, le seau tombe) | `assets/mob-invasion/geo/entity/woodlouse.geo.json`, `animations/entity/woodlouse.animation.json`, `textures/entity/woodlouse.png`, `woodlouse_b.png`, `woodlouse_c.png` | Id `mob-invasion:woodlouse`, préfixe `animation.woodlouse.`, rendu cutout. Le déplacement utilise `run_*` (pas de `walk`). `run` et texture tirés au spawn ; `attack`, `hurt`, `death` à chaque fois. 1) Mort : `getDeathMaxRotation` à 0, retrait après 30 ticks. 2) Dégâts au tick 8. 3) Le saut est **déjà dans l'animation** (+6 px de haut) : une impulsion du code s'additionnerait. 4) Suivi du regard : ajouter à la rotation de `head`, ne pas remplacer. 5) Hitbox proposée 0,5 × 0,95. 6) À vérifier : le seau finit jusqu'à ~1,2 bloc de l'entité (élargir la boîte de rendu s'il disparaît en bord d'écran). Stats et butin : tableau §2 |
| 2026-12-11 | Code | `woodlouse` intégré (12 PV, 3 dégâts, 0 armure, vitesse 0,345, chair putréfiée ×0–1) et les 3 textures du `castoff` branchées. Base commune `ModZombieEntity` pour les prochains zombies. Vérifié sur serveur dédié ; rendu testé en jeu par Melvin le 2026-12-11 | `mob/`, `client/render/ZombieMob*` | Après le test de Melvin |
| 2026-12-11 | Mob | `shoveler` (Le Pelleteur) **livré, validé par Melvin dans Blockbench** (non testé en jeu) : modèle 10 os / 18 cubes (`drill_pick` > `drill_bit` et `coil`, sous `right_arm`), 3 textures 64×64 (palette « Carrière ») avec **un glowmask par texture** (bobine seule), 19 animations : `idle` (3 s, boucle) ; `_a`/`_b`/`_c` de `walk` (1,4 s, boucle), `attack` (0,8 s, coup à 0,4 s), `hurt` (0,5 s), `death` (1,5 / 1,5 / 1,8 s, reste au sol, petit rebond à l'impact), `mine` (1 s, boucle), `drill_spin` (1 s, une fois : le foret s'emballe et la bobine pulse) | `assets/mob-invasion/geo/entity/shoveler.geo.json`, `animations/entity/shoveler.animation.json`, `textures/entity/shoveler.png`, `shoveler_b.png`, `shoveler_c.png` et `shoveler_glowmask.png`, `shoveler_b_glowmask.png`, `shoveler_c_glowmask.png` | Id `mob-invasion:shoveler`, préfixe `animation.shoveler.`, rendu cutout + `AutoGlowingGeoLayer` (GeckoLib cherche `<texture>_glowmask.png` : un fichier par texture). `walk` et texture tirés au spawn ; `attack`, `hurt`, `death`, `mine`, `drill_spin` à chaque fois. 1) Dégâts au tick 8. 2) `drill_spin` sert de **préavis** (1 s, bobine qui pulse) avant l'attaque ; `mine` en boucle quand il creuse. 3) Mort : `getDeathMaxRotation` à 0, retrait après **36 ticks** (`death_c` dure 1,8 s : le foret se détache et tombe à droite). 4) Suivi du regard : ajouter à la rotation de `head`, ne pas remplacer. 5) Hitbox proposée 0,6 × 2,1 ; boîte de rendu élargie (bobine et foret dépassent, le foret tombe jusqu'à ~1 bloc de côté). 6) Les jambes sont sous `root`. Stats et butin : tableau §2 (`quarry_cable`, `cyan_coil`, `drill_pickaxe`) |
| 2026-12-11 | Code | `shoveler` intégré (30 PV, armure 2, dégâts 5, vitesse 0,18 provisoire, hitbox 0,6 × 2,1, mort `c` retirée à 36 ticks, un glowmask par texture) sur la base `ModZombieEntity`. Butin : chair putréfiée ×1, `quarry_cable` ×1–2, `cyan_coil` 20 % ; le Rebut et le Cloporte lâchent aussi `rusty_scrap` (40 % / 25 %). Vérifié sur serveur dédié (invocation, butin) ; **rendu pas vérifié en jeu**. `mine` et `drill_spin` livrées mais **non utilisées** : préavis et creusement à décider avec Melvin | `mob/ShovelerEntity`, `registry/ModEntities`, `datagen/ModEntityLootProvider` | Test de Melvin |
| 2026-12-11 | Mob | `diver` (Le Plongeur) **livré, validé par Melvin dans Blockbench** (non testé en jeu) : modèle 16 os / 17 cubes, 3 textures 64×64 (palette « Laiton cuivré ») avec **un glowmask par texture** (vitre seule), 19 animations : `idle` (3 s, boucle) ; `_a`/`_b`/`_c` de `walk` (1,4 s, boucle), `attack` (0,8 s, coup à 0,4 s), `hurt` (0,5 s), `suck` (1,2 s, boucle), `panic` (1 s, boucle), `death` (1,5 / 1,5 / 1,8 s, reste au sol, petit rebond à l'impact) | `assets/mob-invasion/geo/entity/diver.geo.json`, `animations/entity/diver.animation.json`, `textures/entity/diver.png`, `diver_b.png`, `diver_c.png` et `diver_glowmask.png`, `diver_b_glowmask.png`, `diver_c_glowmask.png` | Id `mob-invasion:diver`, préfixe `animation.diver.`, rendu cutout + `AutoGlowingGeoLayer` (un glowmask par texture). `walk` et texture tirés au spawn ; les autres animations à chaque fois. 1) `attack` : corps à corps, dégâts au tick 8. 2) `suck` : boucle jouée pendant l'aspiration (les deux tuyaux visent le joueur) ; elle n'inflige rien, l'attraction vers le vortex est dans le code. 3) `panic` : boucle jouée tant que le casque est brisé. L'os `helmet_crack` (fissure) est à l'échelle 0 dans **toutes** les animations sauf `panic` : toute animation ajoutée plus tard doit aussi mettre son échelle à 0, sinon la fissure apparaît. 4) Mort : `getDeathMaxRotation` à 0, retrait après **36 ticks** (`death_c` dure 1,8 s). 5) Suivi du regard : ajouter à la rotation de `head` (os sans cube : le casque `diving_helmet` et les tuyaux sont dessous), ne pas remplacer. 6) Hitbox proposée 0,6 × 2,0 ; boîte de rendu large (tuyaux de ~1,4 bloc de large, jusqu'à ~1 bloc devant en `suck`/`attack_c`), `visible_bounds` du geo à 3×3. 7) Les jambes sont sous `root`. Stats et butin : tableau §2 (`air_pipe`, `quarry_cable`, `diving_helmet`) |
| 2026-12-12 | Mob | `diver` **v2 livré, validé par Melvin** (non testé en jeu) : **remplace la v1** (ligne du 2026-12-11). Modèle 20 os / 85 cubes (nouveaux os `vortex` > `vortex_1` à `3`, tornade en hélice sous `head`), 28 animations : `idle` ; `_a`/`_b`/`_c` de `walk`, `attack`, `hurt`, `suck_start` (0,75 s), `suck` (1,2 s, boucle), `suck_end` (0,6 s), `helmet_break` (0,5 s), `panic` (course, 0,6 s, boucle), `death` (2,1 / 2,1 / 2,4 s) | mêmes 8 chemins qu'en v1 (`geo/entity/diver.geo.json`, `animations/entity/diver.animation.json`, `textures/entity/diver*.png`) | Règles et valeurs : « Mécanique du Plongeur » (§2). 1) **Visibilité par le code** : `helmet_crack` affiché seulement casque brisé (dès `helmet_break`), `vortex` seulement pendant `suck_start`/`suck`/`suck_end`. Les deux sont visibles par défaut dans le modèle et **aucune animation ne les cache** : les masquer à chaque frame (`setCustomAnimations` du `GeoModel`). 2) Aspiration : **même lettre** de variante pour `suck_start` (15 ticks), `suck` (boucle) et `suck_end` (12 ticks). Particules discrètes, seulement au-delà du bout de la tornade (~2,4 blocs). 3) Panique : `helmet_break` (10 ticks) puis `panic` à la place de `walk`. `attack` n'anime plus les jambes (la course continue) ; en panique la jouer 1,33× plus vite (coup au tick 6). `attack` et `hurt` n'animent jamais les jambes. 4) Mort : rafale au **tick 12**, retrait après **42 ticks** (`death_a`/`_b`) ou **48** (`death_c`), `getDeathMaxRotation` à 0. Effets de potion : les entités à 3 blocs ou moins les reçoivent au moment de la rafale, avant d'être repoussées, et un petit nuage reste sur le corps (validé par Melvin). 5) `head` : ajouter le suivi du regard sans remplacer (la tornade suit ainsi le joueur). Hitbox 0,6 × 2,0 inchangée, boîte de rendu à élargir (tornade ~2,4 blocs devant) |
| 2026-12-12 | Mob | `shoveler` : **attaque en chaîne livrée, validée par Melvin** (non testée en jeu) : `chain_a` (marteau-piqueur), `chain_b` (balayages alternés), `chain_c` (deux coups montants, deux d'en haut), 2,25 s, coups à 0,55 / 1,10 / 1,65 / 2,20 s, sans clé sur les jambes. `attack_a`, `attack_c` et `hurt_c` n'animent plus les jambes non plus | `assets/mob-invasion/animations/entity/shoveler.animation.json` (seul fichier modifié) | Remplacer `"mine_a"` dans `CHAIN` (`ShovelerEntity`) par une variante `chain_a`/`_b`/`_c` **tirée à chaque chaîne** (le record `ChainAttack` ne porte qu'un nom : il faudra tirer la lettre et la synchroniser). Rien d'autre à changer : 45 ticks et coup tous les 11 ticks correspondent |
| 2026-12-14 | Mob | `gatekeeper` (Le Garde-porte) **livré, animations validées par Melvin dans Blockbench** (non testé en jeu ; `death_a` retouchée une dernière fois avant la copie) : modèle 13 os / 37 cubes, porte de cabine de foreuse avec gyrophare, 3 textures 128×128 (jaune chantier, rouille, poussière de pierre) avec **un glowmask par texture**, 22 animations : `idle` (3 s, boucle) ; `_a`/`_b`/`_c` de `walk` (1,6 s, boucle), `shield_bash` (1 s), `hurt` (0,5 s), `shield_break` (1 s), `run` (0,6 s, boucle), `attack` (0,8 s), `death` (1,5 / 1,5 / 1,8 s, reste au sol) | `assets/mob-invasion/geo/entity/gatekeeper.geo.json`, `animations/entity/gatekeeper.animation.json`, `textures/entity/gatekeeper.png`, `gatekeeper_b.png`, `gatekeeper_c.png` et `gatekeeper_glowmask.png`, `gatekeeper_b_glowmask.png`, `gatekeeper_c_glowmask.png` | Id `mob-invasion:gatekeeper`, préfixe `animation.gatekeeper.`, rendu cutout + `AutoGlowingGeoLayer`. `walk`, `run` et texture tirés au spawn ; `shield_bash`, `hurt`, `shield_break`, `attack`, `death` à chaque fois. 1) Porte intacte : elle absorbe les dégâts **reçus de face** (hache ×2) ; **seuil de casse non chiffré**, à fixer avec Melvin (config). `shield_bash` (charge de porte) touche au **tick 10**. 2) **Visibilité par le code** (`setCustomAnimations`) : `crack` affiché seulement à partir de 50 % du seuil ; `door_shield` masqué une fois la porte cassée (sinon elle réapparaît dans `idle`, `hurt` et `death`). Les deux sont visibles par défaut. 3) Casse : `shield_break` (20 ticks, éclatement au **tick 10**, les morceaux restent au sol jusqu'à la fin), puis `run` à la place de `walk` (plus rapide) et `attack` à mains nues (dégâts au **tick 8**) ; armure −4. L'état « porte cassée » est à synchroniser et sauvegarder. 4) `hurt`, `attack`, `shield_bash` et `shield_break` n'animent jamais les jambes. 5) Mort : `getDeathMaxRotation` à 0 ; retrait après **30 ticks** (`death_a`, `death_b`) ou **36** (`death_c`). 6) Suivi du regard : ajouter à la rotation de `head`, ne pas remplacer. 7) Hitbox proposée 0,6 × 2,1 ; la porte (1,25 bloc) dépasse la hitbox, les flèches sur ses bords passent à côté. Boîte de rendu large (morts : porte jusqu'à ~2,4 blocs devant, corps jusqu'à ~2,5 blocs de côté), `visible_bounds` du geo à 6×3. Stats et butin : tableau §2 |
| 2026-12-14 | Code | `gatekeeper` intégré (55 PV, armure 8 puis 4, dégâts 6, vitesse 0,18 provisoire puis +50 %, hitbox 0,6 × 2,1). Décisions de Melvin : porte à **30** dégâts reçus de face (hache ×2) ; **le feu et les potions passent**, coups et flèches de face sont bloqués ; charge = **coup de porte avec fort recul**, sans élan. Config : `gatekeeper_door_health`, `gatekeeper_bash_knockback`, `gatekeeper_run_speed_bonus`. Butin : chair putréfiée ×1–2, `cyan_coil` 25 %. Porte vérifiée sur serveur dédié ; **rendu et animations pas vérifiés en jeu**. « Marche en tête » non codé | `mob/GatekeeperEntity` | Item : `slag_plate` et `door_shield` à créer pour compléter le butin |
| 2026-12-14 | Mob | `gatekeeper` : retouches après le test en jeu de Melvin (**pas encore revues en jeu**). `walk_c` : la porte ne traverse plus le corps. `shield_bash_a`/`_b`/`_c` et `hurt_a` : porte avancée pour ne plus toucher la tête. `death_b` : le zombie tombe dès la première image. `death_c` **refaite** : il pivote (ralenti le 2026-12-14 pour donner du poids) et s'écrase face contre terre, à l'opposé de la porte, donc la mort se lit avec ou sans porte. `death_a` inchangée, durées inchangées | `assets/mob-invasion/animations/entity/gatekeeper.animation.json` seul | Rien à brancher, à commiter avec l'intégration |

## Demandes inter-sessions

Demandes d'une session à une autre (changement d'id, info manquante, dépendance). Rien n'est modifié avant la validation de Melvin.

| Date | De | Vers | Demande | Statut |
|---|---|---|---|---|
| 2026-12-10 | Mob | Code | `MOB.md` avait été écrasé par une copie d'`ITEM.md` dans `97c780e` (restauré depuis `0c622dc`, à committer). Vérifier les autres markdowns touchés par ce commit | fait (restauration committée dans `5004c7d`) |
| 2026-12-11 | Mob | Item | **Créer les items liés à `castoff`, `woodlouse` et `shoveler`** (demande de Melvin ; ids et taux : `ITEM.md` §3). Équipements : `bucket_helmet` (reprendre le seau du Cloporte : mêmes forme et couleurs, `textures/entity/woodlouse.png`), `unlit_cyan_lamp` (la lampe éteinte du bras gauche du Rebut, `textures/entity/castoff.png`), `drill_pickaxe` (silhouette du Pelleteur validée le 2026-12-11 : reprendre le foret de `mobs\zombies\shoveler\shoveler.bbmodel`). Matériaux lâchés par ces mobs : `rusty_scrap`, `quarry_cable`, `cyan_coil`. Certains sont marqués phase 3 ou 7 : Melvin les demande dès maintenant. Sources des modèles : `Documents\projet-blockbench\mob_Invasion\mobs\zombies\`. À voir avec Melvin : le casque-seau porté a-t-il un modèle 3D sur la tête du joueur ? | à faire |
| 2026-12-12 | Mob | Item | **Créer les items liés à `diver`** (demande de Melvin ; ids et taux : `ITEM.md` §3) : `air_pipe` (matériau : reprendre les tuyaux du Plongeur, anneaux `#1F2226` / `#2E333B`) et `diving_helmet` (armure : reprendre le casque en laiton cuivré `#A8733A` / `#7A5226` / `#D0975A` à vitre cyan `#37D6E0`, texture `diver.png`). Marqués phases 2 et 3 : Melvin les demande dès maintenant. Source : `Documents\projet-blockbench\mob_Invasion\mobs\zombies\diver\`. À voir avec Melvin : le casque porté a-t-il un modèle 3D sur la tête du joueur (comme `bucket_helmet`) ? | à faire |
| 2026-12-12 | Code | Mob | **Animation dédiée à l'attaque en chaîne du Pelleteur** (confirmée par Melvin) : `animation.shoveler.chain_a`, `chain_b`, `chain_c`. 45 ticks (2,25 s), 4 coups de foreuse qui touchent à 0,55 / 1,10 / 1,65 / 2,20 s. Le mob avance pendant la chaîne : **aucune clé sur `right_leg` ni `left_leg`** (le code laisse la marche les animer). Aujourd'hui `mine_a` sert en attendant : ses jambes figées glissent | fait (livré le 2026-12-12, voir le journal) |
| 2026-12-12 | Code | `diver` intégré (26 PV, armure 3, dégâts 4, vitesse 0,18 provisoire, hitbox 0,6 × 2,0) avec toute la « Mécanique du Plongeur » (réglages `diver_*` en config) ; traction appliquée côté client. `shoveler` : `chain_a`/`_b`/`_c` branchées (tirées à chaque chaîne). Butin du Plongeur : chair ×1, `quarry_cable` 30 % ; **`air_pipe` et `diving_helmet` pas encore livrés**, donc ni butin ni résistance à l'aspiration. Serveur dédié : casque brisé, dernier souffle (rafale, effets, nuage) et coup vérifiés ; aspiration et rendu **pas vérifiés** | `mob/DiverEntity`, `mob/DiverSuckGoal`, `client/DiverPull`, `client/render/ZombieMobModel` | Test de Melvin |
| 2026-12-12 | Mob | `diver` : tornade affinée après le test de Melvin (trop brouillonne) : les 68 cubes du vortex sont deux fois plus petits (0,7 à 1,4 px), même trajectoire, mêmes couleurs, mêmes os (rendu de la nouvelle taille pas encore vu en jeu) | `assets/mob-invasion/geo/entity/diver.geo.json` seul | Rien à brancher, à commiter |