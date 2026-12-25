# Mob Invasion !

**Mod Minecraft Fabric — Portails d'invasion interdimensionnels — 1.21.1**

> La nuit, des portails s'ouvrent et déversent des vagues de monstres. Défendez-vous… ou ouvrez-en un vous-même pour affronter son boss.

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A) ![Loader](https://img.shields.io/badge/Loader-Fabric-DBD0B4) ![Java](https://img.shields.io/badge/Java-21-orange) ![Licence](https://img.shields.io/badge/Licence-MIT-blue) ![Statut](https://img.shields.io/badge/Statut-en%20d%C3%A9veloppement-yellow)

> ⚠️ **En développement, pas encore publié.** Le mod est réécrit de zéro. Ce README distingue ce qui est **jouable aujourd'hui** de ce qui est **prévu**.

---

## Sommaire

1. [Présentation](#1-présentation)
2. [Les portails d'invasion](#2-les-portails-dinvasion)
3. [Objets et ressources](#3-objets-et-ressources)
4. [Configuration](#4-configuration)
5. [Roadmap](#5-roadmap)
6. [Développement](#6-développement)
7. [Contribuer](#7-contribuer)
8. [Licence](#8-licence)

---

## 1. Présentation

**Mob Invasion !** ajoute des **portails interdimensionnels en 3D animés** (GeckoLib) qui invoquent des vagues de mobs hostiles de plus en plus difficiles. Les portails sont pensés comme des défis optionnels et réglables, jouables en solo comme en multijoueur.

Chaque type de portail a sa propre forme, ses animations et ses mobs : arche moussue pour les zombies, cage thoracique en os pour les squelettes, cadre de basalte et de lave pour le Nether…

### L'histoire

Il existe une dimension à la technologie très avancée : **l'Entre-Monde**. Elle est peuplée de parasites, et gouvernée par des zombies, des squelettes, des creepers et des endermen exilés là pour avoir voulu dominer toutes les dimensions, à commencer par l'Overworld.

Après avoir épuisé les ressources de leur prison, les exilés ont mis leur intelligence, les mutations génétiques et le savoir des parasites au service d'un seul projet : les **balises dimensionnelles**, qui gardent en mémoire les coordonnées des mondes et permettent d'y ouvrir des portails.

Il leur a fallu des milliers d'années. Ils viennent de réussir.

Leurs souverains en veulent à tous les habitants des autres mondes. Vous n'êtes qu'un obstacle à leur plan, et pour eux, la fin justifie les moyens.

Mais qui, des exilés ou des parasites, commande réellement l'invasion ?

### Direction artistique

Un style proche du Minecraft vanilla, avec des objets **futuristes et spatiaux**. Les outils, les balises et les portails sont en 3D.

---

## 2. Les portails d'invasion

### Les huit portails

| Portail | Mobs | Modèle 3D |
|---|---|---|
| Zombie | zombies et variantes | propre |
| Squelette | squelettes et variantes | propre |
| Creeper | creepers, parfois chargés | propre |
| Drowned | noyés, parfois armés d'un trident | propre |
| Nether | mobs du Nether | propre |
| Enderman | endermen | porte disloquée en obsidienne autour d'une déchirure de vide |
| Mixte | plusieurs familles | emprunté au portail zombie |
| Pillager | mini-raid d'illagers | emprunté au portail zombie |

Les portails invoquent pour l'instant des **mobs vanilla**. Les mobs propres au mod les remplaceront, une famille à la fois (voir [Les mobs](#les-mobs)).

### Portail naturel

- Apparaît **uniquement la nuit**, à partir du 3e jour, près d'un joueur, en surface ou **dans les grottes** (option). Un seul tirage par nuit pour tout le monde. Jamais en difficulté Paisible.
- Émet une faible lumière (niveau 5), pour le repérer de loin.
- Les vagues s'enchaînent dès que tous les mobs de la précédente sont sortis. Le portail pillager attend en plus qu'ils soient tués.
- **5 %** de chance (réglable, désactivable) qu'un boss apparaisse à la fin.
- Le portail **disparaît** quand le dernier mob est invoqué, ou **au lever du jour**.
- Les mobs invoqués restent dans le monde et brûlent au soleil comme les mobs vanilla ; ceux qui ne brûlent pas disparaissent après l'aube s'ils ne visent plus personne.

### Portail rituel

Inspiré des invocations de boss des RPG, il est ouvert volontairement par le joueur avec une **amulette d'invocation**, et prend la forme d'un autel.

1. **Activation** : clic droit avec l'amulette, la nuit, sur un bloc solide, avec assez de place.
2. **Vagues** : il faut **tuer tous les mobs** d'une vague pour que la suivante apparaisse.
3. **Boss** : après la dernière vague, un boss surgit et le portail se ferme. Les boss sont **provisoires** (mobs vanilla agrandis).
4. **Victoire** : un coffre de récompense apparaît, avec 10 % de chance de contenir une balise dimensionnelle.

Règles :

- Un joueur ne peut avoir **qu'une seule invasion rituelle à la fois**, boss compris.
- **Aube avant le boss** : le portail se ferme et lâche **1 fragment de portail**.
- **Aube pendant le combat** : le boss disparaît, sans butin.

### Difficulté

La difficulté du monde (Facile, Normal, Difficile), lue à l'ouverture, fixe le nombre de vagues et de mobs : 3, 4 ou 6 vagues, et 2 pour les portails creeper et enderman. Le détail est dans [`WAVES.md`](WAVES.md).

### Portails jumeaux *(prévu)*

- Paire de portails reliés qui apparaît **de jour**, rarement, et relie deux points distants de **500 à 1 000 blocs** dans des biomes différents.
- Ils restent **3 jours Minecraft**, sont fermés la nuit, puis disparaissent.

### Commandes

Réservées aux opérateurs :

| Commande | Effet |
|---|---|
| `/invasion start <type> [easy\|normal\|hard]` | Ouvre un portail devant soi (de nuit). |
| `/invasion natural` | Fait apparaître un portail comme le ferait la nuit. |
| `/invasion boss` | Saute les vagues et passe au boss. |
| `/invasion anim <action>` | Joue une animation de portail. |
| `/invasion list` / `/invasion stop` | Liste ou ferme les portails chargés. |

---

## 3. Objets, blocs et mobs

### Disponibles

| Objet | Rôle | Obtention |
|---|---|---|
| **Fragment de portail** | Ressource rare, carburant et ingrédient. | 10 % sur un mob de portail tué par un joueur ; coffres de donjons et de structures. |
| **Balise dimensionnelle** | Objet rare. Réagit aux portails proches. | Ancient city, bastion, trial chambers, boss de portail, coffre de récompense, marchand ambulant. |
| **Balise infernale** | Variante du Nether, futur ingrédient. | Établi : 1 balise dimensionnelle, 2 poudres de blaze, 2 répéteurs. |
| **Amulette d'invocation** | Ouvre un portail rituel. | Fabrication : 6 fragments, 1 balise, 2 pépites d'or. |
| **Pierre de rappel** | Retour au point de spawn **de la dimension où tu es** (jamais de changement de dimension), usage unique, refusée en combat. | Établi : 1 balise dimensionnelle et 4 ender pearls donnent 4 pierres. |
| **Rappel lié** | Ouvre deux portails reliant le joueur à un lieu enregistré. Carburant : fragments. Refusé en combat. Le cristal montre son état : éteint sans lieu ou sans fragment, il brille quand un lieu est enregistré, vacille si ce lieu est dans une autre dimension, et pulse à l'ouverture. | Établi : balise dimensionnelle, fragment de portail, 2 ender pearls, 2 poudres lumineuses, 2 bobines cyan, 1 lingot de fer. |
| **Portail de point de mort** | Une montre qui ouvre un portail à sens unique vers ton dernier lieu de mort, dans les 10 minutes qui suivent. Usage unique, réservé à celui qui l'ouvre ; le portail se ferme dès que tu le franchis, puis 10 minutes d'instabilité dimensionnelle. La montre est éteinte sans mort récente et passe en « urgent » sur la fin du délai. | Établi : boussole de récupération, 3 fragments de portail, 1 pierre de rappel. |
| **Casque de plongée** | Respiration I, voile de hublot, retient son porteur face au Plongeur. Réparable avec des plaques de métal (ferraille rouillée cuite au four). | Établi : 4 plaques de métal, 1 lingot de cuivre, 1 vitre, 2 tuyaux d'air (provisoire). |
| **Scaphandre des abysses** | Meilleure protection, Respiration II et vision de nuit sous l'eau. | Lâché usé par le Plongeur (5 %). |
| **Casque-seau** | Le seau du Cloporte sur la tête : protège un peu. Réparable au lingot de fer. | Lâché par le Cloporte (3 %). |
| **Foreuse portative** | Pioche de niveau fer, rapide (500 utilisations), tenue à deux mains : la main secondaire ne sert plus, sauf le totem. En maintenant la touche d'attaque, elle blesse en continu ce qui est devant sa pointe, et ralentit son porteur ; les bras et le bloc miné tremblent. Lourde, elle met un moment à être dégainée. Sa bobine s'éteint quand elle est presque usée. | Établi : tête, moteur et manche en diagonale. La tête est lâchée par le Pelleteur (5 %). |
| **Marche avec la foreuse** | En avançant pendant qu'on fore, le personnage marche lourdement, penché en avant ; à la première personne, la foreuse s'affaisse à chaque pas. | Automatique. |
| **Enchantements de la foreuse** | **Servomoteurs** I à III : ralentissement réduit à 40, 30 puis 20 %. **Tête perforante** I à IV : 1,25 à 2 dégâts par coup au lieu de 1. Ces deux-là sont incompatibles. **Excavation** I à III, compatible avec les deux : mine 2 × 1, 2 × 2 puis 3 × 3 blocs (accroupi : un seul bloc). | Table d'enchantement, livres, enclume. Elle accepte aussi les enchantements de pioche : Efficacité, Fortune, Toucher de soie, Solidité, Raccommodage. |
| **Bouclier-porte** | Bouclier plus solide que le vanilla (672 utilisations), mais plus lourd : on avance moins vite en bloquant. **Clic gauche pendant le blocage** : coup de bouclier (1 cœur, fort recul, recharge de 3 s). La recharge se voit sur l'icône du bouclier. Enchantement **Recul de bouclier** I et II, Solidité, Raccommodage. Le Garde-porte est trop massif pour être repoussé, sauf un peu avec Recul de bouclier II. Se répare avec des plaques de scories. | Établi : 4 plaques de scories, 1 lingot de fer et un bouclier, dont les enchantements sont gardés. Parfois lâché, usé, par le Garde-porte (5 %). |
| **Hache du déterré** | Hache entre le fer et le diamant (600 utilisations), qui écorce et brise les boucliers comme une hache. **Tourbillon** : maintenir le clic droit 1 s (charge, déplacement ralenti ; relâcher avant l'annule sans rien coûter), puis **2 tours** qui frappent à chaque tour tout ce qui est dans 3 blocs, sur 360°, avec recul au dernier ; recharge de 10 s, 3 points de durabilité. Enchantements **Tourbillon prolongé** I–II (un tour de plus par niveau : 3 puis 4 tours) et **Tornade** I (3 tours : coupe le recul, attire les mobs hostiles et les fait tourner autour de toi à 2,5 blocs, hors de leur allonge, puis termine par une rafale qui les repousse, sans dégâts, jamais les joueurs), incompatibles entre eux, avec ceux d'une hache vanilla. Se répare avec des plaques de métal. | Établi : plaques de métal, bobine cyan, os, plaque de scories, câble de carrière. Lâchée usée par les guerriers déterrés (3 %, pas encore branchés). |
| **Lance-côtes** | Arme à distance à tambour (600 utilisations, tambour de 3). Clic droit maintenu = armer comme un arc (0,75 s pour la pleine puissance, un déclic le signale ; la puissance règle dégâts, portée et chance d'étourdir, et un relâchement trop tôt ne tire pas), relâcher = tirer **un éventail de trois éclats** (de vrais projectiles, avec temps de vol et chute ; pleins dégâts jusqu'à 6 blocs, puis baisse jusqu'à 40 % à 12 blocs) ; touche **R** (réglable dans les contrôles) = recharger (1,8 s, sans rien maintenir, le tambour sort par le bas et le nouveau, à la forme de sa munition, s'enclenche ; remplit le tambour avec les munitions de l'inventaire, main secondaire d'abord ; **un seul type par tambour** : un tambour vide prend le type de la première munition trouvée, un tambour entamé ne se complète qu'avec le même) ; tambour vide = clic sec. À la 3ᵉ personne, l'objet de l'autre main est caché pendant la visée, le tir et la recharge ; un bouclier passe dans le dos. Trois munitions : Les trois munitions volent comme une flèche d'arc à pleine charge et laissent une traînée : **éclat d'os** (une cible), **éclat de ferraille** (traverse 3 cibles en y laissant une marque 5 s, se plante dans la 4ᵉ), **éclat de bobine** (une cible, peut étourdir ; le bonus de dégâts de l'étourdissement ne profite qu'aux tirs suivants, pas à la même salve). Les éclats restent plantés 10 s dans les blocs, jusqu'à leur mort dans les mobs (6 au plus) et 30 s dans les joueurs. Le modèle s'éteint quand le tambour est vide. Enchantements **Portée osseuse** I–III, **Éventail large** I–II / **Concentration** I–II (incompatibles), **Tambour étendu** I–II. Se répare avec des plaques de métal. | Établi : os, bobine cyan, câbles de carrière, plaque de métal. Munitions sans forme : 1 os → 4 éclats d'os, 1 ferraille rouillée → 4 éclats de ferraille, 1 bobine cyan + 1 éclat d'os → 2 éclats de bobine. Lâché usé par les guerriers déterrés (3 %, pas encore branchés). |
| **Lame du déterré** | Épée entre le fer et le diamant (600 utilisations). **Fente** : clic droit, une demi-seconde d'élan sur place, puis une **propulsion** de 5 blocs en 0,7 s dans le sens du regard, comme la lance à Élan : le serveur donne une vitesse et le client avance avec sa physique (pas de téléportation), elle frappe chaque entité croisée une fois, s'arrête au premier mur, reste soumise à la gravité en l'air, garde sa vitesse de pointe jusqu'au bout (environ 6,2 blocs au total, sans ralenti) et, sous l'eau, suit le regard sans gravité, recharge de 8 s, 1 point de durabilité par Fente. Geste en vue extérieure et en première personne. Enchantements **Recul de fente** I–II et **Fente acérée** I–III (+20 / +40 / +60 % de dégâts), incompatibles entre eux, avec ceux d'une épée vanilla. Se répare avec des plaques de métal. | Établi : plaques de métal, plaque de scories, os, bobine cyan. Lâchée usée par les guerriers déterrés (3 %, pas encore branchés). |
| **Pelle du déterré** | Pelle entre le fer et le diamant (600 utilisations). **Sape** : chaque coup ralentit la cible, et la pelle creuse plus vite la terre, le sable et le gravier. Chaque swing joue un coup lourd (vue extérieure et première personne). Enchantements **Sape profonde** I à III (lenteur plus longue, et plus forte dès le niveau II) et **Coup de grâce** I à III (dégâts en plus sur une cible ralentie ou étourdie), avec ceux d'une pelle vanilla. Se répare avec des plaques de métal. **Toutes les pelles** (vanilla comprises) peuvent recevoir **Coup de grâce** (table d'enchantement) ; les pelles vanilla **étourdissent** avec une chance et une durée qui dépendent du matériau (bois 3 % / 1 s, pierre 6 % / 1,25 s, fer 8 % / 1,5 s, or 12 % / 1,75 s car lourd, diamant 10 % / 1,75 s, netherite 12 % / 2 s ; 25 % de moins sur un joueur). Voir la particule « coup bonus » ci-dessous. | Établi : plaques de scories, bobine cyan, os et câble de carrière. Lâchée usée par les guerriers déterrés (3 %, pas encore branchés). |
| **Plaque de scories** | Matériau du Bouclier-porte. | Lâchée par le Garde-porte (1 à 2). |
| **Étourdissement** | Effet : l'entité ne bouge plus, ne tourne plus la tête et n'agit plus, et elle reçoit plus de dégâts (×1,5 pour un mob pendant 2 s, ×1,25 pour un joueur pendant 1,5 s). Quatre étoiles tournent autour de sa tête ; à la première personne, la vue du joueur se trouble par vagues. Chaque niveau d'**Étourdissement** ajoute 0,5 s sur un mob et 0,25 s sur un joueur. Ensuite 5 s de répit. Bloquer le coup avec un bouclier l'évite. Boss vanilla immunisés, boss du mod deux fois moins longtemps. | Coup de bouclier (8 %, puis 14, 20 et 26 % avec l'enchantement **Étourdissement** I à III) et coup de porte du Garde-porte (10, 15 ou 20 % selon la difficulté). **Casques** (joueurs et mobs) : fer −0,25 s et chance ×0,95 ; or −0,5 s ; diamant −0,33 s et chance ×0,85 ; netherite −0,5 s, chance ×0,7 et plus de multiplicateur de dégâts ; cuir, maille et tortue n'ont aucun effet. Durée plancher : 0,25 s. **Tête froide** (enchantement de casque, niveaux I à III) : étourdi, tu gagnes Vitesse pendant l'étourdissement et 3 s (+1,5 s par niveau) après. **Particule « coup bonus »** : dès qu'une cible (mob) étourdie encaisse des dégâts de n'importe quelle source, ou qu'un joueur lui porte un coup critique, une particule apparaît là où le coup touche (point visé ou impact du projectile, sinon milieu du corps), même si le coup tue ; anneaux jaunes (étourdie), croix bleue (ralentie + Coup de grâce en main), éclairs rouges (les deux), éclat orange (coup critique). |
| **Pièces de la foreuse** | Moteur (câble de carrière, 2 plaques de métal, bobine cyan, lampe cyan), manche (plaque de métal sur 2 planches), lampe cyan (lampe cassée + redstone). | Établi (provisoire). |
| **Allumeur du Nether** | Ouvre un portail à sens unique entre l'Overworld et le Nether, sans obsidienne, avec un portail de sortie visible à l'arrivée. D'autres joueurs peuvent suivre tant qu'il est ouvert. Durabilité 64, recharge de 60 s. | Établi : balise infernale, fragments de portail, ender pearl, pépite d'or, plaque de métal. |
| **Boussole dimensionnelle** | Pointe vers le portail le plus proche, naturel ou rituel. | Établi : boussole, 3 câbles de carrière, fragment de portail. |
| **Stabilisateur** | Bloc qui empêche les portails naturels autour de la base. | Fabrication : éclat d'améthyste, 2 fragments, 1 balise, 2 obsidiennes, 1 bloc de fer. |

Le **Stabilisateur** consomme un fragment toutes les 10 minutes. Un signal de redstone de 8 ou plus le met en pause, et un comparateur lit son stock.

Avec le mod [Enchantment Descriptions](https://modrinth.com/mod/enchantment-descriptions) (facultatif), chaque livre enchanté du mod affiche à quoi il sert.

**Enchantements** (livres) :

| Enchantement | Effet |
|---|---|
| **Efficacité dimensionnelle** (I à III) | Stabilisateur : 10 / 20 / 30 % de chance de ne pas consommer de fragment. Rappel lié : −5 s de recharge par niveau. Allumeur : −10 s par niveau. |
| **Persistance dimensionnelle** (I à III) | Rappel lié : portails ouverts 5 s de plus par niveau. |
| **Capacité dimensionnelle** (I à III) | Rappel lié : 8 fragments de stockage en plus par niveau. |

L'effet **Instabilité dimensionnelle** bloque toute téléportation. Le lait divise sa durée au lieu de l'effacer.

### Les mobs

| Mob | Particularité | Statut |
|---|---|---|
| **Le Rebut** (`mob-invasion:castoff`) | Zombie lent dont la plaque d'épaule absorbe le premier coup. | Jouable avec `/summon`, pas encore dans les vagues. |
| **Le Cloporte** (`mob-invasion:woodlouse`) | Petit zombie rapide et fragile, un seau sur la tête. | Jouable avec `/summon`, pas encore dans les vagues. |
| **Le Pelleteur** (`mob-invasion:shoveler`) | Zombie de carrière dont le bras est une foreuse à bobine cyan. Sa foreuse tourne pendant qu'il poursuit un joueur ; un coup sur quatre est une chaîne (4 touches en 2 s, puis 1 s de répit) ; il creuse les blocs de la liste si `portal_mob_break_blocks` est activé (un seul Pelleteur par bloc). Lâche du câble de carrière et parfois une bobine cyan ou une tête de foreuse. | Jouable avec `/summon`, pas encore dans les vagues. |
| **Le Garde-porte** (`mob-invasion:gatekeeper`) | Abrité derrière une porte de cabine de foreuse : de face, elle bloque coups et flèches (le feu et les potions passent), et son coup de porte repousse fort. Fissurée à mi-résistance, elle finit par éclater : il perd de l'armure, court et frappe à mains nues. Massif, il recule un tiers de moins. Lâche de la chair putréfiée, des plaques de scories, parfois une bobine cyan et rarement son bouclier. | Jouable avec `/summon`, pas encore dans les vagues. |
| **Le Plongeur** (`mob-invasion:diver`) | Zombie en scaphandre. Il aspire le joueur vers lui (le frapper, se cacher ou sprinter l'interrompt) ; sous la moitié de ses PV, son casque se brise et il panique. À sa mort, une rafale repousse tout autour et transmet ses effets de potion. | Jouable avec `/summon`, pas encore dans les vagues. |

Chaque mob a trois apparences, plusieurs variantes d'animation et son œuf d'apparition (onglet du mod et onglet des œufs en créatif).

Les autres mobs, répartis en factions (zombies, squelettes, creepers, endermen, Nether, parasites), sont décrits dans [`MOB.md`](MOB.md).

### Prévus

Lanterne dimensionnelle, Brise-portail, arme « Fendeuse », nouvelles ressources et nouveaux butins (voir [`ITEM.md`](ITEM.md) et [`BLOCK.md`](BLOCK.md)).

Recyclage : un câble de carrière redonne un lingot de cuivre, un tuyau d'air redonne 4 pépites de fer. La balise dimensionnelle ne se fabrique pas.

> Les recettes de fabrication sont encore provisoires.

---

## 4. Configuration

Le fichier `config/mob-invasion.json` est créé au premier lancement du serveur. Après une mise à jour, les nouvelles options y sont ajoutées au démarrage, sans toucher à tes réglages. Avec [Mod Menu](https://modrinth.com/mod/modmenu) (facultatif), les principaux réglages se modifient aussi en jeu. Les options des portails jumeaux et du portail de point de mort sont réservées : elles n'ont pas encore d'effet.

| Option | Défaut | Description |
|---|---|---|
| `natural_portals_enabled` | `true` | Active les portails naturels. |
| `natural_portal_chance_per_night` | `0.4` | Chance d'apparition d'un portail naturel par nuit (un seul tirage pour tout le monde). |
| `natural_portal_first_day` | `3` | Premier jour dont la nuit peut voir un portail. |
| `natural_boss_enabled` | `true` | Autorise un boss sur les portails naturels. |
| `natural_boss_chance` | `0.05` | Chance de boss sur un portail naturel. |
| `portal_creeper_block_damage` | `false` | Les creepers sortis d'un portail détruisent les blocs en explosant. |
| `portal_boss_bar_enabled` | `false` | Affiche une barre de progression aux joueurs proches d'un portail. |
| `portal_boss_bar_radius` | `48` | Distance d'affichage de cette barre. |
| `portal_mob_target_range` | `64` | Distance à laquelle les mobs de portail traquent les joueurs la nuit. |
| `portal_mob_despawn_delay_seconds` | `30` | Délai sans cible avant la disparition des husks après l'aube. |
| `portal_shard_drop_chance` | `0.1` | Chance qu'un mob de portail tué par un joueur lâche un fragment. |
| `ritual_mob_glow_delay_seconds` | `30` | Délai sans mort avant que les mobs restants d'un rituel brillent. |
| `beacon_trade_emeralds` | `32` | Émeraudes demandées par le marchand ambulant pour une balise. |
| `beacon_trade_shards` | `4` | Fragments demandés pour cette même balise. |
| `recall_combat_cooldown_seconds` | `10` | Secondes après des dégâts pendant lesquelles les pierres de rappel sont refusées. |
| `recall_combat_radius` | `32` | Rayon dans lequel un mob qui cible le joueur bloque les pierres de rappel. |
| `beacon_interference_radius` | `10` | Distance à partir de laquelle les balises réagissent à un portail (affichage). |
| `beacon_interference_open_radius` | `4` | Distance sous laquelle les balises s'ouvrent près d'un portail (affichage). |
| `cave_portals_enabled` | `true` | Autorise les portails dans les grottes. |
| `cave_portal_ratio` | `0.3` | Part des portails naturels qui apparaissent en grotte. |
| `twin_portals_enabled` | `true` | Active les portails jumeaux. |
| `twin_portal_chance_per_day` | `0.05` | Chance d'apparition d'une paire par jour. |
| `twin_portal_min_distance` / `twin_portal_max_distance` | `500` / `1000` | Distance entre les deux portails jumeaux. |
| `twin_portal_max_active_pairs` | `2` | Nombre maximum de paires actives par monde. |
| `death_portal_time_limit_minutes` | `10` | Délai maximum après la mort pour ouvrir le portail de point de mort. |
| `death_portal_instability_minutes` | `10` | Instabilité dimensionnelle après avoir franchi le portail de point de mort. |
| `death_portal_urgent_seconds` | `120` | Temps restant sous lequel la montre passe en « urgent ». |
| `death_portal_open_seconds` | `60` | Temps pendant lequel le portail attend d'être franchi. |
| `portal_mob_break_blocks` | `false` | Les mobs de portail (le Pelleteur pour l'instant) creusent, sans drop, quand un mur les sépare de leur cible. Demande aussi la règle `mobGriefing`. |
| `portal_mob_breakable_blocks` | terre, sable, pierre, bois, feuilles, laine, verre… | Liste de ce qu'ils peuvent creuser : ids de blocs (`minecraft:gravel`) ou étiquettes précédées de `#` (`#minecraft:planks`), blocs d'autres mods compris. Modifiable aussi depuis Mod Menu. Les blocs à données (coffres…) et incassables sont toujours épargnés. |
| `diver_suck_min_distance` / `diver_suck_max_distance` | `4` / `10` | Distances (blocs) entre lesquelles le Plongeur commence à aspirer. |
| `diver_suck_cooldown_seconds` / `diver_suck_ticks` | `8` / `50` | Recharge et durée maximale de l'aspiration. |
| `diver_suck_pull` | `0.6` | Force de l'aspiration, en part de la vitesse de sprint. |
| `diver_panic_health` | `0.5` | Part des PV sous laquelle son casque se brise. |
| `diver_panic_damage` / `diver_panic_attack_ticks` | `0.75` / `12` | Dégâts et délai entre deux coups pendant la panique. |
| `diver_helmet_pull_resistance` | `0.5` | Part de l'aspiration annulée par un casque de plongée. |
| `drill_damage` | `1` | Dégâts de chaque coup de la foreuse (en demi-cœurs). |
| `drill_hit_interval_ticks` | `5` | Ticks entre deux coups tant que la touche d'attaque est tenue. |
| `drill_max_targets` | `3` | Cibles touchées par coup : la créature visée, puis les monstres juste devant. |
| `drill_slowdown` | `0.5` | Part de vitesse perdue tant que la foreuse tourne (minage ou attaque). |
| `drill_knockback` | `0.1` | Recul de chaque coup. |
| `drill_piercing_step` | `0.25` | Dégâts ajoutés à chaque coup par niveau de Tête perforante. |
| `drill_servos_step` | `0.1` | Ralentissement retiré par niveau de Servomoteurs. |
| `drill_range_reduction` | `0.5` | Blocs retirés à la portée d'attaque avec la foreuse. |
| `drill_cone_angle` | `20` | Demi-angle, en degrés, dans lequel la foreuse touche d'autres monstres que celui visé. |
| `drill_draw_ticks` | `12` | Ticks pour dégainer la foreuse ; elle ne mine pas et ne blesse pas pendant ce temps (`0` : immédiat). |
| `drill_holster_ticks` | `5` | Ticks pour la ranger (première personne). |
| `gatekeeper_door_health` | `30` | Dégâts que la porte du Garde-porte encaisse de face avant de casser (la hache compte double). |
| `gatekeeper_bash_knockback` | `1.0` | Recul du coup de porte. |
| `gatekeeper_run_speed_bonus` | `0.5` | Vitesse gagnée par le Garde-porte une fois sa porte brisée. |
| `gatekeeper_knockback_resistance` | `0.33` | Part du recul que le Garde-porte ignore. |
| `door_shield_bash_damage` | `2.0` | Dégâts du coup de bouclier, en demi-cœurs. |
| `door_shield_bash_knockback` | `0.6` | Recul du coup de bouclier, sans enchantement. |
| `door_shield_bash_cooldown_seconds` | `3.0` | Recharge du coup de bouclier. |
| `door_shield_bash_wear` | `2` | Durabilité perdue par coup de bouclier qui touche. |
| `door_shield_block_slowdown` | `0.25` | Lenteur ajoutée en bloquant avec le Bouclier-porte. |
| `shield_knockback_step` | `0.4` | Recul ajouté par niveau de Recul de bouclier. |
| `stun_mob_seconds` | `2.0` | Durée de l'étourdissement sur un mob. |
| `stun_player_seconds` | `1.5` | Durée sur un joueur. |
| `stun_mob_damage_multiplier` | `1.5` | Dégâts reçus par un mob étourdi. |
| `stun_player_damage_multiplier` | `1.25` | Dégâts reçus par un joueur étourdi. |
| `stun_immunity_seconds` | `5.0` | Répit avant de pouvoir être étourdi à nouveau. |
| `shield_stun_chance` | `0.08` | Chance d'étourdir d'un coup de bouclier sans enchantement. |
| `stunning_chance_step` | `0.06` | Chance ajoutée par niveau d'Étourdissement. |
| `gatekeeper_stun_chance_easy` | `0.1` | Chance du coup de porte en Facile. |
| `gatekeeper_stun_chance_normal` | `0.15` | En Normal. |
| `gatekeeper_stun_chance_hard` | `0.2` | En Difficile. |
| `stun_blur_radius` | `7` | Force du flou à la première personne quand on est étourdi (`0` : désactivé). |
| `stunning_mob_seconds_step` | `0.5` | Secondes d'étourdissement ajoutées sur un mob par niveau d'Étourdissement. |
| `stunning_player_seconds_step` | `0.25` | La même chose sur un joueur. |
| `sap_slow_seconds` | `1.5` | Durée de la lenteur infligée par un coup de Pelle du déterré (Sape). |
| `sap_slow_amplifier` | `0` | Niveau de cette lenteur (`0` = Lenteur I). |
| `deep_sap_seconds_step` | `0.5` | Secondes ajoutées à la lenteur par niveau de Sape profonde (qui ajoute aussi un cran de lenteur dès le niveau II). |
| `sap_dig_speed_bonus` | `0.3` | Vitesse de minage en plus de la Pelle du déterré sur la terre, le sable et le gravier (`1` = deux fois plus vite). |
| `lunge_distance` | `5.0` | Distance (en blocs, 1 à 10) de la Fente de la Lame du déterré ; l'élan s'arrête au premier obstacle. |
| `lunge_cooldown_seconds` | `8` | Recharge de la Fente, en secondes. |
| `lunge_knockback` | `0.8` | Recul infligé par la Fente à chaque cible touchée. |
| `lunge_knockback_step` | `0.4` | Recul en plus par niveau de Recul de fente. |
| `lunge_damage_step` | `0.2` | Part des dégâts de l'arme ajoutée par niveau de Fente acérée (`0.2` = +20 %). |
| `whirl_radius` | `3` | Rayon (en blocs) du Tourbillon de la Hache du déterré. |
| `whirl_cooldown_seconds` | `10` | Recharge du Tourbillon, en secondes. |
| `whirl_damage_multiplier` | `0.75` | Part des dégâts de la hache infligée à chaque cible par tour du Tourbillon. |
| `whirl_knockback` | `1` | Recul du Tourbillon (seulement au dernier tour ; coupé par Tornade). |
| `whirl_wear` | `3` | Durabilité perdue par Tourbillon. |
| `tornado_radius` | `5` | Rayon de la rafale de fin de Tornade. |
| `tornado_knockback` | `1.6` | Force de la rafale de Tornade : repousse seulement les mobs hostiles, sans dégâts. |
| `whirl_base_turns` | `2` | Nombre de tours du Tourbillon sans enchantement (1 à 10) ; Tourbillon prolongé en ajoute un par niveau. |
| `tornado_orbit_radius` | `2.5` | Distance (en blocs) à laquelle la Tornade garde les mobs hostiles autour du porteur. |
| `tornado_pull_speed` | `0.3` | Vitesse (blocs par tick) d'attraction et de rotation des mobs pendant la Tornade. |
| `tornado_particles_enabled` | `true` | Volutes, poussière et débris du sol pendant la Tornade. |
| `rib_damage` | `3.5` | Dégâts de chaque éclat du Lance-côtes (3 éclats par tir). |
| `rib_range` | `12` | Distance (blocs) où les dégâts des éclats atteignent leur minimum ; ils continuent ensuite leur vol. |
| `rib_range_step` | `4` | Blocs de portée en plus par niveau de Portée osseuse. |
| `rib_spread` | `14` | Angle (en degrés) entre l'éclat central et chaque éclat latéral. |
| `rib_spread_step` | `6` | Degrés ajoutés par niveau d'Éventail large. |
| `rib_damage_step` | `0.15` | Part des dégâts perdue (Éventail large) ou gagnée (Concentration) par niveau. |
| `rib_stun_chance` | `0.35` | Chance qu'un éclat de bobine étourdisse la cible touchée. |
| `rib_cooldown_seconds` | `0.6` | Délai entre deux tirs du Lance-côtes, en secondes. |
| `rib_wear` | `1` | Durabilité perdue par tir. |
| `rib_draw_seconds` | `0.75` | Durée d'armement du Lance-côtes pour un tir à pleine puissance, en secondes. |
| `rib_min_power` | `0.3` | Puissance (0 à 1) sous laquelle relâcher ne tire pas. |
| `rib_falloff_start` | `6.0` | Les dégâts commencent à baisser au-delà de cette distance, en blocs. |
| `rib_falloff_min` | `0.4` | Part des dégâts restante une fois la portée atteinte. |
| `rib_speed_bone` | `3.0` | Blocs par tick à pleine puissance. |
| `rib_gravity_bone` | `0.05` | Chute ajoutée à chaque tick, en blocs. |
| `rib_speed_scrap` | `3.0` | Blocs par tick à pleine puissance. |
| `rib_gravity_scrap` | `0.05` | Chute ajoutée à chaque tick, en blocs. |
| `rib_speed_coil` | `3.0` | Blocs par tick à pleine puissance. |
| `rib_gravity_coil` | `0.05` | Chute ajoutée à chaque tick, en blocs. |
| `rib_stuck_max` | `6` | Nombre maximal d'éclats plantés dans une cible ; le plus ancien disparaît. |
| `rib_stuck_block_seconds` | `10.0` | Durée pendant laquelle un éclat reste planté dans un bloc, en secondes. |
| `rib_stuck_player_seconds` | `30.0` | Durée d'un éclat planté dans un joueur, en secondes (un mob le garde jusqu'à sa mort). |
| `rib_scrap_pierce` | `3` | Cibles que la ferraille traverse avant de se planter dans la suivante. |
| `rib_mark_seconds` | `5.0` | Durée de la marque sur une cible traversée, en secondes. |
| `rib_mark_max` | `3` | Nombre maximal de marques sur une cible. |
| `rib_focus_step` | `4.5` | Degrés retirés à l'ouverture par niveau de Concentration. |
| `rib_focus_draw_step` | `0.2` | Secondes ajoutées à l'armement par niveau de Concentration. |
| `rib_trail_step` | `1.5` | Blocs entre deux particules de la traînée, 0 pour la désactiver. |
| `shovel_stun_chance_wood` | `0.03` | Chance qu'un coup de pelle vanilla en bois étourdisse la cible. |
| `shovel_stun_chance_stone` | `0.06` | Chance qu'un coup de pelle vanilla en pierre étourdisse la cible. |
| `shovel_stun_chance_iron` | `0.08` | Chance qu'un coup de pelle vanilla en fer étourdisse la cible. |
| `shovel_stun_chance_gold` | `0.12` | Chance qu'un coup de pelle vanilla en or étourdisse la cible. |
| `shovel_stun_chance_diamond` | `0.1` | Chance qu'un coup de pelle vanilla en diamant étourdisse la cible. |
| `shovel_stun_chance_netherite` | `0.12` | Chance qu'un coup de pelle vanilla en netherite étourdisse la cible. |
| `shovel_stun_seconds_wood` | `1.0` | Durée (s) de l'étourdissement des mobs par une pelle en bois. |
| `shovel_stun_seconds_stone` | `1.25` | Durée (s) de l'étourdissement des mobs par une pelle en pierre. |
| `shovel_stun_seconds_iron` | `1.5` | Durée (s) de l'étourdissement des mobs par une pelle en fer. |
| `shovel_stun_seconds_gold` | `1.75` | Durée (s) de l'étourdissement des mobs par une pelle en or. |
| `shovel_stun_seconds_diamond` | `1.75` | Durée (s) de l'étourdissement des mobs par une pelle en diamant. |
| `shovel_stun_seconds_netherite` | `2.0` | Durée (s) de l'étourdissement des mobs par une pelle en netherite. |
| `shovel_stun_player_factor` | `0.75` | Part de cette durée appliquée aux joueurs. |
| `bonus_hit_enabled` | `true` | Particule affichée quand un coup reçoit un bonus de dégâts ou est critique. |
| `bonus_hit_on_players` | `false` | Affiche aussi la particule quand la cible est un joueur. |
| `bonus_hit_min_camera_distance` | `1.5` | Distance (blocs) sous laquelle la particule rétrécit pour ne pas cacher la vue (0 = jamais). |
| `stun_helmet_seconds_iron` | `0.25` | Secondes retirées à l'étourdissement par un casque en fer (joueurs et mobs). |
| `stun_helmet_seconds_gold` | `0.5` | Idem, casque en or (réduit seulement la durée, pas la chance). |
| `stun_helmet_seconds_diamond` | `0.33` | Idem, casque en diamant. |
| `stun_helmet_seconds_netherite` | `0.5` | Idem, casque en netherite. |
| `stun_helmet_chance_iron` | `0.95` | Facteur sur la chance d'être étourdi avec un casque en fer (1 = aucun effet). |
| `stun_helmet_chance_diamond` | `0.85` | Idem, casque en diamant. |
| `stun_helmet_chance_netherite` | `0.7` | Idem, casque en netherite. |
| `stun_helmet_netherite_no_bonus` | `true` | Un porteur de casque en netherite étourdi subit des dégâts normaux (sans multiplicateur). |
| `cool_head_speed_seconds` | `3.0` | Secondes de Vitesse données après un étourdissement par Tête froide niveau I (en plus de la durée de l'étourdissement). |
| `cool_head_speed_seconds_step` | `1.5` | Secondes ajoutées par niveau supplémentaire de Tête froide. |
| `stabilizer_radius` | `64` | Rayon de protection du Stabilisateur. |
| `stabilizer_fuel_interval_minutes` | `10` | Intervalle de consommation d'un fragment par le Stabilisateur. |
| `compass_max_range` | `1000` | Distance (en blocs) au-delà de laquelle la boussole dimensionnelle ignore les portails ; `0` = illimitée. Les portails des chunks non chargés sont connus. |
| `instability_milk_divisor` | `3` | Boire du lait divise l'instabilité dimensionnelle restante par cette valeur (`1` = le lait ne change rien). |
| `nether_igniter_cooldown_seconds` | `60` | Recharge de l'Allumeur du Nether, sans enchantement. |
| `nether_igniter_efficiency_step_seconds` | `10` | Secondes retirées de cette recharge par niveau d'Efficacité dimensionnelle. |
| `nether_igniter_close_delay_seconds` | `15` | Durée d'ouverture du portail après le premier passage. |
| `nether_igniter_unused_seconds` | `60` | Fermeture d'un portail que personne n'a franchi. |
| `bound_recall_open_seconds` | `5` | Durée d'ouverture des portails du rappel lié, sans enchantement. |
| `bound_recall_persistence_step_seconds` | `5` | Secondes ajoutées à l'ouverture par niveau de Persistance dimensionnelle. |
| `bound_recall_cooldown_seconds` | `45` | Recharge du rappel lié après usage, sans enchantement. |
| `bound_recall_efficiency_step_seconds` | `5` | Secondes retirées de la recharge du rappel lié par niveau d'Efficacité dimensionnelle. |
| `bound_recall_fuel_capacity` | `16` | Fragments de portail que le rappel lié peut stocker, sans enchantement. |
| `bound_recall_capacity_step` | `8` | Fragments ajoutés à la capacité par niveau de Capacité dimensionnelle. |

---

## 5. Roadmap

| Phase | Contenu | Statut |
|---|---|---|
| 0 | Fondations Fabric : template, GeckoLib, registres, datagen, CI | ✅ Terminé |
| 1 | Portail 3D : entité GeckoLib, animations, sauvegarde, commandes | ✅ Terminé |
| 2 | Vagues data-driven (JSON), boss bar, apparition naturelle | ✅ Terminé |
| 3 | Difficulté : vagues par difficulté ; Cauchemar, armures et effets de potion | 🚧 En partie |
| 4 | Portail rituel, boss, récompenses, fragments et balises | ✅ Terminé (boss provisoires) |
| 5 | Nouveaux portails, grottes | 🚧 Vagues faites, 3 modèles à créer |
| — | Objets dimensionnels, mobs du mod, portails jumeaux | 🚧 En cours |
| 6 | Polish et v1.0 : traductions, tests, équilibrage, publication | ⏳ À faire |
| 7 | Portage NeoForge 1.21.1 (Architectury) | ⏳ À faire |

Plus tard : compatibilité **Lootr** (butin par joueur en multijoueur), donjon « Ruine dimensionnelle », dimension « Entre-Monde ».

---

## 6. Développement

### Prérequis

| Composant | Détail |
|---|---|
| Minecraft | 1.21.1 |
| Loader | Fabric Loader + Fabric API |
| Java | JDK 21 |
| Mappings | Yarn |
| Animations | GeckoLib 4.9.6 ou plus (**requis**, modèles Blockbench) et [Player Animation Library](https://modrinth.com/mod/player-animation-library) 1.1.6 ou plus (**requis**, gestes du joueur) |
| Facultatif | Mod Menu, pour l'écran de réglages |
| IDE | IntelliJ IDEA |

### Commandes

```bash
./gradlew build        # compile le mod (jar dans build/libs/)
./gradlew runClient    # lance le jeu
./gradlew runServer    # lance un serveur dédié
./gradlew runDatagen   # régénère les ressources (traductions, recettes, loot tables…)
```

### Architecture

- **Un portail = un fichier JSON** dans `data/mob-invasion/portal_type/` (vagues, mobs pondérés, boss, récompense) + un modèle 3D. Ajouter un portail ne demande pas de nouvelle classe Java.
- Toute la logique de jeu tourne côté serveur ; le client ne fait que le rendu.
- Le code commun évite l'API Fabric pour faciliter le portage NeoForge.

Les conventions détaillées sont dans [`CLAUDE.md`](CLAUDE.md).

---

## 7. Contribuer

> Projet en développement actif (solo dev).

Les contributions sont les bienvenues :

1. Forkez le dépôt.
2. Créez une branche : `git checkout -b feature/portail-creeper`.
3. Suivez les conventions de [`CLAUDE.md`](CLAUDE.md) et testez en solo **et** sur serveur dédié.
4. Ouvrez une Pull Request avec des messages au format [Conventional Commits](https://www.conventionalcommits.org/fr/).

Une idée, un bug ? Ouvrez une **issue**.

---

## 8. Licence

Distribué sous licence **MIT**. Voir [`LICENSE`](LICENSE).

---

*Dernière mise à jour : décembre 2026 — Mob Invasion ! v0.x (refonte en cours)*
