package com.wingedsheep.mtg.sets.definitions.fem

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.PrintSheetBooster
import com.wingedsheep.sdk.limited.StripedSheet
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Fallen Empires (1994)
 *
 * Complete: all 102 cards. Holds the canonical [CardDefinition]s of cards whose earliest
 * real-expansion printing is Fallen Empires, with later sets contributing reprint [Printing] rows.
 *
 * Set Code: FEM
 * Release Date: November 1, 1994
 */
object FallenEmpiresSet : MtgSet {

    override val code = "FEM"
    override val displayName = "Fallen Empires"
    override val releaseDate = "1994-11-01"

    /**
     * Fallen Empires printed no basic lands of its own and belongs to no block, so its limited
     * environment borrows Portal's — the same fallback The Dark takes.
     */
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
     * Fallen Empires predates printed token sheets. The Camarid illustration also covers the
     * Fallen Empires callback on Time Spiral's Sarpadian Empires, Vol. VII.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Citizen",
            imageUri = "https://cards.scryfall.io/normal/front/1/6/165164e7-5693-4d65-b789-8ed8a222365b.jpg?1783933883",
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
        ),
        TokenPrinting(
            name = "Thrull",
            imageUri = "https://cards.scryfall.io/normal/front/2/7/2795320c-57fc-4140-b306-a92237390353.jpg?1783942443",
            power = 0,
            toughness = 1,
            colors = setOf(Color.BLACK),
        ),
        TokenPrinting(
            name = "Saproling",
            imageUri = "https://cards.scryfall.io/normal/front/6/9/698d48fa-d6c1-44b9-8aa2-bb03e0e53788.jpg?1783943085",
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
        ),
        TokenPrinting(
            name = "Goblin",
            imageUri = "https://cards.scryfall.io/normal/front/e/9/e9577d3c-ee19-4b53-adac-b304287a066f.jpg?1783943086",
            power = 1,
            toughness = 1,
            colors = setOf(Color.RED),
        ),
        TokenPrinting("Camarid", "/images/tokens/art_crop/fem-camarid.jpeg"),
    )

    /**
     * Fallen Empires boosters held 8 cards: 6 neighbors from the common print sheet and 2 from the uncommon sheet, each
     * card as often as it was printed on its sheet — the multi-art commons sum their arts (Hymn to Tourach's four C1
     * arts make it C4); Scryfall's rares are the U1 cards.
     * Sheet layouts are from The Collation Project (https://www.lethe.xyz/mtg/collation/fem.html), stripe heights from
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

    private val STRIPE_HEIGHTS = listOf(2, 3, 4, 4, 3, 5)

    private val COMMON_SHEET: List<List<String>> = listOf(
        listOf(
            "Mindstab Thrull", "Icatian Moneychanger", "Elvish Scout", "Farrel's Zealot", "Orcish Spy",
            "Basal Thrull", "Merseine", "Combat Medic", "Dwarven Soldier", "Icatian Scout", "Goblin War Drums",
        ),
        listOf(
            "Spore Cloud", "High Tide", "Necrite", "Homarid Warrior", "Delif's Cone", "Thallid", "Brassclaw Orcs",
            "Hymn to Tourach", "Thorn Thallid", "Armor Thrull", "Homarid",
        ),
        listOf(
            "Icatian Javelineers", "Dwarven Soldier", "Order of Leitbur", "Goblin Chirurgeon", "Combat Medic",
            "Homarid", "Icatian Infantry", "Orcish Veteran", "Vodalian Soldiers", "Goblin Grenade",
            "Icatian Moneychanger",
        ),
        listOf(
            "Thallid", "Merseine", "Elvish Hunter", "Vodalian Soldiers", "Thorn Thallid", "Armor Thrull",
            "Elven Fortress", "Order of the Ebon Hand", "Farrel's Zealot", "Initiates of the Ebon Hand", "Night Soil",
        ),
        listOf(
            "Orcish Veteran", "Basal Thrull", "Icatian Infantry", "Brassclaw Orcs", "Hymn to Tourach",
            "Icatian Scout", "Goblin War Drums", "Orcish Spy", "Elvish Scout", "Vodalian Mage", "Tidal Flats",
        ),
        listOf(
            "High Tide", "Dwarven Soldier", "Spore Cloud", "Homarid Warrior", "Necrite", "Icatian Infantry",
            "Brassclaw Orcs", "Vodalian Soldiers", "Hymn to Tourach", "Goblin War Drums", "Icatian Scout",
        ),
        listOf(
            "Elven Fortress", "Icatian Javelineers", "Mindstab Thrull", "Goblin Chirurgeon", "Elvish Hunter",
            "Merseine", "Basal Thrull", "Combat Medic", "Thorn Thallid", "Homarid", "Armor Thrull",
        ),
        listOf(
            "Vodalian Soldiers", "Brassclaw Orcs", "Thorn Thallid", "Homarid", "Order of Leitbur", "Orcish Veteran",
            "Thallid", "Vodalian Mage", "Order of the Ebon Hand", "Icatian Infantry", "Orcish Veteran",
        ),
        listOf(
            "Basal Thrull", "Combat Medic", "Hymn to Tourach", "Goblin War Drums", "Armor Thrull",
            "Initiates of the Ebon Hand", "Farrel's Zealot", "Orcish Spy", "Elvish Scout", "Merseine", "Thallid",
        ),
        listOf(
            "Goblin Chirurgeon", "Tidal Flats", "Night Soil", "Icatian Scout", "Elven Fortress", "Night Soil",
            "Tidal Flats", "Mindstab Thrull", "Icatian Javelineers", "Necrite", "Order of Leitbur",
        ),
        listOf(
            "Elvish Hunter", "Initiates of the Ebon Hand", "Goblin Grenade", "Order of the Ebon Hand",
            "Vodalian Mage", "Icatian Moneychanger", "Goblin Grenade", "Spore Cloud", "High Tide", "Elven Fortress",
            "Homarid Warrior",
        ),
    )

    private val UNCOMMON_SHEET: List<List<String>> = listOf(
        listOf(
            "Farrelite Priest", "Ebon Praetor", "Orcish Captain", "Spirit Shield", "Thrull Retainer", "Conch Horn",
            "Sand Silos", "Deep Spawn", "Icatian Lieutenant", "Spore Flower", "Zelyon Sword",
        ),
        listOf(
            "Raiding Party", "Dwarven Ruins", "Heroism", "Thelonite Druid", "Farrel's Mantle", "Tidal Influence",
            "Soul Exchange", "Feral Thallid", "Svyelunite Temple", "Goblin Kites", "Homarid Spawning Bed",
        ),
        listOf(
            "Homarid Shaman", "Thelon's Chant", "Dwarven Hold", "Svyelunite Priest", "Thelonite Monk",
            "Hand of Justice", "Dwarven Lieutenant", "Ring of Renewal", "Tourach's Chant", "Thrull Champion",
            "Icatian Priest",
        ),
        listOf(
            "Thrull Retainer", "Farrelite Priest", "Raiding Party", "Farrel's Mantle", "Ebon Stronghold",
            "Homarid Spawning Bed", "Breeding Pit", "Spore Flower", "Deep Spawn", "Ruins of Trokair",
            "Orcish Captain",
        ),
        listOf(
            "Seasinger", "Aeolipile", "Thrull Wizard", "Balm of Restoration", "Dwarven Catapult", "Thelonite Druid",
            "Orgg", "Icatian Phalanx", "Hollow Trees", "Thallid Devourer", "Draconian Cylix",
        ),
        listOf(
            "Derelor", "Thelon's Chant", "Dwarven Armorer", "Svyelunite Priest", "Rainbow Vale", "Icatian Town",
            "Dwarven Lieutenant", "Vodalian War Machine", "Tourach's Chant", "Fungal Bloom", "Icatian Priest",
        ),
        listOf(
            "Thrull Wizard", "Icatian Phalanx", "Havenwood Battleground", "Thallid Devourer", "Goblin Kites",
            "Tidal Influence", "Feral Thallid", "Heroism", "Dwarven Ruins", "Seasinger", "Dwarven Catapult",
        ),
        listOf(
            "Orcish Captain", "Elvish Farmer", "Thrull Retainer", "Tourach's Gate", "Farrelite Priest",
            "Soul Exchange", "Elven Lyre", "Deep Spawn", "Goblin Warrens", "Spore Flower", "Icatian Skirmishers",
        ),
        listOf(
            "Homarid Spawning Bed", "Implements of Sacrifice", "Breeding Pit", "Havenwood Battleground",
            "Thrull Wizard", "Farrel's Mantle", "Thelonite Druid", "Breeding Pit", "Bottomless Vault",
            "Raiding Party", "Svyelunite Temple",
        ),
        listOf(
            "Delif's Cube", "Thelon's Chant", "Goblin Flotilla", "Svyelunite Priest", "Thelon's Curse",
            "River Merfolk", "Dwarven Lieutenant", "Icatian Store", "Tourach's Chant", "Vodalian Knights",
            "Icatian Priest",
        ),
        listOf(
            "Goblin Kites", "Tidal Influence", "Ruins of Trokair", "Soul Exchange", "Heroism", "Feral Thallid",
            "Icatian Phalanx", "Thallid Devourer", "Dwarven Catapult", "Ebon Stronghold", "Seasinger",
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.fem.cards"
}
