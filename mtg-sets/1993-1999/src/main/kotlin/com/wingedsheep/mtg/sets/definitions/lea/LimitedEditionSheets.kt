package com.wingedsheep.mtg.sets.definitions.lea

import com.wingedsheep.sdk.limited.PrintSheetBooster
import com.wingedsheep.sdk.limited.StripedSheet
import com.wingedsheep.sdk.model.CardDefinition

/**
 * The Limited Edition print sheets: Alpha's and Beta's 15-card booster held 11 neighbors from the common sheet, 3 from
 * the uncommon sheet and 1 from the rare sheet. Basic lands fill the gaps on all three, so about four of a pack's
 * "commons" are basics and a rare slot can hold an Island.
 *
 * Layouts are from The Collation Project (https://www.lethe.xyz/mtg/collation/leb.html and lea.html), stripe heights
 * from Tavis King's work on striped collation. Beta's sheets are known from pictures. Alpha's common sheet is
 * reconstructed from opened packs; its other two are taken to be Beta's, the rare sheet with an Island where Beta
 * added Volcanic Island.
 */
internal object LimitedEditionSheets {

    fun booster(common: List<List<String>>, rare: List<List<String>>, basicLands: List<CardDefinition>) =
        PrintSheetBooster(
            sheets = listOf(
                StripedSheet(slots = 11, common, STRIPE_HEIGHTS),
                StripedSheet(slots = 3, UNCOMMON, STRIPE_HEIGHTS),
                StripedSheet(slots = 1, rare, STRIPE_HEIGHTS),
            ),
            basicLands = basicLands,
        )

    private val STRIPE_HEIGHTS = listOf(2, 3, 4, 4, 3, 5)

    val ALPHA_COMMON: List<List<String>> = listOf(
        listOf(
            "Swamp", "Howl from Beyond", "Mountain", "Lightning Bolt", "Forest", "Giant Spider", "Plains",
            "Death Ward", "Unsummon", "Island", "Sea Serpent",
        ),
        listOf(
            "Sinkhole", "Swamp", "Frozen Shade", "Swamp", "Mountain", "Shatter", "Hill Giant", "War Mammoth",
            "Wall of Wood", "Forest", "Giant Growth",
        ),
        listOf(
            "Plains", "Forest", "Benalish Hero", "Plains", "Island", "Twiddle", "Power Sink", "Fear", "Swamp",
            "Plague Rats", "Dark Ritual",
        ),
        listOf(
            "False Orders", "Mountain", "Red Elemental Blast", "Ironclaw Orcs", "Llanowar Elves", "Scryb Sprites",
            "Forest", "Plains", "Guardian Angel", "Circle of Protection: Blue", "Plains",
        ),
        listOf(
            "Power Leak", "Prodigal Sorcerer", "Island", "Jump", "Unholy Strength", "Drudge Skeletons", "Swamp",
            "Mountain", "Mons's Goblin Raiders", "Fireball", "Mountain",
        ),
        listOf(
            "Tranquility", "Ironroot Treefolk", "Forest", "Wild Growth", "Plains", "Healing Salve",
            "Circle of Protection: Red", "Invisibility", "Island", "Island", "Creature Bond",
        ),
        listOf(
            "Paralyze", "Terror", "Swamp", "Scathe Zombies", "Firebreathing", "Dwarven Warriors", "Mountain",
            "Forest", "Stream of Life", "Grizzly Bears", "Forest",
        ),
        listOf(
            "Holy Armor", "Plains", "Mesa Pegasus", "Circle of Protection: White", "Spell Blast", "Island",
            "Merfolk of the Pearl Trident", "Swamp", "Pestilence", "Swamp", "Raise Dead",
        ),
        listOf(
            "Mountain", "Hurloon Minotaur", "Disintegrate", "Mountain", "Regeneration", "Forest", "Shanodin Dryads",
            "Pearled Unicorn", "Plains", "Disenchant", "Holy Strength",
        ),
        listOf(
            "Island", "Phantasmal Terrain", "Blue Elemental Blast", "Island", "Drain Life", "Swamp", "Weakness",
            "Earthbind", "Mountain", "Gray Ogre", "Stone Rain",
        ),
        listOf(
            "Fog", "Forest", "Craw Wurm", "Forest", "Samite Healer", "Plains", "Circle of Protection: Green",
            "Island", "Psychic Venom", "Flight", "Island",
        ),
    )

    val BETA_COMMON: List<List<String>> = listOf(
        listOf(
            "Swamp", "Howl from Beyond", "Mountain", "Lightning Bolt", "Forest", "Giant Spider", "Plains",
            "Death Ward", "Unsummon", "Island", "Sea Serpent",
        ),
        listOf(
            "Sinkhole", "Swamp", "Frozen Shade", "Swamp", "Mountain", "Shatter", "Hill Giant", "War Mammoth",
            "Wall of Wood", "Forest", "Giant Growth",
        ),
        listOf(
            "Mountain", "Circle of Protection: Black", "Benalish Hero", "Plains", "Island", "Twiddle", "Power Sink",
            "Fear", "Swamp", "Plague Rats", "Dark Ritual",
        ),
        listOf(
            "False Orders", "Mountain", "Red Elemental Blast", "Ironclaw Orcs", "Llanowar Elves", "Scryb Sprites",
            "Forest", "Plains", "Guardian Angel", "Circle of Protection: Blue", "Plains",
        ),
        listOf(
            "Power Leak", "Prodigal Sorcerer", "Island", "Jump", "Unholy Strength", "Drudge Skeletons", "Swamp",
            "Mountain", "Mons's Goblin Raiders", "Fireball", "Mountain",
        ),
        listOf(
            "Tranquility", "Ironroot Treefolk", "Forest", "Wild Growth", "Plains", "Healing Salve",
            "Circle of Protection: Red", "Invisibility", "Island", "Island", "Creature Bond",
        ),
        listOf(
            "Paralyze", "Terror", "Swamp", "Scathe Zombies", "Firebreathing", "Dwarven Warriors", "Mountain",
            "Forest", "Stream of Life", "Grizzly Bears", "Forest",
        ),
        listOf(
            "Holy Armor", "Plains", "Mesa Pegasus", "Circle of Protection: White", "Spell Blast", "Island",
            "Merfolk of the Pearl Trident", "Swamp", "Pestilence", "Swamp", "Raise Dead",
        ),
        listOf(
            "Mountain", "Hurloon Minotaur", "Disintegrate", "Mountain", "Regeneration", "Forest", "Shanodin Dryads",
            "Pearled Unicorn", "Plains", "Disenchant", "Holy Strength",
        ),
        listOf(
            "Island", "Phantasmal Terrain", "Blue Elemental Blast", "Island", "Drain Life", "Swamp", "Weakness",
            "Earthbind", "Mountain", "Gray Ogre", "Stone Rain",
        ),
        listOf(
            "Fog", "Forest", "Craw Wurm", "Forest", "Samite Healer", "Plains", "Circle of Protection: Green",
            "Island", "Psychic Venom", "Flight", "Island",
        ),
    )

    private val UNCOMMON: List<List<String>> = listOf(
        listOf(
            "Swamp", "Nettling Imp", "Demonic Tutor", "Mountain", "Stone Giant", "Orcish Oriflamme", "Rod of Ruin",
            "Berserk", "Library of Leng", "White Knight", "Black Ward",
        ),
        listOf(
            "Control Magic", "Feedback", "Throne of Bone", "Animate Dead", "Wall of Bone", "Swamp", "Deathgrip",
            "Burrowing", "Living Wall", "Mountain", "Keldon Warlord",
        ),
        listOf(
            "Instill Energy", "Thicket Basilisk", "Forest", "Castle", "Ivory Cup", "Plains", "Swords to Plowshares",
            "Lifetap", "Island", "Steal Artifact", "Counterspell",
        ),
        listOf(
            "Swamp", "Sengir Vampire", "Evil Presence", "Earth Elemental", "Mountain", "Iron Star", "Wall of Stone",
            "Copper Tablet", "Hurricane", "Tsunami", "Forest",
        ),
        listOf(
            "Lure", "Obsianus Golem", "White Ward", "Conversion", "Plains", "Icy Manipulator", "Clone",
            "Animate Artifact", "Swamp", "Bog Wraith", "Simulacrum",
        ),
        listOf(
            "Orcish Artillery", "Flashfires", "Basalt Monolith", "Forest", "Wall of Ice", "Ice Storm", "Conservator",
            "Serra Angel", "Plains", "Consecrate Land", "Sol Ring",
        ),
        listOf(
            "Air Elemental", "Island", "Wall of Air", "Swamp", "Gloom", "Scavenging Ghoul", "Sacrifice", "Soul Net",
            "Wall of Fire", "Fire Elemental", "Mountain",
        ),
        listOf(
            "Forest", "Ley Druid", "Regrowth", "Blue Ward", "Jade Statue", "Plains", "Lance", "Water Elemental",
            "Wall of Water", "Glasses of Urza", "Uthden Troll",
        ),
        listOf(
            "Tunnel", "Mountain", "Dragon Whelp", "Wooden Sphere", "Forest", "Lifeforce", "Wanderlust", "Plains",
            "Celestial Prism", "Wall of Swords", "Resurrection",
        ),
        listOf(
            "Red Ward", "Siren's Call", "Phantom Monster", "Black Vise", "Cursed Land", "Black Knight", "Swamp",
            "Hypnotic Specter", "Dwarven Demolition Team", "Mountain", "Goblin Balloon Brigade",
        ),
        listOf(
            "Camouflage", "Channel", "Forest", "Wall of Brambles", "Juggernaut", "Karma", "Plains", "Green Ward",
            "Crystal Rod", "Phantasmal Forces", "Psionic Blast",
        ),
    )

    val ALPHA_RARE: List<List<String>> = listOf(
        listOf(
            "Winter Orb", "Nightmare", "Jade Monolith", "Manabarbs", "Mox Emerald", "Elvish Archers",
            "Sunglasses of Urza", "Animate Wall", "Tundra", "Sleight of Mind", "Chaos Orb",
        ),
        listOf(
            "Lifelace", "Savannah", "Righteousness", "Ancestral Recall", "Black Lotus", "Bad Moon", "Mox Sapphire",
            "Raging River", "Fungusaur", "Northern Paladin", "Magical Hack",
        ),
        listOf(
            "Cockatrice", "Mox Ruby", "Blaze of Glory", "Disrupting Scepter", "Lord of the Pit", "Mana Flare",
            "Taiga", "Natural Selection", "Crusade", "Mana Short", "Birds of Paradise",
        ),
        listOf(
            "Cyclopean Tomb", "Contract from Below", "Badlands", "Granite Gargoyle", "Mox Pearl", "Timber Wolves",
            "Meekstone", "Savannah Lions", "Vesuvan Doppelganger", "Word of Command", "Forcefield",
        ),
        listOf(
            "Chaoslace", "The Hive", "Lord of Atlantis", "Warp Artifact", "Roc of Kher Ridges", "Force of Nature",
            "Farmstead", "Mahamoti Djinn", "Island", "Volcanic Eruption", "Island",
        ),
        listOf(
            "Lich", "Zombie Master", "Ankh of Mishra", "Tropical Island", "Deathlace", "Smoke", "Gaea's Liege",
            "Island", "Balance", "Pirate Ship", "Island Sanctuary",
        ),
        listOf(
            "Gauntlet of Might", "Demonic Attorney", "Howling Mine", "Bayou", "Fork", "Goblin King",
            "Illusionary Mask", "Living Lands", "Personal Incarnation", "Thoughtlace", "Mox Jet",
        ),
        listOf(
            "Mana Vault", "Demonic Hordes", "Scrubland", "Earthquake", "Helm of Chatzuk", "Verduran Enchantress",
            "Purelace", "Kormus Bell", "Copy Artifact", "Clockwork Beast", "Sedge Troll",
        ),
        listOf(
            "Jayemdae Tome", "Island", "Nevinyrral's Disk", "Royal Assassin", "Two-Headed Giant of Foriys", "Plateau",
            "Living Artifact", "Time Vault", "Reverse Damage", "Drain Power", "Island",
        ),
        listOf(
            "Will-o'-the-Wisp", "Shivan Dragon", "Kudzu", "Blessing", "Time Walk", "Nether Shadow", "Rock Hydra",
            "Fastbond", "Veteran Bodyguard", "Braingeyser", "Stasis",
        ),
        listOf(
            "Mind Twist", "Power Surge", "Web", "Wrath of God", "Underground Sea", "Dingus Egg", "Darkpact",
            "Wheel of Fortune", "Aspect of Wolf", "Armageddon", "Timetwister",
        ),
    )

    val BETA_RARE: List<List<String>> = listOf(
        listOf(
            "Winter Orb", "Nightmare", "Jade Monolith", "Manabarbs", "Mox Emerald", "Elvish Archers",
            "Sunglasses of Urza", "Animate Wall", "Tundra", "Sleight of Mind", "Chaos Orb",
        ),
        listOf(
            "Lifelace", "Savannah", "Righteousness", "Ancestral Recall", "Black Lotus", "Bad Moon", "Mox Sapphire",
            "Raging River", "Fungusaur", "Northern Paladin", "Magical Hack",
        ),
        listOf(
            "Cockatrice", "Mox Ruby", "Blaze of Glory", "Disrupting Scepter", "Lord of the Pit", "Mana Flare",
            "Taiga", "Natural Selection", "Crusade", "Mana Short", "Birds of Paradise",
        ),
        listOf(
            "Cyclopean Tomb", "Contract from Below", "Badlands", "Granite Gargoyle", "Mox Pearl", "Timber Wolves",
            "Meekstone", "Savannah Lions", "Vesuvan Doppelganger", "Word of Command", "Forcefield",
        ),
        listOf(
            "Chaoslace", "The Hive", "Lord of Atlantis", "Warp Artifact", "Roc of Kher Ridges", "Force of Nature",
            "Farmstead", "Mahamoti Djinn", "Volcanic Island", "Volcanic Eruption", "Island",
        ),
        listOf(
            "Lich", "Zombie Master", "Ankh of Mishra", "Tropical Island", "Deathlace", "Smoke", "Gaea's Liege",
            "Island", "Balance", "Pirate Ship", "Island Sanctuary",
        ),
        listOf(
            "Gauntlet of Might", "Demonic Attorney", "Howling Mine", "Bayou", "Fork", "Goblin King",
            "Illusionary Mask", "Living Lands", "Personal Incarnation", "Thoughtlace", "Mox Jet",
        ),
        listOf(
            "Mana Vault", "Demonic Hordes", "Scrubland", "Earthquake", "Helm of Chatzuk", "Verduran Enchantress",
            "Purelace", "Kormus Bell", "Copy Artifact", "Clockwork Beast", "Sedge Troll",
        ),
        listOf(
            "Jayemdae Tome", "Island", "Nevinyrral's Disk", "Royal Assassin", "Two-Headed Giant of Foriys", "Plateau",
            "Living Artifact", "Time Vault", "Reverse Damage", "Drain Power", "Island",
        ),
        listOf(
            "Will-o'-the-Wisp", "Shivan Dragon", "Kudzu", "Blessing", "Time Walk", "Nether Shadow", "Rock Hydra",
            "Fastbond", "Veteran Bodyguard", "Braingeyser", "Stasis",
        ),
        listOf(
            "Mind Twist", "Power Surge", "Web", "Wrath of God", "Underground Sea", "Dingus Egg", "Darkpact",
            "Wheel of Fortune", "Aspect of Wolf", "Armageddon", "Timetwister",
        ),
    )
}
