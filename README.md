# More Leather

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/more-leather"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Rotten flesh cooks down into leather scraps. The thing every player has too much of is the last thing anyone thinks to put in a furnace. Leather gear comes apart into scraps, and four scraps make a leather.

![A furnace screen cooking a stack of rotten flesh into leather scraps, with a hotbar of rotten flesh, scraps, leather, a block of leather, a saddle, leather horse armor, a chestplate and boots](screenshots/furnace.jpg)

## What it does

### Renamed item
- **Rabbit Hide** → **Leather Scraps**
- The vanilla recipe still works: 4 Leather Scraps = 1 Leather

### And the rest

- **Rotten Flesh** smelts into Leather Scraps, in a furnace or a smoker.
- **Leather gear comes apart into scraps** in the crafting grid, and so do books, item frames, empty bundles, saddles and harnesses.
- **A Block of Leather**, from 9 leather, to build with. Saddles and leather horse armor craft as the game's own recipes have them, and by a second pattern each here.
- **Animals and undead drop leather and scraps** on death.
- **In [PvP Dimensions](https://github.com/fatlard1993/pvp-dimensions)'s Guess who**, the Block of Leather can be drawn as one of the suspects.

## Learn more

- [Recipes](docs/recipes.md): the Block of Leather, every deconstruction recipe and how many scraps each gives, the second saddle and horse armor patterns, and smelting.
- [Animal and mob drops](docs/drops.md): what each animal and undead mob drops, and the extra scraps from leather armour worn.

## Learning it

Rotten flesh cooks down into hide. That is the best idea here and it is invisible: a furnace gives no hint what it will accept.

With [Village Quests](https://github.com/fatlard1993/village-quests) installed, a leatherworker teaches the trade in five lessons, in the order somebody would need them: four scraps, four leather got without killing anything, a book, a pair of leather boots unpicked in front of you for twelve scraps, and last a full block of leather. Graduating leaves you a block of leather to keep.

## For server owners

### Pandorical

More Leather goes on the server only, with [Fabric API](https://modrinth.com/mod/fabric-api), and **[Pandorical](https://github.com/fatlard1993/pandorical) is required there and on every player's client**: the Block of Leather is a new block, and a client without Pandorical has no entry for it. Pandorical is also what renames rabbit hide to Leather Scraps and gives it its new picture, so a client without it would still see Rabbit Hide.

### Development

Installing is in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).
