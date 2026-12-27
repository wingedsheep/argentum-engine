package com.wingedsheep.mtg.sets.definitions.cns

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.DedicatedSlot
import com.wingedsheep.sdk.limited.DedicatedSlotBooster
import com.wingedsheep.sdk.limited.SheetSelector
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.Rarity

object ConspiracySet : MtgSet {

    override val code = "CNS"
    override val displayName = "Conspiracy"
    override val releaseDate = "2014-06-06"
    override val basicLandsFallbackCode = "M15"

    // One dedicated slot, removed from the ordinary rarity sheets. Foils are not modeled.
    override val boosterStrategy: BoosterStrategy = DedicatedSlotBooster(
        base = StandardBooster(commons = 10, mythicChance = 10.0 / 80),
        slots = listOf(
            DedicatedSlot(
                sheet = SheetSelector.Named(setOf(
                    "Advantageous Proclamation",
                    "Aether Searcher",
                    "Agent of Acquisitions",
                    "Backup Plan",
                    "Brago's Favor",
                    "Canal Dredger",
                    "Cogwork Grinder",
                    "Cogwork Librarian",
                    "Cogwork Spy",
                    "Cogwork Tracker",
                    "Deal Broker",
                    "Double Stroke",
                    "Immediate Action",
                    "Iterative Analysis",
                    "Lore Seeker",
                    "Lurking Automaton",
                    "Muzzio's Preparations",
                    "Paliano, the High City",
                    "Power Play",
                    "Secret Summoning",
                    "Secrets of Paradise",
                    "Sentinel Dispatch",
                    "Unexpected Potential",
                    "Whispergear Sneak",
                    "Worldknit",
                )),
                rarityWeights = mapOf(
                    Rarity.COMMON to 36.0 / 60,
                    Rarity.UNCOMMON to 16.0 / 60,
                    Rarity.RARE to 8.0 / 60,
                ),
            )
        ),
    )

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.cns.cards"
}
