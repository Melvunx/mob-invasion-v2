# BLOCK.md — Blocs de Mob Invasion !

> **Rappel permanent.** Aucune mécanique d'invasion à long terme sans demande explicite. Le futur mode invasion (style Fungal Infection: Spore) est une **note de vision**, jamais une tâche. L'emprise des parasites est une propriété locale des biomes de l'Entre-Monde, pas une mécanique d'extension.

Cible : Fabric 1.21.1, Yarn, namespace `mob-invasion` (`mob-invasion:<snake_case>`). Statuts **fait** / **à faire** avec la phase du Modboard (1 portail zombie, 2 autres portails, 3 rituel, 4 dimension, 5 parasites, 6 boss, 7 faune et équilibrage). Les ids de blocs ci-dessous sont des **propositions de nommage** dérivées du Modboard ; seuls les blocs nommés au lore sont validés.

## Sommaire

1. [Blocs de portail](#1-blocs-de-portail)
2. [Minerais et ressources minées](#2-minerais)
3. [Blocs de terrain par biome (dimension `between_worlds`)](#3-terrain-par-biome)
4. [Zombies](#4-zombies)
5. [Squelettes](#5-squelettes)
6. [Creepers](#6-creepers)
7. [Endermen](#7-endermen)
8. [Nether (Ignar, Ossignar)](#8-nether)
9. [Parasites](#9-parasites)
10. [Faune et flore de l'Entre-Monde](#10-faune-et-flore)
11. [Structures](#11-structures)
12. [Tableau d'état](#12-tableau-détat)
13. [Points incertains](#13-points-incertains)

---

## 1. Blocs de portail

| Id | Rôle | État | Phase |
|---|---|---|---|
| bloc(s) du portail zombie | **déjà codés et fonctionnels** : ne rien refaire | **fait** | 1 |
| `<faction>_portal_frame`, `<faction>_portal_vortex` | cadre et vortex des portails squelette, creeper, drowned, Nether, enderman, rituel : cadre et vortex à définir à la création de chaque portail | à faire | 2 |
| `corrupted_portal_frame` | cadre teinté de vert (#7FA82E) | à faire | 3 |
| `ritual_portal_frame` | cadre + emplacement d'amulette | à faire | 3 |
| `between_worlds_portal` | portail vers l'Entre-Monde (violet sombre) | à faire | 4 |

Placement : partout dans le monde, sauf le portail Nether (désert, badlands, montagne, enneigés). Voir `PORTAL.md`.

## 1 bis. Protection de la base

| Id | Bloc | Rôle | État | Phase |
|---|---|---|---|---|
| `stabilizer` | Stabilisateur | bloc à interface (fragments + livre d'Efficacité dimensionnelle) qui empêche les portails naturels autour de la base ; règles : `CLAUDE.md`, « Stabilisateur » (rôle et id validés le 2026-12-10). Modèle JSON fixe, texture animée, deux états : allumé et éteint (`lit`) | **fait** : assets livrés le 2026-12-10 (concept « pylône d'ancrage », lumière 7), codé le 2026-12-11, recette et redstone comprises ; **testé en jeu par Melvin le 2026-12-11 : fonctionne** | 3 |

## 2. Minerais

Neuf minerais validés au board Écosystème. Un bloc de minerai chacun (variantes de roche hôte à décider au datagen).

| Id | Minerai | Zones | Filon, outil minimal | Drop (item) | État | Phase |
|---|---|---|---|---|---|---|
| `ferrous_slag_ore` | Scorie ferrée | plaines, carrières, citadelles | filons 8–14, pierre | `ferrous_slag` | à faire | 4 |
| `nerve_copper_ore` | Cuivre-nerf | forêt de câbles, marais, carrières | 6–10, pierre | `nerve_copper` | à faire | 4 |
| `anchor_crystal_ore` | Cristal d'ancrage | carrières, cimetière, forêt de câbles, citadelles | grappes 3–5, fer | `anchor_crystal` | à faire | 4 |
| `rift_shard_ore` | Éclat de faille | ciel fracturé, cimetière, temple | 1–3, fer, Toucher de soie | `rift_shard` | à faire | 4 |
| `flawed_portal_glass_ore` | Verre de portail raté | ciel fracturé, plateaux de verre | 4–8, diamant | `flawed_portal_glass` | à faire | 4 |
| `ossein_ore` | Osséine | cimetière, Second Foyer | 6–12, pierre | `ossein` | à faire | 4 |
| `blazing_basaltine_ore` | Basaltine ardente | profondeurs (forges d'Ignar), lisières du Nid | 2–4, diamant | `blazing_basaltine` | à faire | 4 |
| `soulsilver_ore` | Âmargent | Foyer des frères, Second Foyer | 2–4, diamant | `soulsilver` | à faire | 4 |
| `frostine_ore` | Givrine | poches de froid, géodes du ciel fracturé | 1–2, diamant | `frostine` | à faire | 4 |

Contrainte du lore : le cristal d'ancrage est la première gemme du joueur, dès les carrières ; la givrine repousse les parasites (éclairage anti-emprise).

## 3. Terrain par biome

Dix biomes `between_worlds:<nom>`, source de vérité : board Écosystème. Palettes d'ambiance du Modboard ; les blocs de sol et de décor sont **à dériver** de ces palettes (aucun id imposé par le lore).

| N° | Biome | Ciel · sol · accent | Blocs et dangers à prévoir | Emprise % | Phase |
|---|---|---|---|---|---|
| 1 | `arrival_temple` | #1A1128 · #4A3478 · #66499B | donjon type stronghold, brume, sans eau ; pièges, salles scellées | 0 | 4 |
| 2 | `fractured_sky` | #33225A · #1A1128 · #27C7D9 | obsidienne et verre, îlots flottants, failles cyan ; **ponts de verre** (élytres désactivés) | 5 | 4 |
| 3 | `slag_plains` | #4A3478 · #5B4A63 · #8A6FB8 | scories noires, crevasses orange, monticules fumants | 10 | 4 |
| 4 | `dead_quarries` | #33225A · #6B6275 · eau #2B3A55 | gradins, voies, grues ; éboulements ; eau stagnante | 20 | 4 |
| 5 | `toxic_marsh` | #33225A · #3B2A4A · eau #A66BC4 | boue, eau violette toxique (poison), brume épaisse ; passerelles, cuves | 30 | 4 |
| 6 | `cable_forest` | #33225A · #2A2438 · #27C7D9 | **câbles** géants, gaines, filaments cyan (pas de nerfs) ; arcs, câbles qui fouettent | 35 | 4 |
| 7 | `elders_graveyard` | #4A3478 · #4B4458 · brume #B9B0D0 | stèles, mausolées, anneau brisé ; tombes piégées | 40 | 4 |
| 8 | `sovereign_citadels` | #1A1128 · #2A1F3D · parasite #7FA82E | trois forteresses (Morvak, Pyrrax, Vaëth), un biome et **trois variantes** ; herses, pièges | 60 | 4 |
| 9 | `brothers_depths` | #120C1E · #2B2430 · braise #D9782D | forges d'Ignar (ouest), Foyer d'Ossyra (est), lave, aucun vert ; sous-zone unique `second_home` | 15 | 4 |
| 10 | `the_nest` | #0F0A18 · #2D3A18 · noyau #C8E65A | arène annulaire, Noyau, chambres d'œufs ; chair qui ralentit | 100 | 5 |

Emprise : 40 % maximum hors citadelles (validé). Pas de refuge froid dans l'Entre-Monde. Neige et montagnes de l'Overworld sont épargnées par les parasites ; la givrine forme des poches.

## 4. Zombies

| Id | Bloc | Origine | Usage | État | Phase |
|---|---|---|---|---|---|
| `cracked_bell` | Cloche fendue | butin du Sonneur (5 %) | posée, sonne à l'approche d'un mob de portail (16 blocs) ; **item ou bloc : à classer** (proposé : bloc avec entité) | à faire | 3 |
| `horde_standard` | Étendard de la horde | butin de Morvak (25 %) | planté au centre de l'arène de Morvak ; bannière décorative | à faire | 6 |
| `scrap_blocks` | tas de ferraille, rebuts | décor des plaines de scories | décor (grues, foreuses mortes) | à faire | 4 |
| `grave_stele`, `mausoleum` | stèles et mausolées | cimetière des anciens, citadelle de Morvak | décor, tombes piégées | à faire | 4 |
| id à définir | Bloc de désoxydation (idée de Melvin, 2026-12-11) | à définir | retire la rouille de `rusty_scrap` pour redonner des bouts de métal propre ; apparence, fonctionnement, recette et nom **à discuter avec Melvin** avant toute création | à faire | à fixer |

Le **nodule** zombie n'existe pas : le nodule est un bloc parasite (§9).

## 5. Squelettes

| Id | Bloc | Origine | Usage | État | Phase |
|---|---|---|---|---|---|
| `relay_spinning_wheel` | **Rouet à relais** (nouveau bloc, validé) | avant-postes des squelettes, craftable | fabrique les flèches de relais : 1 flèche + 1 potion normale + 1 fil de relais (4 flèches par potion) ; os, céramique, fils | à faire | 3 |
| `ossuary_cage` | Cage-ossuaire | butin de l'Ossuaire (3 %) | trophée à poser | à faire | 3 |
| `bone_turret` | Tourelle d'os (portative et de l'Ossuaire) | butin de l'Ossuaire (6 %) | **entité** posée, durée limitée, tire des flèches à effet | à faire | 3 |
| `bone_column` | colonnes d'os des portails | portail squelette | **entité séparée** | à faire | 3 |
| `loophole_shield` | Pavois à meurtrières | butin du Rempart (3 %) | bouclier lourd planté au sol (item qui devient entité/bloc temporaire) | à faire | 3 |
| décor du Second Foyer | os, céramique, câbles de relais | `second_home` | décor, sous-zone unique | à faire | 4 |

## 6. Creepers

| Id | Bloc | Origine | Usage | État | Phase |
|---|---|---|---|---|---|
| `unstable_cell_charge` | charge collante posée | projectile du Colleur | explose après 3 s ; **entité**, pas un bloc | à faire | 3 |
| décor de citadelle de Pyrrax | plaques pare-éclats, verre orange fusion #FF7A18 | citadelle de Pyrrax | orange fusion uniquement dans le verre et le métal, avec pulsation ; braise #D9782D réservée à la pierre et à la lave du Nether | à faire | 4 |
| décor de carrière | tas de poudre, gradins | `dead_quarries`, `slag_plains` | décor | à faire | 4 |

## 7. Endermen

| Id | Bloc | Origine | Usage | État | Phase |
|---|---|---|---|---|---|
| `lighthouse_mast` | Mât-phare | butin du Phare (8 %) | posable, marque les ennemis proches ; **item ou bloc : à classer** | à faire | 3 |
| `portal_glass` | verre de portail | butin du Garde-cadre, ciel fracturé | vitres, ponts de verre du ciel fracturé | à faire | 4 |
| décor de citadelle de Vaëth | obsidienne noire, éclats pâles, halo brisé | citadelle de Vaëth | décor | à faire | 4 |

Le Déménageur est le **seul** enderman qui arrache encore des blocs (pince-grue).

## 8. Nether

| Id | Bloc | Origine | Usage | État | Phase |
|---|---|---|---|---|---|
| `brothers_hearth` | **Foyer des frères** | `brothers_depths` | deux logements d'insignes (os-relais d'Ossyra, braise-sceau d'Ignar), niche dorée pour l'Amulette ; allumé par l'Amulette ; se rallume avec de nouvelles insignes | à faire | 6 |
| `alarm_bell` | Cloche d'alarme | butin du Gardien (15 %) | posable | à faire | 3 |
| `portcullis` | herses | portail Nether, bastions | **entité séparée** | à faire | 3 |
| `lava_drip` | gouttes de lave | combat des frères, portail Nether | **entité séparée** | à faire | 3 |
| décor de bastion | blackstone, basalte, lave | bastions, forges | bastions : derniers témoins de la faction | à faire | 4 |
| `ossignar_arena` | arène des frères | `brothers_depths` | colonnes de basalte qui jaillissent (attaque d'Ossignar) | à faire | 6 |

## 9. Parasites

| Id | Bloc | Rôle | État | Phase |
|---|---|---|---|---|
| `parasite_nodule` | Nodule | larve enkystée : bloc destructible et brûlable, relève les mobs voisins ; vert #7FA82E | à faire | 5 |
| `parasite_flesh` | chair / résine du Nid | ralentit ; vert #2D3A18, lueurs #C8E65A | à faire | 5 |
| `parasite_core` | Noyau | cerveau de la colonie au cœur du Nid, distinct du cœur de l'Hôte ; faible au froid et à la Fendeuse ; le détruire finit l'invasion | à faire | 5 |
| `egg_chamber` | chambres d'œufs | arène du Nid | à faire | 5 |
| veines parasites | veines vertes | emprise visuelle locale par biome, jamais extensible | à faire | 5 |

Feu : dégâts doublés sur le tissu parasite. Froid : veines et greffes se rétractent, larves ralenties. Vert interdit hors parasites.

## 10. Faune et flore

La flore est détaillée **par biome** dans le board Écosystème (non transcrit ici). Blocs de flore : **à définir** à partir de ce board. Câbles (hache), boue de rebut (seau), gravats, gemmes brutes, résine de greffe sont des ressources non minées liées aux blocs. Phase 7, textures 64.

## 11. Structures

| Structure | Biome | Unicité | État | Phase |
|---|---|---|---|---|
| salle du portail, bibliothèque, couloirs piégés | `arrival_temple` | donjon type stronghold | à faire | 4 |
| anneaux brisés, ponts de verre | `fractured_sky` | | à faire | 4 |
| pylônes, tas de rebuts, avant-postes | `slag_plains` | | à faire | 4 |
| gradins, voies, grues, contremaîtres | `dead_quarries` | | à faire | 4 |
| passerelles, pompage, cuves | `toxic_marsh` | | à faire | 4 |
| nœuds de jonction, antennes, relais | `cable_forest` | | à faire | 4 |
| mausolées, charniers, anneau brisé | `elders_graveyard` | | à faire | 4 |
| trône, donjon, ponts couverts (3 variantes) | `sovereign_citadels` | un biome, trois variantes | à faire | 4 |
| bastions, forges, arène d'Ossignar | `brothers_depths` | | à faire | 4 à 6 |
| `second_home` (Second Foyer) | sous-zone de `brothers_depths` | **une seule instance**, comme une forteresse | à faire | 4 |
| arène annulaire, Noyau, chambres d'œufs | `the_nest` | **unique** | à faire | 5 |

## 12. Tableau d'état

| Groupe | Fait | À faire | Phase |
|---|---|---|---|
| Portail zombie (blocs) | oui | — | 1 |
| Autres portails (cadres, vortex) | — | oui | 2 à 4 |
| Stabilisateur | assets, code, recette, test en jeu | — | 3 |
| 9 minerais | — | oui | 4 |
| Terrain des 10 biomes | — | oui | 4 à 5 |
| Rouet à relais | — | oui | 3 |
| Foyer des frères, arène | — | oui | 6 |
| Blocs parasites (nodule, chair, Noyau, œufs) | — | oui | 5 |
| Posables (cloche fendue, cage, mât-phare, étendard, cloche d'alarme) | — | oui | 3 à 6 |
| Flore | — | oui | 7 |

## 13. Points incertains

1. **Aucun id de bloc n'est imposé par le lore** hors noms propres (Foyer des frères, Rouet à relais, Noyau, Nodule) : les ids ci-dessus sont des propositions de nommage.
2. Posables à classer item, bloc ou entité : Cloche fendue, Cage-ossuaire, Mât-phare, Pavois, Étendard, Tourelle d'os (décision à l'implémentation).
3. Cadre et vortex des portails non zombie : à définir à la création de chaque portail.
4. Flore par biome : seulement dans le board Écosystème, non relue en détail ici.
5. Variantes de roche hôte des minerais et hardness/résistance : à décider au datagen.
6. Palette des blocs de sol et de décor : seules les couleurs d'ambiance sont fixées.
7. **Phase en cours** (relevé le 2026-12-10) : ce fichier n'en indique aucune. À fixer par Melvin avant toute création.
8. **Stabilisateur** : tranché le 2026-12-10, rôle de `CLAUDE.md`, id `stabilizer` (§1 bis). La phase 3 est reprise d'`ITEM.md`. Apparence validée : concept « pylône d'ancrage » ; lumière 7 quand il est allumé. Validé le 2026-12-10 : pioche en fer minimum, résiste aux explosions, **un fragment toutes les 5 minutes** (au lieu de 20). Restent à définir : la recette (à décider maintenant) et le fait de consommer ou non le jour (codé en attendant : il consomme de jour comme de nuit). **Mise à jour du 2026-12-11** : l'intervalle passe à **10 minutes** (remplace les 5 ci-dessus). Recette validée : ligne 1 `_ A _`, ligne 2 `F B F`, ligne 3 `O I O` (A = `minecraft:amethyst_shard`, F = `portal_shard`, B = `dimensional_beacon`, O = `minecraft:obsidian`, I = `minecraft:iron_block`), 1 Stabilisateur. Redstone validée : désactivé par un signal reçu ≥ 8, comparateur = stock de fragments (voir la demande à la session Code).
9. **Cadres et vortex (§1)** : les portails livrés (zombie, squelette, autel rituel) sont des entités GeckoLib complètes, faites par la session « Model Portal », et le code n'enregistre aucun bloc. Les lignes `<faction>_portal_frame` / `_vortex`, `corrupted_portal_frame`, `ritual_portal_frame` et `between_worlds_portal` semblent dépassées (voir `PORTAL.md`, points 9 et 10) ; la ligne « blocs du portail zombie : fait » ne correspond à aucun bloc. À confirmer avant de les retirer.
10. **Rouet à relais** (ouvert le 2026-12-11) : « 1 flèche + 1 potion + 1 fil de relais » et « 4 flèches par potion » ne disent pas combien de flèches et de fils entrent pour 4 flèches ; sort de la fiole vide ; usage (interface ou clic) ; apparence ; recette, dureté et outil du bloc. `relay_wire` et `relay_arrow` ne sont pas encore livrés.

## Journal de passation

Une ligne par livraison. La session qui livre la remplit, la session code la lit, intègre, puis passe l'état à « fait ».

| Date | Session | Livré | Chemins | À brancher par la session code |
|---|---|---|---|---|
| 2026-12-10 | Bloc | `stabilizer` **v2** : pylône d'ancrage en métal clair, deux états (`lit`). Socle en modèle JSON fixe ; **cristal à part en GeckoLib** (posé et terne éteint, il lévite, tourne et brille allumé). Modèle d'item fixe (cristal éteint). Loot table et tags pioche / fer. **Pas testé en jeu ni relu dans Blockbench** | source : `Documents\projet-blockbench\mob_Invasion\blocks\stabilizer\` (v1 dans `drafts\v1\`) ; mod : `assets/mob-invasion/blockstates/stabilizer.json`, `models/block/stabilizer{,_lit}.json`, `models/item/stabilizer.json`, `geo/block/stabilizer.geo.json`, `animations/block/stabilizer.animation.json`, `textures/block/stabilizer_*`, `data/mob-invasion/loot_table/blocks/stabilizer.json`, `data/minecraft/tags/block/{mineable/pickaxe,needs_iron_tool}.json` | Bloc `mob-invasion:stabilizer` : `Properties.LIT` (défaut `false`, `true` tant qu'il a du carburant), `luminance` 7 si `lit`, `nonOpaque()`, `requiresTool()`, résistance aux explosions (proposé : `strength(5.0F, 1200.0F)`), forme `1,0,1 → 15,2,15` + `2,2,2 → 14,14,14`, `BlockItem`, traductions. Block entity = `GeoBlockEntity` (un seul controller : `animation.stabilizer.idle` si `lit`, sinon `animation.stabilizer.off`, transition 20 ticks). `GeoBlockRenderer` dans `client/` : texture `stabilizer_crystal_lit` si `lit`, sinon `stabilizer_crystal` ; calque lumineux seulement si `lit` (reprendre `PortalGlowLayer` si le glow passe devant les nuages). `getRenderType` reste `MODEL` (le socle vient du JSON). Après `runDatagen`, aucun `models/item/stabilizer.json` ne doit apparaître dans `generated/`. Si le datagen produit un jour les tags de blocs, reprendre ces deux-là. Recette : à valider |
| 2026-12-11 | Code | `stabilizer` **codé** : bloc, block entity, interface, cristal GeckoLib, protection contre les portails naturels (point d'intérêt vanilla). Fragment consommé au début de chaque cycle (comme un four). Vérifié sur serveur sans joueur ; **pas vérifié en jeu** (rendu, interface) | `stabilizer/`, `registry/ModBlocks`, `client/render/StabilizerRenderer`, `client/screen/StabilizerScreen` | Recette et redstone ajoutées le 2026-12-11. Texture d'interface facultative (fond provisoire dessiné en aplats) |

## Demandes inter-sessions

Demandes d'une session à une autre (changement d'id, info manquante, dépendance). Rien n'est modifié avant la validation de Melvin.

| Date | De | Vers | Demande | Statut |
|---|---|---|---|---|
| 2026-12-10 | Bloc | Item | `stabilizer` est un **bloc** (rôle de `CLAUDE.md`, validé par Melvin) : mettre à jour la ligne d'`ITEM.md` §1, qui dit « stabilise un portail ouvert ». La formulation est aussi à corriger dans `PORTAL.md` et `MOB.md`. | à faire |
| 2026-12-10 | Bloc | Code | Passer la valeur par défaut de `stabilizer_fuel_interval_minutes` de **20 à 5** (`ModConfig`, `README.md`, `CLAUDE.md`), validé par Melvin. Un `config/mob-invasion.json` déjà créé garde 20 : le modifier à la main. | **fait** le 2026-12-11 |
| 2026-12-11 | Bloc | Code | Stabilisateur, validé par Melvin : intervalle par défaut **10 minutes** (remplace 5) et recette du point 8 à générer par datagen. Redstone validée le 2026-12-11, voir la ligne suivante. | **fait** le 2026-12-11, pas testé en jeu |
| 2026-12-11 | Bloc | Code | **Redstone du Stabilisateur**, validée par Melvin. **Entrée** : `world.getReceivedRedstonePower(pos) >= 8` désactive le bloc : `lit=false` (la protection suit déjà `lit`), `burnTicks` **en pause** (conservé), aucun fragment consommé ni allumé ; reprise dès que le signal repasse sous 8. Seuil dans une constante nommée ou la config. **Sortie** : `hasComparatorOutput` + `getComparatorOutput` = stock de l'emplacement carburant seul : `n == 0 ? 0 : 1 + n * 14 / 64` (1 fragment → 1, 64 → 15). Ne pas utiliser `ScreenHandler.calculateComparatorOutput` sur tout l'inventaire (le livre compterait). Le stock reste affiché quand le bloc est désactivé ; `0` peut vouloir dire « dernier fragment en train de brûler ». Appeler `world.updateComparators` quand le stock change (à vérifier : `markDirty` du block entity le fait peut-être déjà). Mentionner la redstone dans l'interface ou la description si utile. **À tester** : capteur solaire posé contre le bloc (désactivé le jour, actif au crépuscule dès 13000), levier, comparateur, et un montage où la sortie reboucle sur l'entrée. | **fait** le 2026-12-11, pas testé en jeu |
| 2026-12-11 | Item | Bloc | **Bloc de désoxydation** (demande de Melvin) : voir §4. `rusty_scrap` est conservé ; ce bloc le nettoie en métal sans rouille. À discuter avec Melvin au moment de faire les zombies : nom et id, métal obtenu (le même que le `scrap` des creepers, ou un autre ?), interface ou simple clic, carburant éventuel, durée | à faire |