package com.wingedsheep.mtg.sets.definitions.all

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.PrintSheet
import com.wingedsheep.sdk.limited.PrintSheetBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Alliances (1996)
 *
 * Contains the canonical [CardDefinition]s of cards whose earliest real-expansion
 * printing is Alliances (e.g. Elvish Ranger, Storm Crow), with later sets contributing reprint
 * [Printing] rows.
 *
 * Set Code: ALL
 * Release Date: June 10, 1996
 */
object AlliancesSet : MtgSet {

    override val code = "ALL"
    override val displayName = "Alliances"
    override val releaseDate = "1996-06-10"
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

    // Alliances predates printed token cards. Use matching later printings and
    // local illustrations for tokens that never received a matching printing.
    override val tokenArt = listOf(
        TokenPrinting(name = "Deserter", imageUri = "/images/tokens/all-deserter.svg"),
        TokenPrinting(name = "Graveborn", imageUri = "https://cards.scryfall.io/normal/front/0/7/07ab0fbc-293e-4917-9792-fdc9b512713d.jpg?1783915244"),
        TokenPrinting(name = "Hippo", imageUri = "/images/tokens/all-hippo.svg"),
        TokenPrinting(name = "Knight", imageUri = "/images/tokens/all-knight.svg"),
        TokenPrinting(name = "Orb", imageUri = "/images/tokens/all-orb.svg"),
        TokenPrinting(name = "Soldier", imageUri = "https://cards.scryfall.io/normal/front/c/4/c459f2ec-2aa3-44f6-999f-b1467dd4e27c.jpg?1783906142"),
        TokenPrinting(name = "Splinter", imageUri = "/images/tokens/all-splinter.svg"),
        TokenPrinting(name = "Starfish", imageUri = "/images/tokens/all-starfish.svg"),
        TokenPrinting(name = "Survivor", imageUri = "https://cards.scryfall.io/normal/front/f/4/f4478979-19b6-4524-bbbd-519594c38f5a.jpg?1783934354"),
        TokenPrinting(name = "Zombie", imageUri = "https://cards.scryfall.io/normal/front/1/7/17f001ab-514b-49e7-a657-b2872ad7a1de.jpg?1767954964"),
    )

    // mtg.wtf/pack/all. Sum the frequencies of the two arts for each common.
    // Three nominal uncommons (including Sol Grail) occupy slots on the rare sheet.
    override val boosterStrategy: BoosterStrategy = PrintSheetBooster(listOf(
        PrintSheet(slots = 8, cardCounts = mapOf(
            "Aesthir Glider" to 2,
            "Agent of Stromgald" to 2,
            "Arcane Denial" to 2,
            "Astrolabe" to 2,
            "Awesome Presence" to 2,
            "Balduvian War-Makers" to 2,
            "Benthic Explorers" to 2,
            "Bestial Fury" to 3,
            "Carrier Pigeons" to 2,
            "Casting of Bones" to 2,
            "Elvish Ranger" to 2,
            "Enslaved Scout" to 2,
            "Errand of Duty" to 2,
            "Fevered Strength" to 3,
            "Foresight" to 2,
            "Fyndhorn Druid" to 2,
            "Gift of the Woods" to 2,
            "Gorilla Berserkers" to 3,
            "Gorilla Chieftain" to 2,
            "Gorilla War Cry" to 2,
            "Guerrilla Tactics" to 3,
            "Insidious Bookworms" to 2,
            "Kjeldoran Escort" to 3,
            "Kjeldoran Pride" to 2,
            "Lat-Nam's Legacy" to 2,
            "Lim-Dûl's High Guard" to 2,
            "Martyrdom" to 2,
            "Noble Steeds" to 2,
            "Phantasmal Fiend" to 2,
            "Phyrexian Boon" to 2,
            "Phyrexian War Beast" to 2,
            "Reinforcements" to 2,
            "Royal Herbalist" to 2,
            "Soldevi Adnate" to 2,
            "Soldevi Heretic" to 2,
            "Soldevi Sage" to 3,
            "Soldevi Sentry" to 2,
            "Soldevi Steam Beast" to 2,
            "Stench of Decay" to 2,
            "Storm Crow" to 3,
            "Storm Shaman" to 2,
            "Swamp Mosquito" to 3,
            "Taste of Paradise" to 3,
            "Undergrowth" to 2,
            "Varchild's Crusader" to 2,
            "Veteran's Voice" to 2,
            "Viscerid Armor" to 2,
            "Whip Vine" to 2,
            "Wild Aesthir" to 3,
            "Yavimaya Ancients" to 2,
        )),
        PrintSheet(slots = 3, cardCounts = mapOf(
            "Balduvian Dead" to 2,
            "Bounty of the Hunt" to 2,
            "Browse" to 2,
            "Burnout" to 2,
            "Contagion" to 2,
            "Deadly Insect" to 6,
            "Death Spark" to 2,
            "Diseased Vermin" to 2,
            "Elvish Bard" to 2,
            "Elvish Spirit Guide" to 2,
            "Energy Arc" to 2,
            "False Demise" to 6,
            "Feast or Famine" to 6,
            "Force of Will" to 2,
            "Gorilla Shaman" to 6,
            "Hail Storm" to 2,
            "Inheritance" to 2,
            "Juniper Order Advocate" to 2,
            "Kjeldoran Home Guard" to 2,
            "Krovikan Plague" to 2,
            "Lim-Dûl's Paladin" to 2,
            "Lim-Dûl's Vault" to 2,
            "Mishra's Groundbreaker" to 2,
            "Misinformation" to 2,
            "Mystic Compass" to 2,
            "Nature's Blessing" to 2,
            "Nature's Chosen" to 2,
            "Pillage" to 2,
            "Primitive Justice" to 2,
            "Pyrokinesis" to 2,
            "Reprisal" to 6,
            "Scarab of the Unseen" to 2,
            "Scars of the Veteran" to 2,
            "School of the Unseen" to 2,
            "Seasoned Tactician" to 2,
            "Shield Sphere" to 2,
            "Soldier of Fortune" to 2,
            "Spiny Starfish" to 2,
            "Storm Elemental" to 2,
            "Stromgald Spy" to 2,
            "Suffocation" to 2,
            "Surge of Strength" to 2,
            "Unlikely Alliance" to 2,
            "Viscerid Drone" to 2,
            "Yavimaya Ants" to 2,
        )),
        PrintSheet(slots = 1, cardCounts = mapOf(
            "Ashnod's Cylix" to 1,
            "Balduvian Horde" to 1,
            "Balduvian Trading Post" to 1,
            "Chaos Harlequin" to 1,
            "Diminishing Returns" to 1,
            "Dystopia" to 1,
            "Exile" to 1,
            "Fatal Lore" to 1,
            "Floodwater Dam" to 1,
            "Gargantuan Gorilla" to 1,
            "Gustha's Scepter" to 1,
            "Heart of Yavimaya" to 1,
            "Helm of Obedience" to 1,
            "Ivory Gargoyle" to 1,
            "Kaysa" to 1,
            "Keeper of Tresserhorn" to 1,
            "Kjeldoran Outpost" to 1,
            "Krovikan Horror" to 1,
            "Lake of the Dead" to 1,
            "Library of Lat-Nam" to 1,
            "Lodestone Bauble" to 1,
            "Lord of Tresserhorn" to 1,
            "Misfortune" to 1,
            "Nature's Wrath" to 1,
            "Omen of Fire" to 1,
            "Phantasmal Sphere" to 1,
            "Phelddagrif" to 1,
            "Phyrexian Devourer" to 1,
            "Phyrexian Portal" to 1,
            "Ritual of the Machine" to 1,
            "Rogue Skycaptain" to 1,
            "Royal Decree" to 1,
            "Sheltered Valley" to 1,
            "Sol Grail" to 3,
            "Soldevi Digger" to 1,
            "Soldevi Excavations" to 1,
            "Splintering Wind" to 1,
            "Storm Cauldron" to 1,
            "Sustaining Spirit" to 1,
            "Sworn Defender" to 1,
            "Thawing Glaciers" to 1,
            "Thought Lash" to 1,
            "Tidal Control" to 1,
            "Tornado" to 1,
            "Urza's Engine" to 3,
            "Varchild's War-Riders" to 1,
            "Wandering Mage" to 1,
            "Whirling Catapult" to 3,
            "Winter's Night" to 1,
        )),
    ))

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.all.cards"
}
