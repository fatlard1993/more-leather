package justfatlard.more_leather.gametest;

import java.util.List;

import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

/** An empty bundle of any colour comes apart into scraps. One with something in it does not, and what it holds is kept. */
public final class OnlyEmptyBundles implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksRender();
			world.getServer().runOnServer(server -> {
				for (String name : List.of("bundle", "red_bundle", "light_blue_bundle")) {
					ItemStack bundle = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(name)));
					BundleContents.Mutable contents = new BundleContents.Mutable();
					contents.tryInsert(new ItemStack(Items.DIAMOND, 3));
					ItemStack full = bundle.copy();
					full.set(DataComponents.BUNDLE_CONTENTS, contents.toImmutable());
					ItemStack lost = made(server, full);
					if (!lost.isEmpty()) throw new AssertionError("a " + name + " with diamonds in it comes apart into " + lost);

					ItemStack scraps = made(server, bundle);
					if (!scraps.is(Items.RABBIT_HIDE) || scraps.getCount() != 3) throw new AssertionError("an empty " + name + " makes " + scraps + ", not 3 scraps");
				}
			});
		}
	}

	private static ItemStack made(MinecraftServer server, ItemStack alone) {
		CraftingInput input = CraftingInput.of(1, 1, List.of(alone));
		return server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, server.overworld())
			.map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
	}
}
