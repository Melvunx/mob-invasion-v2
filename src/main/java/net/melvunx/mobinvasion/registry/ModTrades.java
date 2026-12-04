package net.melvunx.mobinvasion.registry;

import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.melvunx.mobinvasion.config.ModConfig;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;

import java.util.Optional;

/** Échanges ajoutés aux marchands. */
public final class ModTrades {
	/** Chez le marchand ambulant, le niveau 2 est la réserve rare : il n'en propose qu'un parmi la liste. */
	private static final int RARE_POOL = 2;
	private static final int MAX_USES = 1;
	private static final int EXPERIENCE = 10;
	private static final float PRICE_MULTIPLIER = 0.05F;

	private ModTrades() {
	}

	public static void register() {
		TradeOfferHelper.registerWanderingTraderOffers(RARE_POOL, factories -> factories.add((trader, random) -> {
			// Lu au moment où le marchand compose ses offres : la config est alors chargée
			ModConfig config = ModConfig.get();
			return new TradeOffer(new TradedItem(Items.EMERALD, config.beaconTradeEmeralds()),
					Optional.of(new TradedItem(ModItems.PORTAL_SHARD, config.beaconTradeShards())),
					new ItemStack(ModItems.DIMENSIONAL_BEACON), MAX_USES, EXPERIENCE, PRICE_MULTIPLIER);
		}));
	}
}
