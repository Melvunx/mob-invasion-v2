package net.melvunx.mobinvasion.config;

/**
 * Équilibrage des armes, des mobs et des effets : modifier une valeur demande de recompiler. Seuls les réglages
 * qu'un joueur ou un serveur voudrait changer restent dans {@link ModConfig}.
 */
public final class Balance {
	/** En blocs. */
	public static final int PORTAL_BOSS_BAR_RADIUS = 48;
	/** Distance à laquelle les mobs de portail te traquent la nuit, en blocs. */
	public static final int PORTAL_MOB_TARGET_RANGE = 64;
	/** Secondes sans cible avant la disparition des husks après l'aube. */
	public static final int PORTAL_MOB_DESPAWN_DELAY_SECONDS = 30;

	/** Secondes sans mort avant que les mobs du rituel brillent. */
	public static final int RITUAL_MOB_GLOW_DELAY_SECONDS = 30;

	/** Les balises réagissent à un portail à cette distance. */
	public static final int BEACON_INTERFERENCE_RADIUS = 10;
	/** Les balises s'ouvrent quand un portail est plus près. */
	public static final int BEACON_INTERFERENCE_OPEN_RADIUS = 4;

	public static final int TWIN_PORTAL_MIN_DISTANCE = 500;
	public static final int TWIN_PORTAL_MAX_DISTANCE = 1000;
	public static final int TWIN_PORTAL_MAX_ACTIVE_PAIRS = 2;

	/** Boire du lait divise l'instabilité dimensionnelle restante par cette valeur (1 = sans effet). */
	public static final int INSTABILITY_MILK_DIVISOR = 3;

	/** Secondes pendant lesquelles les portails restent ouverts, sans enchantement. */
	public static final int BOUND_RECALL_OPEN_SECONDS = 5;
	/** Secondes ajoutées par niveau de Persistance dimensionnelle. */
	public static final int BOUND_RECALL_PERSISTENCE_STEP_SECONDS = 5;
	/** Secondes avant de pouvoir réutiliser l'objet, sans enchantement. */
	public static final int BOUND_RECALL_COOLDOWN_SECONDS = 45;
	/** Secondes retirées de la recharge par niveau d'Efficacité dimensionnelle. */
	public static final int BOUND_RECALL_EFFICIENCY_STEP_SECONDS = 5;
	/** Fragments de portail que l'objet peut stocker, sans enchantement. */
	public static final int BOUND_RECALL_FUEL_CAPACITY = 16;
	/** Fragments ajoutés par niveau de Capacité dimensionnelle. */
	public static final int BOUND_RECALL_CAPACITY_STEP = 8;

	/** Secondes avant de pouvoir réutiliser l'Allumeur du Nether. */
	public static final int NETHER_IGNITER_COOLDOWN_SECONDS = 60;
	/** Secondes retirées de la recharge par niveau d'Efficacité dimensionnelle. */
	public static final int NETHER_IGNITER_EFFICIENCY_STEP_SECONDS = 10;
	/** Secondes d'ouverture après le passage du premier joueur. */
	public static final int NETHER_IGNITER_CLOSE_DELAY_SECONDS = 15;
	/** Secondes avant la fermeture d'un portail que personne n'a franchi. */
	public static final int NETHER_IGNITER_UNUSED_SECONDS = 60;

	/** Minutes d'instabilité dimensionnelle après avoir franchi le portail de mort. */
	public static final int DEATH_PORTAL_INSTABILITY_MINUTES = 10;
	/** Secondes restantes avant la fin du délai à partir desquelles la montre signale l'urgence. */
	public static final int DEATH_PORTAL_URGENT_SECONDS = 120;
	/** Secondes pendant lesquelles le portail de mort attend d'être franchi. */
	public static final int DEATH_PORTAL_OPEN_SECONDS = 60;

	/** Le Plongeur ne commence à aspirer un joueur qu'à partir de ce nombre de blocs. */
	public static final int DIVER_SUCK_MIN_DISTANCE = 4;
	/** Distance maximale en blocs pour commencer à aspirer. */
	public static final int DIVER_SUCK_MAX_DISTANCE = 10;
	/** Secondes entre deux aspirations. */
	public static final int DIVER_SUCK_COOLDOWN_SECONDS = 8;
	/** Durée maximale d'une aspiration, en ticks (20 = 1 s). */
	public static final int DIVER_SUCK_TICKS = 50;
	/** Part de la vitesse de sprint. La marche vaut environ 77 %. */
	public static final double DIVER_SUCK_PULL = 0.6;
	/** Part des PV sous laquelle le casque se brise et le Plongeur panique. */
	public static final double DIVER_PANIC_HEALTH = 0.5;
	/** Part de ses dégâts normaux pendant la panique. */
	public static final double DIVER_PANIC_DAMAGE = 0.75;
	/** Ticks entre deux coups pendant la panique (20 en temps normal). */
	public static final int DIVER_PANIC_ATTACK_TICKS = 12;
	/** Part de la traction annulée par un casque de plongée. */
	public static final double DIVER_HELMET_PULL_RESISTANCE = 0.5;

	/** En demi-cœurs. */
	public static final double DRILL_DAMAGE = 1.0;
	/** 20 ticks = 1 seconde. */
	public static final int DRILL_HIT_INTERVAL_TICKS = 5;
	/** La créature visée, plus les monstres juste devant. */
	public static final int DRILL_MAX_TARGETS = 3;
	/** Vitesse perdue tant que la foreuse tourne. */
	public static final double DRILL_SLOWDOWN = 0.5;
	/** Recul infligé à chaque coup. */
	public static final double DRILL_KNOCKBACK = 0.1;
	/** Ajoutés à chaque coup, en demi-cœurs. */
	public static final double DRILL_PIERCING_STEP = 0.25;
	/** Ralentissement retiré par niveau. */
	public static final double DRILL_SERVOS_STEP = 0.1;
	/** Blocs retirés à la portée d'une épée. */
	public static final double DRILL_RANGE_REDUCTION = 0.5;
	/** En degrés de chaque côté du viseur, pour toucher d'autres monstres. */
	public static final int DRILL_CONE_ANGLE = 20;
	/** En ticks (20 = 1 seconde). Elle ne mine pas et ne blesse pas pendant ce temps. */
	public static final int DRILL_DRAW_TICKS = 12;
	/** En ticks (20 = 1 seconde). */
	public static final int DRILL_HOLSTER_TICKS = 5;

	/** Dégâts reçus de face avant que la porte casse (la hache compte double). */
	public static final int GATEKEEPER_DOOR_HEALTH = 30;
	/** Recul du coup de porte. */
	public static final double GATEKEEPER_BASH_KNOCKBACK = 1.0;
	/** Vitesse gagnée une fois la porte brisée. */
	public static final double GATEKEEPER_RUN_SPEED_BONUS = 0.5;
	/** Part du recul qu'il ignore. */
	public static final double GATEKEEPER_KNOCKBACK_RESISTANCE = 0.33;

	/** En demi-cœurs. */
	public static final double DOOR_SHIELD_BASH_DAMAGE = 2.0;
	/** Recul sans enchantement. */
	public static final double DOOR_SHIELD_BASH_KNOCKBACK = 0.6;
	/** En secondes. */
	public static final double DOOR_SHIELD_BASH_COOLDOWN_SECONDS = 3.0;
	/** Durabilité perdue par coup qui touche. */
	public static final int DOOR_SHIELD_BASH_WEAR = 2;
	/** Lenteur ajoutée à celle d'un bouclier vanilla. */
	public static final double DOOR_SHIELD_BLOCK_SLOWDOWN = 0.25;

	/** Recul ajouté par niveau d'enchantement. */
	public static final double SHIELD_KNOCKBACK_STEP = 0.4;

	/** En secondes. */
	public static final double STUN_MOB_SECONDS = 2.0;
	/** En secondes. */
	public static final double STUN_PLAYER_SECONDS = 1.5;
	/** Multiplicateur des dégâts reçus. */
	public static final double STUN_MOB_DAMAGE_MULTIPLIER = 1.5;
	/** Multiplicateur des dégâts reçus. */
	public static final double STUN_PLAYER_DAMAGE_MULTIPLIER = 1.25;
	/** Secondes sans pouvoir être étourdi de nouveau. */
	public static final double STUN_IMMUNITY_SECONDS = 5.0;

	/** Coup de bouclier sans enchantement. */
	public static final double SHIELD_STUN_CHANCE = 0.08;

	/** Ajoutée par niveau de l'enchantement. */
	public static final double STUNNING_CHANCE_STEP = 0.06;

	/** Chance par coup de porte. */
	public static final double GATEKEEPER_STUN_CHANCE_EASY = 0.1;
	/** Chance par coup de porte. */
	public static final double GATEKEEPER_STUN_CHANCE_NORMAL = 0.15;
	/** Chance par coup de porte. */
	public static final double GATEKEEPER_STUN_CHANCE_HARD = 0.2;

	/** Force maximale du flou, 0 pour le désactiver. */
	public static final int STUN_BLUR_RADIUS = 7;

	/** Ajoutées à la durée par niveau de l'enchantement. */
	public static final double STUNNING_MOB_SECONDS_STEP = 0.5;
	/** Ajoutées à la durée par niveau de l'enchantement. */
	public static final double STUNNING_PLAYER_SECONDS_STEP = 0.25;

	/** En secondes. */
	public static final double SAP_SLOW_SECONDS = 1.5;
	/** 0 = Lenteur I. */
	public static final int SAP_SLOW_AMPLIFIER = 0;

	/** Ajoutées à la durée de la lenteur par niveau de l'enchantement. */
	public static final double DEEP_SAP_SECONDS_STEP = 0.5;

	/** Vitesse de minage en plus sur la terre, le sable et le gravier (1 = deux fois plus vite). */
	public static final double SAP_DIG_SPEED_BONUS = 0.5;

	/** Distance de la Fente de la Lame du déterré, en blocs (elle s'arrête au premier obstacle). */
	public static final double LUNGE_DISTANCE = 4.5;
	/** Secondes avant que la Lame du déterré puisse refaire une Fente. */
	public static final double LUNGE_COOLDOWN_SECONDS = 8.0;
	/** Recul infligé à chaque cible touchée par la Fente. */
	public static final double LUNGE_KNOCKBACK = 0.8;
	/** Recul en plus par niveau de Recul de fente. */
	public static final double LUNGE_KNOCKBACK_STEP = 0.4;
	/** Part des dégâts de l'arme ajoutée par niveau de Fente acérée (0.2 = +20 %). */
	public static final double LUNGE_DAMAGE_STEP = 0.2;

	/** Rayon du Tourbillon de la Hache du déterré, en blocs. */
	public static final double WHIRL_RADIUS = 3.0;
	/** Secondes avant de pouvoir refaire un Tourbillon. */
	public static final double WHIRL_COOLDOWN_SECONDS = 10.0;
	/** Part des dégâts de la hache infligée à chaque cible par tour. */
	public static final double WHIRL_DAMAGE_MULTIPLIER = 0.75;
	/** Recul du dernier tour (coupé par Tornade). */
	public static final double WHIRL_KNOCKBACK = 1.0;
	/** Durabilité perdue par Tourbillon. */
	public static final int WHIRL_WEAR = 3;

	/** Rayon de la rafale qui termine un Tourbillon avec Tornade. */
	public static final double TORNADO_RADIUS = 5.0;
	/** Force de la rafale (mobs hostiles seulement, sans dégâts). */
	public static final double TORNADO_KNOCKBACK = 1.6;

	/** Nombre de tours du Tourbillon de la Hache du déterré sans enchantement (Tourbillon prolongé en ajoute un par niveau). */
	public static final int WHIRL_BASE_TURNS = 2;

	/** Distance à laquelle la Tornade garde les mobs hostiles autour de toi, en blocs (au-dessus de leur allonge d'attaque). */
	public static final double TORNADO_ORBIT_RADIUS = 2.5;
	/** Vitesse (blocs par tick) à laquelle la Tornade attire les mobs hostiles et les fait tourner autour de toi. */
	public static final double TORNADO_PULL_SPEED = 0.3;

	/** Dégâts de chaque éclat (3 éclats par tir). */
	public static final double RIB_DAMAGE = 3.5;
	/** Distance où les dégâts des éclats atteignent leur minimum, en blocs. */
	public static final double RIB_RANGE = 12.0;
	/** Blocs de portée en plus par niveau de Portée osseuse. */
	public static final double RIB_RANGE_STEP = 4.0;
	/** Angle en degrés entre l'éclat central et chaque éclat latéral. */
	public static final double RIB_SPREAD = 14.0;
	/** Degrés ajoutés par niveau d'Éventail large. */
	public static final double RIB_SPREAD_STEP = 6.0;
	/** Part des dégâts perdue (Éventail large) ou gagnée (Concentration) par niveau. */
	public static final double RIB_DAMAGE_STEP = 0.15;
	/** Chance qu'un éclat de bobine étourdisse sa cible. */
	public static final double RIB_STUN_CHANCE = 0.35;
	/** Secondes entre deux tirs. */
	public static final double RIB_COOLDOWN_SECONDS = 0.6;
	/** Durabilité perdue par tir. */
	public static final int RIB_WEAR = 1;
	/** Secondes de visée pour un tir à pleine puissance. */
	public static final double RIB_DRAW_SECONDS = 0.75;
	/** Relâcher avant cette puissance ne tire pas. */
	public static final double RIB_MIN_POWER = 0.3;
	/** Les dégâts commencent à baisser au-delà de cette distance, en blocs. */
	public static final double RIB_FALLOFF_START = 6.0;
	/** Part des dégâts restante une fois la portée atteinte. */
	public static final double RIB_FALLOFF_MIN = 0.4;
	/** Blocs par tick à pleine puissance. */
	public static final double RIB_SPEED_BONE = 3.0;
	/** Chute ajoutée à chaque tick, en centièmes de bloc. */
	public static final double RIB_GRAVITY_BONE = 0.05;
	/** Blocs par tick à pleine puissance. */
	public static final double RIB_SPEED_SCRAP = 3.0;
	/** Chute ajoutée à chaque tick, en centièmes de bloc. */
	public static final double RIB_GRAVITY_SCRAP = 0.05;
	/** Blocs par tick à pleine puissance. */
	public static final double RIB_SPEED_COIL = 3.0;
	/** Chute ajoutée à chaque tick, en centièmes de bloc. */
	public static final double RIB_GRAVITY_COIL = 0.05;
	/** Nombre maximal d'éclats plantés dans une cible ; le plus ancien disparaît. */
	public static final int RIB_STUCK_MAX = 6;
	/** Durée pendant laquelle un éclat reste planté dans un bloc, en secondes. */
	public static final double RIB_STUCK_BLOCK_SECONDS = 10.0;
	/** Durée d'un éclat planté dans un joueur, en secondes (un mob le garde jusqu'à sa mort). */
	public static final double RIB_STUCK_PLAYER_SECONDS = 30.0;
	/** Cibles que la ferraille traverse avant de se planter dans la suivante. */
	public static final int RIB_SCRAP_PIERCE = 3;
	/** Durée de la marque sur une cible traversée, en secondes. */
	public static final double RIB_MARK_SECONDS = 5.0;
	/** Nombre maximal de marques sur une cible. */
	public static final int RIB_MARK_MAX = 3;
	/** Degrés retirés à l'ouverture par niveau de Concentration. */
	public static final double RIB_FOCUS_STEP = 4.5;
	/** Secondes ajoutées à l'armement par niveau de Concentration. */
	public static final double RIB_FOCUS_DRAW_STEP = 0.2;
	/** Blocs entre deux particules de la traînée, 0 pour la désactiver. */
	public static final double RIB_TRAIL_STEP = 1.5;

	/** Chance qu'un coup de pelle en bois étourdisse la cible (pelles vanilla seulement). */
	public static final double SHOVEL_STUN_CHANCE_WOOD = 0.03;
	/** Chance qu'un coup de pelle en pierre étourdisse la cible (pelles vanilla seulement). */
	public static final double SHOVEL_STUN_CHANCE_STONE = 0.06;
	/** Chance qu'un coup de pelle en fer étourdisse la cible (pelles vanilla seulement). */
	public static final double SHOVEL_STUN_CHANCE_IRON = 0.08;
	/** Chance qu'un coup de pelle en or étourdisse la cible (pelles vanilla seulement). */
	public static final double SHOVEL_STUN_CHANCE_GOLD = 0.12;
	/** Chance qu'un coup de pelle en diamant étourdisse la cible (pelles vanilla seulement). */
	public static final double SHOVEL_STUN_CHANCE_DIAMOND = 0.10;
	/** Chance qu'un coup de pelle en netherite étourdisse la cible (pelles vanilla seulement). */
	public static final double SHOVEL_STUN_CHANCE_NETHERITE = 0.12;
	/** Durée d'étourdissement des mobs par une pelle en bois, en secondes. */
	public static final double SHOVEL_STUN_SECONDS_WOOD = 1.0;
	/** Durée d'étourdissement des mobs par une pelle en pierre, en secondes. */
	public static final double SHOVEL_STUN_SECONDS_STONE = 1.25;
	/** Durée d'étourdissement des mobs par une pelle en fer, en secondes. */
	public static final double SHOVEL_STUN_SECONDS_IRON = 1.5;
	/** Durée d'étourdissement des mobs par une pelle en or, en secondes. */
	public static final double SHOVEL_STUN_SECONDS_GOLD = 1.75;
	/** Durée d'étourdissement des mobs par une pelle en diamant, en secondes. */
	public static final double SHOVEL_STUN_SECONDS_DIAMOND = 1.75;
	/** Durée d'étourdissement des mobs par une pelle en netherite, en secondes. */
	public static final double SHOVEL_STUN_SECONDS_NETHERITE = 2.0;
	/** Part de la durée d'étourdissement des mobs appliquée aux joueurs (0,75 = 25 % de moins). */
	public static final double SHOVEL_STUN_PLAYER_FACTOR = 0.75;

	/** La particule rétrécit si la caméra est plus proche, en blocs (évite de cacher la vue). */
	public static final double BONUS_HIT_MIN_CAMERA_DISTANCE = 1.5;

	/** Secondes retirées de la durée d'étourdissement par un casque en fer, sur joueurs et mobs. */
	public static final double STUN_HELMET_SECONDS_IRON = 0.25;
	/** Secondes retirées de la durée d'étourdissement par un casque en or, sur joueurs et mobs. */
	public static final double STUN_HELMET_SECONDS_GOLD = 0.5;
	/** Secondes retirées de la durée d'étourdissement par un casque en diamant, sur joueurs et mobs. */
	public static final double STUN_HELMET_SECONDS_DIAMOND = 0.33;
	/** Secondes retirées de la durée d'étourdissement par un casque en netherite, sur joueurs et mobs. */
	public static final double STUN_HELMET_SECONDS_NETHERITE = 0.5;
	/** Multiplicateur de la chance d'être étourdi avec un casque en fer (1 = aucun effet). */
	public static final double STUN_HELMET_CHANCE_IRON = 0.95;
	/** Multiplicateur de la chance d'être étourdi avec un casque en diamant (1 = aucun effet). */
	public static final double STUN_HELMET_CHANCE_DIAMOND = 0.85;
	/** Multiplicateur de la chance d'être étourdi avec un casque en netherite (1 = aucun effet). */
	public static final double STUN_HELMET_CHANCE_NETHERITE = 0.7;
	/** Un porteur de casque en netherite étourdi subit des dégâts normaux (sans multiplicateur d'étourdissement). */
	public static final boolean STUN_HELMET_NETHERITE_NO_BONUS = true;

	/** Secondes de Vitesse après la fin de l'étourdissement, niveau I de Tête froide. */
	public static final double COOL_HEAD_SPEED_SECONDS = 3.0;
	/** Secondes de Vitesse ajoutées par niveau supplémentaire de Tête froide. */
	public static final double COOL_HEAD_SPEED_SECONDS_STEP = 1.5;

	/** Distance devant l'attaquant à laquelle se pose la traînée d'une épée ou d'une hache, en blocs. */
	public static final double SLASH_REACH = 1.1;
	/** Demi-largeur de la traînée d'épée, en blocs. */
	public static final double SLASH_SWORD_SIZE = 1.1;
	/** Demi-largeur de la traînée de hache, en blocs. */
	public static final double SLASH_AXE_SIZE = 1.2;
	/** Demi-largeur de l'onde au sol de la pelle, en blocs. */
	public static final double SLASH_SHOVEL_SIZE = 1.2;
	/** Demi-largeur des débris de la pelle, en blocs. */
	public static final double SLASH_DEBRIS_SIZE = 0.9;
	/** En première personne, part de la taille gardée par ses propres traînées. */
	public static final double SLASH_FIRST_PERSON_SIZE = 0.6;
	/** En première personne, opacité de ses propres traînées (1 = pleine). */
	public static final double SLASH_FIRST_PERSON_ALPHA = 0.45;

	/**
	 * Épée en première personne : part de la taille gardée. Les lames sont réglées à part des autres traînées, qui
	 * étaient trop peu visibles avec les mêmes valeurs.
	 */
	public static final double SLASH_FIRST_PERSON_BLADE_SIZE = 0.75;
	/** Hache en première personne : part de la taille gardée (son croissant, plus plein, prend plus de place). */
	public static final double SLASH_FIRST_PERSON_AXE_SIZE = 0.6;
	/** Opacité des traînées d'épée, de hache et de l'anneau du Tourbillon en première personne. */
	public static final double SLASH_FIRST_PERSON_BLADE_ALPHA = 0.85;
	/** Inclinaison vers le joueur de ses traînées d'épée en première personne, en degrés. */
	public static final double SLASH_FIRST_PERSON_TILT = 40;
	/** La même pour la hache, en degrés. */
	public static final double SLASH_FIRST_PERSON_AXE_TILT = 30;

	private Balance() {
	}
}
