package com.wingedsheep.mtg.sets.definitions.leg

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.PrintSheetBooster
import com.wingedsheep.sdk.limited.StripedSheet
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Legends (1994)
 *
 * The first large expansion built entirely of new cards. Scaffolded here to hold the
 * canonical [CardDefinition]s of cards whose earliest real-expansion printing is Legends
 * (e.g. Holy Day), with later sets contributing reprint [Printing] rows. Legends printed no
 * basic lands, so sealed/draft deckbuilding borrows Portal's ([basicLandsFallbackCode]).
 * Boosters are the classic 15-card pack (11 commons, 3 uncommons, 1 rare).
 *
 * Set Code: LEG
 * Release Date: June 1, 1994
 */
object LegendsSet : MtgSet {

    override val code = "LEG"
    override val displayName = "Legends"
    override val releaseDate = "1994-06-01"
    override val basicLandsFallbackCode = "POR"

    override val tokenArt: List<TokenPrinting> = listOf(
        // The Wretched
        TokenPrinting(
            name = "Minor Demon",
            imageUri = "https://cards.scryfall.io/art_crop/front/1/4/14c45416-a826-42e9-9967-8838158cf16d.jpg?1783948062",
        ),
        // Serpent Generator
        TokenPrinting(
            name = "Snake",
            imageUri = "https://cards.scryfall.io/art_crop/front/7/c/7c350c38-6cbb-4b8b-823f-45d6a16568cc.jpg?1783948026",
        ),
        // Master of the Hunt
        TokenPrinting(
            name = "Wolves of the Hunt",
            imageUri = "https://cards.scryfall.io/art_crop/front/4/e/4e6bf56e-2d74-4e4d-a667-885853979377.jpg?1783948046",
        ),
    )

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * Legends boosters held 15 cards: 11 neighbors from the common print sheet, 3 from the uncommon sheet and 1 from the
     * rare sheet, each card as often as it was printed on its sheet (46 commons and 7 uncommons are C2/U2). The
     * uncommon sheet was cut in two, top six rows and bottom five, so a pack's uncommons all come from the "A" half
     * (Mana Drain) or all from the "B" half (Karakas). Sheet layouts are from The Collation Project
     * (https://www.lethe.xyz/mtg/collation/leg.html), stripe heights from Tavis King's work on striped collation.
     */
    override val boosterStrategy: BoosterStrategy by lazy {
        PrintSheetBooster(
            listOf(
                StripedSheet(slots = 11, COMMON_SHEET, STRIPE_HEIGHTS),
                StripedSheet(slots = 3, UNCOMMON_SHEET, STRIPE_HEIGHTS, splitAfterRow = 6),
                StripedSheet(slots = 1, RARE_SHEET, STRIPE_HEIGHTS),
            ),
        )
    }

    private val STRIPE_HEIGHTS = listOf(2, 3, 4, 4, 3)

    private val COMMON_SHEET: List<List<String>> = listOf(
        listOf(
            "Zephyr Falcon", "Crookshank Kobolds", "Durkwood Boars", "Divine Offering", "Lost Soul", "Wall of Earth",
            "Emerald Dragonfly", "Tundra Wolves", "Glyph of Doom", "Boomerang", "Wall of Caltrops",
        ),
        listOf(
            "Vampire Bats", "Flash Counter", "Crimson Kobolds", "Moss Monster", "Indestructible Aura", "Energy Tap",
            "Blazing Effigy", "Wolverine Pack", "Glyph of Life", "Ghosts of the Damned", "Glyph of Reincarnation",
        ),
        listOf(
            "Keepers of the Faith", "Wall of Shadows", "Flash Flood", "Kobolds of Kher Keep", "Hornet Cobra",
            "Giant Slug", "Devouring Deep", "Active Volcano", "Cat Warriors", "D'Avenant Archer", "Venarian Gold",
        ),
        listOf(
            "Immolation", "Osai Vultures", "Walking Dead", "Glyph of Delusion", "Subdue", "Clergy of the Holy Nimbus",
            "Syphon Soul", "Remove Soul", "Glyph of Destruction", "Giant Turtle", "Darkness",
        ),
        listOf(
            "Aisling Leprechaun", "Gaseous Form", "Shelkin Brownie", "Remove Enchantments", "Hell Swarm",
            "Giant Strength", "Raging Bull", "Transmutation", "Enchantment Alteration", "Equinox", "Wall of Heat",
        ),
        listOf(
            "Enchanted Being", "Rust", "Alabaster Potion", "Cyclopean Mummy", "Force Spike", "Pyrotechnics",
            "Fire Sprites", "Amrou Kithkin", "Pit Scorpion", "Wall of Vapor", "Chain Lightning",
        ),
        listOf(
            "Spirit Shackle", "Wall of Earth", "Emerald Dragonfly", "Tundra Wolves", "Glyph of Doom", "Boomerang",
            "Crookshank Kobolds", "Durkwood Boars", "Divine Offering", "Lost Soul", "Zephyr Falcon",
        ),
        listOf(
            "Psychic Purge", "Energy Tap", "Blazing Effigy", "Wolverine Pack", "Glyph of Life",
            "Ghosts of the Damned", "Flash Counter", "Crimson Kobolds", "Moss Monster", "Indestructible Aura",
            "Vampire Bats",
        ),
        listOf(
            "Feint", "Giant Slug", "Devouring Deep", "Active Volcano", "Cat Warriors", "D'Avenant Archer",
            "Wall of Shadows", "Flash Flood", "Kobolds of Kher Keep", "Hornet Cobra", "Keepers of the Faith",
        ),
        listOf(
            "Barbary Apes", "Clergy of the Holy Nimbus", "Syphon Soul", "Remove Soul", "Glyph of Destruction",
            "Giant Turtle", "Chain Lightning", "Avoid Fate", "Giant Strength", "Holy Day", "Anti-Magic Aura",
        ),
        listOf(
            "The Brute", "Fire Sprites", "Amrou Kithkin", "Pit Scorpion", "Wall of Vapor", "Rust", "Alabaster Potion",
            "Cyclopean Mummy", "Force Spike", "Pyrotechnics", "Headless Horseman",
        ),
    )

    private val UNCOMMON_SHEET: List<List<String>> = listOf(
        listOf(
            "Rabid Wombat", "Seeker", "Seafarer's Quay", "Mountain Yeti", "Marhault Elsdragon", "Heaven's Gate",
            "Eternal Warrior", "Hammerheim", "Mana Drain", "Kry Shield", "Wall of Dust",
        ),
        listOf(
            "Adventurers' Guildhouse", "Takklemaggot", "Lord Magnus", "Spirit Link", "Shimian Night Stalker",
            "Puppet Master", "Cocoon", "Sir Shandlar of Eberyn", "Backdraft", "Underworld Dreams", "Sivitri Scarzam",
        ),
        listOf(
            "Hunding Gjornersen", "Frost Giant", "Sea Kings' Blessing", "Floral Spuzzem", "Green Mana Battery",
            "Ramirez DePietro", "Wall of Putrid Flesh", "Silhouette", "Blue Mana Battery", "Unholy Citadel",
            "Presence of the Master",
        ),
        listOf(
            "Deadfall", "Relic Barrier", "Land Tax", "Tor Wauki", "Spectral Cloak", "Wall of Tombstones",
            "Cathedral of Serra", "Ivory Guardians", "Radjan Spirit", "Princess Lucrezia", "Brine Hag",
        ),
        listOf(
            "White Mana Battery", "Relic Bind", "Arboria", "Great Defender", "Sylvan Library", "Relic Barrier",
            "Pradesh Gypsies", "Sunastian Falconer", "Undertow", "Wall of Light", "Blight",
        ),
        listOf(
            "Aerathi Berserker", "Kasimir the Lone Wolf", "Touch of Darkness", "Azure Drake", "Storm Seeker",
            "Tolaria", "Life Chisel", "Primordial Ooze", "Quagmire", "Pendelhaven", "Life Chisel",
        ),
        listOf(
            "Urborg", "Backfire", "Lady Orca", "Red Mana Battery", "Demonic Torment", "The Lady of the Mountain",
            "Untamed Wilds", "Karakas", "Great Wall", "Barktooth Warbeard", "Whirling Dervish",
        ),
        listOf(
            "Pavel Maliki", "Evil Eye of Orms-by-Gore", "Greater Realm of Preservation", "Blood Lust", "Reset",
            "Fortified Area", "Crevasse", "Jerrard of the Closed Fist", "Segovian Leviathan", "Fallen Angel",
            "Dwarven Song",
        ),
        listOf(
            "Shield Wall", "Beasts of Bogardan", "Ichneumon Druid", "Hammerheim", "Righteous Avengers",
            "Horror of Horrors", "Tolaria", "Kismet", "Reincarnation", "Black Mana Battery", "Pendelhaven",
        ),
        listOf(
            "Kobold Taskmaster", "Urborg", "Winds of Change", "Torsten Von Ursus", "Kobold Drill Sergeant",
            "Part Water", "Jasmine Boreal", "Hyperion Blacksmith", "Karakas", "Dream Coat", "Riven Turnbull",
        ),
        listOf(
            "Wall of Wonder", "Jedit Ojanen", "Abomination", "Sylvan Paradise", "Mountain Stronghold",
            "Marble Priest", "Craw Giant", "Infernal Medusa", "Tobias Andrion", "Visions", "Lesser Werewolf",
        ),
    )

    private val RARE_SHEET: List<List<String>> = listOf(
        listOf(
            "Divine Intervention", "Voodoo Doll", "Elder Land Wurm", "Bronze Horse", "Jovial Evil", "The Wretched",
            "Jacques le Vert", "Arena of the Ancients", "Greed", "Livonya Silone", "Sword of the Ages",
        ),
        listOf(
            "Al-abara's Carpet", "Divine Transformation", "Alchor's Tomb", "Thunder Spirit", "Mirror Universe",
            "Dakkon Blackblade", "Planar Gate", "Cosmic Horror", "Hazezon Tamar", "Hellfire",
            "Sol'kanar the Swamp King",
        ),
        listOf(
            "Forethought Amulet", "Infinite Authority", "Gauntlets of Chaos", "Lifeblood", "North Star", "Ragnar",
            "Hell's Caretaker", "Gosta Dirk", "Serpent Generator", "Lady Evangela", "Mold Demon",
        ),
        listOf(
            "Petra Sphinx", "Horn of Deafening", "Rapid Fire", "Mana Matrix", "The Abyss", "Triassic Egg",
            "Gabriel Angelfire", "Imprison", "Halfdane", "Nether Void", "Adun Oakenshield",
        ),
        listOf(
            "Knowledge Vault", "The Tabernacle at Pendrell Vale", "Life Matrix", "Spiritual Sanctuary",
            "Nova Pentacle", "Rubinia Soulsinger", "Chains of Mephistopheles", "Ring of Immortals", "Carrion Ants",
            "Sentinel", "Xira Arien",
        ),
        listOf(
            "Acid Rain", "Elven Riders", "Akron Legionnaire", "Field of Dreams", "Typhoon", "Stangg",
            "Caverns of Despair", "Arcades Sabboth", "Tetsuo Umezawa", "Crimson Manticore", "Johan",
        ),
        listOf(
            "Revelation", "Elder Spawn", "Wood Elemental", "In the Eye of Chaos", "Angelic Voices", "Falling Star",
            "Ur-Drago", "Kobold Overlord", "Tuknir Deathlock", "Boris Devilboon", "Land's Edge",
        ),
        listOf(
            "Invoke Prejudice", "Living Plane", "Juxtapose", "Eureka", "Recall", "Gwendlyn Di Corci",
            "Firestorm Phoenix", "Kei Takahashi", "Vaevictis Asmadi", "All Hallow's Eve", "Ayesha Tanaka",
        ),
        listOf(
            "Moat", "Killer Bees", "Cleanse", "Land Equilibrium", "Concordant Crossroads", "Spinal Villain",
            "Nebuchadnezzar", "Storm World", "Ramses Overdark", "Disharmony", "Rasputin Dreamweaver",
        ),
        listOf(
            "Reverberation", "Willow Satyr", "Psionic Entity", "Master of the Hunt", "Teleport", "Lady Caleria",
            "Quarum Trench Gnomes", "Rohgahh of Kher Keep", "Gravity Sphere", "Bartel Runeaxe", "Chromium",
        ),
        listOf(
            "Winter Blast", "Telekinesis", "Pixie Queen", "Time Elemental", "Rebirth", "Palladia-Mors",
            "Axelrod Gunnarson", "Wall of Opposition", "Angus Mackenzie", "Nicol Bolas", "Tempest Efreet",
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.leg.cards"
}
