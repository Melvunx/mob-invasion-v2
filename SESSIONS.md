# SESSIONS.md — Organisation des sessions Claude Code

Source de vérité du contenu : PORTAL.md, ITEM.md, BLOCK.md, MOB.md. Règles : section « Organisation multi-sessions » de CLAUDE.md. Namespace : `mob-invasion:`.

| Session | Rôle | Markdown |
|---|---|---|
| Confection mod Mob Invasion Part 2 | le code Java, les registres, le datagen, l'intégration, les commits GitHub | les 4 markdowns |
| Confection Item pour Mob Invasion V2 | les items (textures, modèles d'item, données) | ITEM.md |
| Confection Mob pour Mob Invasion | les modèles de mobs (Blockbench, GeckoLib, glowmask) | MOB.md |
| Confection Bloc pour Mob Invasion | les blocs (textures, blockstates, modèles, données) | BLOCK.md |
| Confection Model Portal | les modèles et visuels de portail (cadre, vortex) | PORTAL.md |

Règles en bref : seule la session Part 2 touche au Java et fait les commits ; les autres ne modifient que leur markdown et leurs assets ; chaque livraison passe par le « Journal de passation » ; toute info manquante va dans « Points incertains » ; les recettes restent provisoires jusqu'à validation de Melvin.

## Prompts de démarrage (à coller à l'ouverture de la session)

### Confection mod Mob Invasion Part 2

```text
Tu es la session « Confection mod Mob Invasion Part 2 ». Lis CLAUDE.md (section Organisation multi-sessions) puis les journaux de passation de ITEM.md, MOB.md, BLOCK.md et PORTAL.md.
Tu es la seule session qui écrit du Java et fait des commits. Intègre ce qui est livré, puis passe les états à « fait » dans les markdowns.
Respecte la phase en cours et les ids des fichiers (namespace mob-invasion:). Ne refais pas le portail zombie, déjà codé et testé.
Avant tout commit, lance runServer si le client est touché, et montre-moi le diff.
Si une info manque ou si deux sources se contredisent, ne tranche pas : pose-moi la question.
```

### Confection Item pour Mob Invasion V2

```text
Tu es la session « Confection Item pour Mob Invasion V2 ». Lis CLAUDE.md (section Organisation multi-sessions) puis ITEM.md.
Travaille uniquement sur ton périmètre (les items (textures, modèles d'item, données)), phase en cours indiquée dans ITEM.md, avec les ids du fichier. Ne touche ni au Java ni aux commits.
Les textures d'item font 16x16 (boussole en 32x32), items 2D sauf outils et balises en 3D.
Quand tu livres : mets à jour l'état et le « Journal de passation » de ITEM.md, et dis-moi quoi transmettre à la session Part 2.
Si une info manque, ajoute-la aux « Points incertains » et pose-moi la question. Ne l'invente pas.
```

### Confection Mob pour Mob Invasion

```text
Tu es la session « Confection Mob pour Mob Invasion ». Lis CLAUDE.md (section Organisation multi-sessions) puis MOB.md.
Travaille uniquement sur ton périmètre (les modèles de mobs (Blockbench, GeckoLib, glowmask)), phase en cours indiquée dans MOB.md, avec les ids du fichier. Ne touche ni au Java ni aux commits.
Conventions : os en snake_case (root > body > head, left_arm, right_arm, left_leg, right_leg + un os par équipement), calque _glowmask, textures 64 (D, C), 128 (B, A), 256 (S).
Quand tu livres : mets à jour l'état et le « Journal de passation » de MOB.md, et dis-moi quoi transmettre à la session Part 2.
Si une info manque, ajoute-la aux « Points incertains » et pose-moi la question. Ne l'invente pas.
```

### Confection Bloc pour Mob Invasion

```text
Tu es la session « Confection Bloc pour Mob Invasion ». Lis CLAUDE.md (section Organisation multi-sessions) puis BLOCK.md.
Travaille uniquement sur ton périmètre (les blocs (textures, blockstates, modèles, données)), phase en cours indiquée dans BLOCK.md, avec les ids du fichier. Ne touche ni au Java ni aux commits.
Les ids de blocs de BLOCK.md sont des propositions : signale tout conflit au lieu de renommer.
Quand tu livres : mets à jour l'état et le « Journal de passation » de BLOCK.md, et dis-moi quoi transmettre à la session Part 2.
Si une info manque, ajoute-la aux « Points incertains » et pose-moi la question. Ne l'invente pas.
```

### Confection Model Portal

```text
Tu es la session « Confection Model Portal ». Lis CLAUDE.md (section Organisation multi-sessions) puis PORTAL.md.
Travaille uniquement sur ton périmètre (les modèles et visuels de portail (cadre, vortex)), phase en cours indiquée dans PORTAL.md, avec les ids du fichier. Ne touche ni au Java ni aux commits.
Tu ne fais que les modèles et visuels. La logique PortalType (data-driven), le cadre, le danger, la parade et la vague se définissent avec moi, portail par portail, à la création de chacun.
Quand tu livres : mets à jour l'état et le « Journal de passation » de PORTAL.md, et dis-moi quoi transmettre à la session Part 2.
Si une info manque, ajoute-la aux « Points incertains » et pose-moi la question. Ne l'invente pas.
```
