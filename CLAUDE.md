# CLAUDE.md — Mob Invasion !

Ce fichier guide Claude (et tout contributeur) sur le projet. À lire avant toute modification.

## Organisation multi-sessions

**Source de vérité du contenu** : `PORTAL.md`, `ITEM.md`, `BLOCK.md`, `MOB.md` à la racine du projet (ids, statuts fait/à faire, phases 0 à 7). Ce fichier (`CLAUDE.md`) garde les règles de design, de code et de format. Au début de chaque session : lire `CLAUDE.md`, puis le markdown de son rôle (tableau ci-dessous), et les autres en lecture seule si une dépendance apparaît. Les prompts de démarrage sont dans `SESSIONS.md`.

| Session | Rôle | Markdown à lire et à tenir à jour |
|---|---|---|
| Confection mod Mob Invasion Part 2 | Écrit le code Java, les registres, le datagen, l'intégration. **Seule session qui fait des commits GitHub** | les 4 fichiers (lecture) ; passe les statuts à « fait » quand le code est intégré |
| Confection Item pour Mob Invasion V2 | Crée les items : textures, modèles d'item, données | `ITEM.md` |
| Confection Mob pour Mob Invasion | Crée les modèles de mobs (Blockbench, GeckoLib : `.geo.json`, `.animation.json`, textures, glowmask) | `MOB.md` |
| Confection Bloc pour Mob Invasion | Crée les blocs : textures, blockstates, modèles, données | `BLOCK.md` |
| Confection Model Portal | Crée les modèles et visuels de portail (cadre, vortex) | `PORTAL.md` |

**Règles communes**
- Les ids des markdowns sont la référence. Ne jamais inventer ni renommer un id : si un id doit changer, l'écrire dans « Demandes inter-sessions » du markdown concerné et attendre la validation de Melvin. Le préfixe est `mob-invasion:`.
- Chaque session ne modifie que son markdown (colonne État et notes) et les assets de son domaine. **Seule la session code touche au Java, aux registres, aux mixins et fait les commits.**
- À la fin d'un travail, la session passe l'état de « à faire » à « fait », ajoute une ligne dans « Journal de passation » (date, livré, chemins, ce que la session code doit brancher) et dit à Melvin quoi transmettre à la session code. La session code lit les journaux, intègre, passe l'état à « fait » et commite.
- Information manquante (cadre de portail, stats, recette, danger, parade, vague…) : ne pas l'inventer. L'ajouter dans « Points incertains » du markdown et poser la question à Melvin.
- Contradiction entre deux sources : la signaler, ne pas trancher seul.
- `WAVES.md` (+ un fichier JSON par portail dans `data/mob-invasion/portal_type/`) : vagues provisoires des portails par difficulté, avec mobs vanilla. Tenu avec `PORTAL.md` ; le portail zombie reçoit seulement un bloc `difficulties` en plus de son fichier existant.
- Les phases des markdowns fixent l'ordre de travail : ne pas anticiper une phase sans accord.
- Les recettes de ce fichier restent **provisoires** (voir « Objets dimensionnels ») : ne pas écrire de recette définitive sans demande.
- Le portail zombie est déjà codé : décrire seulement ce qui reste à faire, ne pas le refaire.
- Aucune mécanique d'invasion à long terme sans demande explicite. Le futur mode invasion (style *Fungal Infection: Spore*) est une note de vision, jamais une tâche.
- Les 5 boards de mobs et le board Écosystème l'emportent sur l'ancien Modboard.

### Décisions validées le 2026-12-09

- **Namespace** : `mob-invasion` partout (ids `mob-invasion:<snake_case>`, `assets/mob-invasion/`, `data/mob-invasion/`). Les 4 markdowns ont été alignés.
- **Blocs** : confiés à la session « Confection Bloc pour Mob Invasion » (pas à la session Item).
- **Portail zombie, mobs vanilla et `zombie_lord`** : ce n'étaient que des tests, pour pouvoir ajouter ensuite les nouveaux zombies. Ils seront remplacés par les mobs custom de `MOB.md`. Quand tous les types de portail existeront, chaque type aura son boss.
- **Natifs de l'Entre-Monde** : ceux des boards (`MOB.md`). La section « Écosystème natif » ci-dessous reste comme historique.
- **Recettes** : Melvin les valide ; rien n'est définitif sans lui. Celles des objets dimensionnels ont été validées le 2026-12-15 (grilles dans `ITEM.md`), ajustables après essai en jeu.
- **Portail zombie** : testé en jeu par Melvin, il fonctionne.

## Le projet en une phrase

Mod Minecraft qui fait apparaître la nuit des **portails 3D animés** (GeckoLib) qui invoquent des **vagues de mobs hostiles** puis disparaissent ; le joueur peut aussi ouvrir un **portail rituel** avec une amulette d'invocation, où il doit vaincre chaque vague puis un boss.

## Histoire (lore)

**L'Entre-Monde** est une dimension très avancée technologiquement pour l'univers de Minecraft. Ses habitants d'origine sont des **parasites**. Ils sont gouvernés par des **zombies, des squelettes, des creepers et des endermen**, exilés dans ce monde parce qu'ils voulaient dominer toutes les dimensions de Minecraft, en particulier l'Overworld.

Les exilés ont épuisé toutes les ressources de l'Entre-Monde. Grâce à leur intelligence, à des mutations génétiques et à l'aide des parasites, ils ont créé une technologie unique qui ouvre des portails : les **balises dimensionnelles**, dans lesquelles sont enregistrées les coordonnées des dimensions de Minecraft. Après des milliers d'années, ils ont enfin atteint ces mondes et sont prêts à tout envahir.

**Les parasites sont les vrais instigateurs des invasions** : ils manipulent les quatre souverains, qui croient gouverner. Après les quatre boss (zombie, squelette, creeper, enderman), le **boss final** pourrait être un mélange des quatre, contrôlé par les parasites (idée à détailler).

**Les souverains ignorent qu'ils sont manipulés** (décision validée) et ne doivent pas le découvrir. Ils sont furieux contre les habitants des autres mondes, joueur compris : le joueur n'est qu'un obstacle à leur plan, et pour eux la fin justifie les moyens.

L'Entre-Monde pourrait avoir son **propre écosystème**, avec ses parasites et de nouvelles créatures natives (à détailler).

**Priorités** : d'abord les portails et leurs fonctionnalités, comme nouveau danger pour le joueur. À long terme, le mod doit devenir un mod d'**invasion** (référence : *Fungal Infection: Spore*), avec une direction artistique plus science-fiction. Ne pas implémenter de mécanique d'invasion à long terme sans demande.

## Direction artistique

- Proche du vanilla (pixel art, textures en **16×16** pour les items ; **seule exception validée : la boussole en 32×32**), mais les **items sont futuristes, spatiaux, science-fiction**.
- Les **items sont en 2D** (dont la boussole) ; les **outils** (ex. Allumeur du Nether), le **rappel lié** et les **balises** sont **en 3D, y compris dans l'inventaire**.
- Les balises sont des sortes de cubes qui **lévitent** dans la main du joueur.
- La session « Confection Item pour Mob Invasion » produit les textures et modèles des items ; les **blocs sont confiés à la session dédiée « Confection Bloc pour Mob Invasion »** ; la session de code implémente le tout.

## Identité du mod

| Clé | Valeur |
|---|---|
| Nom affiché | `Mob Invasion !` |
| Mod ID | `mob-invasion` (namespace des ressources : `assets/mob-invasion/`, `data/mob-invasion/`) |
| Package racine | `net.melvunx.mobinvasion` |
| Minecraft | 1.21.1 |
| Loader | Fabric (Fabric API) d'abord, NeoForge 1.21.1 ensuite (via Architectury) |
| Java | 21 (`options.release = 21`) |
| Mappings | **Yarn** (`Identifier`, `Registries`, `ServerWorld`, `DataTracker`, `Text`…). Ne jamais écrire de noms Mojang (`ResourceLocation`, `BuiltInRegistries`, `ServerLevel`, `Component`…). |
| Animation 3D | GeckoLib 4.x pour Fabric 1.21.1 (modèles faits dans Blockbench + plugin GeckoLib) |
| Licence | MIT (`"license": "MIT"` dans `fabric.mod.json`) |
| Datagen | activée (entrypoint `fabric-datagen`, sortie dans `src/main/generated/`) |
| Sources client | **un seul source set** (`src/main`), pas de `splitEnvironmentSourceSets` |

## Commandes

```bash
./gradlew build        # compile + jar dans build/libs/
./gradlew runClient    # lance le jeu pour tester
./gradlew runServer    # lance un serveur dédié : À FAIRE avant chaque commit qui touche au client
./gradlew runDatagen   # régénère src/main/generated/ (lang, modèles d'items, loot tables, tags…)
```

Ne jamais éditer à la main un fichier dans `src/main/generated/` : modifier le provider de datagen puis relancer `runDatagen`.

## Règles de gameplay (référence)

Ces règles sont des décisions de design : ne pas les changer sans demande explicite.

**Apparition naturelle**
- Le tirage `natural_portal_chance_per_night` est fait **une seule fois par nuit pour le monde entier**, pas par joueur. But : donner du challenge aux nuits et une raison de les farmer (fragments).
- Aucun portail avant la nuit du **3e jour** (`natural_portal_first_day`). Cette première nuit, tous les joueurs reçoivent « Une force inconnue tente d'envahir votre monde ! ».
- Si le tirage réussit, le portail s'ouvre à une **heure aléatoire** (entre 13000 et 21000), près d'un joueur de l'Overworld tiré au sort (hors créatif et spectateur). Dormir avant cette heure l'évite. Aucun portail en difficulté Paisible.
- Un portail naturel n'apparaît **que la nuit** (temps du monde entre 13000 et 23000) et **rarement** (taux réglable dans la config).
- Il lui faut un **sol plat de 5 × 3 blocs** (l'arche dépasse de 3 blocs de large) et il s'oriente selon les quatre points cardinaux (`ground_width` / `ground_depth` du `portal_type`).
- Il peut apparaître en surface ou **dans une grotte** près d'un joueur sous terre (option de config, activée par défaut).
- Boss sur un portail naturel : désactivable dans la config, **5 %** de chance par défaut.

**Portail naturel : déroulé et fermeture**
- Une vague est finie quand **tous ses mobs ont été invoqués** ; après une pause, la vague suivante commence. On n'attend pas que les mobs soient tués.
- Le portail **disparaît dès que le dernier mob de la dernière vague est invoqué** (ou dès que le boss est sorti s'il y en a un), avec l'animation `close`.
- **Au lever du jour, le portail disparaît**, même au milieu d'une vague.
- Portail zombie : **uniquement des zombies** (zombie, zombie-villageois, bébé zombie, husk), 3 vagues de 3-4, 4-6 puis 6-9 mobs.
- Barre de progression montrée aux joueurs proches : **option désactivée par défaut** (`portal_boss_bar_enabled`, `portal_boss_bar_radius`). Sans elle, c'est le portail qui gonfle qui prévient le joueur.

**Portail rituel (invoqué par le joueur)**
- C'est un portail **visuellement différent** du portail naturel (son propre modèle, façon autel d'invocation de boss de RPG).
- **Un seul modèle d'autel (`ritual_altar`) pour tous les portails rituels**, quel que soit le `portal_type`.
- Objets :
  - **Fragment de portail** (`portal_shard`) : ressource **rare**.
    - **10 %** de chance qu'un mob invoqué par un portail (naturel ou rituel) lâche 1 fragment **quand un joueur le tue** (blessé par un joueur dans les 5 dernières secondes, comme les bâtons de blaze). Une mort au soleil ne donne rien.
    - Présent dans les coffres de donjons / structures, comme la balise.
    - Les **portails naturels ne lâchent jamais de fragment** eux-mêmes.
    - Seule exception : un portail rituel fermé par l'aube avant le boss lâche 1 fragment (voir plus bas).
  - **Balise dimensionnelle** (`dimensional_beacon`) : objet rare. Sources :
    - coffres rares de structures vanilla via `LootTableEvents.MODIFY` : ancient city et trésor de bastion (15 %), récompense « unique » des coffres-forts de trial chambers (40 % de cette table) ;
    - récompense garantie quand on tue le boss d'un portail naturel (les 5 %) ;
    - petite chance dans le coffre de récompense du portail rituel ;
    - échange rare du Wandering Trader (32 émeraudes + 4 fragments par défaut, réglable) ;
    - plus tard : donjon custom « Ruine dimensionnelle » (autel gardé par des mobs de portail).
  - **Amulette d'invocation** (`invocation_amulet`) : recette façonnée sur établi, consommée à l'activation.
    ```
    P F P      P = pépite d'or (minecraft:gold_nugget)
    F B F      F = fragment de portail
    F F F      B = balise dimensionnelle
    ```
- Activation : **clic droit avec l'amulette, la nuit uniquement, sur la face du dessus d'un bloc solide** (jamais dans le vide ni dans l'eau), avec assez de place libre au-dessus pour le modèle. Si une condition manque : message d'explication, l'amulette n'est pas consommée.
- Il demande le même sol plat qu'un portail naturel, s'ouvre dans l'Overworld uniquement (jamais en Paisible, et se ferme si la difficulté y passe). Viser une herbe haute revient à viser le sol.
- **Boss provisoire, simple test** (chaque type de portail aura plus tard son propre boss) (`boss/ZombieLordEntity`, `mob-invasion:zombie_lord`) : rendu d'un zombie agrandi à casque d'or, statistiques à revoir avec la session des créatures. Le champ `boss` du `portal_type` désigne le boss ; il doit implémenter `PortalBoss`. Disparition à l'aube en particules en attendant l'animation `vanish`. `/invasion boss` saute les vagues pour tester.
- **Un seul portail rituel actif par joueur** : impossible d'en ouvrir un autre tant que l'invasion n'est pas terminée, **boss en vie compris** (décision validée). Le lien joueur → invasion est stocké dans un `PersistentState` (survit au redémarrage) et libéré quand le portail se ferme avant le boss, ou quand le boss meurt ou disparaît.
- Vagues : la vague suivante n'apparaît que lorsque **tous les mobs de la vague en cours ont été tués**, après une pause courte (`ritual_pause_between_waves_ticks` du `portal_type`, 30 ticks ; les portails naturels gardent `pause_between_waves_ticks`). Après la dernière vague : **boss obligatoire**.
- **Quand le boss apparaît, le portail se ferme** (anim `boss_emerge` puis `close`). Le combat continue sans portail.
- Boss tué : un **coffre de récompense** apparaît à l'emplacement du portail (loot table `mob-invasion:chests/ritual_reward`, avec une petite chance de balise). Compatibilité **Lootr** prévue plus tard pour que chaque joueur ait son propre loot en multijoueur : garder le coffre comme un simple coffre avec loot table, pour que Lootr puisse le reprendre facilement.
- **Lever du jour avant la phase boss** : le portail se ferme et **lâche 1 fragment de portail** (la phase finale n'a pas été atteinte).
- **Lever du jour pendant la phase boss** : le boss **disparaît avec une animation dédiée** (`vanish`), sans loot. Pas de fragment : la phase finale a été atteinte.
- Mobs qui traînent (proposition par défaut, à ajuster) : après 30 s sans kill, les mobs restants de la vague reçoivent l'effet Glowing pour que le joueur les retrouve ; un mob qui disparaît du monde (despawn, chunk déchargé, autre cause) compte comme tué.

**Mobs invoqués (tous portails)**
- Ils restent dans le monde après la fermeture du portail et **brûlent au soleil** comme les mobs vanilla (pas de protection contre le soleil).
- Ceux qui ne brûlent pas (husk, champ `despawns_after_dawn` du JSON) disparaissent après l'aube s'ils ne visent plus de joueur depuis 30 s (`portal_mob_despawn_delay_seconds`). Un mob renommé est épargné.
- La nuit, ils prennent pour cible le joueur le plus proche à 64 blocs (`portal_mob_target_range`), même sans le voir (`PortalMobUpkeep`).

## Objets dimensionnels (validés — recettes validées)

Recettes validées par Melvin le 2026-12-15 et codées dans `ModRecipeProvider` (grilles exactes dans `ITEM.md`), ajustables après essai en jeu. La balise dimensionnelle n'a **pas** de recette (butin seulement). Ne pas écrire de nouvelle recette définitive sans demande.

**Règle « hors combat »** (pierres de rappel, `travel/TeleportCheck`, réglages `recall_combat_*`) : l'objet est refusé (message + son d'échec, objet non consommé) si le joueur a pris des dégâts dans les 10 dernières secondes **ou** si un mob hostile dans un rayon de 32 blocs le cible (`MobEntity#getTarget() == player`). Ces objets servent à l'exploration, pas à fuir un combat.

**Instabilité dimensionnelle** (effet de statut custom, `dimensional_instability`) : le lait **divise sa durée restante par `instability_milk_divisor`** (3 par défaut, mixin `MilkBucketItemMixin` ; totem et `/effect clear` l'effacent toujours) ; bloque toute téléportation pendant sa durée — ender pearl, fruit de chorus, pierres de rappel, portails jumeaux, Allumeur du Nether, portail de point de mort.

| Objet | Ingrédients | Règles |
|---|---|---|
| **Pierre de rappel** | balise dimensionnelle, 4 ender pearls (donne 4 pierres) | Usage unique. Téléporte au point de spawn du joueur **seulement s'il est dans la dimension où il se trouve** (lit ou spawn du monde dans l'Overworld, ancre de réapparition dans le Nether) : jamais de changement de dimension. Sinon refus, objet non consommé. Règle hors combat. |
| **Rappel lié** (mid game) | balise dimensionnelle, fragment de portail, 2 ender pearls, 2 poudres lumineuses, 2 bobines cyan, lingot de fer | Réutilisable. Sneak + clic droit : enregistre la position (dimension comprise). Clic droit : **ouvre un portail à la position actuelle du joueur (A) et un second au lieu enregistré (B)**, à la taille du joueur, **dans la même dimension**. Les deux restent **5 s** et se repassent dans les deux sens, **retour gratuit** tant qu'ils sont ouverts. **Carburant : 1 fragment de portail par ouverture** (valeur fixe), stocké dans l'objet (data component) comme dans un sac : clic droit avec des fragments sur l'objet dans l'inventaire, **capacité 16** (validée), augmentée par **Capacité dimensionnelle** (`mob-invasion:dimensional_capacity`, niveaux I à III, **+8 par niveau**). Règle hors combat. **Recharge de 45 s** après usage (`ItemCooldownManager`). Portail **jaune** (comme les portails jumeaux : deux portails d'une même dimension), modèle distinct de celui de l'Allumeur (violet). **Durabilité 300**, 1 point par ouverture. Enchantable (table d'enchantement, Solidité, Raccommodage) : **Persistance dimensionnelle** (`mob-invasion:dimensional_persistence`, niveaux I à III, **+5 s d'ouverture par niveau**) et Efficacité dimensionnelle (**−5 s de recharge par niveau** : 45 → 40 → 35 → 30 s). Différence avec la Pierre de rappel : elle est une urgence, sans vrai portail (un minuscule portail laisse seulement passer une ender pearl vers le point de spawn). |
| **Boussole dimensionnelle** | boussole, 3 câbles de carrière, fragment de portail | Pointe vers le portail jumeau actif le plus proche et vers le portail d'invasion le plus proche (sneak + clic droit pour changer de cible). |
| **Balise dimensionnelle infernale** | balise dimensionnelle, 2 poudres de blaze, 2 répéteurs | Ingrédient de l'Allumeur du Nether. |
| **Allumeur du Nether** | balise infernale, fragment de portail, ender pearl, pépite d'or, plaque de métal | Objet **réutilisable avec durabilité** (1 point par portail ouvert). Dans l'Overworld il ouvre un portail temporaire vers le Nether ; **dans le Nether, vers l'Overworld** (coordonnées ×8 / ÷8 comme le vanilla, sol sûr cherché à l'arrivée). Entité GeckoLib, sans obsidienne, sans toucher au portail vanilla. **Aller simple** : le portail (**violet**, comme celui du Nether, modèle distinct de celui du rappel lié) se ferme 15 s après le premier passage et ne peut pas être repris ; d'autres joueurs peuvent suivre pendant ce délai. Un **portail de sortie**, non traversable, apparaît à l'arrivée en même temps que l'entrée et se ferme avec elle. Recharge de 60 s (`ItemCooldownManager`), réduite par Efficacité dimensionnelle. Enchantable : Solidité, Raccommodage, Efficacité dimensionnelle. |
| **Portail de point de mort** | 3 fragments de portail, boussole de récupération, pierre de rappel | Ouvre un portail vers la dernière position de mort, de jour comme de nuit. Usage unique : le portail se ferme dès que le joueur l'a traversé. L'objet ne peut ouvrir le portail que **dans un délai maximum après la mort** (config, 10 min par défaut) ; au-delà, refus avec message. Après le passage : **10 min d'instabilité dimensionnelle**. | **Codé le 2026-12-11** : portail et sortie turquoise avec leur propre modèle (`travel/DeathPortalEntity`, 1,6 × 2,4, animation `expire` si le délai passe sans traversée), réservé au joueur qui l'ouvre, arrivée cherchée dans un rayon de 8 blocs autour du point de mort (eau permise), instabilité et temps d'ouverture dans la config. Le portail s'ouvre à 0,5 s et l'objet est consommé à 1,2 s, à la fin de l'animation.

### Enchantement « Efficacité dimensionnelle »

- Id `mob-invasion:dimensional_efficiency`, **niveaux I à III**.
- En 1.21.1, les enchantements sont **data-driven** : fichier `data/mob-invasion/enchantment/dimensional_efficiency.json` (généré par datagen via `FabricDynamicRegistryProvider`) + tag d'items `mob-invasion:enchantable/dimensional_efficiency` qui liste l'Allumeur (le livre enchanté sert au Stabilisateur). Pas d'enregistrement Java ; le code lit le niveau avec `EnchantmentHelper.getLevel(entry, stack)`.
- **Allumeur du Nether** : recharge réduite de 10 s par niveau (60 → 50 → 40 → 30 s).
- **Stabilisateur** : chance de ne pas consommer de fragment, à chaque consommation : **10 % / 20 % / 30 %** pour les niveaux I / II / III. Le bloc lui-même n'est pas enchanté : l'enchantement vient du livre placé dans son interface (voir ci-dessous).

### Stabilisateur

- Bloc avec block entity et **interface** (`ScreenHandler` côté commun, `HandledScreen` dans `client/`, ouvert avec `ExtendedScreenHandlerFactory` de Fabric pour envoyer la position du bloc).
- Deux emplacements :
  - **Carburant** : n'accepte que des fragments de portail (une pile) ;
  - **Enchantement** : n'accepte qu'un livre enchanté portant Efficacité dimensionnelle. Le livre **n'est pas consommé** : il reste dans l'emplacement, et le retirer annule le bonus.
- Tant qu'il a du carburant, il empêche l'apparition des portails naturels dans un rayon défini (config). Il consomme un fragment à intervalle régulier, sauf si le tirage d'Efficacité dimensionnelle réussit.
- L'interface affiche le carburant restant, le temps avant la prochaine consommation et la chance d'économie actuelle.
- Le contenu (fragments + livre) est sauvegardé dans le block entity et lâché au sol quand le bloc est cassé.
- Redstone (validée le 2026-12-11) : un signal reçu **≥ 8** le désactive (protection coupée, temps restant conservé, rien de consommé) ; un comparateur lit le **stock de fragments** (0 à 15).
- Recette validée (2026-12-11) : `_ A _` / `F B F` / `O I O` (A = éclat d'améthyste, F = fragment de portail, B = balise dimensionnelle, O = obsidienne, I = bloc de fer).

D'autres objets sont validés sans règles détaillées pour l'instant : Lanterne dimensionnelle (révèle les mobs invisibles), Brise-portail (ferme un portail naturel sans récompense), arme « Fendeuse » (dégâts bonus contre les mobs de portail), accord de l'amulette (choix du type de portail rituel), amulette corrompue (rituel Cauchemar), gabarit de forge « Dimensionnel », et à long terme la dimension « Entre-Monde ».

### Portails jumeaux

- Paire de portails reliés, d'un **modèle différent** des portails d'invasion. Ils apparaissent **de jour**, rarement, près d'un joueur en surface.
- Le second portail est placé à **500 à 1 000 blocs** du premier (config : `twin_portal_min_distance` / `twin_portal_max_distance`, plafond dur 2 000), **dans un autre biome** que le premier.
- Ils restent **3 jours Minecraft** (72 000 ticks), sont **fermés et inactifs la nuit**, puis disparaissent. Ils fonctionnent dans les deux sens.
- Au plus **2 paires actives par monde** (config).
- Pour limiter le lag :
  - le choix de la destination interroge seulement la source de biomes (`BiomeSource` + `MultiNoiseUtil`), sans générer de chunk ;
  - le portail de destination n'est créé (et ses chunks chargés) qu'au premier passage d'un joueur ;
  - avant la téléportation, un ticket de chunk charge 3×3 chunks autour de la destination pendant l'animation d'entrée (~2 s), puis le sol est cherché avec la heightmap.

## Configuration

Fichier `config/mob-invasion.json`, lu côté serveur au démarrage avec Gson (déjà fourni par Minecraft, aucune dépendance), recréé avec les valeurs par défaut s'il manque ; les clés absentes d'un fichier existant y sont ajoutées au chargement (les autres valeurs, même invalides, ne sont pas réécrites). Représenté par un record `ModConfig` avec des valeurs par défaut ; une valeur invalide est remplacée par sa valeur par défaut avec un warning dans le log.

```json
{
  "natural_portals_enabled": true,
  "natural_portal_chance_per_night": 0.4,
  "natural_portal_first_day": 3,
  "natural_boss_enabled": true,
  "natural_boss_chance": 0.05,
  "portal_creeper_block_damage": false,
  "portal_boss_bar_enabled": false,
  "portal_boss_bar_radius": 48,
  "portal_mob_target_range": 64,
  "portal_mob_despawn_delay_seconds": 30,
  "portal_shard_drop_chance": 0.1,
  "ritual_mob_glow_delay_seconds": 30,
  "beacon_trade_emeralds": 32,
  "beacon_trade_shards": 4,
  "recall_combat_cooldown_seconds": 10,
  "recall_combat_radius": 32,
  "beacon_interference_radius": 10,
  "beacon_interference_open_radius": 4,
  "cave_portals_enabled": true,
  "cave_portal_ratio": 0.3,
  "twin_portals_enabled": true,
  "twin_portal_chance_per_day": 0.05,
  "twin_portal_min_distance": 500,
  "twin_portal_max_distance": 1000,
  "twin_portal_max_active_pairs": 2,
  "death_portal_time_limit_minutes": 10,
  "stabilizer_radius": 64,
  "stabilizer_fuel_interval_minutes": 10,
  "compass_max_range": 1000,
  "instability_milk_divisor": 3,
  "nether_igniter_cooldown_seconds": 60,
  "nether_igniter_efficiency_step_seconds": 10,
  "nether_igniter_close_delay_seconds": 15,
  "nether_igniter_unused_seconds": 60,
  "death_portal_instability_minutes": 10,
  "death_portal_urgent_seconds": 120,
  "death_portal_open_seconds": 60,
  "portal_mob_break_blocks": false,
  "portal_mob_breakable_blocks": ["#minecraft:dirt", "#minecraft:sand", "#minecraft:base_stone_overworld", "#minecraft:planks", "#minecraft:logs", "#minecraft:leaves", "#minecraft:wool", "minecraft:gravel", "minecraft:cobblestone", "minecraft:mossy_cobblestone", "minecraft:clay", "minecraft:glass", "minecraft:glass_pane", "minecraft:sandstone", "minecraft:netherrack"],
  "diver_suck_min_distance": 4,
  "diver_suck_max_distance": 10,
  "diver_suck_cooldown_seconds": 8,
  "diver_suck_ticks": 50,
  "diver_suck_pull": 0.6,
  "diver_panic_health": 0.5,
  "diver_panic_damage": 0.75,
  "diver_panic_attack_ticks": 12,
  "diver_helmet_pull_resistance": 0.5,
  "drill_damage": 1,
  "drill_hit_interval_ticks": 5,
  "drill_max_targets": 3,
  "drill_slowdown": 0.5,
  "drill_knockback": 0.1,
  "drill_piercing_step": 0.25,
  "drill_servos_step": 0.1,
  "drill_range_reduction": 0.5,
  "drill_cone_angle": 20,
  "drill_draw_ticks": 12,
  "drill_holster_ticks": 5,
  "gatekeeper_door_health": 30,
  "gatekeeper_bash_knockback": 1.0,
  "gatekeeper_run_speed_bonus": 0.5,
  "gatekeeper_knockback_resistance": 0.33,
  "door_shield_bash_damage": 2.0,
  "door_shield_bash_knockback": 0.6,
  "door_shield_bash_cooldown_seconds": 3.0,
  "door_shield_bash_wear": 2,
  "door_shield_block_slowdown": 0.25,
  "shield_knockback_step": 0.4,
  "stun_mob_seconds": 2.0,
  "stun_player_seconds": 1.5,
  "stun_mob_damage_multiplier": 1.5,
  "stun_player_damage_multiplier": 1.25,
  "stun_immunity_seconds": 5.0,
  "shield_stun_chance": 0.08,
  "stunning_chance_step": 0.06,
  "gatekeeper_stun_chance_easy": 0.1,
  "gatekeeper_stun_chance_normal": 0.15,
  "gatekeeper_stun_chance_hard": 0.2,
  "stun_blur_radius": 7,
  "stunning_mob_seconds_step": 0.5,
  "stunning_player_seconds_step": 0.25,
  "sap_slow_seconds": 1.5,
  "sap_slow_amplifier": 0,
  "deep_sap_seconds_step": 0.5,
  "sap_dig_speed_bonus": 0.3,
  "lunge_distance": 5.0,
  "lunge_cooldown_seconds": 8.0,
  "lunge_knockback": 0.8,
  "lunge_knockback_step": 0.4,
  "lunge_damage_step": 0.2,
  "whirl_radius": 3.0,
  "whirl_cooldown_seconds": 10.0,
  "whirl_damage_multiplier": 0.75,
  "whirl_knockback": 1.0,
  "whirl_wear": 3,
  "tornado_radius": 5.0,
  "tornado_knockback": 1.6,
  "whirl_base_turns": 2,
  "tornado_orbit_radius": 2.5,
  "tornado_pull_speed": 0.3,
  "tornado_particles_enabled": true,
  "rib_damage": 3.5,
  "rib_range": 12.0,
  "rib_range_step": 4.0,
  "rib_spread": 14.0,
  "rib_spread_step": 6.0,
  "rib_damage_step": 0.15,
  "rib_stun_chance": 0.35,
  "rib_cooldown_seconds": 0.6,
  "rib_wear": 1,
  "rib_draw_seconds": 0.75,
  "rib_min_power": 0.3,
  "rib_falloff_start": 6.0,
  "rib_falloff_min": 0.4,
  "rib_speed_bone": 3.0,
  "rib_gravity_bone": 0.05,
  "rib_speed_scrap": 3.0,
  "rib_gravity_scrap": 0.05,
  "rib_speed_coil": 3.0,
  "rib_gravity_coil": 0.05,
  "rib_stuck_max": 6,
  "rib_stuck_block_seconds": 10.0,
  "rib_stuck_player_seconds": 30.0,
  "rib_scrap_pierce": 3,
  "rib_mark_seconds": 5.0,
  "rib_mark_max": 3,
  "rib_focus_step": 4.5,
  "rib_focus_draw_step": 0.2,
  "rib_trail_step": 1.5,
  "shovel_stun_chance_wood": 0.03,
  "shovel_stun_chance_stone": 0.06,
  "shovel_stun_chance_iron": 0.08,
  "shovel_stun_chance_gold": 0.12,
  "shovel_stun_chance_diamond": 0.1,
  "shovel_stun_chance_netherite": 0.12,
  "shovel_stun_seconds_wood": 1.0,
  "shovel_stun_seconds_stone": 1.25,
  "shovel_stun_seconds_iron": 1.5,
  "shovel_stun_seconds_gold": 1.75,
  "shovel_stun_seconds_diamond": 1.75,
  "shovel_stun_seconds_netherite": 2.0,
  "shovel_stun_player_factor": 0.75,
  "bonus_hit_enabled": true,
  "bonus_hit_on_players": false,
  "bonus_hit_min_camera_distance": 1.5,
  "stun_helmet_seconds_iron": 0.25,
  "stun_helmet_seconds_gold": 0.5,
  "stun_helmet_seconds_diamond": 0.33,
  "stun_helmet_seconds_netherite": 0.5,
  "stun_helmet_chance_iron": 0.95,
  "stun_helmet_chance_diamond": 0.85,
  "stun_helmet_chance_netherite": 0.7,
  "stun_helmet_netherite_no_bonus": true,
  "cool_head_speed_seconds": 3.0,
  "cool_head_speed_seconds_step": 1.5
}
```

Toute nouvelle option va dans ce fichier (pas de constante en dur pour un réglage d'équilibrage). Pas de bibliothèque de config propre à Fabric : ce format sera repris tel quel sur NeoForge. Écran de réglages en jeu via **Mod Menu** (facultatif, `client/screen/ModConfigScreen`, widgets vanilla) : y ajouter chaque nouvelle option qui a un effet.

## Architecture cible

```
src/main/java/net/melvunx/mobinvasion/
├── MobInvasion.java                 # ModInitializer : appelle les init des registres, rien d'autre
├── config/ModConfig.java            # lecture/écriture de config/mob-invasion.json
├── registry/                        # SEUL endroit où l'on enregistre des choses
│   ├── ModEntities.java             # EntityType<PortalEntity>, boss…
│   ├── ModItems.java                # portal_shard, dimensional_beacon, invocation_amulet…
│   ├── ModSounds.java / ModParticles.java
│   ├── ModResources.java            # lecteurs de données (portal_type)
│   └── ModEvents.java               # branchements sur les événements Fabric
├── portal/
│   ├── PortalEntity.java            # VRAIE entité (extends Entity, implements GeoEntity)
│   ├── PortalPhase.java             # enum OPENING, WAVE, BETWEEN_WAVES, BOSS, CLOSING
│   ├── PortalOrigin.java            # enum NATURAL, RITUAL (RITUAL ⇒ vagues à tuer + boss obligatoire)
│   ├── PortalType.java              # record + Codec ; PortalTypes charge data/*/portal_type/*.json (/reload)
│   ├── PortalActivationState.java   # PersistentState : UUID joueur → UUID portail activé
│   ├── RitualActivation.java        # conditions d'ouverture d'un portail rituel
│   ├── wave/
│   │   ├── WaveDefinition.java      # record + Codec : min/max mobs, pool pondéré, délais
│   │   ├── MobPoolEntry.java        # record (EntityType, weight) + Codec
│   │   ├── WaveController.java      # machine à états ; mode CONTINUOUS (naturel) ou KILL_ALL (rituel, suit les UUID)
│   │   └── WaveTracker.java         # rituel : mobs vivants de la vague, effet Glowing
│   ├── difficulty/
│   │   ├── InvasionDifficulty.java  # EASY, NORMAL, HARD, NIGHTMARE
│   │   └── MobEquipper.java         # armures + effets selon la difficulté
│   └── spawn/
│       ├── NaturalPortalSpawner.java # apparition naturelle la nuit (tick(world), branché sur ServerTickEvents depuis registry/)
│       ├── SurfacePositionFinder.java
│       └── CavePositionFinder.java  # poche d'air sombre sous la surface
├── item/
│   ├── InvocationAmuletItem.java    # ouvre un portail rituel (nuit, bloc solide, place libre, limite par joueur)
│   ├── RecallStoneItem.java / BoundRecallItem.java   # règle hors combat partagée (CombatCheck)
│   ├── DimensionalCompassItem.java
│   ├── NetherIgniterItem.java / DeathPortalItem.java
│   └── (portal_shard, dimensional_beacon, infernal_beacon : items simples enregistrés dans ModItems)
├── travel/                          # portails jumeaux, portail Nether temporaire, portail de point de mort
├── effect/DimensionalInstabilityEffect.java  # bloque les téléportations
├── loot/                            # drop 10 % des fragments, injection dans les loot tables vanilla (LootTableEvents)
├── boss/                            # PortalBoss, BossBond, ZombieLordEntity (provisoire)
├── reward/                          # RewardChest : coffre de récompense
├── command/InvasionCommand.java     # /invasion start <type> [difficulty], /invasion stop, /invasion list
├── datagen/                         # MobInvasionDataGenerator + providers (lang en_us/fr_fr, loot, tags)
└── client/                          # TOUT le code client, rien d'autre ici
    ├── MobInvasionClient.java       # ClientModInitializer : enregistre les renderers
    └── render/
        ├── PortalModel.java         # GeoModel : chemins déduits de l'id du portal_type (origine RITUAL ⇒ ritual_altar)
        └── PortalRenderer.java      # GeoEntityRenderer + AutoGlowingGeoLayer

src/main/resources/
├── fabric.mod.json
├── assets/mob-invasion/
│   ├── geo/portal/<type>.geo.json
│   ├── animations/portal/<type>.animation.json
│   ├── textures/entity/portal/<type>.png (+ <type>_glowmask.png)
│   ├── sounds.json, sounds/
│   └── lang/  (généré)
└── data/mob-invasion/
    ├── portal_type/<type>.json      # définition data-driven de chaque portail
    ├── recipe/invocation_amulet.json # généré par datagen
    └── loot_table/                  # coffre de récompense, drop des fragments (générés par datagen)
```

### Principe clé : un portail = un fichier JSON, pas une classe Java

Champs ajoutés le 2026-12-10 (voir `WAVES.md`) : `difficulties.easy/normal/hard.waves` (repli : `waves`), `wave_mode` (`continuous`, défaut, / `kill_all`, pillager seul ; un rituel est toujours en `kill_all`), `natural_weight` (tirage du portail naturel : 30 commun, 15 moyen, 5 rare), `guaranteed` par vague, `max` / `charged` / `mainhand` par mob. **Temporaires** : `visual_fallback` (emprunte modèle et animations d'un autre type, à la place de `animations`), boss `*_lord` de `boss/temp/`, pools de mobs vanilla, vagues communes au naturel et au rituel. Test : `/invasion start <type> [easy|normal|hard]`.

Ajouter un portail ne doit **pas** demander de nouvelle classe. On ajoute :

1. `data/mob-invasion/portal_type/<type>.json` (vagues, mobs, poids, boss, récompense)
2. `assets/mob-invasion/geo/portal/<type>.geo.json`, `animations/portal/<type>.animation.json`, `textures/entity/portal/<type>.png`
3. Les entrées de traduction dans le provider de datagen

Exemple de `portal_type` :

```json
{
  "waves": [
    { "min_mobs": 3, "max_mobs": 5,  "pool": [{ "entity": "minecraft:zombie", "weight": 100 }] },
    { "min_mobs": 5, "max_mobs": 8,  "pool": [{ "entity": "minecraft:zombie", "weight": 70 }, { "entity": "minecraft:zombie", "weight": 30, "baby": true }] },
    { "min_mobs": 8, "max_mobs": 12, "pool": [{ "entity": "minecraft:zombie", "weight": 50 }, { "entity": "minecraft:husk", "weight": 50 }] }
  ],
  "spawn_interval_ticks": 30,
  "pause_between_waves_ticks": 100,
  "ritual_pause_between_waves_ticks": 30,
  "boss": "mob-invasion:zombie_lord",
  "can_spawn_in_caves": true,
  "compass": { "head": "minecraft:textures/entity/zombie/zombie.png" },
  "particle": "minecraft:soul",
  "reward_loot_table": "mob-invasion:chests/ritual_reward"
}
```

`boss` est le boss utilisé quand il y en a un (portail rituel, ou tirage des 5 % sur un portail naturel) : sa présence dans le JSON ne veut pas dire qu'il apparaît à chaque fois.

Une classe Java spécifique n'est justifiée que pour un comportement impossible à décrire en données (ex. portail Creeper qui fait exploser le terrain) : dans ce cas, prévoir un champ `"behavior"` qui pointe vers un comportement enregistré, plutôt qu'une sous-classe de `PortalEntity`.

## Règles de code

### Côté serveur / côté client
- Toute la logique de jeu (vagues, spawn, état, boss, loot, limite par joueur) s'exécute **côté serveur** uniquement (`if (getWorld().isClient) return;`).
- Le client ne fait que **afficher** : rendu GeckoLib, particules locales, sons d'animation.
- **Aucun import `net.minecraft.client.*` ou `software.bernie.geckolib.renderer.*` hors du package `client/`.** Comme il n'y a pas de source set client séparé, rien ne vérifie ça à la compilation : un oubli fait crasher le serveur dédié. D'où `./gradlew runServer` avant chaque commit.
- Les classes de `client/` ne sont référencées que depuis `MobInvasionClient`.

### Entité portail
- État synchronisé au client via le `DataTracker` (`TrackedData` : phase, type de portail, vague courante) — jamais un champ simple lu côté client.
- État persistant via `writeCustomDataToNbt` / `readCustomDataFromNbt` : un portail doit survivre à un redémarrage du serveur (vague en cours, nombre de mobs invoqués, origine, joueur qui l'a activé).
- Ouverture, idle et fermeture sont choisies par le controller principal d'après la **phase synchronisée** (un joueur qui arrive en cours de route voit la bonne animation). Animations ponctuelles (mob qui sort, début de vague, boss) via les **animations déclenchables** GeckoLib (`triggerableAnim` + `triggerAnim` côté serveur).
- Un portail est **invulnérable et traversable** : seuls l'aube, la fin des vagues, une commande ou un objet prévu pour ça le ferment.
- **Variantes d'animation tirées au hasard** (décision validée) : quand une action a plusieurs animations, le **serveur** en choisit une avec `world.random` à chaque fois. Voir le cahier des charges ci-dessous.
- La vérification « le jour se lève » se fait dans le tick du portail lui-même, pas dans une liste globale : pas de liste statique de portails actifs.
- Fermer un portail passe toujours par une seule méthode (`beginClosing(reason)`) qui joue l'animation, libère le joueur dans `PortalActivationState` et retire l'entité à la fin de l'animation.
- Mobs invoqués : `setPersistent()`, `addCommandTag("mob-invasion.portal")` pour les reconnaître, position de spawn vérifiée (pas dans un bloc).

## Cahier des charges : intégrer le portail zombie (code fait, testé en jeu : fonctionne)

**Mise à jour du 2026-12-09 :** Melvin a testé le portail zombie en jeu, il fonctionne. Le portail, ses vagues de mobs vanilla et le boss `zombie_lord` servaient de test avant l'ajout des nouveaux zombies, qui les remplaceront. Les mentions « à vérifier en jeu » et « jamais testés » ci-dessous datent d'avant ce test.

Implémentation : variantes dans `data/mob-invasion/portal_type/zombie_portal.json`, `PortalEntity.playAction`, `client/render/`. `ritual_altar` est livré et branché (`RITUAL_ALTAR_DELIVERED = true`) : un rituel utilise l'autel si son `portal_type` déclare un bloc `ritual_animations` (mêmes cinq actions, sans suffixe `_a`/`_b`) ; sinon il garde le modèle et les animations de son type. Le serveur décide et synchronise le choix (`RITUAL_VIEW`).

**Fichiers livrés** dans `assets/mob-invasion/` (testés en jeu depuis : fonctionnent) :
- `geo/portal/zombie_portal.geo.json` (39 os, 30 cubes) ;
- `animations/portal/zombie_portal.animation.json` ;
- `textures/entity/portal/zombie_portal.png` : feuille animée 128×1024 (8 images de 128×128, `.png.mcmeta`) ;
- `textures/entity/portal/zombie_portal_glowmask.png` (+ `.mcmeta`).

Ne pas modifier ces fichiers à la main : la source est `Documents\projet-blockbench\mob_Invasion\portals\zombie_portal\zombie_portal.bbmodel`.

**Animations** (préfixe `animation.zombie_portal.`) :

| Action | Variantes et durées en ticks | Controller | Moment clé |
|---|---|---|---|
| `idle` | `idle` 80 (boucle) | principal | |
| `open` | `open_a` 60 (pierre par pierre), `open_b` 50 (spirale) | principal | finit sur la première image de `idle` |
| `close` | `close_a` 56 (pierre par pierre), `close_b` 44 (spirale) | principal | le vortex disparaît en dernier |
| `emit` | `emit_a` 16, `emit_b` 16 | déclenchable | faire apparaître le mob au tick 6 |
| `wave_start` | `wave_start_a` 40 (pics aux ticks 7 et 23), `wave_start_b` 50 (pic au tick 28) | déclenchable | premier mob après la fin |
| `boss_emerge` | `boss_emerge` 80 | déclenchable | faire apparaître le boss au tick 50, fermer après la fin |

**À faire dans le code**
1. **Tirage des variantes côté serveur.** `PortalEntity` demande aujourd'hui `…open`, `…close`, `…emit` et `…wave_start`, qui n'existent pas sans suffixe.
   - `open` / `close` : stocker la variante tirée dans un `TrackedData` (même animation pour tous les joueurs) et en NBT.
   - `emit` / `wave_start` : enregistrer une `triggerableAnim` par variante, puis `triggerAnim` sur celle tirée.
2. **Durées.** Remplacer `OPENING_TICKS` (60) et `CLOSING_TICKS` (40) par la durée de la variante tirée. La liste des variantes (nom, durée, moment clé) va dans le JSON du portail : le serveur ne lit pas les fichiers d'animation, et les autres portails (dont `ritual_altar`) n'auront pas forcément les mêmes.
3. **Chevauchements.** Un `emit` encore en cours masquerait le début de `close` (portail naturel : fermeture au dernier mob) : attendre sa fin ou arrêter le controller déclenchable. Prévoir une courte transition (quelques ticks) pour éviter les sauts entre `idle` et les autres animations.
4. **Rendu** (`client/`) : `PortalModel` (chemins ci-dessus) et `PortalRenderer` avec `AutoGlowingGeoLayer`, sans masquage des faces arrière (le vortex et les chairs sont des plans à une seule face).
5. **Orientation.** La face avant du modèle est au nord. `GeoEntityRenderer` n'applique pas le yaw d'une entité non vivante (à vérifier) : tourner le rendu selon le yaw et orienter le portail vers le joueur à l'apparition.
6. **Taille.** Modèle au repos : environ 4,7 blocs de large avec les racines (3,5 pour l'arche), 3,7 de haut, 1,5 de profondeur. Hitbox conseillée `3.5 × 3.75`. `boss_emerge` agrandit et écarte le modèle : élargir la boîte de visibilité pour qu'il ne disparaisse pas au bord de l'écran.
7. **Ritual.** Les fichiers `ritual_altar` n'existent pas encore : prévoir un repli pour ne pas faire planter le rendu d'un portail rituel.

**À vérifier en jeu** : texture animée et glowmask animé, faces des pierres (UV), interpolation `catmullrom`, apparition des pierres par changement d'échelle, sens des mouvements.

### Général
- Aléatoire : `world.random` / `net.minecraft.util.math.random.Random`, jamais `Math.random()` ni `java.util.Random`.
- Pas de nombre magique : les durées vont dans le JSON du portail, les réglages d'équilibrage dans `ModConfig`, le reste dans une constante nommée (`TICKS_PER_SECOND = 20`).
- Pas de texte en dur dans le code : `Text.translatable("message.mob-invasion.…")` + entrée dans le provider de lang (`en_us` et `fr_fr`).
- Pas de codes couleur `§` : utiliser `Formatting` / `Style`.
- Pas de mixin sans nécessité réelle. Supprimer les mixins d'exemple du template.
- Noms de classes, méthodes et variables en anglais ; commentaires et Javadoc en français acceptés.

### Préparer le portage NeoForge
- Le portage se fera avec **Architectury** (Architectury Loom accepte les mappings Yarn, ce qui évite de renommer tout le code).
- Les appels à l'API Fabric (`Registry.register`, `ServerTickEvents`, `CommandRegistrationCallback`, `FabricDefaultAttributeRegistry`, renderers…) restent confinés à `registry/`, aux entrypoints et à `client/MobInvasionClient`.
- Le reste (`portal/`, `wave/`, `difficulty/`, `reward/`, `config/`) n'importe que du Minecraft vanilla + GeckoLib : il ira tel quel dans le module commun.

## Cahier des charges : items (à implémenter par la session de code)

État au 2026-12-05 : **livrées : les textures animées de `portal_shard` et `invocation_amulet`** (`textures/item/<id>.png` + `.mcmeta`, validées) ; `runDatagen` fait et **vérifié en jeu**. **Livrée, à coder : la balise `dimensional_beacon` en 3D** (voir ci-dessous). Les durées et noms d'os des modèles 3D sont ajoutés ici à leur livraison. Sources : `Documents\projet-blockbench\mob_Invasion\items\`.

| Item | Rendu | Particularités |
|---|---|---|
| `portal_shard` | 2D animé | **livré** ; remplace la texture provisoire `echo_shard` ; feuille 16×192 + `.png.mcmeta` |
| `invocation_amulet` | 2D animé | remplace la texture provisoire `totem_of_undying` ; feuille 16×384 + `.mcmeta`, **livré**. Variantes `invocation_amulet_<type>` (zombie, skeleton, creeper, drowned, nether, enderman) prêtes pour l'« accord de l'amulette » (règles à définir, ne pas coder ; violet = non accordée) |
| Boussole dimensionnelle (`dimensional_compass`) | 2D | voir « Boussole dimensionnelle » ci-dessous ; **codée, à vérifier en jeu** |
| Pierre de rappel (`recall_stone`, id validé) | 2D animé | **livrée et codée** (`RecallStoneItem`, pile de 16) ; feuille 16×288 + `.mcmeta` |
| Rappel lié (`bound_recall`, id validé) | **3D** | **codé** (`BoundRecallItem`, `travel/LinkedPortalEntity`) avec modèle 3D statique livré et branché (`BoundRecallItem` est un `GeoItem` sans animation, `client/render/BoundRecallRenderer` + `ItemGeoModel` partagé avec les balises ; **à vérifier en jeu**) ; portail jaune livré et branché (`TemporaryPortalEntity` / `TemporaryPortalRenderer`, partagés avec le portail violet de l'Allumeur, dont l'entité `nether_igniter_portal` existe sans traversée) ; à vérifier en jeu. Les fragments se chargent en cliquant avec un fragment sur l'objet dans l'inventaire (capacité 16, durabilité 300) |
| Lanterne dimensionnelle, portail de point de mort | **3D** (outils) | GeckoLib ou non : à définir |
| `dimensional_beacon` | **3D GeckoLib** | cube qui lévite ; **livrée et codée** |
| `infernal_beacon` | **3D GeckoLib** | même famille que la balise dimensionnelle |
| Allumeur du Nether | **3D** (GeckoLib s'il est animé) | animations à définir |
| Brise-portail, Fendeuse | à définir | |

**Boussole dimensionnelle** (**design validé, en 32×32** ; **codée le 2026-12-05, à vérifier en jeu** (`item/compass/`, `client/compass/`). Recette validée le 2026-12-15)
- Boussole ronde ; **éteinte** sans cible (pas de rotation folle : aucune énergie à capter).
- Aiguille **violette** pour les portails d'invasion, **jaune** pour les portails jumeaux, **cyan** pour les portails rituels. 32 directions par couleur : `00` = vers le haut, puis sens horaire par pas de 11,25° (convention différente de la boussole vanilla). **Textures en 32×32** (cadran 16×16 agrandi, aiguilles centrées).
- Fichiers livrés : `textures/item/dimensional_compass.png` (éteinte), `dimensional_compass_{invasion,twin,ritual}_{00..31}.png` (96 fichiers), et sept cartouches 24×16 dans `textures/gui/` : `compass_invasion`, `compass_invasion_dark_head`, `compass_invasion_mixed`, `compass_invasion_off`, `compass_ritual`, `compass_twin`, `compass_twin_off`. Les modèles d'item (choix de l'aiguille par prédicat) sont à générer par la session de code. Les portails jumeaux n'étant pas codés, prévoir seulement leur place.
- Cartouches : jumeaux = deux portails à vortex jaune ; invasion = **tête du mob selon le type du portail détecté** en (3, 4) + portail violet ; fond spécial `compass_invasion_dark_head` pour une tête sombre (enderman) ; `compass_invasion_mixed` (point d'interrogation) pour un portail mixte, sans révéler les mobs.
- La tête n'est pas copiée dans le mod : le client la dessine depuis la texture vanilla (région 8×8 en u=8, v=8, plus une surcouche pour drowned et enderman). Texture, surcouche, fond et caractère mixte viennent des données du `portal_type` (pas de liste en dur) et doivent parvenir au client.
- La boussole détecte aussi les **portails rituels** : cartouche cyan `compass_ritual` où le client dessine la **tête du joueur invocateur** (skin, couche chapeau comprise) en (3, 4) ; skin par défaut si le joueur est hors ligne. L'UUID de l'invocateur doit parvenir au client.
- Décisions validées : cartouche grisée sans cible ; message court (et son) au changement de mode ; cartouche affichée **boussole en main seulement** ; les rituels **de tous les joueurs** sont détectés.
- Implémentation : le serveur envoie la cible au joueur (paquet `compass_targets`, toutes les 10 ticks si changement) ; les portails de sa dimension sont connus **même hors des chunks chargés**, grâce à `portal/PortalRegistryState` (annuaire persistant : position, type, invocateur, jour d'ouverture ; inscrit au premier tick du portail, retiré à la fermeture ou à la destruction). Un portail d'une nuit passée ou d'un jour en cours n'est plus montré. Portée limitée par `compass_max_range` (`0` = illimitée). Une boussole au sol, dans un cadre ou tenue par un autre reste éteinte. L'icône d'un type vient du champ `compass` de son JSON (`head`, `overlay`, `texture_height`, `dark`, `mixed`).

**Items 2D** : la texture arrive dans `assets/mob-invasion/textures/item/<id>.png` (+ `.png.mcmeta` si animée). Pour un item déjà déclaré dans `ModModelProvider`, aucun code : relancer `./gradlew runDatagen`. Pour un nouvel item, l'ajouter à `ModModelProvider`.

**Items 3D GeckoLib** (à faire à la livraison de la première balise)

Fichiers livrés dans `assets/mob-invasion/` :
- `geo/item/<id>.geo.json`
- `animations/item/<id>.animation.json` : au minimum `animation.<id>.idle` (boucle, lévitation)
- `textures/item/<id>.png` (+ `<id>_glowmask.png`)
- `models/item/<id>.json` : `"parent": "builtin/entity"` et réglages d'affichage (fichier écrit à la main, hors datagen)

À faire dans le code :
1. **Retirer l'item 3D de `ModModelProvider`.** Sinon le datagen voit `textures/item/<id>.png`, génère un modèle plat avec la texture UV et entre en conflit avec le modèle livré. Vérifier que l'ancien fichier de `src/main/generated/` a disparu.
2. Classe d'item implémentant `GeoItem`, avec un controller qui joue `idle` en boucle, y compris dans l'inventaire.
3. Renderer (`GeoItemRenderer` + modèle, `AutoGlowingGeoLayer` pour le glowmask) dans `client/` uniquement. La classe d'item ne doit importer aucune classe client : le fournisseur de rendu de `createGeoRenderer` est rempli depuis `MobInvasionClient` (API à vérifier dans GeckoLib 4.9.6).
4. Un seul code pour toutes les balises : chemins déduits de l'id de l'item, pas une classe par balise.
5. Tester avec `runClient` (inventaire, première et troisième personne, item au sol, cadre) et `runServer`.

**`dimensional_beacon`** (**livrée et codée le 2026-12-05, à vérifier en jeu** : `BeaconItem`, `client/render/Beacon*`, `client/BeaconSignalDetector`) : concept « cube éclaté ». Source : `Documents\projet-blockbench\mob_Invasion\items\beacons\dimensional_beacon\`. Ne pas modifier les fichiers livrés à la main.

- Dans le mod : `geo/item/dimensional_beacon.geo.json` (12 os, 25 cubes), `animations/item/dimensional_beacon.animation.json`, `textures/item/dimensional_beacon.png` et `dimensional_beacon_glowmask.png` (32×32, non animées).
- `models/item/dimensional_beacon.json` : copie du fichier source (réglages d'affichage validés dans Blockbench) ; l'item n'est plus dans `ModModelProvider`.
- Os : `root` > `float` > `core` et `shell` > huit `corner_{top,bottom}_{nw,ne,sw,se}`. Le modèle est **centré sur y=0** (voulu : `GeoItemRenderer` place cette origine au centre de l'item).

| Animation (`animation.dimensional_beacon.`) | Durée (boucle) | Quand |
|---|---|---|
| `idle` | 160 ticks | par défaut, inventaire compris |
| `interference` | 60 ticks | portail d'invasion ou rituel à portée |
| `interference_open` | 60 ticks | portail d'invasion ou rituel tout près (la balise s'ouvre) |
| `interference_calm` | 80 ticks | portail jumeau **actif** à portée (résonance) ; rien quand il est fermé la nuit |

**Paliers (validés)** : distance entre le joueur et le portail le plus proche.
- plus de 10 blocs : `idle` ;
- de 4 à 10 blocs : `interference` (ou `interference_calm` pour un jumeau, jusqu'au contact) ;
- moins de 4 blocs, invasion ou rituel : `interference_open`.
- Les deux distances vont dans `ModConfig` (noms proposés : `beacon_interference_radius` = 10, `beacon_interference_open_radius` = 4), avec Mod Menu et README.
- Propositions : un portail d'invasion l'emporte sur un jumeau ; marge d'environ 1 bloc autour des seuils pour éviter le clignotement ; transition du controller d'environ 10 ticks (c'est elle qui donne l'ouverture progressive).
- **Ne pas faire varier la vitesse d'animation en continu avec la distance** : dans GeckoLib 4.9.6, `AnimationController.adjustTick` calcule vitesse × (tick − offset), l'animation sauterait. L'intensification passe par les paliers.
- Détection côté client (recherche de l'entité portail proche). Proposition simple : mesurer depuis le joueur local. À vérifier : sans identifiant d'instance GeckoLib, toutes les balises partagent le même état d'animation. Les portails jumeaux n'étant pas codés, prévoir seulement leur place.
- `interference_open` dépasse d'environ 3 px de la case d'inventaire : **accepté**.

**À vérifier en jeu** : hauteur et taille dans chaque contexte (inventaire, mains, sol, cadre, tête), glowmask, easing, coins qui s'écartent bien en diagonale, sens de rotation, transitions entre paliers.

**Outil 3D sans animation** : simple `models/item/<id>.json` exporté de Blockbench, sans code de rendu ; seul le point 1 s'applique.

## Sons (session dédiée, plus tard)

Melvin consacrera une session aux sons des portails, des items, etc. **Rien à produire ni à coder avant.**

Idée notée pour la balise dimensionnelle : un grésillement irrégulier pendant `interference` et `interference_open`, un bourdonnement régulier pendant `interference_calm`, pour percevoir le portail sans regarder l'objet.

## Cahier des charges : boss et créatures de l'Entre-Monde (session de modélisation, plus tard)

Destiné à une session dédiée à la modélisation. **Rien ici n'est à coder ni à modéliser sans demande.** Hormis l'histoire (section « Histoire »), tout ce qui suit est une **proposition à discuter** avec Melvin.

### Boss final : la chimère parasitée

Validé comme idée : après les boss zombie, squelette, creeper et enderman, un boss final qui pourrait mélanger les quatre, contrôlé par les parasites.

Proposition : **un hôte à la silhouette claire** (reconnaissable en ombre chinoise, pas quatre mobs collés), où le parasite active un pouvoir par phase.

| Phase | Partie activée | Pouvoir | Animations à prévoir |
|---|---|---|---|
| 1 | chair de zombie | régénération, invocations | `summon`, `regenerate` |
| 2 | os de squelette | tirs à distance | `shoot` |
| 3 | noyau de creeper | explosions | `charge`, `explode` |
| 4 | membres d'enderman | téléportation | `teleport_out`, `teleport_in` |
| 5 | le parasite sort de l'hôte | vraie phase finale (forme à concevoir) | `emerge`, attaques à définir |

Animations communes : `spawn`, `idle`, `walk`, `attack`, `phase_change`, `death`. Prévoir un os par partie activable et des textures ou glowmasks qui montrent la phase en cours.

### Écosystème natif

*Historique : les natifs retenus sont ceux du board Écosystème (voir `MOB.md`). Les créatures ci-dessous sont des propositions antérieures.*

| Créature | Rôle | Idée visuelle à explorer |
|---|---|---|
| Larve parasite | transforme un mob de l'Overworld en hôte | petite, rapide, vrilles |
| Brouteur | passif, mange la biomasse ; trace de l'ancien équilibre du monde | massif et lent |
| Prédateur de parasites | allié possible du joueur | silhouette opposée à celle des parasites |

### Cadre technique et artistique

- GeckoLib 4.x, format « GeckoLib Animated Model », animations `animation.<mob>.<action>`.
- Rangement : `Documents\projet-blockbench\mob_Invasion\dimension\{bosses,mobs}\<mob>\`.
- Code visuel commun avec les items : **métal = technologie des exilés**, **vrilles et biomasse verte = parasites** (palette dans `items\_palette\`).
- Questions ouvertes : les quatre souverains sont-ils les boss des portails (`zombie_lord`…) ou des boss distincts de la dimension ? Quelle forme a le parasite seul ?

## Checklists

**Nouveau portail**
- [ ] `data/mob-invasion/portal_type/<type>.json` (dont `boss` et `can_spawn_in_caves`)
- [ ] Modèle Blockbench exporté : `geo/portal/<type>.geo.json`, `animations/portal/<type>.animation.json`
- [ ] Animations présentes : `idle` (boucle), `open`, `close`, `emit` (un mob sort), `wave_start`, `boss_emerge`
- [ ] Le boss a une animation `vanish` (disparition au lever du jour)
- [ ] Texture + glowmask
- [ ] Traductions (nom du portail, messages)
- [ ] Testé en solo (`runClient`) et sur serveur dédié (`runServer`), de nuit, en surface et en grotte

**Nouvelle option de config** : champ dans `ModConfig` avec valeur par défaut, validation, mention dans le README.

**Nouvelle entité / item / bloc** : enregistrement dans `registry/`, traduction, modèle/texture, loot table si besoin, `runDatagen`.

## Git

**Référence : `~\home\melvunx\.claude\rules\git.md`**. Ce fichier contient toutes les règles Git du projet (branches, commits, etc.). Le lire et le suivre ; ne pas les redéfinir ici. En cas de divergence avec les lignes ci-dessous, c'est `git.md` qui fait foi : signaler la divergence à Melvin.

Rappel minimal, déjà présent avant `git.md` :

- Branche par fonctionnalité : `feature/<nom>`, `fix/<nom>`.
- Messages au format Conventional Commits : `feat(portal): add wave controller`, `fix(render): …`, `docs: …`.
- Ne jamais committer `run/`, `build/`, `.gradle/`.

## Statut

Refonte complète à partir d'un template Fabric neuf. L'ancien code (`melvunx.mobinvasion.net`, mappings Mojang) sert uniquement de référence : ne pas le copier tel quel.
