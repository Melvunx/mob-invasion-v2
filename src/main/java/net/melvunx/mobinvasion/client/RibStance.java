package net.melvunx.mobinvasion.client;

import net.melvunx.mobinvasion.item.RibLauncher;
import net.melvunx.mobinvasion.item.RibLauncherItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Quels joueurs sont en train de viser, tirer ou recharger au Lance-côtes, et de quel bras. Pendant ce temps,
 * l'autre main sert au geste : ce qu'elle tient ne doit pas être dessiné à la troisième personne. Un bouclier, lui,
 * fait l'aller-retour entre cette main et le dos.
 */
public final class RibStance {
	private static final int SHOOT_TICKS = 12;
	private static final int RELOAD_TICKS = 36;
	/** Durée pour passer le bouclier dans le dos, et autant pour le reprendre. */
	private static final int STOW_TICKS = 7;
	/** Le bras part en arrière et un peu sur le côté au milieu du mouvement (radians). */
	private static final float REACH_PITCH = 1.0F;
	private static final float REACH_ROLL = 0.35F;

	private static final Map<PlayerEntity, Stance> STANCES = new WeakHashMap<>();

	/**
	 * @param since âge du joueur quand ses deux mains ont été prises (conservé de la visée au tir)
	 * @param end   âge auquel le geste finit ; une visée n'a pas de fin prévue
	 */
	private record Stance(Arm arm, int since, int end) {
	}

	/**
	 * Le bouclier en chemin ou dans le dos.
	 *
	 * @param onBack     0 = à la place de la main, 1 = dans le dos
	 * @param returning  vrai quand le geste est fini et que le bouclier revient
	 * @param armPitch   ce qu'il faut ajouter à l'angle avant-arrière du bras libre (radians)
	 * @param armRoll    ce qu'il faut ajouter à son écartement (radians)
	 */
	public record Stow(Arm freeArm, float onBack, boolean returning, float armPitch, float armRoll) {
	}

	private RibStance() {
	}

	static void onGesture(PlayerEntity player, Identifier animation, Arm arm) {
		Stance last = STANCES.get(player);
		int age = player.age;
		int duration;
		if (animation.equals(RibLauncher.AIM)) {
			duration = Integer.MAX_VALUE - age;
		} else if (animation.equals(RibLauncher.SHOOT)) {
			duration = SHOOT_TICKS;
		} else if (animation.equals(RibLauncher.RELOAD)) {
			duration = RELOAD_TICKS;
		} else {
			// Geste interrompu : on commence à reprendre le bouclier
			if (last != null && age < last.end()) {
				STANCES.put(player, new Stance(last.arm(), last.since(), age));
			}
			return;
		}
		int since = age;
		if (last != null) {
			// Geste enchaîné, ou relancé pendant le retour : le bouclier repart d'où il est
			since = age < last.end() ? last.since() : age - (int) (onBack(last, age) * STOW_TICKS);
		}
		STANCES.put(player, new Stance(arm, since, age + duration));
	}

	/** @return le bras qui tient le lance-côtes pendant un geste, ou null si le joueur a les mains libres */
	private static Arm busyArm(PlayerEntity player) {
		Stance stance = STANCES.get(player);
		return stance != null && player.age < stance.end() && holdsLauncher(player, stance.arm()) ? stance.arm() : null;
	}

	/** Vrai si l'objet de ce bras ne doit pas être dessiné dans la main. */
	public static boolean hidesItem(LivingEntity entity, Arm arm, ItemStack stack) {
		if (!(entity instanceof PlayerEntity player)) {
			return false;
		}
		Arm busy = busyArm(player);
		if (busy != null) {
			return arm != busy;
		}
		Stow stow = stow(player, 0);
		return stow != null && stow.freeArm() == arm && stack.getItem() instanceof ShieldItem;
	}

	/** @return le bouclier hors de la main à cet instant, ou null s'il n'y en a pas */
	public static Stow stow(PlayerEntity player, float tickDelta) {
		Stance stance = STANCES.get(player);
		if (stance == null || !holdsLauncher(player, stance.arm())) {
			return null;
		}
		Arm free = stance.arm().getOpposite();
		if (!(stack(player, free).getItem() instanceof ShieldItem)) {
			return null;
		}
		float now = player.age + tickDelta;
		boolean returning = now >= stance.end();
		// Avancement du mouvement en cours : poser, ou reprendre
		float t = Math.min(1, (now - (returning ? stance.end() : stance.since())) / STOW_TICKS);
		if (returning && t >= 1) {
			return null;
		}
		float reach = MathHelper.sin((float) Math.PI * t);
		// Dans le modèle, l'écartement du bras gauche est un roulis négatif
		float outward = free == Arm.LEFT ? -1 : 1;
		return new Stow(free, onBack(stance, now), returning, reach * REACH_PITCH, outward * reach * REACH_ROLL);
	}

	private static float onBack(Stance stance, float now) {
		float there = smooth((Math.min(now, stance.end()) - stance.since()) / STOW_TICKS);
		return now < stance.end() ? there : there * (1 - smooth((now - stance.end()) / STOW_TICKS));
	}

	private static float smooth(float t) {
		t = MathHelper.clamp(t, 0, 1);
		return t * t * (3 - 2 * t);
	}

	private static ItemStack stack(PlayerEntity player, Arm arm) {
		return player.getStackInHand(arm == player.getMainArm() ? Hand.MAIN_HAND : Hand.OFF_HAND);
	}

	/** Changer d'objet pendant le geste rend la main tout de suite. */
	private static boolean holdsLauncher(PlayerEntity player, Arm arm) {
		return stack(player, arm).getItem() instanceof RibLauncherItem;
	}
}
