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
| `balise_dimensionnelle` | Balise dimensionnelle | Repère les coordonnées d'autres dimensions | craft ; méthode des forgerons ; 10 % sur Morvak | sprite fait | 1 |
| `boussole_dimensionnelle` | Boussole dimensionnelle | Indique le portail ou la balise | craft (fil de cuivre-nerf) | sprite fait | 1 |
| `fragment_portail` | Fragment de portail | Clé de portail | drops, coffres (coffre de test validé) | sprite fait | 1 |
| `pierre_rappel` | Pierre de rappel | Retour à l'Overworld | craft | sprite fait | 1 |
| `amulette_invocation` | Amulette d'invocation | Allume rituels et Foyer des frères ; consommée | craft | sprite fait | 3 |
| `stabilisateur` | Stabilisateur | Stabilise un portail ouvert ; cœur : Cellule instable de Pyrrax | craft (voir board lore) | à faire | 3 |
| `brise_portail` | Brise-portail | Ferme ou détruit un portail ; Cellule instable, Bobine de charge, Vérin d'onde de choc (version renforcée) | craft | à faire | 3 |
| `lanterne_dimensionnelle` | Lanterne dimensionnelle | **Révèle le camouflage** (validé) ; craft avec Lampe cyan éteinte (zombies) et Cellule-lanterne (creepers). La Lentille frontale d'enderman n'y entre pas | craft | à faire | 7 |
| `fendeuse` | Fendeuse | Lame froid et feu qui sectionne la greffe de nuque sans tuer le porteur | plans d'Ossignar ; basaltine ardente et givrine | à faire | 6 |
| `pierre_ancree` | Pierre ancrée | Annule les téléportations forcées (Voleur, Échangeur, Vaëth) | Ancre du vide | à faire | 6 |
| `portails_jumeaux` | Portails jumeaux (objet) | Nom réservé à l'objet du Modboard | craft | à faire | 3 |
| `amulette_corrompue` | Amulette corrompue | Rituel Cauchemar, meilleur loot : Cœur de horde + amulette + lingot de netherite | craft | à faire | 3 |
| `gabarit_dimensionnel` | Gabarit de forge « Dimensionnel » | Gabarit de forge (composants de la horde) ; recette à définir | craft | à faire | 3 |

Contrainte : usages de Boussole, Pierre de rappel, Stabilisateur et Brise-portail encore proposés (jaune au Modboard).

---

## 3. Zombies

Matériaux de la horde : Ferraille rouillée (D), Câble de carrière (C), Bobine cyan (C à S), Plaque de scories (B à A). Ils servent de composants à la Fendeuse, au Brise-portail, à la Lanterne et au gabarit « Dimensionnel » ; recettes à définir.

| Id | Nom | Type | Source (taux) | Usage | État | Phase |
|---|---|---|---|---|---|---|
| `minecraft:rotten_flesh` | Chair putréfiée | matériau (vanilla supposé) | tous (×0 à 4 selon grade) | nourriture | à vérifier | 3 |
| `ferraille_rouillee` | Ferraille rouillée | matériau | Rebut 40 %, Cloporte 25 %, Morvak ×8–12 | composant de base | à faire | 2 |
| `cable_carriere` | Câble de carrière | matériau | Pelleteur ×1–2, Plongeur 30 % | composant | à faire | 2 |
| `bobine_cyan` | Bobine cyan | matériau | C à S (Garde-porte 25 %, Sonneur 25 %, Pelleteur 20 %, Morvak ×3–5) | composant technologique | à faire | 3 |
| `plaque_scories` | Plaque de scories | matériau | B à A (×1–3) | composant | à faire | 3 |
| `tuyau_air` | Tuyau d'air | matériau | Plongeur ×1–2 | ingrédient du Casque de plongée | à faire | 2 |
| `coeur_horde` | Cœur de horde | trophée / ingrédient (**validé**) | Morvak ×1 | Amulette corrompue | à faire | 6 |
| `etendard_horde` | Étendard de la horde | bannière / posable | Morvak 25 % | décoratif | à faire | 6 |
| `greffe_morvak` | Greffe de Morvak | objet de lore | Morvak, 100 % si sectionnée à la Fendeuse en phase 2 | preuve et page de lore | à faire | 6 |
| `nodule_greffe` | Nodule de greffe | objet de lore (commun à toutes les factions) | A greffés, 100 % à la Fendeuse | étude de la greffe ; réactif qui révèle les mobs parasités ; trop longtemps en main : faim | à faire | 5 |
| `pelle_fossoyeur` | Pelle du Fossoyeur | outil | Fossoyeur 6 % | creuse vite terre, sable, gravier ; durabilité moyenne | à faire | 3 |
| `serum_cyan` | Sérum cyan | consommable | Nourrice ×1–2 | régénération courte | à faire | 3 |
| `biberon_pression` | Biberon à pression | outil | Nourrice 10 % | flacon rechargeable, 3 doses de sérum | à faire | 3 |
| `verin_onde_choc` | Vérin d'onde de choc | composant | Colosse 15 % | version renforcée du Brise-portail | à faire | 3 |
| `bouclier_porte` | Bouclier-porte | bouclier | Garde-porte 5 % | bouclier lourd, ralentit son porteur | à faire | 3 |
| `cloche_fendue` | Cloche fendue | posable (item ou bloc, à classer) | Sonneur 5 % | sonne quand un mob de portail approche, portée 16 blocs | à faire | 3 |
| `pioche_foreuse` | Pioche-foreuse | outil | Pelleteur 3 % | très rapide, s'use vite | à faire | 3 |
| `casque_plongee` | Casque de plongée | armure | Plongeur 5 % | respiration sous l'eau, résiste à l'aspiration du vortex Drowned | à faire | 3 |
| `lampe_cyan_eteinte` | Lampe cyan éteinte | ingrédient | Rebut 3 % | ingrédient de la Lanterne dimensionnelle | à faire | 7 |
| `casque_seau` | Casque-seau | casque cosmétique | Cloporte 3 % | protection de cuir | à faire | 3 |

## 4. Squelettes

| Id | Nom | Type | Source (taux) | Usage | État | Phase |
|---|---|---|---|---|---|---|
| `minecraft:bone`, `minecraft:arrow` | Os, Flèches | vanilla | tous | munitions, craft | fait (vanilla) | — |
| `os_relais` | Os-relais | insigne bleu d'âme | A squelettes, **garanti** | active Ossignar au Foyer ; insigne d'Ossyra | à faire | 3 |
| `fil_relais` | Fil de relais | matériau | Relayeur 60 %, Cadet 10 % | crafts cyan, Panier, flèches de relais | à faire | 3 |
| `plaque_ceramique` | Plaque de céramique | matériau | Rempart 60 %, Arpenteur 40 % | armure de céramique | à faire | 3 |
| `cristal_givre` | Cristal de givre | matériau | Givreur 50 % | armes givrées (les parasites craignent le froid) | à faire | 3 |
| `parchemin_archive` | Parchemin d'archive | lore | Scribe 60 % | page d'histoire ou de bestiaire | à faire | 3 |
| `crane_nomme` | Crâne nommé | trophée | Ossuaire 50 % | trophée au nom gravé | à faire | 3 |
| `etiquette_ceramique` | Étiquette de céramique | trophée de troc | Ramasseur 8 % | troc plus tard | à faire | 3 |
| `arc_long_guetteur` | Arc long du Guetteur | arme | Guetteur 8 % | longue portée, tir tendu | à faire | 3 |
| `longue_vue_guetteur` | Longue-vue du Guetteur | outil | Guetteur 10 % | surligne les ennemis lointains | à faire | 3 |
| `registre_fermoir` | Registre à fermoir | outil de lore | Scribe 6 % | liste les mobs déjà rencontrés | à faire | 3 |
| `tourelle_os_portative` | Tourelle d'os portative | posable | Ossuaire 6 % | tire sur les ennemis proches, durée limitée | à faire | 3 |
| `cage_ossuaire` | Cage-ossuaire | trophée posable | Ossuaire 3 % | décoratif | à faire | 3 |
| `pavois_meurtrieres` | Pavois à meurtrières | bouclier lourd planté | Rempart 3 % | les flèches du joueur passent par les meurtrières | à faire | 3 |
| `anneau_relais` | Anneau de relais | accessoire | Relayeur 6 % | accélère le tir ; à équilibrer | à faire | 3 |
| `cadran_arpenteur` | Cadran d'arpenteur | outil | Arpenteur 5 % | aiguille cyan vers le portail le plus proche | à faire | 3 |
| `bonbonne_givre` | Bonbonne de givre | lancé | Givreur 8 % | gèle une zone | à faire | 3 |
| `fleche_relais` | Flèche de relais | munition à effet de potion | Cadet 5 % ; craft | empennage cyan, pointe teintée ; effet d'une potion normale ; 4 flèches par potion | à faire | 3 |
| `panier_cables` | Panier de câbles | carquois-sac | Ramasseur 3 % ; craft : 3 fil de relais + 1 cuir (proposé) | jusqu'à 128 flèches de types mélangés, tir direct depuis l'inventaire ou la main secondaire, touche pour changer de type ; bundle vanilla absent par défaut en 1.21.1, à coder | à faire | 3 |

**Flèches de relais** : fabriquées au Rouet à relais (voir `BLOCK.md`) avec 1 flèche + 1 potion normale + 1 fil de relais. Effets des mobs : lenteur, faiblesse, poison court, lueur, fatigue minière, **jamais de dégâts instantanés**. Bonus contre les parasites (lenteur, poison). Cadet : lenteur ou faiblesse 4 s ; Guetteur : lueur ou poison court ; tourelle de l'Ossuaire : alterne lenteur, faiblesse, fatigue minière ; Ramasseur : ne tire pas, rend les flèches tombées.

## 5. Creepers

| Id | Nom | Type | Source (taux) | Usage | État | Phase |
|---|---|---|---|---|---|---|
| `minecraft:gunpowder` | Poudre | vanilla | tous | | fait (vanilla) | — |
| `ferraille` | Ferraille | matériau | Pyrrax ×6–10, A, B | composant (distinct de la Ferraille rouillée, à confirmer) | à faire | 3 |
| `cellule_instable` | Cellule instable | cœur technologique (**validé**) | Pyrrax ×1 garanti | cœur du Stabilisateur et du Brise-portail ; un exemplaire par boss | à faire | 6 |
| `cellule_usee` | Cellule usée | combustible | Pétard 8 %, A 40–60 % | recyclable en poudre ; munition du Lance-cellules | à faire | 3 |
| `plaque_pare_eclats` | Plaque pare-éclats | matériau d'armure | Pyrrax ×2–3, Bastion 50 % | armure de plaques, résiste aux explosions | à faire | 3 |
| `bobine_charge` | Bobine de charge | composant | Bobineur 35 % | Brise-portail, Stabilisateur | à faire | 3 |
| `charge_collante` | Charge collante | projectile | Colleur 50 % | se colle à un bloc ou un mob, explose après 3 s | à faire | 3 |
| `sacoche_poudre` | Sacoche à poudre | accessoire | Semeur 8 % | stocke la poudre, ramassage auto dans un petit rayon | à faire | 3 |
| `cellule_lanterne` | Cellule-lanterne | ingrédient | Lampion 10 % | Lanterne dimensionnelle | à faire | 7 |
| `lance_cellules` | Lance-cellules | arme à distance | Artificier 12 % | tire en cloche, explosion faible qui abîme peu les blocs | à faire | 3 |
| `foret_sapeur` | Foret du Sapeur | outil | Sapeur 12 % | pioche à foret, mine rapide, ligne de 3 blocs ; inutile au combat | à faire | 3 |
| `radiateur_soupapes` | Radiateur à soupapes | module de plastron | Réacteur 15 % | −30 % de dégâts d'explosion, souffle de vapeur quand on est touché | à faire | 3 |

`fragment_portail` : A 25 à 35 % (Artificier 25, Sapeur 25, Réacteur 35), Pyrrax ×1–2 à 60 %.

## 6. Endermen

| Id | Nom | Type | Source (taux) | Usage | État | Phase |
|---|---|---|---|---|---|---|
| `eclat_verre` | Éclat de verre | matériau | Tesson ×0–2, Fretin ×0–1 | base des fragments | à faire | 3 |
| `fil_cyan` | Fil cyan | matériau | Voleur ×2–3, Déménageur ×1–2, Échangeur ×1 | conducteur des fragments et de la balise | à faire | 3 |
| `verre_portail` | Verre de portail | matériau | Garde-cadre ×1–2 | vitres, craft (distinct de Verre de portail raté) | à faire | 3 |
| `lentille_cyan` | Lentille cyan | matériau | Phare ×1 | cœur de la balise | à faire | 3 |
| `eclat_miroir` | Éclat de miroir | matériau | Miroir ×2–4 | amulette | à faire | 3 |
| `plaquette_coordonnees` | Plaquette de coordonnées | matériau | Passeur ×1–2 | marque le point de l'Anneau | à faire | 3 |
| `eclat_halo` | Éclat de halo | matériau | Vaëth ×3–5 | amulette | à faire | 6 |
| `ancre_vide` | Ancre du vide | clé de forge | Vaëth ×1 | forge la Pierre ancrée | à faire | 6 |
| `nodule_greffe_vif` | Nodule de greffe vif | objet de lore | Vaëth 25 % (à la Fendeuse selon la règle commune) | étude de la greffe | à faire | 6 |
| `anneau_passeur` | Anneau du Passeur | équipement | Passeur 15 % | téléporte à un point marqué, longue recharge | à faire | 3 |
| `grappin_voleur` | Grappin du Voleur | équipement | Voleur 15 % | tire le joueur vers un bloc visé, portée limitée | à faire | 3 |
| `lentille_frontale` | Lentille frontale | équipement | Miroir 12 % | porté au front, fait briller le vrai ennemi parmi ses doubles | à faire | 3 |
| `cadre_bouclier` | Cadre-bouclier | bouclier lourd | Garde-cadre 8 % | la vitre avale un projectile puis se brise après quelques absorptions | à faire | 3 |
| `mat_phare` | Mât-phare | posable | Phare 8 % | marque les ennemis proches ; coordination possible avec la tourelle d'os (à définir) | à faire | 3 |
| `pince_grue` | Pince-grue | équipement | Déménageur 10 % | arrache un bloc à distance et le repose ailleurs, recharge de quelques secondes | à faire | 3 |
| `cle_jumelle` | Clé jumelle | équipement | Échangeur 10 % | échange la place du joueur avec un mob visé, longue recharge | à faire | 3 |
| `tesson_ebreche` | Tesson ébréché | arme à usage unique | Tesson 4 % | coup de tesson avec petit saut en avant | à faire | 3 |
| `bocal_lueur` | Bocal à lueur | lampe | Fretin 5 % | lampe cyan portable sans torche ; s'éteint à la pluie | à faire | 3 |
| `minecraft:ender_pearl` | Perle d'Ender | vanilla | D et C seulement (×0–1) | B, A, S l'ont remplacée par du verre de portail | validé par défaut | 3 |

## 7. Nether (Ignar, Ossignar)

| Id | Nom | Type | Source (taux) | Usage | État | Phase |
|---|---|---|---|---|---|---|
| `braise_forge` | Braise de forge | combustible | presque tous | brûle plus longtemps que le charbon ; recettes de forge | à faire | 3 |
| `eclat_blackstone` | Éclat de blackstone | matériau | Brandonnier, Briseur, Bastionnaire | construction, forge | à faire | 3 |
| `fonte_noire` | Fonte noire | lingot | C à S | outils et armures des bâtisseurs | à faire | 3 |
| `plaque_basalte` | Plaque de basalte | matériau | Briseur 30 %, Bastionnaire 60 %, A | armures et boucliers | à faire | 3 |
| `cuir_noirci` | Cuir noirci | matériau | Souffleur 60 % | sangles, tabliers, soufflets | à faire | 3 |
| `cendres` | Cendres | matériau | Chauffeur ×0–2 | teinture grise, éteint un foyer | à faire | 3 |
| `noyau_braise` | Noyau de braise | matériau rare | Braisière 25 %, Ossignar ×2–4 | alimente chapelet et encensoir | à faire | 3 |
| `braise_sceau` | Braise-sceau | insigne (**garanti** sur A) | A du Nether | insigne d'activation du Foyer ; rappelle l'origine Nether | à faire | 3 |
| `brandon_poix` | Brandon de poix | torche | Brandonnier 40 % | brûle longtemps, résiste à la pluie | à faire | 3 |
| `rondache_basalte` | Rondache de basalte | bouclier | Brandonnier 3 % | | à faire | 3 |
| `tisonnier` | Tisonnier | arme | Chauffeur 8 % | | à faire | 3 |
| `hotte_braises` | Hotte à braises | accessoire | Chauffeur 3 % | | à faire | 3 |
| `creuset_fele` | Creuset fêlé | matériau | Fondeur 25 % | | à faire | 3 |
| `louche_creuset` | Louche-creuset | outil | Fondeur 4 % | | à faire | 3 |
| `pic_basalte` | Pic de basalte | outil | Briseur 4 % | | à faire | 3 |
| `herse_bouclier` | Herse-bouclier | bouclier | Bastionnaire 3 % | | à faire | 3 |
| `soufflet_dorsal` | Soufflet dorsal | équipement | Souffleur 3 % | | à faire | 3 |
| `cloche_alarme` | Cloche d'alarme | posable | Gardien 15 % | | à faire | 3 |
| `hallebarde_gardien` | Hallebarde du Gardien | arme | Gardien 3 % | | à faire | 3 |
| `chapelet_braises` | Chapelet de braises | accessoire | Braisière 8 % | alimenté par le Noyau de braise | à faire | 3 |
| `encensoir_braises` | Encensoir de braises | arme / outil | Braisière 3 % | alimenté par le Noyau de braise | à faire | 3 |
| `tenailles` | Tenailles | outil | Forgeron déchu 12 % | | à faire | 3 |
| `marteau_forgeron_dechu` | Marteau du Forgeron déchu | arme unique | Forgeron déchu : 1/3 puis jamais, une fois par joueur | le vrai Marteau, outil de forge | à faire | 3 |
| `epee_ignar` | Épée d'Ignar | arme légendaire unique | Ossignar, une fois par joueur | inspirée de l'épée de Surtur | à faire | 6 |
| `eclat_lame` | Éclat de lame | matériau rare | Ossignar ×1–2, après la première victoire | répare l'Épée avec de la Fonte noire | à faire | 6 |
| `sceau_banni` | Sceau du banni | clé (âmargent) | Ossignar 100 % | laissez-passer des frères ; porté, il calme les soldats libres de leur faction dans les profondeurs | à faire | 6 |
| `memoire_os` | Mémoire d'os | objet de lore | Ossignar 100 % | livre vivant qui révèle des indices sur les parasites ; réservée à Ossignar | à faire | 6 |
| `plans_fendeuse` | Plans de la Fendeuse | plans | Ossignar, une fois par joueur | permet de forger la Fendeuse ; usage détaillé à reprendre du lore | à faire | 6 |

Ossignar est le **seul butin** du combat des frères (Ignar ne meurt pas seul). L'arc d'Ossyra se brise et tombe au sol, brisé, comme symbole de la défaite : décor, pas un objet jouable.

## 8. Parasites

| Id | Nom | Source | Usage | État | Phase |
|---|---|---|---|---|---|
| `resine_greffe` | Résine de greffe | drop de la greffe / nodule | indice de lore, ingrédient | à faire | 5 |
| (déjà listé §3) | Nodule de greffe | voir §3 | étude de la greffe | à faire | 5 |
| butin Reine-ruche, Hôte, Noyau | — | — | **à définir** | à faire | 6 |

## 9. Faune, flore, minerais et ressources

**Drops des natifs** : Veilleur (éclat de faille, poussière de verre), Glaneur (ferraille, gemmes brutes), Porteur (cuir de scorie, gravats), Tisseur (fil conducteur, cuivre-nerf). Peuple des Braises : aucun drop.

| Id | Nom | Zones | Rareté et outil | Usage |
|---|---|---|---|---|
| `scorie_ferree` | Scorie ferrée | plaines, carrières, citadelles | commune, filons 8–14, pioche en pierre | ferraille des outils ; base du Stabilisateur |
| `cuivre_nerf` | Cuivre-nerf | forêt de câbles, marais, carrières | commune, 6–10, pierre | conducteur : fils de Boussole et de Balise |
| `cristal_ancrage` | Cristal d'ancrage | carrières, cimetière, forêt de câbles, citadelles | peu commune, grappes 3–5, fer | gemme des balises, Pierre ancrée ; première gemme |
| `eclat_faille` | Éclat de faille | ciel fracturé, cimetière, temple | rare, 1–3, fer, Toucher de soie | fragment de portail, noyau du Brise-portail |
| `verre_portail_rate` | Verre de portail raté | ciel fracturé, plateaux de verre | peu commune, 4–8, diamant | verre des lanternes et balises ; poudre du Brise-portail |
| `osseine` | Osséine | cimetière, Second Foyer | commune, 6–12, pierre | poudre d'os : amulettes, équipement des squelettes |
| `basaltine_ardente` | Basaltine ardente | profondeurs, lisières du Nid | rare, 2–4, diamant | métal de forge ; chauffe la Fendeuse |
| `amargent` | Âmargent | Foyer des frères, Second Foyer | rare, 2–4, diamant | Sceau du banni, anneaux d'Amulette |
| `givrine` | Givrine | poches de froid, géodes du ciel fracturé | très rare, 1–2, diamant | repousse les parasites : lame de la Fendeuse, éclairage anti-emprise |

Ressources non minées : câbles (hache), ferraille, gravats, boue de rebut (seau), gemmes brutes, résine de greffe. Blocs des minerais : voir `BLOCK.md`. État : tout **à faire**, phase 4.

## 10. Points incertains

1. `rotten_flesh` : « Chair putréfiée » est supposée être la chair de zombie vanilla ; à confirmer (sinon item mod).
2. `ferraille` (creepers, « déjà au lore ») et `ferraille_rouillee` (zombies) : deux objets distincts ou un seul ?
3. `verre_portail` (item butin enderman) et `verre_portail_rate` (minerai) : distincts ou fusionnés ?
4. Usages encore « proposés » : Boussole, Pierre de rappel, Stabilisateur, Brise-portail.
5. Recettes (Fendeuse, Brise-portail, Lanterne, gabarit « Dimensionnel », Amulette corrompue) : à définir ; usage détaillé des plans de la Fendeuse à reprendre du board du lore.
6. Butin de la Reine-ruche et de l'Hôte : non défini.
7. Taux et quantités de tous les butins : bases à régler au test, ainsi que les statistiques des équipements jouables.
8. Nodule de greffe de Vaëth : taux 25 % du board enderman contre règle commune « 100 % à la Fendeuse » : la règle commune l'emporte (validé), le 25 % reste en doublon à supprimer.

## Journal de passation

Une ligne par livraison. La session qui livre la remplit, la session code la lit, intègre, puis passe l'état à « fait ».

| Date | Session | Livré | Chemins | À brancher par la session code |
|---|---|---|---|---|
| | | | | |

## Demandes inter-sessions

Demandes d'une session à une autre (changement d'id, info manquante, dépendance). Rien n'est modifié avant la validation de Melvin.

| Date | De | Vers | Demande | Statut |
|---|---|---|---|---|
| | | | | |

