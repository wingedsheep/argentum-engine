package com.wingedsheep.mtg.sets.definitions.atq

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.PrintSheetBooster
import com.wingedsheep.sdk.limited.StripedSheet
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Antiquities (1994)
 *
 * Set Code: ATQ
 * Release Date: 1994-03-04
 *
 * All 85 cards are implemented, including Bronze Tablet for ante games.
 */
object AntiquitiesSet : MtgSet {

    override val code = "ATQ"
    override val displayName = "Antiquities"
    override val releaseDate = "1994-03-04"
    override val basicLandsFallbackCode = "POR"

    override val cards: List<CardDefinition> by lazy {
        // Self-stamp [code] onto every card, honouring the MtgSet contract that `cards` is already
        // set-stamped. This makes `CardDefinition.setCode` a reliable "originally printed in ATQ"
        // signal for every consumer (engine tests included), not only the game-server load path —
        // which is what Golgothian Sylex's OriginallyPrintedInSet("ATQ") predicate reads.
        CardDiscovery.findIn(CARDS_PACKAGE).map { if (it.setCode == null) it.copy(setCode = code) else it }
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * Antiquities boosters held 8 cards: 6 neighbors from the common print sheet and 2 from the uncommon sheet, each
     * card as often as it was printed on its sheet — Scryfall's rares are the U1 cards; Mishra's Factory and Strip Mine
     * have arts on both sheets. The common sheet prints copies of a card close together, so packs often repeat one.
     * Sheet layouts are from The Collation Project (https://www.lethe.xyz/mtg/collation/atq.html), stripe heights from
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

    private val STRIPE_HEIGHTS = listOf(3, 3, 4, 2, 5, 4)

    private val COMMON_SHEET: List<List<String>> = listOf(
        listOf(
            "Drafna's Restoration", "Urza's Mine", "Ornithopter", "Argivian Blacksmith", "Orcish Mechanics",
            "Battering Ram", "Artifact Possession", "Cursed Rack", "Yotian Soldier", "Reverse Polarity", "Strip Mine",
        ),
        listOf(
            "Clay Statue", "Phyrexian Gremlins", "Urza's Mine", "Ornithopter", "Argivian Blacksmith",
            "Orcish Mechanics", "Battering Ram", "Artifact Possession", "Mishra's Factory", "Staff of Zegon",
            "Reverse Polarity",
        ),
        listOf(
            "Atog", "Yotian Soldier", "Phyrexian Gremlins", "Urza's Mine", "Ornithopter", "Argivian Blacksmith",
            "Orcish Mechanics", "Battering Ram", "Artifact Possession", "Urza's Power Plant", "Staff of Zegon",
        ),
        listOf(
            "Crumble", "Artifact Blast", "Yotian Soldier", "Phyrexian Gremlins", "Urza's Mine", "Ornithopter",
            "Argivian Blacksmith", "Orcish Mechanics", "Clay Statue", "Artifact Possession", "Feldon's Cane",
        ),
        listOf(
            "Tablet of Epityr", "Crumble", "Artifact Blast", "Yotian Soldier", "Reconstruction", "Urza's Mine",
            "Grapeshot Catapult", "Artifact Ward", "Atog", "Clay Statue", "Phyrexian Gremlins",
        ),
        listOf(
            "Urza's Power Plant", "Tablet of Epityr", "Crumble", "Artifact Blast", "Urza's Chalice", "Reconstruction",
            "Urza's Mine", "Grapeshot Catapult", "Reverse Polarity", "Atog", "Clay Statue",
        ),
        listOf(
            "Sage of Lat-Nam", "Urza's Tower", "Tablet of Epityr", "Crumble", "Priest of Yawgmoth", "Urza's Chalice",
            "Reconstruction", "Urza's Power Plant", "Grapeshot Catapult", "Argothian Pixies", "Atog",
        ),
        listOf(
            "Dragon Engine", "Sage of Lat-Nam", "Urza's Tower", "Tablet of Epityr", "Argothian Treefolk",
            "Priest of Yawgmoth", "Urza's Chalice", "Reconstruction", "Urza's Power Plant", "Grapeshot Catapult",
            "Argothian Pixies",
        ),
        listOf(
            "Artifact Ward", "Dragon Engine", "Drafna's Restoration", "Urza's Tower", "Amulet of Kroog",
            "Argothian Treefolk", "Priest of Yawgmoth", "Urza's Chalice", "Sage of Lat-Nam", "Urza's Power Plant",
            "Battering Ram",
        ),
        listOf(
            "Argothian Pixies", "Artifact Ward", "Dragon Engine", "Drafna's Restoration", "Urza's Tower",
            "Amulet of Kroog", "Argothian Treefolk", "Priest of Yawgmoth", "Staff of Zegon", "Reverse Polarity",
            "Urza's Power Plant",
        ),
        listOf(
            "Amulet of Kroog", "Argothian Pixies", "Artifact Ward", "Dragon Engine", "Drafna's Restoration",
            "Urza's Tower", "Amulet of Kroog", "Argothian Treefolk", "Artifact Blast", "Staff of Zegon",
            "Sage of Lat-Nam",
        ),
    )

    private val UNCOMMON_SHEET: List<List<String>> = listOf(
        listOf(
            "Rakalite", "Damping Field", "Rocket Launcher", "Dwarven Weaponsmith", "Armageddon Clock", "Powerleech",
            "Onulet", "Energy Flux", "Ashnod's Transmogrant", "Power Artifact", "Millstone",
        ),
        listOf(
            "Gate to Phyrexia", "Mishra's War Machine", "Damping Field", "Wall of Spears", "Shatterstorm",
            "Weakstone", "Powerleech", "Armageddon Clock", "Strip Mine", "Jalum Tome", "Power Artifact",
        ),
        listOf(
            "Primal Clay", "Gate to Phyrexia", "Su-Chi", "Damping Field", "Jalum Tome", "Dwarven Weaponsmith",
            "Golgothian Sylex", "Mishra's Factory", "Urza's Miter", "Strip Mine", "Ashnod's Transmogrant",
        ),
        listOf(
            "Goblin Artisans", "Rakalite", "Yawgmoth Demon", "Su-Chi", "Martyrs of Korlis", "Ashnod's Altar",
            "Dwarven Weaponsmith", "Obelisk of Undoing", "Mishra's Factory", "Candelabra of Tawnos",
            "Transmute Artifact",
        ),
        listOf(
            "Tetravus", "Detonate", "Rakalite", "Xenic Poltergeist", "Su-Chi", "Gaea's Avenger", "Ashnod's Altar",
            "Goblin Artisans", "Colossus of Sardia", "Titania's Song", "Onulet",
        ),
        listOf(
            "Martyrs of Korlis", "Mightstone", "Detonate", "Primal Clay", "Xenic Poltergeist", "Millstone",
            "Strip Mine", "Urza's Avenger", "Goblin Artisans", "Onulet", "Titania's Song",
        ),
        listOf(
            "Ashnod's Battle Gear", "Argivian Archaeologist", "Mightstone", "Detonate", "Coral Helm",
            "Xenic Poltergeist", "Millstone", "Citanul Druid", "Triskelion", "Ashnod's Battle Gear",
            "Rocket Launcher",
        ),
        listOf(
            "Haunting Wind", "Tawnos's Weaponry", "Martyrs of Korlis", "Bronze Tablet", "Power Artifact",
            "Tawnos's Wand", "Mishra's Workshop", "Ashnod's Transmogrant", "Citanul Druid", "Weakstone",
            "Wall of Spears",
        ),
        listOf(
            "Ivory Tower", "Haunting Wind", "Shapeshifter", "Circle of Protection: Artifacts", "The Rack",
            "Energy Flux", "Tawnos's Wand", "Citanul Druid", "Tawnos's Coffin", "Titania's Song", "Rocket Launcher",
        ),
        listOf(
            "Transmute Artifact", "Ivory Tower", "Haunting Wind", "The Rack", "Circle of Protection: Artifacts",
            "Tawnos's Weaponry", "Hurkyl's Recall", "Tawnos's Wand", "Mishra's Factory", "Clockwork Avian",
            "Powerleech",
        ),
        listOf(
            "Mightstone", "Transmute Artifact", "The Rack", "Gate to Phyrexia", "Ivory Tower",
            "Circle of Protection: Artifacts", "Tawnos's Weaponry", "Energy Flux", "Primal Clay", "Wall of Spears",
            "Weakstone",
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.atq.cards"
}
