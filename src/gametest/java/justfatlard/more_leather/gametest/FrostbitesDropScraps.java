package justfatlard.more_leather.gametest;

import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Frostbite;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

/**
 * A frostbite drops leather scraps as its zombie siblings do, and more for leather it wears.
 *
 * <p>26.4's frostbite is a zombie that drops rotten flesh, and was left out of both the undead's
 * scraps and the leather-armour bonus. Twenty plain ones are killed, which all coming up empty at
 * 0-1 each would take one chance in a million; then one in leather boots, which always gives three.
 */
public final class FrostbitesDropScraps implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			world.getConnection().waitForChunksRender();
			server.runOnServer(s -> s.setDifficulty(Difficulty.NORMAL, true));

			int plain = scraps(context, server, 20, false, 0);
			if (plain == 0) throw new AssertionError("twenty frostbites dropped no leather scraps");
			int booted = scraps(context, server, 1, true, 12);
			if (booted < 3) throw new AssertionError("a frostbite in leather boots dropped " + booted + " scraps, not at least 3");
		}
	}

	private static int scraps(ClientGameTestContext context, TestServerContext server, int count, boolean boots, int along) {
		BlockPos[] spot = new BlockPos[1];
		server.runOnServer(s -> {
			ServerLevel level = s.overworld();
			spot[0] = s.getPlayerList().getPlayers().get(0).blockPosition().offset(6 + along, 0, 0);
			for (int i = 0; i < count; i++) {
				Frostbite mob = new Frostbite(EntityTypes.FROSTBITE, level);
				mob.snapTo(spot[0].getX() + 0.5, spot[0].getY(), spot[0].getZ() + 0.5, 0, 0);
				mob.setNoAi(true);
				if (boots) {
					mob.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
					mob.setDropChance(EquipmentSlot.FEET, 0);
				}
				level.addFreshEntity(mob);
				mob.kill(level);
			}
		});
		context.waitTicks(5);
		int[] found = {0};
		server.runOnServer(s -> {
			ServerLevel level = s.overworld();
			for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(spot[0]).inflate(4))) {
				if (item.getItem().is(Items.RABBIT_HIDE)) found[0] += item.getItem().getCount();
				item.discard();
			}
		});
		return found[0];
	}
}
