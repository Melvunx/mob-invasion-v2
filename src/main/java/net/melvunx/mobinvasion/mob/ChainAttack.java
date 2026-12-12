package net.melvunx.mobinvasion.mob;

/**
 * Attaque en chaîne d'un zombie du mod : tant qu'elle dure, il avance sur sa cible et la touche à intervalles réguliers,
 * puis reste un moment sans attaquer. Reculer ou lever un bouclier la fait échouer.
 *
 * @param animation        nom de l'animation sans la variante (ex. {@code chain}) : a, b ou c est tirée à chaque chaîne
 * @param chance           part des attaques (0 à 1) remplacées par la chaîne
 * @param durationTicks    durée de la chaîne
 * @param hitIntervalTicks ticks entre deux coups ; 11 au minimum, sinon l'invulnérabilité de la cible en annule
 * @param damageMultiplier part des dégâts d'un coup normal infligée par chaque coup
 * @param recoveryTicks    pause sans attaque après la chaîne
 * @param speedBonus       bonus de vitesse pendant la chaîne (0,3 = +30 %)
 */
public record ChainAttack(String animation, float chance, int durationTicks, int hitIntervalTicks,
						  float damageMultiplier, int recoveryTicks, double speedBonus) {
}
