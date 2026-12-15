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
| Zombie | `mob-invasion:zombie_portal` (id existant, testé en jeu : fonctionne) | déjà codé | déjà codé | troupes zombies | à décrire | **fait** (vagues par difficulté codées le 2026-12-10 ; reste : parades, variantes) | 1 |
| Squelette | `mob-invasion:skeleton_portal` | à définir | partout | Arpenteur, Givreur, tourelles | viser les réservoirs, tuer le Relayeur | à faire (vagues et boss provisoires codés le 2026-12-10, modèle branché, à vérifier en jeu) | 2 |
| Creeper | `mob-invasion:creeper_portal` | anneau à cuves | partout | explosions, réacteurs | voir board Creepers | **modèle livré le 2026-12-10** (à brancher et vérifier en jeu) ; vagues et boss provisoires codés ; reste : danger, parade | 2 |
| Drowned | `mob-invasion:drowned_portal` | à définir | partout | Plongeur, eau, vortex | à définir | **modèle branché le 2026-12-11** (testé en jeu le 2026-12-11) ; vagues et boss provisoires codés ; reste : danger, parade | 2 |
| Nether (frères) | `mob-invasion:nether_portal` | à définir | désert, badlands, montagne, enneigés | lave, herses, soufflet | herse de dos, eau contre braises | **modèle branché le 2026-12-11** (à vérifier en jeu) ; vagues et boss provisoires codés ; reste : danger, parade, hitbox | 2 |
| Pillager (mini-raid) | `mob-invasion:pillager_portal` | à définir | partout | raid (toute la vague à tuer avant la suivante) : pillagers, vindicators, sorcières, evokers, ravageurs (provisoire, voir `WAVES.md`) | à définir | à faire (vagues et boss provisoires codés le 2026-12-10, visuel zombie en attendant) | 2 |
| Mixte | `mob-invasion:mixed_portal` | à définir | partout | factions mélangées (provisoire, voir `WAVES.md`) | à définir | à faire (vagues et boss provisoires codés le 2026-12-10, visuel zombie en attendant) | 2 |
| Enderman | `mob-invasion:enderman_portal` | à définir | partout | téléportations forcées | Pierre ancrée | **modèle livré le 2026-12-12, branché le 2026-12-13** (testé en jeu par Melvin le 2026-12-14 ; saut annoncé `warp` à coder) ; vagues et boss provisoires codés ; danger et parade définis le 2026-12-12 (§6) | 2 |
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
- **Cadre et vortex** (validés par Melvin le 2026-12-11) : hublot de plongée en laiton à moitié enfoncé dans un bassin, bouteilles d'air, volant, tuyaux annelés animés ; vortex en tourbillon. Large et bas.
- **Emplacement** : sol sec, comme les autres portails (l'eau est dans le modèle) ; aucune recherche de zone d'eau à coder.
- Danger, parade, vague : **à définir**. État : modèle validé par Melvin et copié dans le mod, phase 2.

---

## 4. Squelettes

**Faction** : les Rallumés (ex-Veilleurs de Cendre) d'Ossyra, squelettes et piglins forgerons du Nether, libres, sans greffe.

| Élément | Contenu |
|---|---|
| Id | `mob-invasion:skeleton_portal` |
| Cadre | **cage de forge** (concept A, validé le 2026-12-10) : trois paires de côtes en arche, colonne vertébrale au sommet, braseros à flamme d'âme ; apparition « la flamme d'abord » ; pixels bleu d'âme émissifs ; lumière comme tout portail naturel (point 11) |
| Biomes | partout dans le monde |
| Pool | D : Cadet, Ramasseur ; C : Arpenteur, Givreur ; B : Rempart, Relayeur ; lieutenants au rituel : Guetteur, Scribe, Ossuaire |
| Danger | Arpenteur (mortier en cloche), Givreur (cône de givre), tourelles d'os de l'Ossuaire, flèches de relais à effets |
| Parade | viser les réservoirs, tuer le **Relayeur** en premier |
| Vague | à définir |
| Entités annexes | tourelles d'os, colonnes d'os des portails : entités séparées |
| Lien Entre-Monde | Second Foyer (`between_worlds:second_home`) |
| État / phase | modèle livré et branché, vagues codées ; danger et parade à définir / 2 |

Note lore : les troupes d'Ossyra voient le joueur comme une menace mais sont aussi éclaireuses des parasites (le froid les repousse, le feu les blesse plus).

## 5. Creepers

**Faction** : les démolisseurs de Pyrrax.

| Élément | Contenu |
|---|---|
| Id | `mob-invasion:creeper_portal` |
| Cadre | **anneau à cuves** (concept A + chenillard, validé le 2026-12-10) : anneau riveté en 12 segments sur un berceau, 4 cuves de fusion, 2 soupapes, un voyant par segment ; orange fusion ; apparition par assemblage mécanique |
| Biomes | partout |
| Pool | D : Pétard, Lampion ; C : Colleur, Semeur ; B : Bastion, Bobineur ; lieutenants : Artificier, Sapeur, Réacteur |
| Danger | explosions, réacteurs (blast, vent de soupape), charges collantes, traînée de poudre |
| Parade | voir board Creepers |
| Vague | à définir |
| Règle | le D qui explose seul ne laisse rien : le tuer avant la mèche |
| État / phase | modèle livré ; danger et parade à définir / 2 |

## 6. Endermen

**Faction** : les Portiers de Vaëth (nom validé).

| Élément | Contenu |
|---|---|
| Id | `mob-invasion:enderman_portal` |
| Cadre | porte disloquée : blocs d'obsidienne en lévitation, déchirure de vide à éclats cyan, ancres enchaînées, étiquettes de passeurs, éclats pâles ; mouvement par téléportations (validé le 2026-12-11 ; modèle livré le 2026-12-12, à brancher et tester en jeu) |
| Biomes | partout |
| Pool | D : Tesson, Fretin (essaim) ; C : Déménageur, Échangeur ; B : Garde-cadre, Phare ; lieutenants : Passeur 60 %, Voleur 30 %, Miroir 10 % |
| Danger | téléportations forcées (Voleur, Échangeur, Vaëth) ; **saut annoncé du portail** : à intervalles, un éclair cyan avertit puis les joueurs proches sont déplacés de quelques blocs sur un sol sûr (validé le 2026-12-12) |
| Parade | **s'accroupir** pendant l'avertissement pour ne pas être déplacé, dès le premier portail (validé le 2026-12-12) ; **Pierre ancrée** (forgée avec l'Ancre du vide) : immunité en fin de partie |
| Règle | tous les endermen D à S sont agressifs en permanence (validé) |
| Vague | 2 vagues (WAVES.md). Avec les mobs du mod, par grade : facile D + C ; normal D + C, puis B en vague 2 ; difficile comme normal plus un lieutenant (A) à la fin de la vague 2. Les D sortent de la déchirure, les C, B et A se téléportent autour du joueur (validé le 2026-12-12). En attendant : endermen vanilla |
| État / phase | à faire / 2 |

Proposé (jaune au Modboard, validé par défaut) : seuls les D (0 à 1) et C lâchent encore une Perle d'Ender ; seul le Déménageur prend des blocs.

## 7. Nether

**Faction** : les Rallumés d'Ignar. Portail ouvert par la **faction des frères** (validé).

| Élément | Contenu |
|---|---|
| Id | `mob-invasion:nether_portal` |
| Cadre | porte de bastion à deux tours (Ignar : lave, marteau, soufflet ; Ossyra : os, crâne, lanterne d'âme), herse relevée au repos, vortex à deux feux (validé le 2026-12-11 ; modèle livré le 2026-12-11, à brancher et tester en jeu) |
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

### Portails temporaires d'objets (rappel lié, Allumeur du Nether)

Ce ne sont pas des portails d'invasion : ils sont ouverts par un objet, durent quelques secondes et se traversent. Ils doivent être **visuellement différents l'un de l'autre** pour marquer la différence entre les deux objets. Le code est fait avec des visuels provisoires (le rappel lié : cadre de particules jaunes ; l'Allumeur n'est pas encore codé).

| Portail | Id | Couleur | Taille | Durée et sens | État |
|---|---|---|---|---|---|
| Portail du rappel lié | `mob-invasion:linked_portal` (entité codée) | **jaune** (comme les portails jumeaux : même dimension) | ouverture à la taille du joueur, 1,4 de large × 2 de haut | par paire (départ et arrivée), 5 s de base, jusqu'à 20 s avec l'enchantement ; traversée dans les deux sens | **modèle livré et branché le 2026-12-09** (rendu `TemporaryPortalRenderer`, cadre de particules retiré, à vérifier en jeu) |
| Portail de l'Allumeur du Nether | `mob-invasion:nether_igniter_portal` (id et taille **2 × 3 blocs** validés par Melvin le 2026-12-09 ; entité `NetherIgniterPortalEntity` **codée**, sans traversée : elle viendra avec l'objet) | **violet**, comme le portail du Nether | 2 × 3 blocs | **aller simple**, se ferme 15 s après le passage du joueur ; passage Overworld ↔ Nether | **modèle livré et branché le 2026-12-09** (rendu `TemporaryPortalRenderer`, hitbox 2,0 × 3,0 ; à vérifier en jeu) |
| Portail de point de mort (ouvert par `death_portal`) | `mob-invasion:death_portal` | **turquoise**, comme la montre (validé le 2026-12-11) | ovale sans cadre, taille joueur, environ 1,6 × 2,4 blocs | **aller simple**, se ferme dès que le joueur l'a traversé ; animation `expire` quand le délai se termine sans passage | **codé le 2026-12-12**, à vérifier en jeu |

**Style retenu (validé 2026-12-09)** : sans cadre, énergie pure (ce sont des portails technologiques ouverts par un objet, pas des ruines). Les deux ont un vortex animé en plan unique, une couronne (halo) derrière lui et de petits cubes qui bougent seuls. Rappel lié : ovale jaune, spirale qui rentre vers le centre, 8 étincelles qui pulsent. Allumeur : rectangle violet à bord de braise, spirale à deux bras qui tourne, 16 braises qui montent le long du bord. Ils se distinguent par la couleur, la forme (ovale / rectangle) et le sens du mouvement (vers l'intérieur / rotation).

À livrer pour chacun : `geo/portal/<id>.geo.json`, `animations/portal/<id>.animation.json` (au minimum `open`, `idle` en boucle, `close`), texture et glowmask. Le portail du rappel lié existe en **deux exemplaires simultanés** (départ et arrivée) : un seul modèle suffit, le code en place deux. Sa durée d'ouverture varie (config et enchantement) : `idle` doit boucler sans fin et `close` se jouer à la fermeture, quelle que soit la durée. Face avant du modèle au nord, comme le portail zombie (le code l'oriente). Ne pas inventer la taille de celui de l'Allumeur : la poser en question.

## 10. Faune et flore de l'Entre-Monde

Aucun portail : les natifs (Veilleur, Glaneur, Porteur, Tisseur, Peuple des Braises) vivent dans la dimension. Le Peuple des Braises est hostile aux parasites et neutre envers le joueur. Aucune exigence de PortalType. Le détail des biomes est dans `BLOCK.md` et `MOB.md`. Phase 7.

## 11. Points incertains

1. Id et chemin exacts du portail zombie existant : à lire dans le code avant d'aligner les autres.
2. Cadre, danger, parade et vague de tous les portails non zombie : volontairement non définis.
3. Taux 60/30/10 exacts pour les squelettes et les creepers : l'ordre courant/rare/très rare n'est pas transcrit au Modboard (seuls zombies, endermen et Nether sont explicites).
4. Parades et vagues du portail zombie : dans le board Zombies, pas dans le Modboard.
5. Biomes de portail « partout » : le Modboard ne fixe pas encore de biomes précis (tu l'as indiqué).
6. Hitbox du portail de l'Allumeur : le modèle fait 2,5 × 3,5 blocs avec la couronne (le vortex seul : 2 × 3). À fixer à la création de l'entité (suggestion : 2,0 × 3,0, base posée au sol).
7. Rappel lié : le vortex (2 blocs de haut) est **surélevé de 0,25 bloc** pour que la couronne ne s'enfonce pas dans le sol. Il dépasse donc de 0,25 bloc le haut de la hitbox 1,4 × 2,0. Dis-moi si tu préfères le poser au ras du sol (la couronne serait alors coupée par le sol).
8. Durées d'ouverture et de fermeture des deux portails (voir journal) : elles sont proposées par le modèle, à valider par la session code selon le gameplay.
9. **Id du rituel** : `PORTAL.md` listait `mob-invasion:ritual_portal` (id du portail), le code et `CLAUDE.md` lisent l'asset `ritual_altar`. Melvin a validé le 2026-12-10 : fichiers `ritual_altar.*` ; l'id `ritual_portal` du `portal_type` ne change pas.
10. **Forme du rituel** : « cadre construit par le joueur » (tableau §2 et §9) ne décrit plus ce qui est livré : le portail rituel est un **autel complet** qui apparaît au clic de l'amulette (arche + socle + cristal), pas un cadre à construire. Melvin l'a validé le 2026-12-10 ; à corriger dans le tableau si tu confirmes.
11. **Lumière** (décisions de Melvin, 2026-12-10) : portail rituel **niveau 7** au moins ; **portails naturels niveau 5** (pour les repérer de loin la nuit et accompagner les textures émissives). Remplace la décision « rituel seul » du même jour. Non concernés : portails d'objets (rappel lié, Allumeur), sauf demande.
12. **Squelette** : hitbox et sol requis du portail (suggestion : hitbox 3,5 × 3,75, sol 5 × 3 comme le zombie ; le modèle fait environ 4,4 × 3,8 × 2 blocs). Danger, parade et vague restent à définir avec Melvin.
13. **Sérum d'anti-zombification** (nom provisoire, lore des frères) : immunise les piglins brutes de la faction contre la zombification dans l'Overworld. Pour l'instant, seulement une explication de lore ; objet, recette ou enchantement à décider par Melvin. Ne rien créer avant sa décision.
14. **Creeper** : hitbox et sol requis (suggestion : hitbox 3,5 × 3,75, sol 5 × 3 ; le modèle fait environ 4,9 × 4,1 × 1,25 blocs, pots d'échappement jusqu'à 4,8, flammes plus haut encore pendant les actions).
15. **Drowned** : hitbox (suggestion : 3,5 × 3 ; le modèle fait environ 5,1 de large, 3,9 de haut avec le manomètre, 2,1 de profondeur).
16. **Nether** : hitbox (suggestion : 4,5 × 4,5 ; le modèle fait environ 5,8 de large avec la lanterne qui dépasse d'un côté, 5,4 de haut avec les flammes, 2 de profondeur). Le sol requis reste 5 × 3 : la lanterne peut entrer dans un mur voisin. En grotte, il faut au moins 6 blocs de haut. Les herses du danger sont des entités séparées, non modélisées. Danger, parade et vague restent à définir avec Melvin.
17. **Enderman** : hitbox (suggestion : 4 × 5 ; le modèle fait environ 4,9 blocs de large avec les ancres, 3,9 pour la porte seule, 5,6 de haut avec les éclats, 1,2 de profondeur). Le sol requis reste 5 × 3 ; en grotte, il faut au moins 6 blocs de haut. Danger, parade et vague : définis le 2026-12-12 (§6), valeurs au point 18.
18. **Saut annoncé (Enderman)** : base retenue le 2026-12-12, à ajuster en jeu : intervalle 30 / 20 / 14 s (facile / normal / difficile), avertissement 1,5 s (30 ticks), joueurs à 16 blocs ou moins, déplacement de 4 à 8 blocs sur un sol sûr, l'Instabilité dimensionnelle ne protège pas (proposé). Les comportements des autres portails seront définis ensemble, une fois tous les modèles faits.

## Journal de passation

Une ligne par livraison. La session qui livre la remplit, la session code la lit, intègre, puis passe l'état à « fait ».

| Date | Session | Livré | Chemins | À brancher par la session code |
|---|---|---|---|---|
| 2026-12-09 | Model Portal | Modèles des deux portails temporaires d'objets : `linked_portal` (rappel lié, jaune, vortex ovale 1,4 × 2) et `nether_igniter_portal` (Allumeur du Nether, violet, rectangle 2 × 3). Chacun : 1 vortex plan, 1 couronne plan, des petits cubes animés ; 3 animations `idle` (boucle), `open`, `close`. Textures animées (8 images, `frametime` 2) + glowmask. **Rien n'a été testé en jeu** | Source Blockbench : `Documents\projet-blockbench\mob_Invasion\portals\<id>\` (`.bbmodel`, `.geo.json`, `animations/`, `textures/`). Dans le mod : `assets/mob-invasion/geo/portal/<id>.geo.json`, `animations/portal/<id>.animation.json`, `textures/entity/portal/<id>.png`, `.png.mcmeta`, `<id>_glowmask.png`, `<id>_glowmask.png.mcmeta` | **Rendu** : même `PortalModel`/`PortalRenderer` que le zombie avec `AutoGlowingGeoLayer`, **sans masquage des faces arrière** (vortex et couronne sont des plans à une seule face). **Animations** (`animation.<id>.<action>`) : `idle` boucle (`linked_portal` 2 s, `nether_igniter_portal` 3 s) ; `open` (0,5 s / 1,0 s) puis `idle` ; `close` (0,4 s / 0,8 s), qui reste figée sur sa dernière image : retirer l'entité à la fin. `open` finit sur la première image d'`idle`. `close` est lancé depuis n'importe quelle phase d'`idle` : prévoir une transition de quelques ticks. Pas de variantes aléatoires. **Rappel lié** : un seul modèle pour les deux exemplaires ; durée libre (`idle` boucle, `close` à la fermeture) ; vortex surélevé de 0,25 bloc (point 7 des incertains). **Allumeur** : entité à créer avec cet id ; hitbox à fixer (point 6). **Orientation** : face avant au nord, comme le zombie. Retirer le cadre de particules du rappel lié quand le rendu fonctionne (les particules du portail peuvent rester en complément). Boîtes de visibilité : 3 × 3 (rappel lié) et 4 × 4,5 (Allumeur) |
| 2026-12-10 | Model Portal | Modèle du portail rituel, asset **`ritual_altar`** (un seul pour tous les types de rituel) : arche symétrique en pierre claire sur un socle à deux marches, filets et runes cyan émissifs, cristal-amulette qui flotte au-dessus de la clé de voûte, vortex cyan (anneaux qui s'élargissent). 16 os, 19 cubes, texture animée 128 × 1 024 (8 images, `frametime` 2) + glowmask. Animations : `idle` (boucle 4 s), `open` (2,2 s), `close` (1,6 s), `emit` (1,0 s), `wave_start` (2,0 s), `boss_emerge` (3,0 s). Aucune variante aléatoire. **Rien n'a été testé en jeu** | Source : `Documents\projet-blockbench\mob_Invasion\portals\ritual_altar\`. Dans le mod : `assets/mob-invasion/geo/portal/ritual_altar.geo.json`, `animations/portal/ritual_altar.animation.json`, `textures/entity/portal/ritual_altar.png`, `.png.mcmeta`, `ritual_altar_glowmask.png`, `ritual_altar_glowmask.png.mcmeta` | **Passer `RITUAL_ALTAR_DELIVERED` à `true`** dans `PortalEntity` (l'asset `ritual_altar` est déjà celui que le code lit). **Variantes** : une seule par action, **noms sans suffixe** (`open`, `close`, `emit`, `wave_start`, `boss_emerge`) : les déclarer ainsi dans la liste de variantes du JSON du portail rituel. **Durées et moments clés** (secondes → ticks) : `open` 2,2 s (44 ticks) ; `close` 1,6 s (32) ; `emit` 1,0 s (20), mob à 0,3 s (tick 6) ; `wave_start` 2,0 s (40), pic à 1,0 s (tick 20), premier mob après la fin ; `boss_emerge` 3,0 s (60), **pic à 2,0 s (tick 40) : faire apparaître le lieutenant ou le boss**, fermer après la fin. `open` finit sur la première image d'`idle` ; `idle` boucle (le cristal fait un tour complet de 0 à 360°). `emit` et `wave_start` n'ont pas de `loop` : ils finissent en pose neutre. **Rendu** : même renderer que le zombie, sans masquage des faces arrière (vortex et runes sont des plans). **Taille** : environ 4 blocs de large (socle) × 3,9 de haut (arche) × 1,25 de profondeur ; le cristal monte à 4,6 blocs et jusqu'à ~5,3 pendant `boss_emerge` ; boîte de visibilité 4,5 × 5. Hitbox conseillée : 3,5 × 3,0. **Orientation** : face avant au nord. **Au sol** : la base du modèle est à y = 0 (le socle fait 4 unités = 0,25 bloc de haut ; l'arche est sur le socle). Pendant `open` et `close`, les piliers et le linteau sortent du socle ou s'y enfoncent (position y négative) : ne pas couper le rendu au niveau du sol |
| 2026-12-10 | Model Portal | Retour de test sur `ritual_altar` : faces du dessous ajoutées (chapiteaux, fûts, socle, clé de voûte), consoles en pierre entre piliers et linteau (os `pillar_left` / `pillar_right`, 23 cubes), **12 variantes** : `emit_a` à `emit_d`, `wave_start_a` à `wave_start_d`, `boss_emerge_a` à `boss_emerge_d`. Les animations d'origine restent. Texture inchangée. **Pas testé en jeu ; Melvin va relire et sûrement modifier les animations** | `geo/portal/ritual_altar.geo.json`, `animations/portal/ritual_altar.animation.json` (source dans `portals\ritual_altar\`, version précédente dans `drafts\v1_2026-12-10\`) | Dans **chaque** `portal_type` avec `ritual_animations`, ajouter les variantes à la liste (mêmes durées et ticks que l'originale) : `emit` + `emit_a..d` : `duration` 20, `key_ticks` [6] ; `wave_start` + `wave_start_a..d` : 40, [20] ; `boss_emerge` + `boss_emerge_a..d` : 60, [40]. Ceci remplace « une seule variante par action » de la ligne précédente. Attendre la relecture de Melvin avant de commiter les assets |
| 2026-12-10 | Model Portal | Modèle du portail squelette `skeleton_portal` (cage de forge) : 38 os, 54 cubes, texture 128 × 128 (8 images) + glowmask, 11 animations. **Pas testé en jeu** | `assets/mob-invasion/geo/portal/skeleton_portal.geo.json`, `animations/portal/skeleton_portal.animation.json`, `textures/entity/portal/skeleton_portal*` (source : `portals\skeleton_portal\`) | Bloc `animations` du futur `portal_type` (durées en ticks) : `open_a` 60, `open_b` 50 ; `close_a` 48, `close_b` 40 ; `emit_a`, `emit_b` 16, `key_ticks` [6] ; `wave_start_a` 40, [20] ; `wave_start_b` 48, [28] ; `boss_emerge_a`, `boss_emerge_b` 80, [50]. `idle` boucle 80. Renderer actuel sans changement. Boîte de visibilité 5,5 × 5,5. Le `portal_type` attend le danger et les vagues |
| 2026-12-10 | Code | **Vagues par difficulté** (facile, normal, difficile) pour les 8 `portal_type` de `WAVES.md`, difficulté lue à l'ouverture ; `max`, `charged`, `mainhand`, `guaranteed`, `wave_mode`, `visual_fallback` ; creepers de portail sans dégâts de blocs (mixin, option `portal_creeper_block_damage`) ; 7 boss provisoires dans `boss/temp/`. Vérifié sur serveur sans joueur ; **pas vérifié en jeu** (rendu, ciblage des joueurs) | `data/mob-invasion/portal_type/`, `portal/`, `boss/temp/`, `mixin/CreeperEntityMixin` | **Au Model Portal** : un portail dont le modèle est prêt remplace `visual_fallback` par son bloc `animations` dans son `portal_type`. Modèle `skeleton_portal` **branché** (à vérifier en jeu) ; poids d'apparition `natural_weight` (30 / 15 / 5). Le portail Nether apparaît **partout** pour l'instant (la règle de biomes du §1 viendra avec les mobs du mod). Reste à décider : zone d'eau du portail Drowned |
| 2026-12-10 | Code | Retours de test : barre de progression qui affichait « vague 5/0 » corrigée ; mode `summoned` renommé `continuous` et écrit dans les 8 fichiers (`kill_all` : pillager seul) ; **une vague de moins en normal et difficile** (sauf creeper, déjà à 2) | `data/mob-invasion/portal_type/`, `portal/PortalBossBar`, `WAVES.md` | Effectifs et délais : réglés par Melvin dans les JSON (`/reload`) |
| 2026-12-10 | Model Portal | Modèle du portail creeper `creeper_portal` (anneau à cuves et chenillard) : 46 os, 68 cubes, texture 128 × 128 (8 images) + glowmask, 11 animations. **Pas testé en jeu** | `assets/mob-invasion/geo/portal/creeper_portal.geo.json`, `animations/portal/creeper_portal.animation.json`, `textures/entity/portal/creeper_portal*` (source : `portals\creeper_portal\`) | Dans `creeper_portal.json` : **retirer `visual_fallback`** et ajouter le bloc `animations` (mêmes noms et durées que `skeleton_portal.json`) : `open_a` 60, `open_b` 50 ; `close_a` 48, `close_b` 40 ; `emit_a`, `emit_b` 16, `key_ticks` [6] ; `wave_start_a` 40, [20] ; `wave_start_b` 48, [28] ; `boss_emerge_a`, `boss_emerge_b` 80, [50]. `idle` boucle 80. Boîte de visibilité 6 × 6. Lumière : niveau 5 (portail naturel) |
| 2026-12-11 | Code | `creeper_portal` branché : `visual_fallback` retiré, blocs `animations` et `ritual_animations` identiques au portail squelette. **Testé en jeu par Melvin** ; marge de visibilité des portails portée à 4,5 | `data/mob-invasion/portal_type/creeper_portal.json` | Rien à produire |
| 2026-12-11 | Model Portal | **Nouvelle version de `creeper_portal` et `skeleton_portal`**, copiée dans le mod. Les deux : à l'ouverture le vortex apparaît d'abord et les pièces en sortent ; à la fermeture elles y rentrent, vortex en dernier. Creeper : tuyères à flammes sur les segments 1, 3, 9 et 11, pots d'échappement sur les deux soupapes (retouches de Melvin incluses) : 50 os, 86 cubes. Testé en jeu par Melvin le 2026-12-11 | `geo/portal/`, `animations/portal/`, `textures/entity/portal/` : `creeper_portal*` et `skeleton_portal*` | Aucun changement de code : mêmes noms d'animation, mêmes durées. À commiter après le test de Melvin. Boîte de visibilité du creeper : **8 × 8** (au lieu de 6 × 6) |
| 2026-12-11 | Model Portal | Modèle du portail `drowned_portal` (hublot de plongée corrodé et moussu, tuyaux annelés) : 71 os, 97 cubes, texture 128 × 128 (8 images) + glowmask, 11 animations. Validé par Melvin dans Blockbench, testé en jeu le 2026-12-11 | `assets/mob-invasion/geo/portal/drowned_portal.geo.json`, `animations/portal/drowned_portal.animation.json`, `textures/entity/portal/drowned_portal*` (source : `portals\drowned_portal\`) | Dans `drowned_portal.json` : **retirer `visual_fallback`** et ajouter les blocs `animations` et `ritual_animations`, identiques à ceux de `skeleton_portal.json` (mêmes noms, durées et `key_ticks`). Boîte de visibilité **8 × 6**. Sol 5 × 3 inchangé, aucune recherche de zone d'eau. Lumière : niveau 5 (portail naturel) |
| 2026-12-11 | Code | `drowned_portal` branché (`visual_fallback` retiré, `animations` et `ritual_animations`) . **Testé en jeu le 2026-12-11** | `data/mob-invasion/portal_type/drowned_portal.json`, `travel/` | Rien à produire |
| 2026-12-11 | Model Portal | Modèle du portail `nether_portal` (porte de bastion des deux frères : tour d'Ignar avec marteau et soufflet, tour d'Ossyra avec crâne, cage thoracique, torche et lanterne d'âme, herse, vortex à deux feux). 11 animations, mêmes noms et durées que le squelette. Validé par Melvin dans Blockbench, testé en jeu par Melvin le 2026-12-11 : fonctionne | `geo/portal/nether_portal.geo.json`, `animations/portal/nether_portal.animation.json`, `textures/entity/portal/nether_portal.png` (+ `_glowmask`, `.mcmeta`) | Dans `data/mob-invasion/portal_type/nether_portal.json` : retirer `visual_fallback`, ajouter `animations` et `ritual_animations` comme `skeleton_portal.json` (mêmes durées ; `key_ticks` emit [6], wave_start_a [20], wave_start_b [28], boss_emerge [50]). Hitbox et sol : point incertain 16 |
| 2026-12-11 | Code | `nether_portal` branché (`visual_fallback` retiré, `animations` et `ritual_animations` copiés du squelette : mêmes durées, vérifiées contre le fichier d'animation). Charge et ouvre des vagues sur serveur dédié ; **rendu pas vérifié en jeu** | `data/mob-invasion/portal_type/nether_portal.json` | Test de Melvin ; hitbox et sol (point incertain 16) à décider |
| 2026-12-11 | Model Portal | Modèle du portail ouvert par `death_portal` : ovale turquoise sans cadre (environ 1,6 × 2,4 blocs), couronne, 8 âmes qui montent, 6 particules lumineuses. 4 animations : `idle` (boucle 3 s), `open` (0,6 s), `close` (0,5 s), `expire` (1,8 s, le portail s'effiloche en volutes d'âmes). Validé par Melvin dans Blockbench, **pas encore testé en jeu** | `geo/portal/death_portal.geo.json`, `animations/portal/death_portal.animation.json`, `textures/entity/portal/death_portal.png` (+ `_glowmask`, `.mcmeta`) | Confirmer l'**id de l'entité** (fichiers nommés `death_portal`). Rendu comme `TemporaryPortalRenderer` (aller simple, sans cadre). `open` à l'apparition, `idle` en boucle, `close` quand le joueur a traversé, `expire` si le délai se termine sans passage (puis retirer l'entité à la fin, 1,8 s). Hitbox suggérée 1,6 × 2,4. Idée de Melvin : particules de sable d'âmes (`minecraft:soul`) au début de `expire` et en continu autour du portail |

## Demandes inter-sessions

Demandes d'une session à une autre (changement d'id, info manquante, dépendance). Rien n'est modifié avant la validation de Melvin.

| Date | De | Vers | Demande | Statut |
|---|---|---|---|---|
| 2026-12-09 | Code | Portail | **Faire les modèles des deux portails temporaires d'objets** : portail jaune du rappel lié (`linked_portal`) et portail violet de l'Allumeur du Nether. Détails dans §9, « Portails temporaires d'objets ». Le code attend ces fichiers pour remplacer le cadre de particules provisoire. | **livré le 2026-12-09** (voir journal) ; id `nether_igniter_portal` à confirmer par la session code |
| 2026-12-10 | Portail | Code | **Bug : les nuages se dessinent par-dessus le vortex** (capture `portals\ritual_altar\bug\`). Cause probable : `PortalGlowLayer` utilise `getEntityTranslucentEmissive`, qui n'écrit pas la profondeur (`COLOR_MASK`), et GeckoLib retire les pixels lumineux de la texture de base. Piste : un `RenderLayer` émissif qui écrit la profondeur, par exemple `getEntityCutoutNoCull` sur la texture émissive (les textures de portail n'ont que des alphas 0 ou 255). Touche aussi les autres portails (même calque). | **codé le 2026-12-10, à vérifier en jeu** |
| 2026-12-10 | Portail | Code | **Lumière du portail rituel : niveau 7 au moins** (demande de Melvin). Une entité n'émet pas de lumière : piste, un bloc `minecraft:light[level=7]` posé par le serveur dans de l'air et retiré à la fermeture, à la destruction de l'entité, y compris après un redémarrage (position en NBT). Voir point incertain 11. | **codé le 2026-12-10, à vérifier en jeu** |
| 2026-12-10 | Portail | Code | **Lumière des portails naturels : niveau 5** (demande de Melvin) : on les repère mal de loin la nuit, et les textures émissives sans lumière sur le décor font bizarre. Même mécanisme que la lumière 7 du rituel (ligne ci-dessus). Tous les portails apparus naturellement, quel que soit le type. Voir point 11. | **codé le 2026-12-10, à vérifier en jeu** |
| 2026-12-12 | Code | `death_portal` branché : entité `mob-invasion:death_portal` (1,6 × 2,4), `open` / `idle` / `close`, `expire` si personne n'a traversé, particules `minecraft:soul` | `travel/DeathPortalEntity` | Rien à produire. À vérifier en jeu |
| 2026-12-12 | Model Portal | Modèle du portail enderman `enderman_portal` (porte disloquée : 13 blocs d'obsidienne en lévitation, déchirure de vide, deux ancres enchaînées, 5 étiquettes, 8 éclats, mouvements par téléportation) : 33 os, 83 cubes, texture 128 × 128 (8 images) + glowmask, 11 animations. Animations validées par Melvin. **Pas testé en jeu** | `assets/mob-invasion/geo/portal/enderman_portal.geo.json`, `animations/portal/enderman_portal.animation.json`, `textures/entity/portal/enderman_portal*` (source : `portals\enderman_portal\`) | Dans `enderman_portal.json` : **retirer `visual_fallback`** et ajouter `animations` + `ritual_animations`, mêmes noms, durées et `key_ticks` que `skeleton_portal.json`. `idle` boucle 80. Renderer sans changement, sans masquage des faces arrière (la déchirure est un plan). Boîte de visibilité 10 × 9 (les blocs s'écartent jusqu'à 3 blocs pendant `boss_emerge`). Lumière : niveau 5. Particules de téléportation éventuelles : côté code (`particle` du JSON). Hitbox : point 17 des incertains |
| 2026-12-12 | Model Portal | Correctif `death_portal` (bug vu en jeu : bandes noires et hachures dans une grotte) : glowmask complet et une seule face pour le vortex et la couronne. **À vérifier en jeu** | `geo/portal/death_portal.geo.json`, `textures/entity/portal/death_portal_glowmask.png` (version précédente dans `portals\death_portal\drafts\v1_2026-12-12\`) | Rien à coder. Les 6 fichiers `death_portal` ne sont pas encore commités |
| 2026-12-12 | Model Portal | `death_portal` : **vraie cause du portail coupé en deux** (vu en vidéo) : images de 128 × 64 sans `width`/`height` dans les `.mcmeta`, GeckoLib les lisait en 128 × 128. Corrigé. `enderman_portal` et `nether_portal` : faces superposées retirées (déchirure, vortex) ; vortex du Nether entièrement dans le glowmask. **À vérifier en jeu** | `textures/entity/portal/death_portal*.mcmeta`, `geo/portal/enderman_portal.geo.json`, `geo/portal/nether_portal.geo.json`, `textures/entity/portal/nether_portal_glowmask.png` | Rien à coder. Commiter les fichiers |
| 2026-12-12 | Model Portal | `death_portal` : portail non coupé confirmé par Melvin en jeu. Âmes immobiles corrigées : `open` passe de `hold_on_last_frame` à une lecture unique, sinon `idle` ne démarrait jamais après `thenPlay`. **À vérifier en jeu** | `animations/portal/death_portal.animation.json` | Rien à coder. Même défaut probable sur `linked_portal` et `nether_igniter_portal` (même contrôleur), correction en attente de Melvin |
| 2026-12-12 | Model Portal | `linked_portal` et `nether_igniter_portal` : même correction de `open` (lecture unique), leur `idle` ne démarrait pas. **À vérifier en jeu** | `animations/portal/linked_portal.animation.json`, `animations/portal/nether_igniter_portal.animation.json` | Rien à coder |
| 2026-12-12 | Model Portal | Retour de test de Melvin : les animations des portails corrigés fonctionnent, les bugs sont réglés | | Commiter les correctifs |
| 2026-12-12 | Model Portal | `enderman_portal` : animations `warp_a` et `warp_b` (avertissement du saut : éclats en anneau qui se resserre, image fantôme qui clignote de plus en plus vite, éclair), face superposée retirée sur l'image fantôme. **Pas testé en jeu** | `geo/portal/enderman_portal.geo.json`, `animations/portal/enderman_portal.animation.json` | **Comportement à coder** (valeurs au point 18, dans le JSON ou la config, pas en dur) : action `warp` avec variantes `warp_a` / `warp_b`, durée 40 ticks, `key_ticks` [30]. À intervalles, hors ouverture, fermeture et sortie du boss, jouer l'animation puis au tick 30 déplacer les joueurs proches (hors créatif et spectateur) **sauf ceux qui sont accroupis** à cet instant, vers un sol sûr (ni lave, ni vide, ni bloc plein). La Pierre ancrée, quand elle existera, immunise. Champ `behavior` du `portal_type` (nom au choix de la session code) |
