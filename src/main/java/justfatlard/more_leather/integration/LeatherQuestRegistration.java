package justfatlard.more_leather.integration;

import java.util.List;
import java.util.function.Predicate;
import justfatlard.village_quests.api.LessonApi;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A leatherworker teaching where hide actually comes from, and what it is worth.
 *
 * <p>Registered with Village Quests when that mod is present. The lessons are
 * the leather economy this mod creates, in the order somebody would need them:
 * what the unit is, where to get it for nothing, what is already made of it,
 * what unpicking costs, and how to carry it.
 *
 * <p>The numbers below were read off this mod's own recipe files rather than
 * its README, which is wrong about harnesses. The load-bearing one is the
 * ratio: every leather thing gives back exactly three quarters of the hide
 * that went into it. Plain leather is the only exact round trip.
 *
 * <p>This class must only be touched behind a mod-loaded check. It refers to
 * Village Quests types directly, so loading it without that mod present throws.
 */
public final class LeatherQuestRegistration {
	private LeatherQuestRegistration() {}

	private static final Identifier LEATHER_BLOCK =
		Identifier.fromNamespaceAndPath("more-leather-justfatlard", "leather_block");

	/** What unpicking leather boots gives back, from {@code deconstruct_leather_boots}. */
	private static final int BOOTS_IN_SCRAPS = 12;

	/** The scrap is vanilla rabbit hide, renamed and reskinned for Pandorical clients. */
	private static final Item SCRAP = Items.RABBIT_HIDE;

	/**
	 * Looked up on every call, never cached, and never resolved while building
	 * the lesson list: this craft is registered from {@code Main} before the
	 * block item is put in the registry, so anything eager here reads as absent
	 * forever. The predicate and the graduation gift both run long afterwards.
	 */
	private static Item leatherBlock() {
		return BuiltInRegistries.ITEM.getOptional(LEATHER_BLOCK).orElse(null);
	}

	private static Predicate<ItemStack> atLeast(Item item, int count) {
		return stack -> stack.is(item) && stack.getCount() >= count;
	}

	public static void register() {
		LessonApi.register(new LessonApi.Craft(
			"more-leather:leatherwork",
			"leatherworker",
			LessonApi.Policy.standard(),
			lessons(),
			new LessonApi.Openings(
				LessonApi.lines(
					"{former} has died, and I'm sorry. They were teaching you leatherwork, and I can teach you the rest. ",
					"I know {former} was teaching you leatherwork. I can carry on now that they've died. ",
					"You were {former}'s student. I'll start from where they stopped. "),
				LessonApi.lines(
					"I've got your next leather lesson ready. Ask me for work when you want it.",
					"I can teach you something else about leather. Ask me for work when you're ready.",
					"There's another leather lesson for you. Ask me for work whenever you like."),
				LessonApi.lines(
					"{former} has died. They were teaching you leatherwork, weren't they? I can teach you the rest if you ask "
						+ "me for work.",
					"I heard about {former}. I'm a leatherworker too, so ask me for work if you want to finish your lessons."),
				LessonApi.lines(
					"You know where to find leather without hurting a cow! Somebody taught you well.",
					"I hear you keep your rotten flesh now, and turn it into leather. That's clever.",
					"{mentor} taught you leatherwork, didn't they? They're a good teacher.")),
			new LessonApi.Hooks() {
				@Override
				public void onLesson(ServerPlayer player, ServerLevel world, int beat, LessonApi.Teacher teacher) {
					// Lesson four is a ratio, and a ratio is better handed back
					// than described. They unpick the boots in front of you.
					if (beat == 4) {
						teacher.give(new ItemStack(SCRAP, BOOTS_IN_SCRAPS));
					}
				}

				@Override
				public void onGraduate(ServerPlayer player, ServerLevel world, LessonApi.Teacher teacher) {
					teacher.says("You can have your leather block back. You've earned it!");
					Item block = leatherBlock();
					if (block != null) teacher.give(new ItemStack(block));
					teacher.laterInTheVillage("I heard you finished all the leather lessons with "
						+ teacher.name() + ". Now you can make leather out of rotten flesh!", 0);
				}
			}));
	}

	private static List<LessonApi.Lesson> lessons() {
		return List.of(
			new LessonApi.Lesson(
				"Would you bring me 4 leather scraps? You get them from rabbits, or by putting a piece of leather on a "
					+ "crafting table. I'll show you what they're for.",
				"bring {name} 4 leather scraps. Rabbits drop them, and 1 leather makes 4",
				"Thank you! That's 4 scraps.",
				"4 scraps make 1 leather, and 1 leather makes 4 scraps. You can go back and forth on a crafting table and "
					+ "never lose any.",
				"So if you have scraps and need leather, or leather and need scraps, you can always make one into the other.",
				SCRAP, atLeast(SCRAP, 4), 6),

			new LessonApi.Lesson(
				"Now would you bring me 4 leather? You don't need to hurt a cow for it. Cook some rotten flesh in a furnace or "
					+ "a smoker and it turns into leather scraps, and 4 scraps make 1 leather.",
				"bring {name} 4 leather. Rotten flesh cooked in a furnace makes leather scraps",
				"Thank you! That's 4 leather.",
				"A furnace turns rotten flesh into leather scraps, and a smoker does it faster. Most people throw rotten flesh "
					+ "away because they don't know that.",
				"Zombies drop rotten flesh, and there are more of them every night, so you'll never run out.",
				Items.LEATHER, atLeast(Items.LEATHER, 4), 6),

			new LessonApi.Lesson(
				"Would you bring me a book? Any plain book will do. You can make one, buy one from a librarian, or find one in "
					+ "a chest.",
				"bring {name} a book",
				"Thank you! Let me show you what's in it.",
				"A book has leather in it. If you put one on a crafting table, you get 3 leather scraps back.",
				"Item frames and bundles have leather in them too, and you can take them apart the same way. So when you find "
					+ "old books in a chest, take them home with you.",
				Items.BOOK, stack -> stack.is(Items.BOOK), 8),

			new LessonApi.Lesson(
				"Would you bring me a pair of leather boots? It doesn't matter if you make them, buy them or find them. I'll "
					+ "take them apart and show you how much leather comes out.",
				"bring {name} a pair of leather boots",
				"Thank you! Here are 12 scraps from those boots.",
				"The boots took 4 leather to make, which is 16 scraps, and I got 12 back. You always get three quarters back, "
					+ "from boots, helmets, saddles, books and anything else made of leather.",
				"So don't make things out of leather just to take them apart again, because you lose a quarter. But if you "
					+ "find leather armor in a chest, all the scraps you get from it are free.",
				Items.LEATHER_BOOTS, stack -> stack.is(Items.LEATHER_BOOTS), 8),

			new LessonApi.Lesson(
				"This is the last lesson. Would you bring me a block of leather? It takes 9 leather, and you can get all of it "
					+ "from rotten flesh and old books.",
				"bring {name} a block of leather. 9 leather makes one",
				"Thank you! That's a fine block.",
				"9 leather makes a block, and a block turns back into 9 leather, so you don't lose any. It's the best way to "
					+ "store a lot of it.",
				"You know everything I know about leather now. Cook your rotten flesh, take apart what you find, and you'll "
					+ "always have plenty.",
				null, stack -> {
					Item block = leatherBlock();
					return block != null && stack.is(block);
				}, 12));
	}
}
