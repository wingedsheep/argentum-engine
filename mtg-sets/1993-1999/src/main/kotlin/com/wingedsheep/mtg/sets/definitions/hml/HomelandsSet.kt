package com.wingedsheep.mtg.sets.definitions.hml

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.PrintSheet
import com.wingedsheep.sdk.limited.PrintSheetBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Homelands (1995)
 *
 * Contains the canonical [CardDefinition]s of cards whose earliest real-expansion
 * printing is Homelands (e.g. Dry Spell), with later sets contributing reprint [Printing] rows.
 *
 * Set Code: HML
 * Release Date: October 1, 1995
 */
object HomelandsSet : MtgSet {

    override val code = "HML"
    override val displayName = "Homelands"
    override val releaseDate = "1995-10-01"
    override val basicLandsFallbackCode = "POR"

    override val cards: List<CardDefinition> by lazy {
        // Apocalypse Chime checks the original expansion even outside the production registry.
        CardDiscovery.findIn(CARDS_PACKAGE).map { if (it.setCode == null) it.copy(setCode = code) else it }
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    override val tokenArt = listOf(
        TokenPrinting(name = "Kelp", imageUri = "/images/tokens/hml-kelp.svg"),
        TokenPrinting(name = "Serf", imageUri = "https://cards.scryfall.io/normal/front/c/9/c98dbedd-b1f1-4a9c-af37-8ce2ae07a247.jpg?1783937530"),
        TokenPrinting(name = "Skeleton", imageUri = "https://cards.scryfall.io/normal/front/6/8/6894192e-782b-49ef-b9fc-28b76e2268ab.jpg?1783942525"),
        TokenPrinting(name = "Spirit", imageUri = "/images/tokens/hml-spirit.svg"),
    )

    // mtg.wtf/pack/hml. Sum the frequencies of the two arts for each common.
    // The uncommon sheet omits Timmerian Fiends, excluded by the ante policy.
    override val boosterStrategy: BoosterStrategy = PrintSheetBooster(listOf(
        PrintSheet(slots = 6, cardCounts = mapOf(
            "Abbey Matron" to 4,
            "Aliban's Tower" to 4,
            "Ambush" to 1,
            "Ambush Party" to 4,
            "Anaba Bodyguard" to 4,
            "Anaba Shaman" to 4,
            "Aysen Bureaucrats" to 4,
            "Carapace" to 4,
            "Cemetery Gate" to 4,
            "Chandler" to 1,
            "Clockwork Gnomes" to 1,
            "Clockwork Steed" to 1,
            "Clockwork Swarm" to 1,
            "Coral Reef" to 1,
            "Dark Maze" to 4,
            "Dry Spell" to 4,
            "Dwarven Trader" to 4,
            "Ebony Rhino" to 1,
            "Feast of the Unicorn" to 4,
            "Folk of An-Havva" to 4,
            "Funeral March" to 1,
            "Giant Albatross" to 4,
            "Greater Werewolf" to 1,
            "Headstone" to 1,
            "Hungry Mist" to 4,
            "Jinx" to 1,
            "Joven" to 1,
            "Joven's Ferrets" to 1,
            "Labyrinth Minotaur" to 4,
            "Leaping Lizard" to 1,
            "Memory Lapse" to 4,
            "Merchant Scroll" to 1,
            "Mesa Falcon" to 4,
            "Prophecy" to 1,
            "Reef Pirates" to 4,
            "Renewal" to 1,
            "Roterothopter" to 1,
            "Samite Alchemist" to 4,
            "Sengir Bats" to 4,
            "Serra Bestiary" to 1,
            "Serra Paladin" to 1,
            "Serrated Arrows" to 1,
            "Shrink" to 4,
            "Torture" to 4,
            "Trade Caravan" to 4,
            "Willow Faerie" to 4,
        )),
        PrintSheet(slots = 2, cardCounts = mapOf(
            "Abbey Gargoyles" to 3,
            "Aether Storm" to 3,
            "An-Havva Constable" to 1,
            "An-Havva Inn" to 3,
            "An-Havva Township" to 3,
            "An-Zerrin Ruins" to 1,
            "Anaba Ancestor" to 1,
            "Anaba Spirit Crafter" to 1,
            "Apocalypse Chime" to 1,
            "Autumn Willow" to 1,
            "Aysen Abbey" to 3,
            "Aysen Crusader" to 1,
            "Aysen Highway" to 1,
            "Baki's Curse" to 1,
            "Baron Sengir" to 1,
            "Beast Walkers" to 1,
            "Black Carriage" to 1,
            "Broken Visage" to 1,
            "Castle Sengir" to 3,
            "Chain Stasis" to 1,
            "Daughter of Autumn" to 1,
            "Death Speakers" to 3,
            "Didgeridoo" to 1,
            "Drudge Spell" to 3,
            "Dwarven Pony" to 1,
            "Dwarven Sea Clan" to 1,
            "Eron the Relentless" to 3,
            "Evaporate" to 3,
            "Faerie Noble" to 1,
            "Feroz's Ban" to 1,
            "Forget" to 1,
            "Ghost Hounds" to 3,
            "Giant Oyster" to 3,
            "Grandmother Sengir" to 1,
            "Hazduhr the Abbot" to 1,
            "Heart Wolf" to 1,
            "Ihsan's Shade" to 3,
            "Irini Sengir" to 3,
            "Ironclaw Curse" to 1,
            "Joven's Tools" to 3,
            "Koskun Falls" to 1,
            "Koskun Keep" to 3,
            "Leeches" to 1,
            "Mammoth Harness" to 1,
            "Marjhan" to 1,
            "Mystic Decree" to 1,
            "Narwhal" to 1,
            "Orcish Mine" to 3,
            "Primal Order" to 1,
            "Rashka the Slayer" to 3,
            "Retribution" to 3,
            "Reveka, Wizard Savant" to 1,
            "Root Spider" to 3,
            "Roots" to 3,
            "Rysorian Badger" to 1,
            "Sea Sprite" to 3,
            "Sea Troll" to 3,
            "Sengir Autocrat" to 1,
            "Serra Aviary" to 1,
            "Serra Inquisitors" to 3,
            "Soraya the Falconer" to 1,
            "Spectral Bears" to 3,
            "Truce" to 1,
            "Veldrane of Sengir" to 1,
            "Wall of Kelp" to 1,
            "Willow Priestess" to 1,
            "Winter Sky" to 1,
            "Wizards' School" to 3,
        )),
    ))

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.hml.cards"
}
