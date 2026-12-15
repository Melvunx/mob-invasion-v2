# ITEM.md — Objets de Mob Invasion !

> **Toutes les recettes de ce fichier sont provisoires** : Melvin les valide une par une.

> **Rappel permanent.** Aucune mécanique d'invasion à long terme sans demande explicite. Le futur mode invasion (style Fungal Infection: Spore) est une **note de vision**, jamais une tâche.

Cible : Fabric 1.21.1, Yarn, namespace `mob-invasion` (ids `mob-invasion:<snake_case>`, sans accent). Statuts : **fait** / **à faire**, avec la phase du Modboard (1 objets de base, 3 lieutenants et rituel, 6 souverains et boss, 7 équilibrage). « Sprite fait » = texture d'item faite, logique à coder. Les objets vanilla réutilisés (`minecraft:bone`, `minecraft:arrow`, `minecraft:gunpowder`, `minecraft:ender_pearl`, `minecraft:rotten_flesh`) sont signalés.

## Sommaire

1. [Règles communes de butin](#1-règles-communes-de-butin)
2. [Objets du joueur et technologie](#2-objets-du-joueur-et-technologie)
3. [Zombies](#3-zombies)
4. [Squelettes](#4-squelettes)
5. [Creepers](#5-creepers)
6. [Endermen](#6-endermen)
7. [Nether (Ignar, Ossignar)](#7-nether-ignar-ossignar)
8. [Parasites](#8-parasites)
9. [Faune et flore de l'Entre-Monde, minerais et ressources](#9-faune-flore-minerais-et-ressources)
10. [Points incertains](#10-points-incertains)

---

## 1. Règles communes de butin

- **Fragment de portail** : 10 % sur tous les mobs de portail D à S (portail exclu). Cumulé avec les taux propres : creepers A 25 à 35 %, Pyrrax 60 %, Ossignar ×1 à 2. Pas de fragment pour les mobs de l'Entre-Monde.
- **Pillage** (règle unique validée) : +1 au maximum des quantités, +5 points sur les chances par niveau, **armes uniques exclues**.
- **Armes uniques de boss** : une seule fois par joueur (Épée d'Ignar, plans de la Fendeuse, Marteau).
- **Marteau du Forgeron déchu** : 1 chance sur 3 jusqu'au premier exemplaire, puis plus jamais.
- **Nodule de greffe** : 100 % à la Fendeuse sur tous les A et S greffés (zombies, creepers, endermen). Sans Fendeuse, il ne tombe pas.
- **Insignes du Foyer** : os-relais **garanti** sur chaque lieutenant A squelette ; braise-sceau **garantie** sur chaque A du Nether (validé).
- Le D creeper qui explose seul ne laisse rien. Pas de disque de musique.
- Les équipements rares sont **jouables** mais plus faibles que l'original (jamais au-dessus du fer ou du diamant). Les taux sont des bases à régler au test.
- Les pièces jouables ont recharge et durabilité ; Raccommodage et réparation à l'enclume possibles, enchantements spéciaux envisagés (à définir).
- Les posables (Cloche fendue, Cage-ossuaire, Mât-phare, Pavois, Étendard, Tourelle d'os, Rouet à relais) sont **à classer item ou bloc** : voir `BLOCK.md`.

## 2. Objets du joueur et technologie

| Id | Nom | Usage | Origine | État | Phase |
|---|---|---|---|---|---|
| `dimensional_beacon` | Balise dimensionnelle | Repère les coordonnées d'autres dimensions | craft ; méthode des forgerons ; 10 % sur Morvak | **fait** : 3D GeckoLib livrée le 2026-12-05, codée, testée en jeu le 2026-12-09 (« tout fonctionne bien »). Animations `idle`, `interference`, `interference_open`, `interference_calm` | 1 |
| `dimensional_compass` | Boussole dimensionnelle | Indique le portail ou la balise | craft (fil de cuivre-nerf) | **fait** : textures 32×32 livrées le 2026-12-05, codée, testée en jeu le 2026-12-09 | 1 |
| `portal_shard` | Fragment de portail | Clé de portail | drops, coffres (coffre de test validé) | sprite fait | 1 |
| `recall_stone` | Pierre de rappel | Urgence : pas de vrai portail (un minuscule portail laisse passer une ender pearl) ; téléporte au point de spawn du joueur **seulement s'il est dans la dimension courante** (décision du 2026-12-11) | craft | **fait** : texture animée 16×288, codée, testée en jeu le 2026-12-09 | 1 |
| `bound_recall` | Rappel lié (id proposé) | Réutilisable. Sneak + clic droit : marque la position (dimension comprise). Clic droit : **ouvre, à la position actuelle du joueur, un portail à sa taille** vers le lieu marqué, **dans la même dimension** (A vers B) ; le portail reste ouvert **5 s** et on peut le repasser dans l'autre sens. **Carburant : fragments de portail** (nécessaires pour ouvrir). Règle hors combat. Recharge après usage. Enchantements : **Persistance dimensionnelle** (`dimensional_persistence`) allonge l'ouverture, **Efficacité dimensionnelle** (`dimensional_efficiency`) réduit la recharge (voir §10, points 9 à 11) | craft (provisoire : poudre lumineuse, lingot de fer, ender pearl, fragment de portail, balise dimensionnelle) | **3D statique** (validé le 2026-12-09 : les fragments stockés ne se voient pas sur le modèle), modèle vide, rangé dans `items/tools/bound_recall/` ; **logique codée** ; **modèle 3D livré, branché et testé en jeu par Melvin le 2026-12-09** (rendu GeckoLib statique, fonctionnel) ; le modèle du portail jaune reste à livrer (session Portail) | 1 |
| `infernal_beacon` | Balise dimensionnelle infernale | Ingrédient de l'Allumeur du Nether ; **3D GeckoLib**, même famille que la balise dimensionnelle | craft (provisoire : balise dimensionnelle, poudre de blaze, 2 répéteurs de redstone) | **fait** : codée le 2026-12-11 (id validé le 2026-12-09), 3D GeckoLib, `idle` + 3 interférences ; testée en jeu par Melvin le 2026-12-11 | 1 |
| `nether_igniter` | Allumeur du Nether | Réutilisable, durabilité (1 point par portail ouvert). Overworld : ouvre un portail temporaire vers le Nether ; Nether : vers l'Overworld (×8 / ÷8). Aller simple, le portail se ferme 15 s après le passage ; recharge de 60 s réduite par Efficacité dimensionnelle ; enchantable : Solidité, Raccommodage, Efficacité dimensionnelle. **3D** (GeckoLib s'il est animé, animations à définir) ; son portail est **violet** (voir `PORTAL.md`) | craft (provisoire : balise infernale, fragments de portail, ender pearl, pépites d'or) | **codé** le 2026-12-11 : 3D GeckoLib, 6 animations, portail à sens unique avec portail de sortie ; testé en jeu le 2026-12-11 ; recette à définir | 1 |
| `death_portal` | Portail de point de mort | Ouvre un portail vers la dernière position de mort, de jour comme de nuit. Usage unique, le portail se ferme dès que le joueur l'a traversé ; délai maximum après la mort (config) ; après le passage : 10 min d'instabilité dimensionnelle. **3D GeckoLib** : montre à gousset à couvercle ajouré, turquoise (validé le 2026-12-11) | craft (provisoire : fragments de portail, `minecraft:recovery_compass`, rappel lié) | **codé le 2026-12-11**, à tester en jeu ; son portail réutilise le modèle violet de l'Allumeur en attendant le sien (id validé le 2026-12-09) | 1 |
| `invocation_amulet` | Amulette d'invocation | Allume rituels et Foyer des frères ; consommée | craft | sprite fait | 3 |
| `stabilizer` | Stabilisateur | Stabilise un portail ouvert ; cœur : Cellule instable de Pyrrax | craft (voir board lore) | à faire | 3 |
| `portal_breaker` | Brise-portail | Ferme ou détruit un portail ; Cellule instable, Bobine de charge, Vérin d'onde de choc (version renforcée) | craft | à faire | 3 |
| `dimensional_lantern` | Lanterne dimensionnelle | **Révèle le camouflage** (validé) ; craft avec Lampe cyan cassée (zombies) et Cellule-lanterne (creepers). La Lentille frontale d'enderman n'y entre pas | craft | à faire | 7 |
| `splitter` | Fendeuse | Lame froid et feu qui sectionne la greffe de nuque sans tuer le porteur | plans d'Ossignar ; basaltine ardente et givrine | à faire | 6 |
| `anchored_stone` | Pierre ancrée | Annule les téléportations forcées (Voleur, Échangeur, Vaëth) | Ancre du vide | à faire | 6 |
| `twin_portals` | Portails jumeaux (objet) | Nom réservé à l'objet du Modboard | craft | à faire | 3 |
| `corrupted_amulet` | Amulette corrompue | Rituel Cauchemar, meilleur loot : Cœur de horde + amulette + lingot de netherite | craft | à faire | 3 |
| `dimensional_template` | Gabarit de forge « Dimensionnel » | Gabarit de forge (composants de la horde) ; recette à définir | craft | à faire | 3 |

Contrainte : usages de Boussole, Pierre de rappel, Stabilisateur et Brise-portail encore proposés (jaune au Modboard).

---

## 3. Zombies

Matériaux de la horde : Ferraille rouillée (D), Câble de carrière (C), Bobine cyan (C à S), Plaque de scories (B à A). Ils servent de composants à la Fendeuse, au Brise-portail, à la Lanterne et au gabarit « Dimensionnel » ; recettes à définir.

| Id | Nom | Type | Source (taux) | Usage | État | Phase |
|---|---|---|---|---|---|---|
| `minecraft:rotten_flesh` | Chair putréfiée | matériau (vanilla supposé) | tous (×0 à 4 selon grade) | nourriture | à vérifier | 3 |
| `rusty_scrap` | Ferraille rouillée | matériau | Rebut 40 %, Cloporte 25 %, Morvak ×8–12 | composant de base | **fait** : texture livrée, item codé et butin branché le 2026-12-11 ; à tester en jeu | 2 |
| `quarry_cable` | Câble de carrière | matériau | Pelleteur ×1–2, Plongeur 30 % | composant | **fait** : texture livrée, item codé et butin branché le 2026-12-11 ; à tester en jeu | 2 |
| `cyan_coil` | Bobine cyan | matériau | C à S (Garde-porte 25 %, Sonneur 25 %, Pelleteur 20 %, Morvak ×3–5) | composant technologique | **fait** : texture livrée, item codé et butin branché le 2026-12-11 ; à tester en jeu | 3 |
| `slag_plate` | Plaque de scories | matériau | Garde-porte ×1–2 (B à A, ×1–3) | recette du Bouclier-porte et réparation | **fait** (codé le 2026-12-14, à tester en jeu) | 3 |
| `air_pipe` | Tuyau d'air | matériau | Plongeur ×1–2 | ingrédient du Casque de plongée | **fait** : codé et testé en jeu le 2026-12-12 | 2 |
| `horde_heart` | Cœur de horde | trophée / ingrédient (**validé**) | Morvak ×1 | Amulette corrompue | à faire | 6 |
| `horde_standard` | Étendard de la horde | bannière / posable | Morvak 25 % | décoratif | à faire | 6 |
| `morvak_graft` | Greffe de Morvak | objet de lore | Morvak, 100 % si sectionnée à la Fendeuse en phase 2 | preuve et page de lore | à faire | 6 |
| `graft_nodule` | Nodule de greffe | objet de lore (commun à toutes les factions) | A greffés, 100 % à la Fendeuse | étude de la greffe ; réactif qui révèle les mobs parasités ; trop longtemps en main : faim | à faire | 5 |
| `gravedigger_shovel` | Pelle du Fossoyeur | outil | Fossoyeur 6 % | creuse vite terre, sable, gravier ; durabilité moyenne | à faire | 3 |
| `cyan_serum` | Sérum cyan | consommable | Nourrice ×1–2 | régénération courte | à faire | 3 |
| `pressure_bottle` | Biberon à pression | outil | Nourrice 10 % | flacon rechargeable, 3 doses de sérum | à faire | 3 |
| `shockwave_piston` | Vérin d'onde de choc | composant | Colosse 15 % | version renforcée du Brise-portail | à faire | 3 |
| `door_shield` | Bouclier-porte | bouclier | établi `P I P / P B P / _ P _` (P = plaque de scories, I = lingot de fer, B = bouclier vanilla), enchantements gardés ; Garde-porte 5 %, usé (25–50 %) | blocage vanilla ; **coup de bouclier** (clic gauche en bloquant) : 1 cœur, fort recul, recharge 3 s ; durabilité 672, réparé avec la plaque ; un peu plus lent que le vanilla en bloquant ; enchantement « Recul de bouclier » I–II (`shield_knockback`) | **fait** (2026-12-14), à tester en jeu : animations troisième et première personne codées | 3 |
| `cracked_bell` | Cloche fendue | posable (item ou bloc, à classer) | Sonneur 5 % | sonne quand un mob de portail approche, portée 16 blocs | à faire | 3 |
| `portable_drill` | Foreuse portative (ancien id `drill_pickaxe`) | outil à deux mains | craft : tête + moteur + manche | niveau de minage du fer (pas d'obsidienne) ; vitesse 7 et durabilité 500 (validée), réparable avec `steel_plate` ; enchantement de minage en zone `drill_excavation` ; main secondaire bloquée tant qu'elle est en main ; enchantements incompatibles entre eux `drill_servos` (Servomoteurs I-III) et `drill_piercing` (Tête perforante I-IV), validés le 2026-12-14 ; `drill_excavation` (Excavation I-III : 2×1, 2×2, 3×3, compatible avec les deux autres) | modèle 3D GeckoLib, animations et affichage **livrés le 2026-12-12** ; **fait**, testé en jeu le 2026-12-14 | 3 |
| `drill_head` | Tête de foreuse | pièce | Pelleteur 5 % | pièce de la Foreuse portative | **fait**, testé en jeu le 2026-12-14 | 3 |
| `drill_motor` | Moteur de foreuse | pièce | craft : `cyan_lamp`, `cyan_coil`, `steel_plate`, `quarry_cable` | pièce de la Foreuse portative | **fait**, testé en jeu le 2026-12-14 | 3 |
| `drill_handle` | Manche de foreuse | pièce | craft : bois au choix, `steel_plate` | pièce de la Foreuse portative | **fait**, testé en jeu le 2026-12-14 | 3 |
| `steel_plate` | Plaque de métal | matériau | `rusty_scrap` cuit au four (puis bloc de désoxydation) | composant | **fait** : codé et testé en jeu le 2026-12-12 | 3 |
| `cyan_lamp` | Lampe cyan | ingrédient | craft : `unlit_cyan_lamp` + redstone | chargée une fois, à la fabrication du moteur | **fait**, testé en jeu le 2026-12-14 | 3 |
| `diving_helmet` | Casque de plongée | armure | craft : `steel_plate`, lingot de cuivre, panneau de verre, `air_pipe` | version de base : protection 2, durabilité 120, réparable avec `steel_plate` ; Respiration I, cumulable avec l'enchantement ; voile de hublot ; résiste à l'aspiration du vortex Drowned ; pas de vision de nuit | **fait** : codé et testé en jeu le 2026-12-12 | 3 |
| `abyssal_diving_helmet` | Scaphandre des abysses | armure | Plongeur 5 % (usé) | protection 3, durabilité 160, réparable avec `steel_plate` ; Respiration II, cumulable avec l'enchantement ; vision de nuit sous l'eau ; voile de hublot ; résiste à l'aspiration du vortex Drowned | **fait** : codé et testé en jeu le 2026-12-12 | 3 |
| `unlit_cyan_lamp` | Lampe cyan cassée | ingrédient | Rebut 10 % | ingrédient de la Lanterne dimensionnelle | **fait** : texture livrée, item codé et butin du Rebut (10 %, décision du 2026-12-12) branché ; testé en jeu le 2026-12-12 | 7 |
| `bucket_helmet` | Casque-seau | casque cosmétique | Cloporte 3 % | protection 1, durabilité 55 (comme le cuir), réparable à l'enclume avec un lingot de fer ; porté : vrai seau 3D sur la tête, icône d'inventaire 2D | **fait**, testé en jeu le 2026-12-14 | 3 |

## 4. Squelettes

| Id | Nom | Type | Source (taux) | Usage | État | Phase |
|---|---|---|---|---|---|---|
| `minecraft:bone`, `minecraft:arrow` | Os, Flèches | vanilla | tous | munitions, craft | fait (vanilla) | — |
| `relay_bone` | Os-relais | insigne bleu d'âme | A squelettes, **garanti** | active Ossignar au Foyer ; insigne d'Ossyra | à faire | 3 |
| `relay_wire` | Fil de relais | matériau | Relayeur 60 %, Cadet 10 % | crafts cyan, Panier, flèches de relais | à faire | 3 |
| `ceramic_plate` | Plaque de céramique | matériau | Rempart 60 %, Arpenteur 40 % | armure de céramique | à faire | 3 |
| `frost_crystal` | Cristal de givre | matériau | Givreur 50 % | armes givrées (les parasites craignent le froid) | à faire | 3 |
| `archive_scroll` | Parchemin d'archive | lore | Scribe 60 % | page d'histoire ou de bestiaire | à faire | 3 |
| `named_skull` | Crâne nommé | trophée | Ossuaire 50 % | trophée au nom gravé | à faire | 3 |
| `ceramic_tag` | Étiquette de céramique | trophée de troc | Ramasseur 8 % | troc plus tard | à faire | 3 |
| `lookout_longbow` | Arc long du Guetteur | arme | Guetteur 8 % | longue portée, tir tendu | à faire | 3 |
| `lookout_spyglass` | Longue-vue du Guetteur | outil | Guetteur 10 % | surligne les ennemis lointains | à faire | 3 |
| `clasp_ledger` | Registre à fermoir | outil de lore | Scribe 6 % | liste les mobs déjà rencontrés | à faire | 3 |
| `portable_bone_turret` | Tourelle d'os portative | posable | Ossuaire 6 % | tire sur les ennemis proches, durée limitée | à faire | 3 |
| `ossuary_cage` | Cage-ossuaire | trophée posable | Ossuaire 3 % | décoratif | à faire | 3 |
| `loophole_shield` | Pavois à meurtrières | bouclier lourd planté | Rempart 3 % | les flèches du joueur passent par les meurtrières | à faire | 3 |
| `relay_ring` | Anneau de relais | accessoire | Relayeur 6 % | accélère le tir ; à équilibrer | à faire | 3 |
| `surveyor_dial` | Cadran d'arpenteur | outil | Arpenteur 5 % | aiguille cyan vers le portail le plus proche | à faire | 3 |
| `frost_canister` | Bonbonne de givre | lancé | Givreur 8 % | gèle une zone | à faire | 3 |
| `relay_arrow` | Flèche de relais | munition à effet de potion | Cadet 5 % ; craft | empennage cyan, pointe teintée ; effet d'une potion normale ; 4 flèches par potion | à faire | 3 |
| `cable_basket` | Panier de câbles | carquois-sac | Ramasseur 3 % ; craft : 3 fil de relais + 1 cuir (proposé) | jusqu'à 128 flèches de types mélangés, tir direct depuis l'inventaire ou la main secondaire, touche pour changer de type ; bundle vanilla absent par défaut en 1.21.1, à coder | à faire | 3 |

**Flèches de relais** : fabriquées au Rouet à relais (voir `BLOCK.md`) avec 1 flèche + 1 potion normale + 1 fil de relais. Effets des mobs : lenteur, faiblesse, poison court, lueur, fatigue minière, **jamais de dégâts instantanés**. Bonus contre les parasites (lenteur, poison). Cadet : lenteur ou faiblesse 4 s ; Guetteur : lueur ou poison court ; tourelle de l'Ossuaire : alterne lenteur, faiblesse, fatigue minière ; Ramasseur : ne tire pas, rend les flèches tombées.

## 5. Creepers

| Id | Nom | Type | Source (taux) | Usage | État | Phase |
|---|---|---|---|---|---|---|
| `minecraft:gunpowder` | Poudre | vanilla | tous | | fait (vanilla) | — |
| `scrap` | Ferraille | matériau | Pyrrax ×6–10, A, B | composant (distinct de la Ferraille rouillée, à confirmer) | à faire | 3 |
| `unstable_cell` | Cellule instable | cœur technologique (**validé**) | Pyrrax ×1 garanti | cœur du Stabilisateur et du Brise-portail ; un exemplaire par boss | à faire | 6 |
| `spent_cell` | Cellule usée | combustible | Pétard 8 %, A 40–60 % | recyclable en poudre ; munition du Lance-cellules | à faire | 3 |
| `shrapnel_plate` | Plaque pare-éclats | matériau d'armure | Pyrrax ×2–3, Bastion 50 % | armure de plaques, résiste aux explosions | à faire | 3 |
| `charge_coil` | Bobine de charge | composant | Bobineur 35 % | Brise-portail, Stabilisateur | à faire | 3 |
| `sticky_charge` | Charge collante | projectile | Colleur 50 % | se colle à un bloc ou un mob, explose après 3 s | à faire | 3 |
| `powder_pouch` | Sacoche à poudre | accessoire | Semeur 8 % | stocke la poudre, ramassage auto dans un petit rayon | à faire | 3 |
| `lantern_cell` | Cellule-lanterne | ingrédient | Lampion 10 % | Lanterne dimensionnelle | à faire | 7 |
| `cell_launcher` | Lance-cellules | arme à distance | Artificier 12 % | tire en cloche, explosion faible qui abîme peu les blocs | à faire | 3 |
| `sapper_drill` | Foret du Sapeur | outil | Sapeur 12 % | **n'est plus un outil séparé (2026-12-12)** : deuxième tête montable sur `portable_drill`, mine une ligne de 3 blocs ; inutile au combat | à faire | 3 |
| `valve_radiator` | Radiateur à soupapes | module de plastron | Réacteur 15 % | −30 % de dégâts d'explosion, souffle de vapeur quand on est touché | à faire | 3 |

`portal_shard` : A 25 à 35 % (Artificier 25, Sapeur 25, Réacteur 35), Pyrrax ×1–2 à 60 %.

## 6. Endermen

| Id | Nom | Type | Source (taux) | Usage | État | Phase |
|---|---|---|---|---|---|---|
| `glass_shard` | Éclat de verre | matériau | Tesson ×0–2, Fretin ×0–1 | base des fragments | à faire | 3 |
| `cyan_wire` | Fil cyan | matériau | Voleur ×2–3, Déménageur ×1–2, Échangeur ×1 | conducteur des fragments et de la balise | à faire | 3 |
| `portal_glass` | Verre de portail | matériau | Garde-cadre ×1–2 | vitres, craft (distinct de Verre de portail raté) | à faire | 3 |
| `cyan_lens` | Lentille cyan | matériau | Phare ×1 | cœur de la balise | à faire | 3 |
| `mirror_shard` | Éclat de miroir | matériau | Miroir ×2–4 | amulette | à faire | 3 |
| `coordinates_tablet` | Plaquette de coordonnées | matériau | Passeur ×1–2 | marque le point de l'Anneau | à faire | 3 |
| `halo_shard` | Éclat de halo | matériau | Vaëth ×3–5 | amulette | à faire | 6 |
| `void_anchor` | Ancre du vide | clé de forge | Vaëth ×1 | forge la Pierre ancrée | à faire | 6 |
| `live_graft_nodule` | Nodule de greffe vif | objet de lore | Vaëth 25 % (à la Fendeuse selon la règle commune) | étude de la greffe | à faire | 6 |
| `ferryman_ring` | Anneau du Passeur | équipement | Passeur 15 % | téléporte à un point marqué, longue recharge | à faire | 3 |
| `thief_grapple` | Grappin du Voleur | équipement | Voleur 15 % | tire le joueur vers un bloc visé, portée limitée | à faire | 3 |
| `front_lens` | Lentille frontale | équipement | Miroir 12 % | porté au front, fait briller le vrai ennemi parmi ses doubles | à faire | 3 |
| `frame_shield` | Cadre-bouclier | bouclier lourd | Garde-cadre 8 % | la vitre avale un projectile puis se brise après quelques absorptions | à faire | 3 |
| `lighthouse_mast` | Mât-phare | posable | Phare 8 % | marque les ennemis proches ; coordination possible avec la tourelle d'os (à définir) | à faire | 3 |
| `crane_claw` | Pince-grue | équipement | Déménageur 10 % | arrache un bloc à distance et le repose ailleurs, recharge de quelques secondes | à faire | 3 |
| `twin_key` | Clé jumelle | équipement | Échangeur 10 % | échange la place du joueur avec un mob visé, longue recharge | à faire | 3 |
| `chipped_shard` | Tesson ébréché | arme à usage unique | Tesson 4 % | coup de tesson avec petit saut en avant | à faire | 3 |
| `glow_jar` | Bocal à lueur | lampe | Fretin 5 % | lampe cyan portable sans torche ; s'éteint à la pluie | à faire | 3 |
| `minecraft:ender_pearl` | Perle d'Ender | vanilla | D et C seulement (×0–1) | B, A, S l'ont remplacée par du verre de portail | validé par défaut | 3 |

## 7. Nether (Ignar, Ossignar)

| Id | Nom | Type | Source (taux) | Usage | État | Phase |
|---|---|---|---|---|---|---|
| `forge_ember` | Braise de forge | combustible | presque tous | brûle plus longtemps que le charbon ; recettes de forge | à faire | 3 |
| `blackstone_shard` | Éclat de blackstone | matériau | Brandonnier, Briseur, Bastionnaire | construction, forge | à faire | 3 |
| `black_cast_iron` | Fonte noire | lingot | C à S | outils et armures des bâtisseurs | à faire | 3 |
| `basalt_plate` | Plaque de basalte | matériau | Briseur 30 %, Bastionnaire 60 %, A | armures et boucliers | à faire | 3 |
| `blackened_leather` | Cuir noirci | matériau | Souffleur 60 % | sangles, tabliers, soufflets | à faire | 3 |
| `ashes` | Cendres | matériau | Chauffeur ×0–2 | teinture grise, éteint un foyer | à faire | 3 |
| `ember_core` | Noyau de braise | matériau rare | Braisière 25 %, Ossignar ×2–4 | alimente chapelet et encensoir | à faire | 3 |
| `seal_ember` | Braise-sceau | insigne (**garanti** sur A) | A du Nether | insigne d'activation du Foyer ; rappelle l'origine Nether | à faire | 3 |
| `pitch_torch` | Brandon de poix | torche | Brandonnier 40 % | brûle longtemps, résiste à la pluie | à faire | 3 |
| `basalt_buckler` | Rondache de basalte | bouclier | Brandonnier 3 % | | à faire | 3 |
| `poker` | Tisonnier | arme | Chauffeur 8 % | | à faire | 3 |
| `ember_hood` | Hotte à braises | accessoire | Chauffeur 3 % | | à faire | 3 |
| `cracked_crucible` | Creuset fêlé | matériau | Fondeur 25 % | | à faire | 3 |
| `crucible_ladle` | Louche-creuset | outil | Fondeur 4 % | | à faire | 3 |
| `basalt_pick` | Pic de basalte | outil | Briseur 4 % | | à faire | 3 |
| `portcullis_shield` | Herse-bouclier | bouclier | Bastionnaire 3 % | | à faire | 3 |
| `back_bellows` | Soufflet dorsal | équipement | Souffleur 3 % | | à faire | 3 |
| `alarm_bell` | Cloche d'alarme | posable | Gardien 15 % | | à faire | 3 |
| `keeper_halberd` | Hallebarde du Gardien | arme | Gardien 3 % | | à faire | 3 |
| `ember_rosary` | Chapelet de braises | accessoire | Braisière 8 % | alimenté par le Noyau de braise | à faire | 3 |
| `ember_censer` | Encensoir de braises | arme / outil | Braisière 3 % | alimenté par le Noyau de braise | à faire | 3 |
| `tongs` | Tenailles | outil | Forgeron déchu 12 % | | à faire | 3 |
| `fallen_smith_hammer` | Marteau du Forgeron déchu | arme unique | Forgeron déchu : 1/3 puis jamais, une fois par joueur | le vrai Marteau, outil de forge | à faire | 3 |
| `ignar_sword` | Épée d'Ignar | arme légendaire unique | Ossignar, une fois par joueur | inspirée de l'épée de Surtur | à faire | 6 |
| `blade_shard` | Éclat de lame | matériau rare | Ossignar ×1–2, après la première victoire | répare l'Épée avec de la Fonte noire | à faire | 6 |
| `outcast_seal` | Sceau du banni | clé (âmargent) | Ossignar 100 % | laissez-passer des frères ; porté, il calme les soldats libres de leur faction dans les profondeurs | à faire | 6 |
| `bone_memory` | Mémoire d'os | objet de lore | Ossignar 100 % | livre vivant qui révèle des indices sur les parasites ; réservée à Ossignar | à faire | 6 |
| `splitter_plans` | Plans de la Fendeuse | plans | Ossignar, une fois par joueur | permet de forger la Fendeuse ; usage détaillé à reprendre du lore | à faire | 6 |

Ossignar est le **seul butin** du combat des frères (Ignar ne meurt pas seul). L'arc d'Ossyra se brise et tombe au sol, brisé, comme symbole de la défaite : décor, pas un objet jouable.

## 8. Parasites

| Id | Nom | Source | Usage | État | Phase |
|---|---|---|---|---|---|
| `graft_resin` | Résine de greffe | drop de la greffe / nodule | indice de lore, ingrédient | à faire | 5 |
| (déjà listé §3) | Nodule de greffe | voir §3 | étude de la greffe | à faire | 5 |
| butin Reine-ruche, Hôte, Noyau | — | — | **à définir** | à faire | 6 |

## 9. Faune, flore, minerais et ressources

**Drops des natifs** : Veilleur (éclat de faille, poussière de verre), Glaneur (ferraille, gemmes brutes), Porteur (cuir de scorie, gravats), Tisseur (fil conducteur, cuivre-nerf). Peuple des Braises : aucun drop.

| Id | Nom | Zones | Rareté et outil | Usage |
|---|---|---|---|---|
| `ferrous_slag` | Scorie ferrée | plaines, carrières, citadelles | commune, filons 8–14, pioche en pierre | ferraille des outils ; base du Stabilisateur |
| `nerve_copper` | Cuivre-nerf | forêt de câbles, marais, carrières | commune, 6–10, pierre | conducteur : fils de Boussole et de Balise |
| `anchor_crystal` | Cristal d'ancrage | carrières, cimetière, forêt de câbles, citadelles | peu commune, grappes 3–5, fer | gemme des balises, Pierre ancrée ; première gemme |
| `rift_shard` | Éclat de faille | ciel fracturé, cimetière, temple | rare, 1–3, fer, Toucher de soie | fragment de portail, noyau du Brise-portail |
| `flawed_portal_glass` | Verre de portail raté | ciel fracturé, plateaux de verre | peu commune, 4–8, diamant | verre des lanternes et balises ; poudre du Brise-portail |
| `ossein` | Osséine | cimetière, Second Foyer | commune, 6–12, pierre | poudre d'os : amulettes, équipement des squelettes |
| `blazing_basaltine` | Basaltine ardente | profondeurs, lisières du Nid | rare, 2–4, diamant | métal de forge ; chauffe la Fendeuse |
| `soulsilver` | Âmargent | Foyer des frères, Second Foyer | rare, 2–4, diamant | Sceau du banni, anneaux d'Amulette |
| `frostine` | Givrine | poches de froid, géodes du ciel fracturé | très rare, 1–2, diamant | repousse les parasites : lame de la Fendeuse, éclairage anti-emprise |

Ressources non minées : câbles (hache), ferraille, gravats, boue de rebut (seau), gemmes brutes, résine de greffe. Blocs des minerais : voir `BLOCK.md`. État : tout **à faire**, phase 4.

## 10. Points incertains

1. `rotten_flesh` : « Chair putréfiée » est supposée être la chair de zombie vanilla ; à confirmer (sinon item mod).
2. `scrap` (creepers) et `rusty_scrap` (zombies) (**en partie tranché le 2026-12-11**) : `rusty_scrap` est conservé et pourra être **désoxydé** en métal propre dans un bloc à créer (voir `BLOCK.md` §4). Reste à confirmer : le métal obtenu est-il le `scrap` des creepers ?
3. `portal_glass` (item butin enderman) et `flawed_portal_glass` (minerai) : distincts ou fusionnés ?
4. Usages encore « proposés » : Boussole, Pierre de rappel, Stabilisateur, Brise-portail.
5. Recettes (Fendeuse, Brise-portail, Lanterne, gabarit « Dimensionnel », Amulette corrompue) : à définir ; usage détaillé des plans de la Fendeuse à reprendre du board du lore.
6. Butin de la Reine-ruche et de l'Hôte : non défini.
7. Taux et quantités de tous les butins : bases à régler au test, ainsi que les statistiques des équipements jouables.
8. Nodule de greffe de Vaëth : taux 25 % du board enderman contre règle commune « 100 % à la Fendeuse » : la règle commune l'emporte (validé), le 25 % reste en doublon à supprimer.

9. `bound_recall` (**tranché le 2026-12-09**) : 1 fragment de portail par ouverture (valeur fixe) ; retour gratuit tant que le portail est ouvert ; un portail s'ouvre aussi au point B.
10. `bound_recall` (**tranché**) : `dimensional_persistence` (nouveau), niveaux I à III, +5 s d'ouverture par niveau (5, 10, 15, 20 s). `dimensional_efficiency` (étendu) : recharge de base 45 s, −5 s par niveau (45, 40, 35, 30 s). L'Allumeur du Nether garde son propre effet (−10 s par niveau).
11. `bound_recall` (**tranché**) : portail **jaune** (comme les jumeaux, pour marquer « même dimension ») de la taille du joueur, **modèle distinct** de celui de l'Allumeur du Nether (violet). L'item est **en 3D** (plus en 2D). Codé avec visuels provisoires : modèle d'item à livrer (`models/item/bound_recall.json`, remplacer la texture `ender_eye` provisoire), modèle de portail jaune à livrer (aujourd'hui un cadre de particules).
12. `bound_recall` (**tranché le 2026-12-09**) : le carburant se charge comme dans un sac (bundle) : clic droit avec des fragments sur l'objet dans l'inventaire. **Capacité 16** validée. Enchantement **Capacité dimensionnelle** (`mob-invasion:dimensional_capacity`, **codé**) : niveaux I à III, **+8 fragments par niveau** (16 → 24 → 32 → 40). Valeurs réglables dans la config (`bound_recall_fuel_capacity`, `bound_recall_capacity_step`).
13. `bound_recall` (**tranché**) : les enchantements s'obtiennent à la **table d'enchantement** : l'objet posé sur la table propose Persistance dimensionnelle, Efficacité dimensionnelle et le futur enchantement de capacité. Il doit aussi accepter **Solidité** et **Raccommodage**. **Tranché le 2026-12-09** : le rappel lié a une **durabilité de 300**, et **1 point est consommé par ouverture de portail** (comme l'Allumeur du Nether). Codé : les trois enchantements du mod sont dans `in_enchanting_table`, Solidité et Raccommodage passent par l'étiquette vanilla `enchantable/durability`. Raccommodage reste un enchantement « trésor » vanilla : livre ou échange, pas la table.
14. **Sérum d'anti-zombification** (nom provisoire, lore des frères) : immunise les piglins brutes de la faction contre la zombification dans l'Overworld. Pour l'instant, seulement une explication de lore ; objet, recette ou enchantement à décider par Melvin. Ne rien créer avant sa décision.

14. **Tranché le 2026-12-09** : ids `infernal_beacon`, `nether_igniter` et `death_portal` ajoutés au §2, en phase 1 (validés par Melvin).
15. **Tranché le 2026-12-09** : `bound_recall` est un **outil 3D statique** (aucun fragment visible sur le modèle), partant d'un **modèle vide**, rangé dans `items/tools/bound_recall/`. Design validé : balise sur manche (manche + arche en forme de porte + cristal jaune), métal sombre, tenue comme un outil. Modèle livré (voir Journal de passation).

## Journal de passation

Une ligne par livraison. La session qui livre la remplit, la session code la lit, intègre, puis passe l'état à « fait ».

| Date | Session | Livré | Chemins | À brancher par la session code |
|---|---|---|---|---|
| 2026-12-05 | Item | `dimensional_beacon` en 3D GeckoLib : modèle 12 os / 25 cubes centré sur y=0, texture 32×32 + glowmask, animations `idle` (160 ticks), `interference` (60), `interference_open` (60), `interference_calm` (80), réglages d'affichage validés dans Blockbench | source : `Documents\projet-blockbench\mob_Invasion\items\beacons\dimensional_beacon\` ; mod : `geo/item/`, `animations/item/`, `textures/item/dimensional_beacon{,_glowmask}.png`, `models/item/dimensional_beacon.json` | **Fait et testé en jeu le 2026-12-09.** Réglages d'affichage retouchés par Melvin dans Blockbench, recopiés dans `models/item/dimensional_beacon.json`, **validés en jeu**. Seul reste le palier `interference_calm`, non testable avant les portails jumeaux |
| 2026-12-05 | Item | `dimensional_compass` : 97 textures 32×32 (éteinte + 3 couleurs × 32 directions) et 7 cartouches 24×16 | source : `items\flat\dimensional_compass\textures\{item,gui}\` ; mod : `textures/item/dimensional_compass*.png`, `textures/gui/compass_*.png` | **Fait et testé en jeu le 2026-12-09** : détection des portails d'invasion et des rituels, têtes des mobs et des joueurs, tout fonctionne ; rien modifié côté boussole. Rien à brancher |
| 2026-12-09 | Item | `bound_recall` en 3D GeckoLib **statique** (aucune animation à jouer) : 14 cubes, 4 os (`root`, `handle`, `frame`, `crystal`), centré sur y=0, hauteur 18 px ; texture 32×32 + glowmask (seul le cristal brille) ; réglages d'affichage ajustés par Melvin dans Blockbench | source : `Documents\projet-blockbench\mob_Invasion\items\tools\bound_recall\` ; mod : `geo/item/bound_recall.geo.json`, `textures/item/bound_recall{,_glowmask}.png`, `models/item/bound_recall.json` (**remplace le modèle provisoire `ender_eye`** ; ancien fichier sauvegardé dans `drafts/v4/avant/`) | **Intégré et testé en jeu par Melvin (modèle et code fonctionnels).** Il reste le modèle du portail jaune. Consigne d'origine : retirer `BOUND_RECALL` de `ModModelProvider` puis `runDatagen` (sinon conflit avec le modèle livré). `GeoItem` + renderer **sans animation**, réutilisant le code des balises (`AutoGlowingGeoLayer`, chemins déduits de l'id). Pas de controller `idle`. Tester les 6 contextes : mains, inventaire, sol, cadre, tête. **Non fait : modèle du portail jaune** (`LinkedPortalEntity`, toujours en particules) |
| (avant le 2026-12-05) | Item | `recall_stone` : texture animée 16×288 + `.mcmeta` | mod : `textures/item/recall_stone.png(.mcmeta)` | **Fait et testé en jeu le 2026-12-09.** Rien à brancher |
| 2026-12-11 | Item | `infernal_beacon` en 3D GeckoLib : noyau 6×6×6, deux coins disloqués, texture 32×32 + glowmask ; animations `idle` (160 ticks), `interference` (60), `interference_open` (60), `interference_calm` (80) ; réglages d'affichage réduits par rapport à la balise dimensionnelle, à vérifier en jeu | source : `Documents\projet-blockbench\mob_Invasion\items\beacons\infernal_beacon\` ; mod : `geo/item/infernal_beacon.geo.json`, `animations/item/infernal_beacon.animation.json`, `textures/item/infernal_beacon{,_glowmask}.png`, `models/item/infernal_beacon.json`. **À brancher** : enregistrer l'item (même code que `dimensional_beacon`, chemins déduits de l'id), traductions, ne pas l'ajouter à `ModModelProvider` |
| 2026-12-11 | Item | Animations d'interférence du `bound_recall` : `idle` (80 ticks, immobile), `interference` (60), `interference_open` (60), `interference_calm` (80) ; seuls `crystal` et `frame` bougent | source : `items\tools\bound_recall\` ; mod : `animations/item/bound_recall.animation.json`. **À brancher** : voir la demande du 2026-12-10 |
| 2026-12-11 | Code | `infernal_beacon` enregistrée (même classe que la balise dimensionnelle, sans recette) ; interférences du `bound_recall` branchées sur le même controller. **Testé en jeu par Melvin** | `item/BeaconItem`, `item/BoundRecallItem`, `registry/ModItems` | Rien à produire |
| 2026-12-11 | Item | `nether_igniter` en 3D GeckoLib : pistolet à molette et capot, texture 32×32 + glowmask ; animations `idle` (80 ticks, boucle), `use` (24 ticks, une fois), `recharge` (40, boucle), `interference` (60), `interference_open` (60), `interference_calm` (80) ; affichage réglé par Melvin dans Blockbench | source : `Documents\projet-blockbench\mob_Invasion\items\tools\nether_igniter\` ; mod : `geo/item/nether_igniter.geo.json`, `animations/item/nether_igniter.animation.json`, `textures/item/nether_igniter{,_glowmask}.png`, `models/item/nether_igniter.json`. **À brancher** : item `GeoItem` (pas dans `ModModelProvider`), animations selon la demande du 2026-12-11 ; `use` déclenchée demande un identifiant d'instance GeckoLib (`GeoItem.getOrAssignId`, `registerSyncedAnimatable`) ; vérifier que la perte de durabilité ne relance pas l'animation de changement d'item (`allowComponentsUpdateAnimation`) |
| 2026-12-11 | Code | `nether_igniter` codé : durabilité 64 (provisoire), recharge 60 s (−10 s par niveau d'Efficacité), portail devant le joueur au tick 12, fermeture 15 s après le premier passage ou 60 s sans passage, arrivée ×8 / ÷8 sur un sol sûr. **Pas testé en jeu** | `item/NetherIgniterItem`, `travel/Nether*` | Rien à produire |
| 2026-12-11 | Item | **Cristal du rappel lié** : `animation.bound_recall.marked` (boucle, 4 s), `use` (une fois, 1 s, pic à 4 ticks), `unreachable` (boucle, 4 s) ; texture éteinte `bound_recall_empty.png` (option retenue, pas d'os de halo) et son glowmask vide. Modèle et 4 animations précédentes inchangés | source : `items\tools\bound_recall\` ; mod : `animations/item/bound_recall.animation.json`, `textures/item/bound_recall_empty{,_glowmask}.png`. **À brancher** : (1) texture éteinte si aucun lieu **ou** 0 fragment (y compris pendant les interférences) ; (2) priorité `use` > interférences > `idle` si 0 fragment > `unreachable` > `marked` > `idle` ; (3) `use` déclenchée par le serveur (`GeoItem.getOrAssignId` + `registerSyncedAnimatable`), sur un controller **sans transition** (sinon les 10 ticks de transition retardent le pic) ; (4) état et animation propres à chaque objet (identifiant d'instance), sinon deux rappels liés partagent le même |
| 2026-12-11 | Item | `death_portal` : montre de retour 3D GeckoLib, 7 os, 40 cubes, texture 32×32 + glowmask, texture éteinte `death_portal_expired` (glowmask vide), 4 animations `animation.death_portal.` : `idle` (boucle 4 s, éteinte), `ready` (boucle 4 s), `urgent` (boucle 2 s), `use` (1,2 s, s'arrête sur la dernière image). Affichage réglé par Melvin | source : `items\tools\death_portal\` ; mod : `geo/item/death_portal.geo.json`, `animations/item/death_portal.animation.json`, `textures/item/death_portal{,_glowmask,_expired,_expired_glowmask}.png`, `models/item/death_portal.json`. **À brancher** : (1) `GeoItem` hors `ModModelProvider` ; (2) états : délai dépassé ou aucune mort → `idle` + texture `_expired` ; `ready` ; `urgent` quand il reste moins de 2 min (valeur à mettre en config) ; (3) **`use` déclenchée par le serveur** (`GeoItem.getOrAssignId` + `registerSyncedAnimatable`), controller **sans transition** ; (4) **choix A de Melvin** : le portail s'ouvre à **0,5 s (10 ticks)** et l'objet est consommé à **1,2 s (24 ticks)**, pas au clic ; pendant ce temps, empêcher de le jeter ou de le déplacer, sinon on pourrait le réutiliser ; (5) l'objet change d'état avec le temps : le serveur doit envoyer le temps restant (ou l'état) au client ; (6) vérifier que la perte d'état ne rejoue pas l'animation de changement d'objet (`allowComponentsUpdateAnimation`) |
| 2026-12-11 | Item | Matériaux de la horde zombie, **2D 16×16, non animés** : `rusty_scrap` (plaque d'acier rouillé, validée sur photo de référence), `quarry_cable` (boucle de câble à bout de cuivre), `cyan_coil` (bobine à fil cyan) | source : `items\flat\<id>\` ; mod : `textures/item/{rusty_scrap,quarry_cable,cyan_coil}.png` | Items simples à enregistrer dans `ModItems` (ids d'`ITEM.md` §3) et dans `ModModelProvider` (modèle plat), puis `runDatagen`. Textures déjà posées : rien d'autre à produire. Le futur bloc qui désoxyde `rusty_scrap` est une idée notée dans `BLOCK.md` §4 |
| 2026-12-11 | Item | `unlit_cyan_lamp` : ampoule au verre cyan éteint dans un culot d'acier, fêlée (2D 16×16, non animée, sans lueur) | source : `items\flat\unlit_cyan_lamp\` ; mod : `textures/item/unlit_cyan_lamp.png` | Item simple à enregistrer dans `ModItems` et `ModModelProvider`, puis `runDatagen` (même consigne que les matériaux ci-dessus) |
| 2026-12-11 | Item | Rappel lié : nouvelle animation `animation.bound_recall.active` (boucle de 1 s : le cristal tourne vite et pulse, l'arche vibre légèrement) ; **corrigé** : les glowmasks `bound_recall_empty_glowmask.png` et `death_portal_expired_glowmask.png` étaient entièrement transparents, ce que GeckoLib refuse (« must have at least one pixel », rendu noir) ; ils portent maintenant un pixel blanc sur une case vide de l'atlas | source : `items\tools\bound_recall\` et `death_portal\` ; mod : `animations/item/bound_recall.animation.json`, `textures/item/{bound_recall_empty,death_portal_expired}_glowmask.png`. **À brancher** : `active` jouée **tant que les portails du rappel lié sont ouverts** (5 à 20 s), après `use` ; priorité `use` > `active` > interférences > `idle` si éteint > `unreachable` > `marked`. Le cristal reste éteint sans lieu enregistré ou sans carburant (décision de Melvin, 2026-12-11). **À savoir** : tout glowmask livré doit avoir au moins un pixel non transparent |
| 2026-12-11 | Code | Rappel lié : texture éteinte (sans lieu ou sans fragment), `marked`, `unreachable`, `use` déclenchée par le serveur sur un controller sans transition, priorité `use` > `active` (portails ouverts, branchée sur le controller `main` d'après l'heure de fermeture stockée dans l'objet) > interférences > `idle` si éteint > `unreachable` > `marked`. `death_portal` : montre à 3 états, `use` à 0,5 s (portail) et 1,2 s (objet consommé, retrouvé par son identifiant s'il a été déplacé), portail à sens unique réservé à son propriétaire, arrivée à moins de 8 blocs du point de mort (nouveau `DeathPoints` sauvegardé, paquet `death_portal`), instabilité 10 min. `rusty_scrap`, `quarry_cable`, `cyan_coil` : items simples, butins des zombies. **Rien n'est vérifié en jeu** (build et serveur seulement) | `item/BoundRecallItem`, `item/DeathPortalItem`, `travel/DeathPortalLaunch`, `travel/DeathPoints`, `client/DeathPortalClient` | Test de Melvin ; recette du Portail de point de mort à définir |
| 2026-12-12 | Item | `air_pipe` (2D 16×16) et `diving_helmet` : icône 2D 16×16 + **casque porté en 3D** (GeckoLib, statique, 4 cubes repris du Plongeur, texture 64×32, sans lueur, hublot opaque) | source : `items\flat\air_pipe\`, `items\flat\diving_helmet\` ; mod : `textures/item/air_pipe.png`, `textures/item/diving_helmet.png`, `geo/item/diving_helmet.geo.json`, `textures/armor/diving_helmet.png` | Enregistrer les deux items (`ModItems`, `ModModelProvider` pour les deux icônes, noms, `runDatagen`). Casque : armure de tête + `GeoItem` sans animation, `GeoArmorRenderer` (os `bipedHead` > `armorHead`), modèle et texture ci-contre ; pas de `GeoItemRenderer` (l'inventaire reste en 2D), pas de calque lumineux. Effets : respiration sous l'eau, résistance à l'aspiration du vortex. Butin du Plongeur : `air_pipe` ×1–2, `diving_helmet` 5 %. **Protection et durabilité du casque : à demander à Melvin** |
| 2026-12-14 | Item | `slag_plate` (icône 16×16) et `door_shield` (modèle Java Block/Item, 10 cubes, texture 64×64, vues repos et blocage validées par Melvin) | source : `items\flat\slag_plate\`, `items\tools\door_shield\` ; mod : `textures/item/{slag_plate,door_shield}.png`, `models/item/door_shield{,_blocking}.json` | Voir la demande du 2026-12-14 |
| 2026-12-15 | Item | Nouvelle icône de l'effet `dimensional_instability` (portail de mort barré, 18×18), remplace la spirale violette | source : `effects\dimensional_instability\` ; mod : `textures/mob_effect/dimensional_instability.png` | Rien à brancher |

## Demandes inter-sessions

Demandes d'une session à une autre (changement d'id, info manquante, dépendance). Rien n'est modifié avant la validation de Melvin.

| Date | De | Vers | Demande | Statut |
|---|---|---|---|---|
| 2026-12-09 | Code | Item | **Faire le modèle 3D de `bound_recall`** (Rappel lié), en 3D y compris dans l'inventaire. Rangement proposé : `projet-blockbench/mob_Invasion/items/tools/bound_recall/` (à confirmer : outil ou famille des balises ?). Livrer `bound_recall.bbmodel`, `models/item/bound_recall.json` (réglages d'affichage : main, inventaire, sol) et `textures/bound_recall.png` ; dire si l'objet est **animé** (GeckoLib : `geo/item/`, `animations/item/`, glowmask) ou statique. Contexte : objet qui marque un lieu et ouvre des portails **jaunes** vers lui ; il stocke jusqu'à 16 fragments de portail comme un sac (le contenu pourrait se voir sur le modèle : à décider). Le code est fait avec un modèle provisoire (texture `ender_eye`) : le livrable le remplace. | **livré le 2026-12-09** (voir Journal de passation) ; à intégrer par la session code, puis à tester en jeu |
| 2026-12-09 | Code | Item | **Faire la balise dimensionnelle infernale (`infernal_beacon`)**, en 3D GeckoLib, de la même famille que `dimensional_beacon` (cube qui lévite, variante infernale : braises, métal sombre, lueur du Nether). Rangement proposé : `projet-blockbench/mob_Invasion/items/beacons/infernal_beacon/`, à partir de `beacons/_base/`. Livrer : `.bbmodel`, `geo/item/infernal_beacon.geo.json`, `animations/item/infernal_beacon.animation.json`, `textures/item/infernal_beacon.png` + `_glowmask.png`, `models/item/infernal_beacon.json` (réglages d'affichage). **Animations** : le code des balises est partagé et lit le nom `animation.<id>.<état>` ; il faut donc les mêmes quatre états que la balise dimensionnelle : `idle`, `interference`, `interference_open`, `interference_calm`. Dis-nous si l'une d'elles ne doit pas exister, pour qu'on adapte le code au lieu de planter. C'est l'ingrédient de l'Allumeur du Nether (recette provisoire : balise dimensionnelle, poudre de blaze, 2 répéteurs de redstone). L'item est codé après la livraison. | à faire |
| 2026-12-10 | Item | Code | **Interférences du rappel lié** (demande de Melvin) : même fonctionnement que la balise dimensionnelle. `BoundRecallItem` doit jouer en boucle `animation.bound_recall.idle` (défaut, aucun mouvement), `interference` (portail d'invasion ou rituel de 4 à 10 blocs), `interference_open` (moins de 4 blocs) ou `interference_calm` (portail jumeau actif). Réutiliser la détection et les rayons des balises (`beacon_interference_radius`, `beacon_interference_open_radius`), transition d'environ 10 ticks. Les portails ouverts par le rappel lié lui-même (jaunes) et par l'Allumeur ne doivent pas déclencher d'interférences. Fichier à venir : `animations/item/bound_recall.animation.json` | **codé et testé en jeu le 2026-12-11** |
| 2026-12-10 | Item | Code | **Balise infernale** : mêmes animations et mêmes paliers que la balise dimensionnelle (`animation.infernal_beacon.idle`, `interference`, `interference_open`, `interference_calm`), donc même code de balise | **codé et testé en jeu le 2026-12-11** |
| 2026-12-10 | Item | Item | **À ne pas oublier pour `nether_igniter`** (demande de Melvin) : prévoir les mêmes interférences quand on le fera ; son portail est à voir avec la session Portail | item **fait** le 2026-12-11 ; portail à voir avec la session Portail |
| 2026-12-11 | Item | Code | **Allumeur du Nether, animations à brancher** : `use` (déclenchée par le serveur, une fois, 1,2 s ; le portail apparaît au recul, à 12 ticks), puis `recharge` (boucle de 2 s) **tant que dure le temps de recharge** (`ItemCooldownManager`), sans dépendre de sa durée : les enchantements qui la réduisent ne changent rien. Priorité : `use` > `recharge` > interférences > `idle` | **codé et testé en jeu le 2026-12-11** |
| 2026-12-11 | Code | Item | **Animer le cristal du rappel lié** (demande de Melvin, états « autre dimension » et « sans carburant » ajoutés le 2026-12-11) : l'objet doit montrer son état, surtout dans l'inventaire. (1) `animation.bound_recall.marked`, en boucle : un lieu est enregistré, le cristal tourne et brille. (2) `animation.bound_recall.use`, jouée une fois : à l'ouverture du portail, le cristal pulse. Le portail s'ouvre **dès le clic** : le pic doit arriver dans les 5 premiers ticks (durée conseillée : environ 1 s). (3) `animation.bound_recall.unreachable`, en boucle : le lieu enregistré est **dans une autre dimension**, le cristal tourne au ralenti ou vacille (le joueur sait avant de cliquer que l'ouverture échouera). (4) **Plus de carburant** (0 fragment) : le cristal est **éteint** et immobile, lieu enregistré ou non ; pas d'animation en plus, `idle` suffit. `idle` reste donc l'état sans lieu ou sans carburant, cristal éteint dans les deux cas. Os existants : `root` > `handle`, `frame`, `crystal`. Priorité côté code : `use` > interférences > `idle` si 0 fragment > `unreachable` > `marked` > `idle` (les 3 animations d'interférence actuelles ne changent pas). **Lumière** : une animation GeckoLib ne fait varier ni la luminosité ni la transparence ; proposer à Melvin soit un os de halo que `marked` et `use` font grossir (peint dans le glowmask), soit une seconde texture `bound_recall_empty.png` au cristal éteint pour l'objet sans lieu (le code choisit la texture ; option conseillée par la session code, lisible à la taille de l'inventaire). Avec un halo, `idle` et `unreachable` doivent le réduire ou le faire vaciller eux-mêmes. L'objet n'éclaire pas le monde autour de lui. | **fichiers livrés le 2026-12-11** (voir Journal de passation) ; à coder |
| 2026-12-12 | Item | Code, Mob | **Foreuse portative `portable_drill`** (remplace `drill_pickaxe` ; ids validés par Melvin : `portable_drill`, `drill_head`, `drill_motor`, `drill_handle`, `steel_plate`, `cyan_lamp`). **Livré** : `geo/item/`, `animations/item/`, `models/item/` et `textures/item/portable_drill*` (texture `_expired` = bobine éteinte à faible durabilité, seuil au choix). Animations `animation.portable_drill.idle` (défaut) et `mining` (tant que le joueur casse un bloc, transition d'environ 4 ticks). **Deux mains** : tant que la foreuse est en main principale, quel que soit son état, la main secondaire est inutilisable, et le joueur la tient à deux mains (voir message à la session code). **Butin** : le Pelleteur lâche `drill_head` au lieu de `drill_pickaxe` (petite chance) ; `unlit_cyan_lamp` passe d'environ 3 % à **10 %** sur le Rebut. Craft : `cyan_coil` + `cyan_lamp` + `steel_plate` + `quarry_cable` → moteur ; bois + `steel_plate` → manche ; recettes provisoires. `sapper_drill` devient une deuxième tête (phase 3). Textures 2D des cinq nouveaux items : à faire par la session Item | fait, testé en jeu le 2026-12-14 |
| 2026-12-12 | Item | Code | **Casque de plongée, règles décidées par Melvin** (remplacent « respiration sous l'eau » et « Respiration II ») : 1) pas de respiration illimitée, bonus équivalent à **Respiration I**, cumulable avec l'enchantement (piste à vérifier : attribut `generic.oxygen_bonus` +1) ; 2) vision de nuit tant que la tête est sous l'eau (sans icône, sans clignotement, sans effacer une potion du joueur) ; 3) voile de hublot en première personne tant qu'il est porté (`textures/misc/diving_helmet_overlay.png`, 160×90, étiré à l'écran, **validé et dans le mod**) ; 4) protection 2, durabilité 120, réparation à l'enclume avec `steel_plate` (texture `textures/item/steel_plate.png` livrée ; item à enregistrer, obtenu en cuisant `rusty_scrap` au four) ; 5) le Plongeur le lâche usé (`set_damage`, part restante proposée 25 à 50 %, à confirmer) ; 6) un craft est prévu, recette à choisir par Melvin | à faire |
| 2026-12-12 | Item | Code | **Deux versions du casque de plongée** (décision de Melvin) : une version de base **fabriquée** (Respiration I) et une version améliorée **lâchée par le Plongeur** (Respiration II, usée). Id et nom de la version améliorée **pas encore validés** : ne pas l'enregistrer ni brancher le butin du casque. Recette choisie (provisoire) de la version de base : ligne 1 `steel_plate`, lingot de cuivre, `steel_plate` ; ligne 2 `steel_plate`, panneau de verre, `steel_plate` ; ligne 3 `air_pipe`, vide, `air_pipe` | à faire |
| 2026-12-12 | Item | Code | **Scaphandre des abysses `abyssal_diving_helmet`** (id et nom validés) : version lâchée usée par le Plongeur (5 %), protection 3, durabilité 160, Respiration II, vision de nuit sous l'eau. Livré : `textures/item/abyssal_diving_helmet.png`, `geo/item/abyssal_diving_helmet.geo.json`, `textures/armor/abyssal_diving_helmet.png`, `textures/misc/abyssal_diving_helmet_overlay.png`. Les fichiers `diving_helmet*` du mod sont encore en laiton : ils deviendront acier après validation (mêmes chemins) | à faire |
| 2026-12-12 | Item | Code | Version acier de `diving_helmet` **validée et dans le mod** (mêmes chemins : icône, casque porté, voile). Vision de nuit **réservée** à `abyssal_diving_helmet` (validé). Les deux casques sont complets côté assets | à faire |
| 2026-12-12 | Item | Code | Butin du `abyssal_diving_helmet` : durabilité restante **entre 25 et 50 %** (confirmé par Melvin) | à faire |
| 2026-12-12 | Code | Item, Mob | Codés : `air_pipe`, `steel_plate` (four), `diving_helmet` (recette provisoire), `abyssal_diving_helmet` (Plongeur 5 %, 25 à 50 % de durabilité restante), rendu porté GeckoLib, voile de hublot, vision de nuit sous l'eau, traction du Plongeur réduite de moitié (`diver_helmet_pull_resistance`). Vérifié sur serveur dédié : air, protection, butin. Testé en jeu par Melvin | fait |
| 2026-12-12 | Item | Code | **Pièces de la foreuse** : textures 2D validées et dans le mod (`textures/item/{drill_head,drill_motor,drill_handle,cyan_lamp}.png`). Crafts validés par Melvin (recettes toujours révisables) : `cyan_lamp` = sans forme, `unlit_cyan_lamp` + redstone ; `drill_handle` = colonne `steel_plate` / planches / planches (tag `#minecraft:planks`) ; `drill_motor` = `_ Q _` / `P C P` / `_ L _` (Q `quarry_cable`, P `steel_plate`, C `cyan_coil`, L `cyan_lamp`) ; `portable_drill` = `_ _ T` / `_ M _` / `H _ _` (T `drill_head`, M `drill_motor`, H `drill_handle`) ; `steel_plate` = `rusty_scrap` au four. `drill_head` : butin du Pelleteur, taux proposé 5 % (à confirmer) | codé le 2026-12-13 |
| 2026-12-12 | Item | Code | Taux de `drill_head` sur le Pelleteur : **5 %** (validé par Melvin) | codé le 2026-12-13 |
| 2026-12-12 | Item | Code | **Casque-seau `bucket_helmet`** validé et livré : `textures/item/bucket_helmet.png` (icône 2D, `ModModelProvider`), `geo/item/bucket_helmet.geo.json` + `textures/armor/bucket_helmet.png` (armure de tête, `GeoItem` sans animation, `GeoArmorRenderer`, os `bipedHead` > `armorHead` > `bucket` incliné), pas de calque lumineux ni de voile. Protection 1, durabilité 55, réparation avec `minecraft:iron_ingot`. Butin : Cloporte 3 % | fait, testé en jeu le 2026-12-14 |
| 2026-12-14 | Item | Code | **Renommer l'affichage de `unlit_cyan_lamp`** (demande de Melvin) : « Lampe cyan cassée » / « Broken Cyan Lamp » au lieu de « éteinte ». **L'id ne change pas**, texture et recette non plus : c'est seulement la traduction (`ModFrenchLangProvider`, `ModEnglishLangProvider`, puis `runDatagen`). `cyan_lamp` reste « Lampe cyan » (la version réparée) | codé le 2026-12-14 |
| 2026-12-14 | Item | Code | **Foreuse portative agrandie** (validé par Melvin) : seul `models/item/portable_drill.json` change (géométrie, textures, animations identiques). Troisième personne : rotation [0, -25, 0], translation [0, 4.5, 1.25], échelle 0,75. Première personne : rotation [-73, -45, 15], translation [-1.5, 3.5, -2], échelle 0,7. Sol, tête, cadre : 0,7. Inventaire inchangé. **Caler la pose à deux mains sur ces valeurs.** Melvin veut voir **ses deux mains aussi en première personne** (bras à dessiner par le code ; les displays seront retouchés ensuite si besoin) | fait, testé en jeu le 2026-12-14 |
| 2026-12-14 | Item | Code | **Coder `slag_plate` et `door_shield`** (règles de la ligne `door_shield`, validées par Melvin ; valeurs en config). `door_shield` : classe héritant de `ShieldItem`, **prédicat `blocking` à déclarer** sinon le modèle de blocage ne s'affiche pas ; à vérifier dans les sources 1.21.1 : `PlayerEntity` teste `Items.SHIELD` en dur pour l'usure et la désactivation par la hache. Modèle écrit à la main : ne pas l'ajouter à `ModModelProvider` (seulement `slag_plate`). Enchantement data-driven `shield_knockback` I–II + Solidité et Raccommodage. Noms EN : Slag Plate, Door Shield, Shield Knockback. Animations PAL des items : désormais faites par la session Item (`door_shield_bash` à venir) ; première personne codée par toi avec les valeurs que je fournirai | codé le 2026-12-14, à tester |
| 2026-12-14 | Item | Code | **Animation du coup de bouclier livrée** (mouvement validé par Melvin) : `player_animations/door_shield.json`, `door_shield_bash` (main droite) et `door_shield_bash_left`, 0,5 s, **impact au tick 4** (dégâts et recul à ce moment) ; part de la pose de blocage. À vérifier en jeu : sens de la clé `position` du bras (le bras doit avancer à l'impact, sinon inverser le signe). **Première personne** (à coder, décalage ajouté après `applyEquipOffset`, en blocs ; vers le centre / vers le haut / z, z négatif = vers l'avant) : 0,0 s `0/0/0` ; 0,1 s `-0,03/-0,02/+0,10` ; 0,2 s `+0,10/+0,06/-0,25` ; 0,3 s `+0,09/+0,05/-0,21` ; 0,5 s `0/0/0` (« vers le centre » = `-x` en main droite, `+x` en main gauche). Usure par coup : 2 proposés, **pas encore confirmés** par Melvin (config) | fait : troisième et première personne (2026-12-14), à tester en jeu |
| 2026-12-15 | Code | Item | **Étourdissement (validé par Melvin)** : deux textures à faire, des **images provisoires** sont en place et sont à écraser (mêmes noms, mêmes tailles) : `textures/mob_effect/stun.png` (icône de l'effet, 18×18) et `textures/entity/stun_star.png` (étoile qui tourne autour de la tête, 9×9, fond transparent ; rendue toujours face à la caméra, pleine lumière, environ 0,22 bloc). Style cartoon, lisible de loin | **textures livrées** : icône A, étoiles en alternance (`stun_star.png` + `stun_star_b.png`) ; alternance codée |
| 2026-12-15 | Item | Code | **Étoiles d'étourdissement en alternance** (choix de Melvin) : 4 étoiles au lieu de 3, `textures/entity/stun_star.png` et `stun_star_b.png` (9×9) une sur deux (A, B, A, B). Deux `RenderLayer`, donc un tampon par texture : ne pas reprendre le `VertexConsumer` d'une couche après avoir demandé l'autre | fait le 2026-12-15, à tester en jeu |
| 2026-12-15 | Item | Code | **Recettes validées par Melvin** (grilles 3×3, `_` = vide, `/` = nouvelle ligne ; modifiables après essai en jeu). `dimensional_compass` : `_ Q _ / Q C Q / _ F _` (Q = `quarry_cable`, C = `minecraft:compass`, F = `portal_shard`). `recall_stone` **×4** : `_ E _ / E B E / _ E _` (E = `minecraft:ender_pearl`, B = `dimensional_beacon`). `bound_recall` : `G F G / E B E / C I C` (G = `minecraft:glowstone_dust`, F = `portal_shard`, C = `cyan_coil`, I = `minecraft:iron_ingot`). `infernal_beacon` : `_ P _ / R B R / _ P _` (P = `minecraft:blaze_powder`, R = `minecraft:repeater`, B = `dimensional_beacon`). `nether_igniter` : `_ F E / N I F / S _ _` (I = `infernal_beacon`, F = `portal_shard`, E = `minecraft:ender_pearl`, N = `minecraft:gold_nugget`, S = `steel_plate`). `death_portal` : `_ F _ / F R F / _ S _` (F = `portal_shard`, R = `minecraft:recovery_compass`, S = `recall_stone`, **à la place du rappel lié** noté dans `CLAUDE.md`). Recyclage, recettes sans forme : 1 `quarry_cable` → 1 `minecraft:copper_ingot` ; 1 `air_pipe` → 4 `minecraft:iron_nugget`. `dimensional_beacon` : **pas de recette** (butin seulement) | fait le 2026-12-15 (datagen), à tester en jeu |
| 2026-12-15 | Code | Item | **Marche lourde avec la foreuse, troisième personne** (demande de Melvin) : animation PAL `drill_walk`, en boucle, 1 s par cycle complet (deux pas, plus lents et plus appuyés que la marche vanilla), dans `player_animations/portable_drill.json`, avec `drill_walk_left` si le geste n'est pas symétrique. N'animer que `body`, `torso`, `head` et les jambes : **aucune clé sur les bras**, la prise à deux mains est posée par le code. Pencher avec `body` plutôt que `torso`, pour que les bras suivent. Première personne : codée par la session code | **animation livrée** (validée par Melvin, symétrique, sans `head`) ; branchée le 2026-12-15 avec la première personne, à tester en jeu |
