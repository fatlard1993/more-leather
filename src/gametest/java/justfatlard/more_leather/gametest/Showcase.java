package justfatlard.more_leather.gametest;

import justfatlard.more_leather.Main;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.gametest.Pictures;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

/**
 * The picture for the readme and the mod page: a furnace cooking rotten flesh down into leather
 * scraps, with a pack holding what the scraps go on to make.
 */
public final class Showcase implements FabricClientGameTest {
	private static final long SEED = 20261218L;

	@Override
	public void runTest(ClientGameTestContext context) {
		// Only a picture comes of this, so without -Ppictures its world is not built at all.
		if (!Pictures.wanted()) return;
		try (TestSingleplayerContext world = Pictures.world(context, SEED)) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();
			// Leather scraps and the leather block are drawn by Pandorical's client.
			server.waitFor(s -> PandoricalApi.isAvailable(connection.getServerPlayer()));
			Pictures.stage(context, server, Pictures.MORNING);

			BlockPos furnace = server.computeOnServer(s -> {
				BlockPos spawn = connection.getServerPlayer().blockPosition();
				BlockPos at = Pictures.dryGround(s.overworld(), spawn.getX(), spawn.getZ(), 24);
				if (at == null) throw new AssertionError("no dry ground near spawn");
				s.overworld().setBlockAndUpdate(at, Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, Direction.SOUTH));
				if (!(s.overworld().getBlockEntity(at) instanceof AbstractFurnaceBlockEntity oven)) throw new AssertionError("no furnace");
				oven.setItem(0, new ItemStack(Items.ROTTEN_FLESH, 37));
				oven.setItem(1, new ItemStack(Items.COAL, 9));
				oven.setItem(2, new ItemStack(Items.RABBIT_HIDE, 11));
				return at;
			});
			Pictures.carry(server, connection,
				new ItemStack(Items.ROTTEN_FLESH, 64),
				new ItemStack(Items.RABBIT_HIDE, 24),
				new ItemStack(Items.LEATHER, 12),
				new ItemStack(Main.LEATHER_BLOCK_ITEM, 4),
				new ItemStack(Items.SADDLE),
				new ItemStack(Items.LEATHER_HORSE_ARMOR),
				new ItemStack(Items.LEATHER_CHESTPLATE),
				new ItemStack(Items.LEATHER_BOOTS));
			Pictures.open(context, server, connection, furnace);
			// Long enough for the flames and the arrow to be part way along.
			context.waitTicks(80);
			Pictures.shootScreen(context, connection, "furnace");
		}
	}
}
