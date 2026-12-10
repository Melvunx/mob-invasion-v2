# WAVES.md — Vagues des portails (version provisoire, mobs vanilla)

> **Statut : révisé le 2026-12-10 avec les décisions de Melvin.** Les pools utilisent des mobs vanilla, en attendant les mobs de `MOB.md`. Quand les nouveaux mobs existent, on ne change que les `pool` (nombres de vagues et effectifs restent). Poids et effectifs : points de départ que Melvin règle en test avec la session code. Cadres, dangers et parades des portails non zombie restent à définir à leur création (voir `PORTAL.md`).

## 1. Principe

- **Nombre de vagues par difficulté** : facile 3, normal 5, difficile 7. Exceptions voulues : **creeper = 2 vagues à toute difficulté**, **enderman = 3 vagues au maximum** (2 en facile).
- **Les portails n'ont pas la même vague** : chacun a sa famille de mobs et sa courbe. Le portail mixte mélange les factions ; le portail pillager est un mini-raid.
- **Une vague = une ligne** : `min_mobs`, `max_mobs`, `pool` pondéré (somme des poids = 100). Le nombre de vagues est la longueur de la liste, comme dans `zombie_portal.json`.
- **Courbe** : la dernière vague est la plus forte, et elle est d'autant plus grosse que la difficulté monte. Les listes de facile et normal reprennent des étapes de la liste difficile (facile : vagues 1, 2, 4 ; normal : 1, 2, 3, 5, 6 ; difficile : 1 à 7).
- **Difficulté** (validé) : difficulté du monde (facile, normal, difficile), lue **à l'ouverture du portail** et stockée dedans. Pas de portail en Paisible. **NIGHTMARE** : jamais naturel, uniquement **invoqué par le joueur** (rituel de l'amulette corrompue) comme défi supplémentaire ; rien à coder pour l'instant.
- **Mobs qui ne brûlent pas au soleil** : chaque entrée du pool d'un mob qui ne brûle pas (husk, piglin zombifié, piglin brute, creeper, enderman, endermite, blaze, squelette wither, sorcière, slime, illagers, ravageur) porte `despawns_after_dawn: true`, comme les husks aujourd'hui (règle de `CLAUDE.md`). Zombies, squelettes, stray, bogged et drowned brûlent : pas de champ.

## 2. Format JSON proposé

Le champ `waves` actuel devient une liste par difficulté. Les autres champs du `portal_type` ne bougent pas.

```json
{
  "difficulties": {
    "easy":   { "waves": [ { "min_mobs": 3, "max_mobs": 4, "pool": [ ... ] }, ... ] },
    "normal": { "waves": [ ... ] },
    "hard":   { "waves": [ ... ] }
  }
}
```

Champs d'entrée de `pool` : `entity`, `weight`, `baby`, `despawns_after_dawn` (existants), plus trois champs **optionnels nouveaux** :
- `max` : plafond de ce mob par vague (au-delà, retirage dans le pool) ;
- `charged` : `true` pour un creeper chargé ;
- `mainhand` : objet en main, pour le drowned au trident.

Champ de vague optionnel : `guaranteed` (liste de `{entity, count}`) = mobs ajoutés **en plus** du tirage, hors `min_mobs` / `max_mobs` (illusionniste du portail pillager en difficile).

Champ de portail optionnel : `wave_mode` = `"summoned"` (vague finie quand tous ses mobs sont invoqués : défaut des portails naturels) ou `"kill_all"` (la vague suivante attend la mort de toute la vague : défaut du rituel, imposé au portail pillager même en naturel).

Compatibilité : si `difficulties` est absent, le code utilise `waves` comme avant. Fichiers machine-lisibles : **un fichier par portail** (`skeleton_portal.json`, `creeper_portal.json`…), au même format que `zombie_portal.json`. Le portail zombie reste tel quel : son bloc `difficulties` est fourni à part dans `zombie_portal_difficulties.json`, à fusionner sans toucher au reste.

Champs TEMPORAIRES des nouveaux fichiers : `visual_fallback` (réutilise le visuel de `zombie_portal` tant que le modèle n'existe pas), `boss` (boss provisoire `*_lord`), `compass` (têtes vanilla ; `texture_height` à confirmer par la session code), `ground_width`/`ground_depth`/`can_spawn_in_caves` (copiés du zombie, à régler à la création de chaque portail). Pas de `animations` : les modèles n'existent pas encore.

## 3. Récapitulatif

| Portail | Id | Facile | Normal | Difficile |
|---|---|---|---|---|
| Zombie | `mob-invasion:zombie_portal` | 3 vagues, 13 à 17 mobs | 5 vagues, 27 à 34 mobs | 7 vagues, 43 à 54 mobs |
| Squelette | `mob-invasion:skeleton_portal` | 3 vagues, 10 à 13 mobs | 5 vagues, 22 à 27 mobs | 7 vagues, 35 à 43 mobs |
| Drowned | `mob-invasion:drowned_portal` | 3 vagues, 13 à 17 mobs | 5 vagues, 27 à 34 mobs | 7 vagues, 42 à 53 mobs |
| Nether (frères) | `mob-invasion:nether_portal` | 3 vagues, 13 à 16 mobs | 5 vagues, 25 à 32 mobs | 7 vagues, 39 à 49 mobs |
| Mixte (nouveau) | `mob-invasion:mixed_portal` | 3 vagues, 13 à 17 mobs | 5 vagues, 27 à 34 mobs | 7 vagues, 43 à 54 mobs |
| Pillager, mini-raid (nouveau) | `mob-invasion:pillager_portal` | 3 vagues, 13 à 16 mobs | 5 vagues, 25 à 32 mobs | 7 vagues, 39 à 50 mobs |
| Creeper | `mob-invasion:creeper_portal` | 2 vagues, 5 à 7 mobs | 2 vagues, 7 à 9 mobs | 2 vagues, 10 à 13 mobs |
| Enderman | `mob-invasion:enderman_portal` | 2 vagues, 3 à 5 mobs | 3 vagues, 9 à 12 mobs | 3 vagues, 12 à 15 mobs |

Effectifs totaux invoqués sur tout le portail (hors mobs garantis). Le portail rituel enchaîne ces mêmes vagues puis le boss.

## 4. Détail par portail

### Zombie — `zombie_portal`

3 / 5 / 7 vagues. Les husks arrivent à la vague 3 du plan et pèsent plus d'un tiers de la dernière vague difficile.

**Facile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | zombie 80 · zombie-villageois 20 |
| 2 | 4 à 5 | zombie 65 · zombie-villageois 20 · bébé zombie 15 |
| 3 | 6 à 8 | zombie 45 · zombie-villageois 15 · bébé zombie 20 · husk 20 |

**Normal**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | zombie 80 · zombie-villageois 20 |
| 2 | 4 à 5 | zombie 65 · zombie-villageois 20 · bébé zombie 15 |
| 3 | 5 à 6 | zombie 55 · zombie-villageois 15 · bébé zombie 15 · husk 15 |
| 4 | 7 à 9 | zombie 40 · zombie-villageois 10 · bébé zombie 20 · husk 30 |
| 5 | 8 à 10 | zombie 35 · zombie-villageois 10 · bébé zombie 20 · husk 35 |

**Difficile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | zombie 80 · zombie-villageois 20 |
| 2 | 4 à 5 | zombie 65 · zombie-villageois 20 · bébé zombie 15 |
| 3 | 5 à 6 | zombie 55 · zombie-villageois 15 · bébé zombie 15 · husk 15 |
| 4 | 6 à 8 | zombie 45 · zombie-villageois 15 · bébé zombie 20 · husk 20 |
| 5 | 7 à 9 | zombie 40 · zombie-villageois 10 · bébé zombie 20 · husk 30 |
| 6 | 8 à 10 | zombie 35 · zombie-villageois 10 · bébé zombie 20 · husk 35 |
| 7 | 10 à 12 | zombie 30 · zombie-villageois 10 · bébé zombie 25 · husk 35 |

### Squelette — `skeleton_portal`

3 / 5 / 7 vagues, effectifs environ 25 % plus bas que les zombies : les tireurs sont plus pénibles en groupe.

**Facile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 2 à 3 | squelette 100 |
| 2 | 3 à 4 | squelette 80 · stray 20 |
| 3 | 5 à 6 | squelette 50 · stray 25 · bogged 25 |

**Normal**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 2 à 3 | squelette 100 |
| 2 | 3 à 4 | squelette 80 · stray 20 |
| 3 | 4 à 5 | squelette 60 · stray 25 · bogged 15 |
| 4 | 6 à 7 | squelette 45 · stray 30 · bogged 25 |
| 5 | 7 à 8 | squelette 42 · stray 30 · bogged 28 |

**Difficile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 2 à 3 | squelette 100 |
| 2 | 3 à 4 | squelette 80 · stray 20 |
| 3 | 4 à 5 | squelette 60 · stray 25 · bogged 15 |
| 4 | 5 à 6 | squelette 50 · stray 25 · bogged 25 |
| 5 | 6 à 7 | squelette 45 · stray 30 · bogged 25 |
| 6 | 7 à 8 | squelette 42 · stray 30 · bogged 28 |
| 7 | 8 à 10 | squelette 40 · stray 30 · bogged 30 |

### Drowned — `drowned_portal`

3 / 5 / 7 vagues. Les drowned au trident sont plafonnés à 2 par vague. Zone d'eau du portail encore à définir (voir `PORTAL.md`).

**Facile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | drowned 100 |
| 2 | 4 à 5 | drowned 85 · bébé drowned 15 |
| 3 | 6 à 8 | drowned 55 · bébé drowned 20 · drowned + trident 25 (max 2) |

**Normal**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | drowned 100 |
| 2 | 4 à 5 | drowned 85 · bébé drowned 15 |
| 3 | 5 à 6 | drowned 65 · bébé drowned 15 · drowned + trident 20 (max 2) |
| 4 | 7 à 9 | drowned 50 · bébé drowned 20 · drowned + trident 30 (max 2) |
| 5 | 8 à 10 | drowned 45 · bébé drowned 20 · drowned + trident 35 (max 2) |

**Difficile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | drowned 100 |
| 2 | 4 à 5 | drowned 85 · bébé drowned 15 |
| 3 | 5 à 6 | drowned 65 · bébé drowned 15 · drowned + trident 20 (max 2) |
| 4 | 6 à 8 | drowned 55 · bébé drowned 20 · drowned + trident 25 (max 2) |
| 5 | 7 à 9 | drowned 50 · bébé drowned 20 · drowned + trident 30 (max 2) |
| 6 | 8 à 10 | drowned 45 · bébé drowned 20 · drowned + trident 35 (max 2) |
| 7 | 9 à 11 | drowned 40 · bébé drowned 25 · drowned + trident 35 (max 2) |

### Nether (frères) — `nether_portal`

3 / 5 / 7 vagues. Mobs : squelettes, squelettes wither, blazes, piglins zombifiés et **peu de piglins brutes** (à partir de la vague 4 du plan, plafonnés à 1 ou 2, car puissants). Pas de piglins ordinaires (neutres si le joueur porte de l'or). Les brutes sont immunisées contre la zombification par le « sérum d'anti-zombification » (lore, voir §6) ; les piglins zombifiés doivent attaquer le joueur d'emblée. Biomes d'apparition limités (désert, badlands, montagne, enneigés).

**Facile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | squelette 50 · squelette wither 20 (max 2) · piglin zombifié 30 |
| 2 | 4 à 5 | squelette 40 · squelette wither 20 (max 2) · piglin zombifié 25 · blaze 15 (max 1) |
| 3 | 6 à 7 | squelette 25 · squelette wither 25 (max 3) · piglin zombifié 22 · blaze 22 (max 2) · piglin brute 6 (max 1) |

**Normal**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | squelette 50 · squelette wither 20 (max 2) · piglin zombifié 30 |
| 2 | 4 à 5 | squelette 40 · squelette wither 20 (max 2) · piglin zombifié 25 · blaze 15 (max 1) |
| 3 | 5 à 6 | squelette 33 · squelette wither 24 (max 3) · piglin zombifié 25 · blaze 18 (max 2) |
| 4 | 6 à 8 | squelette 22 · squelette wither 26 (max 3) · piglin zombifié 23 · blaze 21 (max 3) · piglin brute 8 (max 1) |
| 5 | 7 à 9 | squelette 19 · squelette wither 27 (max 4) · piglin zombifié 22 · blaze 22 (max 3) · piglin brute 10 (max 2) |

**Difficile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | squelette 50 · squelette wither 20 (max 2) · piglin zombifié 30 |
| 2 | 4 à 5 | squelette 40 · squelette wither 20 (max 2) · piglin zombifié 25 · blaze 15 (max 1) |
| 3 | 5 à 6 | squelette 33 · squelette wither 24 (max 3) · piglin zombifié 25 · blaze 18 (max 2) |
| 4 | 6 à 7 | squelette 25 · squelette wither 25 (max 3) · piglin zombifié 22 · blaze 22 (max 2) · piglin brute 6 (max 1) |
| 5 | 6 à 8 | squelette 22 · squelette wither 26 (max 3) · piglin zombifié 23 · blaze 21 (max 3) · piglin brute 8 (max 1) |
| 6 | 7 à 9 | squelette 19 · squelette wither 27 (max 4) · piglin zombifié 22 · blaze 22 (max 3) · piglin brute 10 (max 2) |
| 7 | 8 à 10 | squelette 17 · squelette wither 27 (max 4) · piglin zombifié 24 · blaze 20 (max 3) · piglin brute 12 (max 2) |

### Mixte (nouveau) — `mixed_portal`

3 / 5 / 7 vagues. Zombies et squelettes en base. Les pillagers (arbalète) arrivent à la vague 2 du plan, les vindicators (hache) et slimes à la 3, creepers et sorcières à la 4, endermen à la 5. Plafonds par vague : creeper 3, enderman 2, sorcière 2, slime 2. Taille des slimes : tirage vanilla.

**Facile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | zombie 45 · squelette 40 · bébé zombie 15 |
| 2 | 4 à 5 | zombie 35 · squelette 30 · bébé zombie 10 · husk 10 · pillager (arbalète) 15 |
| 3 | 6 à 8 | zombie 20 · squelette 20 · husk 8 · stray 7 · pillager (arbalète) 12 · vindicator (hache) 10 · creeper 12 (max 3) · sorcière 5 (max 2) · slime 6 (max 2) |

**Normal**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | zombie 45 · squelette 40 · bébé zombie 15 |
| 2 | 4 à 5 | zombie 35 · squelette 30 · bébé zombie 10 · husk 10 · pillager (arbalète) 15 |
| 3 | 5 à 6 | zombie 25 · squelette 25 · bébé zombie 5 · husk 10 · pillager (arbalète) 15 · vindicator (hache) 10 · slime 10 (max 2) |
| 4 | 7 à 9 | zombie 17 · squelette 17 · husk 8 · stray 6 · pillager (arbalète) 12 · vindicator (hache) 10 · creeper 12 (max 3) · enderman 5 (max 2) · sorcière 7 (max 2) · slime 6 (max 2) |
| 5 | 8 à 10 | zombie 15 · squelette 15 · husk 8 · stray 7 · bogged 3 · pillager (arbalète) 11 · vindicator (hache) 10 · creeper 12 (max 3) · enderman 7 (max 2) · sorcière 7 (max 2) · slime 5 (max 2) |

**Difficile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | zombie 45 · squelette 40 · bébé zombie 15 |
| 2 | 4 à 5 | zombie 35 · squelette 30 · bébé zombie 10 · husk 10 · pillager (arbalète) 15 |
| 3 | 5 à 6 | zombie 25 · squelette 25 · bébé zombie 5 · husk 10 · pillager (arbalète) 15 · vindicator (hache) 10 · slime 10 (max 2) |
| 4 | 6 à 8 | zombie 20 · squelette 20 · husk 8 · stray 7 · pillager (arbalète) 12 · vindicator (hache) 10 · creeper 12 (max 3) · sorcière 5 (max 2) · slime 6 (max 2) |
| 5 | 7 à 9 | zombie 17 · squelette 17 · husk 8 · stray 6 · pillager (arbalète) 12 · vindicator (hache) 10 · creeper 12 (max 3) · enderman 5 (max 2) · sorcière 7 (max 2) · slime 6 (max 2) |
| 6 | 8 à 10 | zombie 15 · squelette 15 · husk 8 · stray 7 · bogged 3 · pillager (arbalète) 11 · vindicator (hache) 10 · creeper 12 (max 3) · enderman 7 (max 2) · sorcière 7 (max 2) · slime 5 (max 2) |
| 7 | 10 à 12 | zombie 13 · squelette 13 · husk 8 · stray 7 · bogged 5 · pillager (arbalète) 11 · vindicator (hache) 11 · creeper 12 (max 3) · enderman 8 (max 2) · sorcière 7 (max 2) · slime 5 (max 2) |

### Pillager, mini-raid (nouveau) — `pillager_portal`

**Mini-raid dans un portail**, inspiré des raids vanilla (qui ont aussi 3 / 5 / 7 vagues selon la difficulté) : pillagers à l'arbalète, vindicators à la hache, sorcières, puis evokers et ravageurs. **En difficile, la dernière vague ajoute un illusionniste garanti** (en plus du tirage). Le ravageur et l'evoker sont plafonnés par vague. **Mode `kill_all` (validé)** : comme dans un raid, il faut tuer toute la vague avant que la suivante démarre, y compris en portail naturel. Champs de portail proposés : `"wave_mode": "kill_all"`, `pause_between_waves_ticks` 160.

**Facile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | pillager (arbalète) 70 · vindicator (hache) 30 |
| 2 | 4 à 5 | pillager (arbalète) 60 · vindicator (hache) 40 |
| 3 | 6 à 7 | pillager (arbalète) 40 · vindicator (hache) 35 · sorcière 12 (max 2) · ravageur 13 (max 1) |

**Normal**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | pillager (arbalète) 70 · vindicator (hache) 30 |
| 2 | 4 à 5 | pillager (arbalète) 60 · vindicator (hache) 40 |
| 3 | 5 à 6 | pillager (arbalète) 45 · vindicator (hache) 30 · sorcière 10 (max 2) · ravageur 15 (max 2) |
| 4 | 6 à 8 | pillager (arbalète) 35 · vindicator (hache) 35 · sorcière 10 (max 2) · evoker 8 (max 1) · ravageur 12 (max 1) |
| 5 | 7 à 9 | pillager (arbalète) 30 · vindicator (hache) 35 · sorcière 10 (max 2) · evoker 10 (max 2) · ravageur 15 (max 2) |

**Difficile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | pillager (arbalète) 70 · vindicator (hache) 30 |
| 2 | 4 à 5 | pillager (arbalète) 60 · vindicator (hache) 40 |
| 3 | 5 à 6 | pillager (arbalète) 45 · vindicator (hache) 30 · sorcière 10 (max 2) · ravageur 15 (max 2) |
| 4 | 6 à 7 | pillager (arbalète) 40 · vindicator (hache) 35 · sorcière 12 (max 2) · ravageur 13 (max 1) |
| 5 | 6 à 8 | pillager (arbalète) 35 · vindicator (hache) 35 · sorcière 10 (max 2) · evoker 8 (max 1) · ravageur 12 (max 1) |
| 6 | 7 à 9 | pillager (arbalète) 30 · vindicator (hache) 35 · sorcière 10 (max 2) · evoker 10 (max 2) · ravageur 15 (max 2) |
| 7 | 8 à 11 | pillager (arbalète) 28 · vindicator (hache) 33 · sorcière 10 (max 2) · evoker 11 (max 2) · ravageur 18 (max 2) — **en plus : 1 illusionniste garanti** |

### Creeper — `creeper_portal`

**2 vagues quelle que soit la difficulté.** La difficulté joue sur le nombre de creepers et sur la part de creepers chargés (plafonnés à 3 par vague). Pas de dégâts de blocs (voir §6). Champs de portail proposés : `spawn_interval_ticks` 40 (évite les réactions en chaîne), `pause_between_waves_ticks` 200.

**Facile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 2 à 3 | creeper 100 |
| 2 | 3 à 4 | creeper 100 |

**Normal**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | creeper 100 |
| 2 | 4 à 5 | creeper 85 · creeper chargé 15 (max 3) |

**Difficile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 4 à 5 | creeper 100 |
| 2 | 6 à 8 | creeper 70 · creeper chargé 30 (max 3) |

### Enderman — `enderman_portal`

**3 vagues au maximum** : 2 en facile (validé), 3 en normal et difficile. La difficulté joue sur le nombre d'endermen et sur la part d'endermites. Champs de portail proposés : `spawn_interval_ticks` 60, `pause_between_waves_ticks` 160.

**Facile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 1 à 2 | enderman 100 |
| 2 | 2 à 3 | enderman 85 · endermite 15 |

**Normal**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 2 à 3 | enderman 85 · endermite 15 |
| 2 | 3 à 4 | enderman 80 · endermite 20 |
| 3 | 4 à 5 | enderman 75 · endermite 25 |

**Difficile**

| Vague | Mobs | Répartition (poids) |
|---|---|---|
| 1 | 3 à 4 | enderman 75 · endermite 25 |
| 2 | 4 à 5 | enderman 70 · endermite 30 |
| 3 | 5 à 6 | enderman 65 · endermite 35 |

**Apparition naturelle** (`natural_weight` dans chaque fichier, décidé le 2026-12-10) : communs 30 (zombie, squelette), moyens 15 (drowned, mixte), rares 5 (Nether, creeper, enderman, pillager). Soit environ 27 %, 14 % et 5 % par portail. Le portail Nether apparaît partout pour l'instant ; la limite par biome viendra avec les mobs du mod.

## 5. Boss temporaires (à créer en fin de session)

Un boss provisoire par type de portail, pour tester la fin du rituel (et les 5 % de boss naturel) avant les vrais boss. Sur le modèle de `boss/ZombieLordEntity` (déjà existant) : mob vanilla agrandi, statistiques réglables, `PortalBoss`. Ils vivent dans `boss/temp/` pour être supprimés ou transformés d'un coup. Plus tard, le champ `boss` de chaque `portal_type` pointe vers les vrais boss et lieutenants de `MOB.md`.

| Portail | Boss temporaire | Base vanilla |
|---|---|---|
| Zombie | `zombie_lord` (existant) | zombie agrandi, casque d'or |
| Squelette | `skeleton_lord` | squelette ou stray agrandi, arc |
| Creeper | `creeper_lord` | creeper chargé agrandi, sans dégâts de blocs |
| Drowned | `drowned_lord` | drowned agrandi, trident |
| Nether | `nether_lord` | piglin brute ou squelette wither agrandi |
| Enderman | `enderman_lord` | enderman agrandi |
| Mixte | `mixed_lord` | zombie ou squelette agrandi |
| Pillager | `pillager_lord` | vindicator agrandi avec bannière de raid (validé) |

Les noms `*_lord` sont provisoires : ne pas les confondre avec Morvak, Ossyra, Pyrrax, Vaëth, Ignar.

## 6. Décisions validées et notes pour la session code

**Validé par Melvin (2026-12-10)**
- Difficulté : celle du monde. NIGHTMARE : uniquement invoqué par le joueur, jamais naturel.
- Enderman à 2 vagues en facile. Portail mixte `mixed_portal` (id nouveau), avec pillagers (arbalète), vindicators (hache), sorcières et slimes (taille au tirage vanilla).
- `pillager_portal` : mini-raid. **On tue toute la vague avant la suivante**, comme en rituel et comme un raid vanilla (pas de mode continu). Illusionniste garanti à la dernière vague en difficile. Boss `pillager_lord` avec bannière de raid.
- Nether : piglins zombifiés et **piglins brutes en petit nombre** (pas de piglins ordinaires). Les brutes sont immunisées contre la zombification dans l'Overworld grâce au **sérum d'anti-zombification** (explication de lore : la faction des frères compte des piglins). Les piglins zombifiés ciblent le joueur dès l'apparition.
- Creepers de portail : **pas de dégâts de blocs** pour l'instant (ils explosent comme dans l'eau ; les entités subissent toujours les dégâts). Réglable en config.
- Poids et effectifs : réglés par Melvin en test avec la session code.

**Notes pour la session code**
1. **Piglins zombifiés** : neutres en vanilla. Les mettre en colère contre le joueur ciblé dès l'apparition (système `Angerable`), pas seulement `setTarget`, sinon ils peuvent oublier le joueur.
2. **Bannière du `pillager_lord`** : bannière de raid (bannière sinistre) sur la tête. Ne pas lui donner le statut de capitaine vanilla : tuer un capitaine donne Bad Omen, qui déclencherait un vrai raid de village. À confirmer par Melvin.
3. **Creepers sans dégâts de blocs** : intercepter l'explosion des creepers marqués `mob-invasion.portal` (type de destruction `NONE`, dégâts aux entités conservés). Un mixin est justifié ici (pas d'événement dans Fabric API), à confirmer. Ajouter `portal_creeper_block_damage` (défaut `false`) dans `ModConfig`, Mod Menu et README.
4. **Piglins brutes** : les rendre immunes à la zombification à l'apparition (`setImmuneToZombification(true)` sur `AbstractPiglinEntity`, nom exact à vérifier dans les mappings Yarn 1.21.1), sans item ni enchantement pour l'instant. Le « sérum d'anti-zombification » est la justification de lore ; son éventuel objet est à décider plus tard par Melvin (noté dans `ITEM.md`).
5. **Mode `kill_all` en naturel** : le portail pillager attend la mort de toute la vague. L'aube le ferme quand même au milieu d'une vague (règle générale).

