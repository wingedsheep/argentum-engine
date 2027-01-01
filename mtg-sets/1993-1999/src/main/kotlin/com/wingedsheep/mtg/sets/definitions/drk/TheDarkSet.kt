package com.wingedsheep.mtg.sets.definitions.drk

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.PrintSheetBooster
import com.wingedsheep.sdk.limited.StripedSheet
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * The Dark (1994)
 *
 * Set Code: DRK
 * Release Date: August 1, 1994
 *
 * Scaffolded to hold the canonical [CardDefinition]s of cards whose earliest real-expansion
 * printing is The Dark (e.g. Bog Imp), with later sets contributing reprint [Printing] rows.
 * Every card in the set is one of those canonicals — The Dark introduced no reprints — so
 * [printings] is empty, and the set has no basic lands of its own (hence [basicLandsFallbackCode]).
 *
 * Since filled in: all 119 cards are implemented and field-verified against Scryfall, so the set
 * is draftable (not `incomplete`).
 */
object TheDarkSet : MtgSet {

    override val code = "DRK"
    override val displayName = "The Dark"
    override val releaseDate = "1994-08-01"
    override val basicLandsFallbackCode = "POR"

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
     * The Dark boosters held 8 cards: 6 neighbors from the common print sheet and 2 from the uncommon sheet,
     * each card as often as it was printed on its sheet — Scryfall's rares are the U1 cards.
     * Sheet layouts are from The Collation Project (https://www.lethe.xyz/mtg/collation/drk.html), stripe heights from
     * Tavis King's work on striped collation.
     */
    override val boosterStrategy: BoosterStrategy by lazy {
        PrintSheetBooster(
            sheets = listOf(
                StripedSheet(slots = 6, COMMON_SHEET, STRIPE_HEIGHTS),
                StripedSheet(slots = 2, UNCOMMON_SHEET, STRIPE_HEIGHTS),
            ),
        )
    }

    private val STRIPE_HEIGHTS = listOf(2, 3, 4, 4, 3)

    private val COMMON_SHEET: List<List<String>> = listOf(
        listOf(
            "Water Wurm", "Savaen Elves", "Marsh Gas", "Fissure", "Dust to Dust", "Drowned", "Land Leeches",
            "Bog Rats", "Goblin Rock Sled", "Miracle Worker", "Sunken City",
        ),
        listOf(
            "Murk Dwellers", "Goblins of the Flarg", "Squire", "Giant Shark", "Scavenger Folk", "Bog Imp",
            "Goblin Digging Team", "Brainwash", "Riptide", "Dark Heart of the Wood", "Marsh Goblins",
        ),
        listOf(
            "Pikemen", "Ashes to Ashes", "Carnivorous Plant", "Festival", "Erosion", "Holy Light", "Gaea's Touch",
            "Giant Shark", "Dust to Dust", "Word of Binding", "Scarwood Goblins",
        ),
        listOf(
            "Goblin Caves", "Venom", "Deep Water", "Word of Binding", "Goblin Hero", "Dark Heart of the Wood",
            "Marsh Goblins", "Fissure", "Scavenger Folk", "Erosion", "Festival",
        ),
        listOf(
            "Ghost Ship", "Morale", "Goblin Shrine", "Gaea's Touch", "Murk Dwellers", "Scarwood Goblins",
            "Sunken City", "Miracle Worker", "Marsh Gas", "Goblin Hero", "Carnivorous Plant",
        ),
        listOf(
            "Marsh Viper", "Inquisition", "Holy Light", "Goblin Digging Team", "Savaen Elves", "Water Wurm", "Morale",
            "Goblin Shrine", "Land Leeches", "Brainwash", "Riptide",
        ),
        listOf(
            "Dust to Dust", "Scavenger Folk", "Bog Imp", "Drowned", "Goblins of the Flarg", "Squire", "Inquisition",
            "Marsh Viper", "Ghost Ship", "Bog Rats", "Goblin Rock Sled",
        ),
        listOf(
            "Marsh Gas", "Fissure", "Venom", "Ashes to Ashes", "Miracle Worker", "Sunken City", "Holy Light",
            "Bog Imp", "Goblin Digging Team", "Savaen Elves", "Squire",
        ),
        listOf(
            "Giant Shark", "Pikemen", "Goblin Caves", "Deep Water", "Dark Heart of the Wood", "Marsh Goblins",
            "Scarwood Goblins", "Drowned", "Gaea's Touch", "Goblins of the Flarg", "Murk Dwellers",
        ),
        listOf(
            "Festival", "Goblin Hero", "Land Leeches", "Goblin Rock Sled", "Bog Rats", "Venom", "Deep Water",
            "Goblin Caves", "Inquisition", "Morale", "Water Wurm",
        ),
        listOf(
            "Carnivorous Plant", "Word of Binding", "Erosion", "Brainwash", "Riptide", "Maze of Ith",
            "Ashes to Ashes", "Pikemen", "Marsh Viper", "Ghost Ship", "Goblin Shrine",
        ),
    )

    private val UNCOMMON_SHEET: List<List<String>> = listOf(
        listOf(
            "Dance of Many", "Curse Artifact", "Reflecting Mirror", "Mana Clash", "Tormod's Crypt",
            "Sisters of the Flame", "Dark Sphere", "Blood Moon", "Necropolis", "The Fallen", "Apprentice Wizard",
        ),
        listOf(
            "Fire and Brimstone", "Scarwood Hag", "Mind Bomb", "Runesword", "Whippoorwill", "Martyr's Cry",
            "Fountain of Youth", "War Barge", "Spitting Slug", "Cave People", "Eater of the Dead",
        ),
        listOf(
            "Living Armor", "Niall Silvain", "Scarecrow", "Tangle Kelp", "Barl's Cage", "Fellwar Stone",
            "Worms of the Earth", "Eater of the Dead", "Amnesia", "Lurker", "Necropolis",
        ),
        listOf(
            "Uncle Istvan", "Tivadar's Crusade", "Banshee", "Cleansing", "Amnesia", "The Fallen",
            "Elves of Deep Shadow", "Witch Hunter", "Coal Golem", "Merfolk Assassin", "Elves of Deep Shadow",
        ),
        listOf(
            "City of Shadows", "Wand of Ith", "Leviathan", "Fire Drake", "Fasting", "Tracker", "Uncle Istvan",
            "Orc General", "Psychic Allergy", "Banshee", "Inferno",
        ),
        listOf(
            "Fountain of Youth", "Ball Lightning", "Runesword", "Fire and Brimstone", "Grave Robbers",
            "Diabolic Machine", "Tivadar's Crusade", "Mana Vortex", "War Barge", "Blood of the Martyr",
            "Spitting Slug",
        ),
        listOf(
            "Orc General", "Book of Rass", "Sorrow's Path", "Scarwood Hag", "Bone Flute", "Electric Eel",
            "Reflecting Mirror", "Angry Mob", "Sisters of the Flame", "Exorcist", "Standing Stones",
        ),
        listOf(
            "Scarwood Bandits", "Tangle Kelp", "Diabolic Machine", "Goblin Wizard", "Angry Mob", "Preacher",
            "Brothers of Fire", "Tower of Coireall", "Electric Eel", "Fellwar Stone", "Rag Man",
        ),
        listOf(
            "Tower of Coireall", "Blood of the Martyr", "Whippoorwill", "Curse Artifact", "Nameless Race",
            "People of the Woods", "Tormod's Crypt", "Season of the Witch", "Book of Rass", "Wormwood Treefolk",
            "Brothers of Fire",
        ),
        listOf(
            "Flood", "Eternal Flame", "Wand of Ith", "Hidden Path", "Skull of Orm", "Cave People",
            "Frankenstein's Monster", "Flood", "Standing Stones", "Bone Flute", "Scarecrow",
        ),
        listOf(
            "People of the Woods", "Fasting", "Fire Drake", "Dark Sphere", "Safe Haven", "Merfolk Assassin",
            "Coal Golem", "Living Armor", "Stone Calendar", "Skull of Orm", "Knights of Thorn",
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.drk.cards"
}
