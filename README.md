# More Leather

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/more-leather"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Rotten flesh cooks down into leather scraps. The thing every player has too much of is the last thing anyone thinks to put in a furnace. Leather gear comes apart into scraps, four scraps make a leather, and saddles and horse armor can be crafted.

![A furnace screen cooking a stack of rotten flesh into leather scraps, with a hotbar of rotten flesh, scraps, leather, a block of leather, a saddle, leather horse armor, a chestplate and boots](screenshots/furnace.jpg)

## What it does

### Renamed item
- **Rabbit Hide** → **Leather Scraps**
- The vanilla recipe still works: 4 Leather Scraps = 1 Leather

### Block of Leather
- Craft 9 leather into a decorative **Block of Leather** (leather roll)
- Directional placement like logs
- Decompresses back to 9 leather

### Deconstruction recipes
Break down leather items into scraps (shapeless crafting):

| Item | → Scraps |
|------|----------|
| Leather Helmet | 15 |
| Leather Chestplate | 24 |
| Leather Leggings | 21 |
| Leather Boots | 12 |
| Leather Horse Armor | 21 |
| Leather | 4 |
| Book | 3 |
| Item Frame | 3 |
| Glow Item Frame | 3 |
| Book and Quill | 3 |
| Written Book | 3 |
| Bundle | 3 |
| Saddle | 9 |
| Harness (all colors) | 6 |

### New crafting recipes
- **Saddle**: 3 leather + 2 string + 2 iron ingots
- **Leather Horse Armor**: 7 leather

### Smelting recipes
- **Rotten Flesh** → Leather Scraps (furnace or smoker, 0.1 XP)

### Animal and mob drops
Animals and undead drop leather and/or leather scraps on death, and fishing junk turns up 1-2 scraps half the time.

| Animal | Leather | Scraps |
|--------|---------|--------|
| Cat, Ocelot, Fox, Wolf | 0-1 | 0-2 |
| Pig, Sheep, Goat | 0-1 | 1-3 |
| Strider | 0-1 | 1-2 |
| Polar Bear, Panda, Sniffer | 1-2 | 1-3 |
| Camel | 1-2 | 1-2 |
| Cow, Horse, Donkey, Mule, Llama, Trader Llama | vanilla | 1-2 |
| Mooshroom, Hoglin | vanilla | 2-4 |
| Ravager | 2-3 | 2-4 |
| Bat | none | 0-1 |
| Zombie, Drowned, Frostbite, Zombie Villager | none | 0-1 |
| Husk | none | 0-2 |

A zombie, husk, drowned, frostbite, zombie villager, skeleton, stray, wither skeleton, piglin or zombified piglin wearing leather armour drops extra scraps for each piece worn: helmet 4, chestplate 6, leggings 5, boots 3.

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
