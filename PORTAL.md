# PORTAL.md — Portails de Mob Invasion !

> **Rappel permanent.** Aucune mécanique d'invasion à long terme sans demande explicite. Le futur mode invasion (style Fungal Infection: Spore) est une **note de vision**, jamais une tâche. L'emprise des parasites reste locale à l'Entre-Monde.

Cible technique : Fabric 1.21.1, mappings **Yarn** (validé), GeckoLib 4.9.6, package `net.melvunx.mobinvasion`, namespace `mob-invasion`. Source de vérité : Modboard v2 (phases validées 0 à 7). Légende : **fait** / **à faire**. Les phases sont celles du Modboard (0 fondations, 1 portail zombie et objets de base, 2 autres portails et troupes D et C, 3 lieutenants et rituel, 4 dimension, 5 parasites, 6 souverains et boss, 7 faune, flore, équilibrage).

## Sommaire

1. [Règles communes](#1-règles-communes)
2. [Tableau d'état](#2-tableau-détat)
3. [Zombies — portail zombie (fait) et Drowned](#3-zombies)
4. [Squelettes — portail squelette](#4-squelettes)
5. [Creepers — portail creeper](#5-creepers)
6. [Endermen — portail enderman](#6-endermen)
7. [Nether — portail des frères](#7-nether)
8. [Parasites — portail corrompu](#8-parasites)
9. [Portails transverses : rituel et retour vers l'Entre-Monde](#9-portails-transverses)
10. [Faune et flore de l'Entre-Monde](#10-faune-et-flore-de-lentre-monde)
11. [Points incertains](#11-points-incertains)

---

## 1. Règles communes

- **PortalType data-driven** : chaque portail est une définition de données (cadre, pool de mobs par grade, vagues, biomes, danger). Le portail zombie existe déjà : aligner le format des autres sur son implémentation, ne pas le refondre.
- **Placement** : tous les portails de mobs apparaissent **n'importe où dans le monde**, sauf le **portail de la faction des frères** (Nether), limité aux biomes **désert, badlands, montagne et enneigés** (validé).
- **Propriétaire du portail Nether** : la faction des frères (validé), pas Ossyra ou Ignar seuls.
- **À définir à la création de chaque portail** (comme pour le zombie) : cadre, danger, parade, vague. Les cases « à définir » ci-dessous ne sont **pas** à inventer avant ce moment.
- **Fragment de portail** : les mobs de portail D à S ont 10 % de lâcher un fragment ; le portail lui-même n'en lâche pas. Les creepers A (25 à 35 %), Pyrrax (60 %) et Ossignar (×1 à 2) en ajoutent. Les mobs de l'Entre-Monde n'en lâchent pas. Voir `ITEM.md`.
- **Tirage de lieutenant (portail rituel)** : un lieutenant A tiré au hasard, **60 % courant / 30 % rare / 10 % très rare** (le lore prime sur l'ancien « boss garanti »). Les souverains S attendent dans l'Entre-Monde.
- **Portail corrompu** : n'importe quel exilé en sort avec du vert parasite (un B, C ou D seulement dans ce cas) ; il ne compte plus parmi sa faction d'origine.
- **Nom réservé** : « Portails jumeaux » reste le nom de l'**objet** ; l'événement vers l'Entre-Monde s'appelle « les portails de l'Entre-Monde ».
- **Coffre de test** pour les fragments : validé (table de butin de coffre à définir).

## 2. Tableau d'état

| Portail | Id proposé | Cadre | Biomes d'apparition | Danger et vague | Parade | État | Phase |
|---|---|---|---|---|---|---|---|
| Zombie | `mob-invasion:zombie_portal` (id existant, testé en jeu : fonctionne) | déjà codé | déjà codé | troupes zombies | à décrire | **fait** (reste : parades, variantes, vagues) | 1 |
| Squelette | `mob-invasion:skeleton_portal` | à définir | partout | Arpenteur, Givreur, tourelles | viser les réservoirs, tuer le Relayeur | à faire | 2 |
| Creeper | `mob-invasion:creeper_portal` | à définir | partout | explosions, réacteurs | voir board Creepers | à faire | 2 |
| Drowned | `mob-invasion:drowned_portal` | à définir | partout | Plongeur, eau, vortex | à définir | à faire | 2 |
| Nether (frères) | `mob-invasion:nether_portal` | à définir | désert, badlands, montagne, enneigés | lave, herses, soufflet | herse de dos, eau contre braises | à faire | 2 |
| Enderman | `mob-invasion:enderman_portal` | à définir | partout | téléportations forcées | Pierre ancrée | à faire | 2 |
| Corrompu | `mob-invasion:corrupted_portal` | cadre teinté de vert | partout | exilés verts | Brise-portail, froid | à faire | 3 |
| Rituel | `mob-invasion:ritual_portal` | cadre + amulette | où le joueur le construit | un lieutenant 60/30/10 | préparer l'arène | à faire | 3 |
| Vers l'Entre-Monde | `mob-invasion:between_worlds_portal` | à définir | arrival_temple (côté arrivée) | événement « portails de l'Entre-Monde » | Pierre de rappel | à faire | 4 |
| Portails des frères (Foyer) | `mob-invasion:brothers_hearth` | structure, voir `BLOCK.md` | brothers_depths | combat Ignar puis Ossignar | — | à faire | 6 |

---

## 3. Zombies

**Faction** : horde de Morvak (S). Ouvriers de carrière et de chantier, exilés pour l'ambition de Morvak.

### 3.1 Portail zombie — **déjà codé et fonctionnel**

Ne décrire et ne coder que ce qui reste :

| Reste à faire | Détail | Phase |
|---|---|---|
| Parades | à reporter depuis le board Zombies (non transcrit au Modboard) | 1 |
| Variantes | variante corrompue (voir §8) | 3 |
| Vagues | vagues dès la nuit 3 pour les D ; vagues avancées pour les B ; contenu exact à reporter du board Zombies | 1 à 3 |
| Pool de mobs | D : Rebut, Cloporte (en grappes) ; C : Pelleteur ; B : Garde-porte, Sonneur ; lieutenants au rituel seulement | 2 à 3 |

Butin et équipements : voir `ITEM.md` §Zombies et `MOB.md`.

### 3.2 Portail Drowned (rattaché à la faction zombie)

- Le **Plongeur** (casque à hublot, tuyaux d'air) fait le lien avec l'eau ; son tuyau aspire le joueur vers le vortex. Le Casque de plongée résiste à l'aspiration.
- Cadre, danger, parade, vague : **à définir à la création**. État : à faire, phase 2.

---

## 4. Squelettes

**Faction** : les Rallumés (ex-Veilleurs de Cendre) d'Ossyra, squelettes et piglins forgerons du Nether, libres, sans greffe.

| Élément | Contenu |
|---|---|
| Id | `mob-invasion:skeleton_portal` |
| Cadre | à définir |
| Biomes | partout dans le monde |
| Pool | D : Cadet, Ramasseur ; C : Arpenteur, Givreur ; B : Rempart, Relayeur ; lieutenants au rituel : Guetteur, Scribe, Ossuaire |
| Danger | Arpenteur (mortier en cloche), Givreur (cône de givre), tourelles d'os de l'Ossuaire, flèches de relais à effets |
| Parade | viser les réservoirs, tuer le **Relayeur** en premier |
| Vague | à définir |
| Entités annexes | tourelles d'os, colonnes d'os des portails : entités séparées |
| Lien Entre-Monde | Second Foyer (`between_worlds:second_home`) |
| État / phase | à faire / 2 |

Note lore : les troupes d'Ossyra voient le joueur comme une menace mais sont aussi éclaireuses des parasites (le froid les repousse, le feu les blesse plus).

## 5. Creepers

**Faction** : les démolisseurs de Pyrrax.

| Élément | Contenu |
|---|---|
| Id | `mob-invasion:creeper_portal` |
| Cadre | à définir (orange fusion dans le verre et le métal) |
| Biomes | partout |
| Pool | D : Pétard, Lampion ; C : Colleur, Semeur ; B : Bastion, Bobineur ; lieutenants : Artificier, Sapeur, Réacteur |
| Danger | explosions, réacteurs (blast, vent de soupape), charges collantes, traînée de poudre |
| Parade | voir board Creepers |
| Vague | à définir |
| Règle | le D qui explose seul ne laisse rien : le tuer avant la mèche |
| État / phase | à faire / 2 |

## 6. Endermen

**Faction** : les Portiers de Vaëth (nom validé).

| Élément | Contenu |
|---|---|
| Id | `mob-invasion:enderman_portal` |
| Cadre | à définir (obsidienne noire, éclats pâles, cyan) |
| Biomes | partout |
| Pool | D : Tesson, Fretin (essaim) ; C : Déménageur, Échangeur ; B : Garde-cadre, Phare ; lieutenants : Passeur 60 %, Voleur 30 %, Miroir 10 % |
| Danger | téléportations forcées (Voleur, Échangeur, Vaëth) |
| Parade | **Pierre ancrée** (forgée avec l'Ancre du vide) |
| Règle | tous les endermen D à S sont agressifs en permanence (validé) |
| Vague | à définir |
| État / phase | à faire / 2 |

Proposé (jaune au Modboard, validé par défaut) : seuls les D (0 à 1) et C lâchent encore une Perle d'Ender ; seul le Déménageur prend des blocs.

## 7. Nether

**Faction** : les Rallumés d'Ignar. Portail ouvert par la **faction des frères** (validé).

| Élément | Contenu |
|---|---|
| Id | `mob-invasion:nether_portal` |
| Cadre | à définir (blackstone, basalte, braise) |
| Biomes | **désert, badlands, montagne, enneigés uniquement** |
| Pool | D : Brandonnier, Chauffeur ; C : Fondeur, Briseur ; B : Bastionnaire, Souffleur ; lieutenants : Gardien (courant), Braisière (rare), Forgeron déchu (très rare) |
| Danger | lave, herses, soufflet |
| Parade | briser la herse de dos, tuer le Souffleur en premier, eau contre l'anneau de braises de la Braisière |
| Vague | à définir |
| Entités annexes | gouttes de lave, herses, Foyer des frères (entités / structure séparées) |
| État / phase | à faire / 2 |

**Foyer des frères et Ossignar (phase 6).** Le joueur active le boss optionnel avec une insigne de chaque frère (os-relais d'Ossyra, braise-sceau d'Ignar) posée dans les deux logements du Foyer (`brothers_depths`), allumé par l'Amulette d'invocation (consommée). Phase 1 : Ignar au corps à corps, Ossyra en soutien. Phase 2 : fusion sous 50 % de vie d'Ignar. Les armes de boss ne tombent qu'une fois par joueur ; le Foyer se rallume avec de nouvelles insignes. Barrière de flammes d'âme autour d'Ossyra tant qu'Ignar > 50 % (proposé).

## 8. Parasites

Les parasites n'ont **pas de portail propre** et pas de grades D à S.

- **Portail corrompu** : cadre teinté de vert, n'importe où ; il fait sortir des exilés « verts » (greffés), qui quittent leur faction. Parade : Brise-portail, froid. Phase 3.
- **Reine-ruche (A+)** : seule lieutenante de l'Hôte, **exclue du tirage 60/30/10** ; elle apparaît seule.
- **Le Nid** (`between_worlds:the_nest`) : arène de l'Hôte (S+), accessible depuis la dimension, pas par un portail de mob. Phase 5.
- Aucune mécanique d'invasion au-delà de l'Entre-Monde.

## 9. Portails transverses

- **Portail rituel** : cadre + Amulette d'invocation, construit par le joueur ; tire un lieutenant A (60/30/10). Phase 3.
- **Vers l'Entre-Monde** : portails de l'Entre-Monde, arrivée à `between_worlds:arrival_temple` (donjon type stronghold). Retour par la **Pierre de rappel**. Phase 4.
- **Stabilisateur** (stabilise un portail ouvert) et **Brise-portail** (ferme ou détruit un portail) : voir `ITEM.md`.

## 10. Faune et flore de l'Entre-Monde

Aucun portail : les natifs (Veilleur, Glaneur, Porteur, Tisseur, Peuple des Braises) vivent dans la dimension. Le Peuple des Braises est hostile aux parasites et neutre envers le joueur. Aucune exigence de PortalType. Le détail des biomes est dans `BLOCK.md` et `MOB.md`. Phase 7.

## 11. Points incertains

1. Id et chemin exacts du portail zombie existant : à lire dans le code avant d'aligner les autres.
2. Cadre, danger, parade et vague de tous les portails non zombie : volontairement non définis.
3. Taux 60/30/10 exacts pour les squelettes et les creepers : l'ordre courant/rare/très rare n'est pas transcrit au Modboard (seuls zombies, endermen et Nether sont explicites).
4. Parades et vagues du portail zombie : dans le board Zombies, pas dans le Modboard.
5. Biomes de portail « partout » : le Modboard ne fixe pas encore de biomes précis (tu l'as indiqué).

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

