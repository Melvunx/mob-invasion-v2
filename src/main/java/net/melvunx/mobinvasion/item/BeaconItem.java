package net.melvunx.mobinvasion.item;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Balise en 3D. Une seule classe pour toutes les balises : modèle, textures et animations sont déduits de l'id.
 * Cette classe tourne aussi sur serveur : le rendu et la détection des portails sont fournis par le client.
 */
public class BeaconItem extends Item implements GeoItem {
	private static final String CONTROLLER = "main";
	/** Le fondu entre deux paliers donne l'ouverture progressive de la balise. */
	private static final int TRANSITION_TICKS = 10;

	private static Supplier<BeaconSignal> signal = () -> BeaconSignal.IDLE;
	private static BiConsumer<BeaconItem, Consumer<GeoRenderProvider>> renderers = (item, consumer) -> {
	};

	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

	public BeaconItem(Settings settings) {
		super(settings);
	}

	/** Appelée une fois par le client, avant le premier rendu. */
	public static void setClientHooks(Supplier<BeaconSignal> signalSource,
									  BiConsumer<BeaconItem, Consumer<GeoRenderProvider>> rendererSource) {
		signal = signalSource;
		renderers = rendererSource;
	}

	@Override
	public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
		renderers.accept(this, consumer);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(signalController(this));
	}

	/**
	 * Joue en boucle {@code animation.<id>.<palier>} selon le portail le plus proche. Partagé avec le rappel lié.
	 * Vitesse d'animation fixe : la faire varier ferait sauter l'animation (GeckoLib 4.9.6).
	 */
	static <T extends Item & GeoItem> AnimationController<T> signalController(T item) {
		return new AnimationController<>(item, CONTROLLER, TRANSITION_TICKS, state -> {
			String name = "animation." + Registries.ITEM.getId(item).getPath() + "." + signal.get().animation();
			return state.setAndContinue(RawAnimation.begin().thenLoop(name));
		});
	}

	/** Un portail est à portée : l'animation d'interférence passe devant l'état propre de l'objet. */
	static boolean signalActive() {
		return signal.get() != BeaconSignal.IDLE;
	}

	/** Nom de l'état d'interférence en cours : {@code idle}, {@code interference}… */
	static String signalName() {
		return signal.get().animation();
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}
}
