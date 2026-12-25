package net.melvunx.mobinvasion.enchantment;

import net.melvunx.mobinvasion.MobInvasion;
import net.melvunx.mobinvasion.registry.ModEffects;
import net.melvunx.mobinvasion.registry.ModItemTags;

import net.minecraft.enchantment.EnchantmentLevelBasedValue;
import net.minecraft.enchantment.effect.value.AddEnchantmentEffect;
import net.minecraft.component.EnchantmentEffectComponentTypes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.loot.condition.AnyOfLootCondition;
import net.minecraft.loot.condition.EntityPropertiesLootCondition;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.predicate.entity.EntityEffectPredicate;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.registry.RegistryEntryLookup;
import net.minecraft.world.World;

import java.util.List;

/**
 * Enchantements du mod. En 1.21.1 ils sont data-driven : il n'y a rien à enregistrer en Java, seulement des
 * clés et une définition que le datagen écrit dans {@code data/mob-invasion/enchantment/}. Les effets
 * n'ont pas de composant : le code des objets lit simplement le niveau.
 */
public final class ModEnchantments {
	public static final RegistryKey<Enchantment> DIMENSIONAL_PERSISTENCE = key("dimensional_persistence");
	public static final RegistryKey<Enchantment> DIMENSIONAL_EFFICIENCY = key("dimensional_efficiency");
	public static final RegistryKey<Enchantment> DIMENSIONAL_CAPACITY = key("dimensional_capacity");

	/** Foreuse : moins de ralentissement. Incompatible avec {@link #DRILL_PIERCING}. */
	public static final RegistryKey<Enchantment> DRILL_SERVOS = key("drill_servos");
	/** Foreuse : plus de dégâts. */
	public static final RegistryKey<Enchantment> DRILL_PIERCING = key("drill_piercing");

	/** Foreuse : mine une zone. Compatible avec les deux autres. */
	public static final RegistryKey<Enchantment> DRILL_EXCAVATION = key("drill_excavation");

	/** Bouclier-porte : le coup de bouclier repousse plus loin. */
	public static final RegistryKey<Enchantment> SHIELD_KNOCKBACK = key("shield_knockback");

	/** Armes qui étourdissent : augmente la chance d'étourdir. */
	public static final RegistryKey<Enchantment> STUNNING = key("stunning");

	/** Casques : après un étourdissement, Vitesse pendant quelques secondes. */
	public static final RegistryKey<Enchantment> COOL_HEAD = key("cool_head");

	/** Pelle du déterré : la Sape ralentit plus longtemps et plus fort. */
	public static final RegistryKey<Enchantment> DEEP_SAP = key("deep_sap");
	/** Pelle du déterré : dégâts bonus sur une cible ralentie ou étourdie. */
	public static final RegistryKey<Enchantment> FINISHER = key("finisher");

	/** Lame du déterré : la Fente repousse plus loin. Incompatible avec {@link #LUNGE_DAMAGE}. */
	public static final RegistryKey<Enchantment> LUNGE_KNOCKBACK = key("lunge_knockback");
	/** Lame du déterré : la Fente fait plus de dégâts. */
	public static final RegistryKey<Enchantment> LUNGE_DAMAGE = key("lunge_damage");
	public static final TagKey<Enchantment> LUNGE_EXCLUSIVE_SET = TagKey.of(RegistryKeys.ENCHANTMENT,
			MobInvasion.id("exclusive_set/lunge"));

	/** Hache du déterré : le Tourbillon dure plus de tours. Incompatible avec {@link #WHIRL_TORNADO}. */
	public static final RegistryKey<Enchantment> WHIRL_DURATION = key("whirl_duration");
	/** Hache du déterré : le Tourbillon se termine par une rafale qui repousse les mobs hostiles. */
	public static final RegistryKey<Enchantment> WHIRL_TORNADO = key("whirl_tornado");
	public static final TagKey<Enchantment> WHIRL_EXCLUSIVE_SET = TagKey.of(RegistryKeys.ENCHANTMENT,
			MobInvasion.id("exclusive_set/whirl"));

	/** Lance-côtes : les éclats vont plus loin. */
	public static final RegistryKey<Enchantment> RIBCAGE_RANGE = key("ribcage_range");
	/** Lance-côtes : cône plus large, éclats moins forts. Incompatible avec {@link #RIBCAGE_FOCUS}. */
	public static final RegistryKey<Enchantment> RIBCAGE_SPREAD = key("ribcage_spread");
	/** Lance-côtes : cône resserré, éclats plus forts. */
	public static final RegistryKey<Enchantment> RIBCAGE_FOCUS = key("ribcage_focus");
	/** Lance-côtes : un cran de plus dans le tambour par niveau. */
	public static final RegistryKey<Enchantment> RIBCAGE_DRUM = key("ribcage_drum");
	public static final TagKey<Enchantment> RIBCAGE_EXCLUSIVE_SET = TagKey.of(RegistryKeys.ENCHANTMENT,
			MobInvasion.id("exclusive_set/ribcage"));

	/** Les enchantements de foreuse s'excluent : il faut choisir entre mobilité et dégâts. */
	public static final TagKey<Enchantment> DRILL_EXCLUSIVE_SET = TagKey.of(RegistryKeys.ENCHANTMENT,
			MobInvasion.id("exclusive_set/drill"));

	/** Tous les enchantements du mod, dans l'ordre d'affichage. */
	public static final List<RegistryKey<Enchantment>> ALL = List.of(DIMENSIONAL_PERSISTENCE, DIMENSIONAL_EFFICIENCY,
			DIMENSIONAL_CAPACITY, DRILL_SERVOS, DRILL_PIERCING,
			DRILL_EXCAVATION, SHIELD_KNOCKBACK, STUNNING, COOL_HEAD, DEEP_SAP, FINISHER,
			LUNGE_KNOCKBACK, LUNGE_DAMAGE, WHIRL_DURATION, WHIRL_TORNADO,
			RIBCAGE_RANGE, RIBCAGE_SPREAD, RIBCAGE_FOCUS, RIBCAGE_DRUM);

	public static final int MAX_LEVEL = 3;
	public static final int MAX_PIERCING_LEVEL = 4;
	public static final int MAX_SHIELD_LEVEL = 2;
	public static final int MAX_STUNNING_LEVEL = 3;
	public static final int MAX_COOL_HEAD_LEVEL = 3;
	public static final int MAX_LUNGE_KNOCKBACK_LEVEL = 2;
	public static final int MAX_WHIRL_DURATION_LEVEL = 2;
	public static final int MAX_RIBCAGE_SPREAD_LEVEL = 2;
	private static final int WEIGHT = 2;
	private static final int ANVIL_COST = 4;
	/** Dégâts bonus du Coup de grâce : 1,5 au niveau I, puis +1 par niveau (provisoire, à régler en jeu). */
	private static final float FINISHER_BASE_DAMAGE = 1.5F;
	private static final float FINISHER_DAMAGE_STEP = 1.0F;

	private ModEnchantments() {
	}

	private static RegistryKey<Enchantment> key(String name) {
		return RegistryKey.of(RegistryKeys.ENCHANTMENT, MobInvasion.id(name));
	}

	/** Appelé par le datagen : écrit les définitions JSON. */
	public static void bootstrap(Registerable<Enchantment> registerable) {
		RegistryEntryLookup<Item> items = registerable.getRegistryLookup(RegistryKeys.ITEM);
		register(registerable, DIMENSIONAL_PERSISTENCE, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_DIMENSIONAL_PERSISTENCE), WEIGHT, MAX_LEVEL,
				Enchantment.leveledCost(15, 10), Enchantment.leveledCost(45, 10), ANVIL_COST,
				AttributeModifierSlot.ANY)));
		register(registerable, DIMENSIONAL_EFFICIENCY, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_DIMENSIONAL_EFFICIENCY), WEIGHT, MAX_LEVEL,
				Enchantment.leveledCost(15, 10), Enchantment.leveledCost(45, 10), ANVIL_COST,
				AttributeModifierSlot.ANY)));
		register(registerable, DIMENSIONAL_CAPACITY, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_DIMENSIONAL_CAPACITY), WEIGHT, MAX_LEVEL,
				Enchantment.leveledCost(15, 10), Enchantment.leveledCost(45, 10), ANVIL_COST,
				AttributeModifierSlot.ANY)));

		// Coûts plus bas que les enchantements dimensionnels, pour que le niveau IV reste obtenable à la table
		RegistryEntryList<Enchantment> exclusive = registerable.getRegistryLookup(RegistryKeys.ENCHANTMENT)
				.getOrThrow(DRILL_EXCLUSIVE_SET);
		register(registerable, DRILL_SERVOS, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_DRILL), WEIGHT, MAX_LEVEL,
				Enchantment.leveledCost(10, 10), Enchantment.leveledCost(40, 10), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)).exclusiveSet(exclusive));
		register(registerable, DRILL_PIERCING, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_DRILL), WEIGHT, MAX_PIERCING_LEVEL,
				Enchantment.leveledCost(5, 9), Enchantment.leveledCost(30, 9), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)).exclusiveSet(exclusive));
		register(registerable, DRILL_EXCAVATION, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_DRILL), 1, MAX_LEVEL,
				Enchantment.leveledCost(10, 12), Enchantment.leveledCost(40, 12), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)));
		register(registerable, SHIELD_KNOCKBACK, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_DOOR_SHIELD), WEIGHT, MAX_SHIELD_LEVEL,
				Enchantment.leveledCost(10, 12), Enchantment.leveledCost(40, 12), ANVIL_COST,
				AttributeModifierSlot.HAND)));
		register(registerable, STUNNING, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_STUNNING), WEIGHT, MAX_STUNNING_LEVEL,
				Enchantment.leveledCost(10, 10), Enchantment.leveledCost(40, 10), ANVIL_COST,
				AttributeModifierSlot.HAND)));
		// Tête froide : tous les casques enchantables (étiquette vanilla), actif seulement porté sur la tête
		register(registerable, COOL_HEAD, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ItemTags.HEAD_ARMOR_ENCHANTABLE), WEIGHT, MAX_COOL_HEAD_LEVEL,
				Enchantment.leveledCost(10, 10), Enchantment.leveledCost(40, 10), ANVIL_COST,
				AttributeModifierSlot.HEAD)));
		bootstrapRisen(registerable, items);
	}

	/** Enchantements des armes du déterré (ajoutés au fil des armes). */
	private static void bootstrapRisen(Registerable<Enchantment> registerable, RegistryEntryLookup<Item> items) {
		register(registerable, DEEP_SAP, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_RISEN_SHOVEL), WEIGHT, MAX_LEVEL,
				Enchantment.leveledCost(10, 10), Enchantment.leveledCost(40, 10), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)));
		// Coup de grâce : l'effet « damage » est le même que Tranchant, mais il ne joue que si la cible a l'un des
		// deux effets. La condition se lit sur la victime (THIS) au moment où les dégâts sont calculés.
		LootCondition.Builder slowedOrStunned = AnyOfLootCondition.builder(
				EntityPropertiesLootCondition.builder(LootContext.EntityTarget.THIS, EntityPredicate.Builder.create()
						.effects(EntityEffectPredicate.Builder.create().addEffect(StatusEffects.SLOWNESS))),
				EntityPropertiesLootCondition.builder(LootContext.EntityTarget.THIS, EntityPredicate.Builder.create()
						.effects(EntityEffectPredicate.Builder.create().addEffect(ModEffects.STUN))));
		register(registerable, FINISHER, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_FINISHER), WEIGHT, MAX_LEVEL,
				Enchantment.leveledCost(10, 10), Enchantment.leveledCost(40, 10), ANVIL_COST,
				AttributeModifierSlot.MAINHAND))
				.addEffect(EnchantmentEffectComponentTypes.DAMAGE,
						new AddEnchantmentEffect(EnchantmentLevelBasedValue.linear(FINISHER_BASE_DAMAGE, FINISHER_DAMAGE_STEP)),
						slowedOrStunned));

		// Lame : les deux enchantements de Fente s'excluent (reculer plus loin ou frapper plus fort). Leur niveau est
		// lu par la Fente elle-même, pas par un effet de dégâts : un coup normal de l'épée n'en profite pas
		RegistryEntryList<Enchantment> lungeExclusive = registerable.getRegistryLookup(RegistryKeys.ENCHANTMENT)
				.getOrThrow(LUNGE_EXCLUSIVE_SET);
		register(registerable, LUNGE_KNOCKBACK, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_RISEN_BLADE), WEIGHT, MAX_LUNGE_KNOCKBACK_LEVEL,
				Enchantment.leveledCost(10, 12), Enchantment.leveledCost(40, 12), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)).exclusiveSet(lungeExclusive));
		register(registerable, LUNGE_DAMAGE, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_RISEN_BLADE), WEIGHT, MAX_LEVEL,
				Enchantment.leveledCost(10, 10), Enchantment.leveledCost(40, 10), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)).exclusiveSet(lungeExclusive));

		// Hache : choisir entre plus de tours et la rafale finale. Niveaux lus par le Tourbillon lui-même
		RegistryEntryList<Enchantment> whirlExclusive = registerable.getRegistryLookup(RegistryKeys.ENCHANTMENT)
				.getOrThrow(WHIRL_EXCLUSIVE_SET);
		register(registerable, WHIRL_DURATION, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_RISEN_AXE), WEIGHT, MAX_WHIRL_DURATION_LEVEL,
				Enchantment.leveledCost(10, 12), Enchantment.leveledCost(40, 12), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)).exclusiveSet(whirlExclusive));
		register(registerable, WHIRL_TORNADO, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_RISEN_AXE), 1, 1,
				Enchantment.leveledCost(20, 0), Enchantment.leveledCost(50, 0), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)).exclusiveSet(whirlExclusive));

		// Lance-côtes : niveaux lus par le tir (portée, cône, dégâts) et par le tambour (capacité)
		RegistryEntryList<Enchantment> ribcageExclusive = registerable.getRegistryLookup(RegistryKeys.ENCHANTMENT)
				.getOrThrow(RIBCAGE_EXCLUSIVE_SET);
		register(registerable, RIBCAGE_RANGE, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_RIB_LAUNCHER), WEIGHT, MAX_LEVEL,
				Enchantment.leveledCost(10, 10), Enchantment.leveledCost(40, 10), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)));
		register(registerable, RIBCAGE_SPREAD, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_RIB_LAUNCHER), WEIGHT, MAX_RIBCAGE_SPREAD_LEVEL,
				Enchantment.leveledCost(10, 12), Enchantment.leveledCost(40, 12), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)).exclusiveSet(ribcageExclusive));
		register(registerable, RIBCAGE_FOCUS, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_RIB_LAUNCHER), WEIGHT, MAX_RIBCAGE_SPREAD_LEVEL,
				Enchantment.leveledCost(10, 12), Enchantment.leveledCost(40, 12), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)).exclusiveSet(ribcageExclusive));
		register(registerable, RIBCAGE_DRUM, Enchantment.builder(Enchantment.definition(
				items.getOrThrow(ModItemTags.ENCHANTABLE_RIB_LAUNCHER), WEIGHT, MAX_RIBCAGE_SPREAD_LEVEL,
				Enchantment.leveledCost(15, 10), Enchantment.leveledCost(45, 10), ANVIL_COST,
				AttributeModifierSlot.MAINHAND)));
	}

	private static void register(Registerable<Enchantment> registerable, RegistryKey<Enchantment> key,
								 Enchantment.Builder builder) {
		registerable.register(key, builder.build(key.getValue()));
	}

	/** Niveau d'un enchantement sur un objet, 0 s'il n'y est pas. Les enchantements viennent du registre du monde. */
	public static int level(World world, RegistryKey<Enchantment> key, ItemStack stack) {
		return world.getRegistryManager().getOptional(RegistryKeys.ENCHANTMENT)
				.flatMap(registry -> registry.getEntry(key))
				.map(entry -> EnchantmentHelper.getLevel(entry, stack))
				.orElse(0);
	}

	/**
	 * Même chose sans monde : utile pour une infobulle, qui n'a pas de {@code World}. On parcourt les
	 * enchantements portés par l'objet et on compare leur clé.
	 */
	public static int level(RegistryKey<Enchantment> key, ItemStack stack) {
		// Gère aussi les livres enchantés, qui rangent leurs enchantements dans un autre composant
		ItemEnchantmentsComponent enchantments = EnchantmentHelper.getEnchantments(stack);
		for (RegistryEntry<Enchantment> entry : enchantments.getEnchantments()) {
			if (entry.matchesKey(key)) {
				return enchantments.getLevel(entry);
			}
		}
		return 0;
	}
}
