# Mob Invasion !

**Mod Minecraft Fabric — Portails d'invasion interdimensionnels — 1.21.1**

> La nuit, des portails s'ouvrent et déversent des vagues de monstres. Défendez-vous… ou ouvrez-en un vous-même pour affronter son boss.

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A) ![Loader](https://img.shields.io/badge/Loader-Fabric-DBD0B4) ![Java](https://img.shields.io/badge/Java-21-orange) ![Licence](https://img.shields.io/badge/Licence-MIT-blue) ![Statut](https://img.shields.io/badge/Statut-en%20d%C3%A9veloppement-yellow)

> ⚠️ **Refonte en cours.** Le mod est réécrit de zéro. Ce README décrit le design visé : les fonctionnalités sont implémentées au fil de la [roadmap](#5-roadmap).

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

Un style proche du Minecraft vanilla, avec des objets **futuristes et spatiaux**. Les outils et les balises sont en 3D.

---

## 2. Les portails d'invasion

### Portail naturel

- Apparaît **uniquement la nuit**, **rarement**, près d'un joueur, en surface ou **dans les grottes** (option).
- Invoque plusieurs vagues de mobs ; la vague suivante arrive dès que tous les mobs de la précédente sont sortis.
- **5 %** de chance (réglable, désactivable) qu'un boss apparaisse à la fin.
- Le portail **disparaît** quand le dernier mob est invoqué, ou **au lever du jour**.
- Les mobs invoqués restent dans le monde et brûlent au soleil comme les mobs vanilla.

### Portail rituel

Inspiré des invocations de boss des RPG, il est ouvert volontairement par le joueur avec une **amulette d'invocation**.

1. **Activation** : clic droit avec l'amulette, la nuit, sur un bloc solide.
2. **Vagues** : il faut **tuer tous les mobs** d'une vague pour que la suivante apparaisse.
3. **Boss** : après la dernière vague, un boss surgit et le portail se ferme.
4. **Victoire** : un coffre de récompense apparaît, avec une petite chance de contenir une balise dimensionnelle.

Règles :

- Un joueur ne peut avoir **qu'une seule invasion rituelle à la fois**, boss compris.
- **Aube avant le boss** : le portail se ferme et lâche **1 fragment de portail**.
- **Aube pendant le combat** : le boss disparaît dans une animation, sans butin.

### Portails jumeaux

- Paire de portails reliés qui apparaît **de jour**, rarement, et relie deux points distants de **500 à 1 000 blocs** dans des biomes différents.
- Ils restent **3 jours Minecraft**, sont fermés la nuit, puis disparaissent.

---

## 3. Objets et ressources

| Objet | Rôle |
|---|---|
| **Fragment de portail** | Ressource rare : 10 % de chance sur chaque mob de portail, coffres de donjons. |
| **Balise dimensionnelle** | Objet rare : coffres de structures (trial chambers, ancient city, bastion), boss de portail naturel, coffre de récompense, Wandering Trader. |
| **Amulette d'invocation** | Ouvre un portail rituel. 6 fragments + 1 balise + 2 pépites d'or. |
| **Pierre de rappel** | Retour au point de spawn, usage unique, inutilisable en combat. |
| **Rappel lié** | Téléportation vers une position enregistrée, carburant : fragments. Inutilisable en combat. |
| **Boussole dimensionnelle** | Pointe vers le portail jumeau actif et le portail d'invasion le plus proches. |
| **Allumeur du Nether** | Ouvre un portail temporaire aller simple entre l'Overworld et le Nether, sans obsidienne. Durabilité, recharge de 60 s. |
| **Portail de point de mort** | Ramène à l'endroit de la mort (dans les 10 min qui suivent). Provoque ensuite 10 min d'*Instabilité dimensionnelle* (aucune téléportation possible). |
| **Stabilisateur** | Bloc qui empêche les portails naturels autour de la base. Interface avec un emplacement de fragments (carburant) et un emplacement de livre enchanté. |

**Enchantement *Efficacité dimensionnelle*** (I à III) :

- **Allumeur du Nether** : −10 s de recharge par niveau.
- **Stabilisateur** : 10 / 20 / 30 % de chance de ne pas consommer de fragment.

D'autres objets sont prévus : Lanterne dimensionnelle, Brise-portail, arme « Fendeuse », amulettes accordées et corrompues, gabarit de forge « Dimensionnel »…

> Les recettes de fabrication sont encore provisoires.

---

## 4. Configuration

Le fichier `config/mob-invasion.json` est créé au premier lancement du serveur. Avec [Mod Menu](https://modrinth.com/mod/modmenu) (facultatif), les principaux réglages se modifient aussi en jeu :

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
| `stabilizer_radius` | `64` | Rayon de protection du Stabilisateur. |
| `stabilizer_fuel_interval_minutes` | `10` | Intervalle de consommation d'un fragment par le Stabilisateur. |
| `compass_max_range` | `1000` | Distance (en blocs) au-delà de laquelle la boussole dimensionnelle ignore les portails ; `0` = illimitée. Les portails des chunks non chargés sont connus. |
| `instability_milk_divisor` | `3` | Boire du lait divise l'instabilité dimensionnelle restante par cette valeur (`1` = le lait ne change rien). |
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
| 1 | Portail 3D (MVP) : entité GeckoLib, animations, sauvegarde, commandes | ⏳ |
| 2 | Vagues data-driven (JSON), boss bar, apparition naturelle | ⏳ |
| 3 | Difficulté : Facile → Cauchemar, armures et effets de potion | ⏳ |
| 4 | Portail rituel, boss, récompenses, fragments et balises | ⏳ |
| 5 | Nouveaux portails : Squelette, Creeper, Drowned, Nether, Enderman, grottes | ⏳ |
| — | Objets dimensionnels et portails jumeaux | ⏳ |
| 6 | Polish et v1.0 : traductions, tests, équilibrage, publication | ⏳ |
| 7 | Portage NeoForge 1.21.1 (Architectury) | ⏳ |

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
| Animations | GeckoLib 4 (modèles Blockbench) |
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
