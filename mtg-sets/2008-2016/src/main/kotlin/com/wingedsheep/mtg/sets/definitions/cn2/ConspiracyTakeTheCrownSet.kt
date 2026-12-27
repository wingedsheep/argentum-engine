package com.wingedsheep.mtg.sets.definitions.cn2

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

object ConspiracyTakeTheCrownSet : MtgSet {

    override val code = "CN2"
    override val displayName = "Conspiracy: Take the Crown"
    override val releaseDate = "2016-08-26"
    override val basicLandsFallbackCode = "SOI"

    // One dedicated slot, removed from the ordinary rarity sheets. Foils are not modeled.
    override val boosterStrategy: BoosterStrategy = DedicatedSlotBooster(
        base = StandardBooster(commons = 10, mythicChance = 12.0 / 106),
        slots = listOf(
            DedicatedSlot(
                sheet = SheetSelector.Named(setOf(
                    "Adriana's Valor",
                    "Assemble the Rank and Vile",
                    "Echoing Boon",
                    "Emissary's Ploy",
                    "Hired Heist",
                    "Hold the Perimeter",
                    "Hymn of the Wilds",
                    "Incendiary Dissent",
                    "Natural Unity",
                    "Sovereign's Realm",
                    "Summoner's Bond",
                    "Weight Advantage",
                )),
                rarityWeights = mapOf(
                    Rarity.COMMON to 40.0 / 56,
                    Rarity.UNCOMMON to 8.0 / 56,
                    Rarity.RARE to 6.0 / 56,
                    Rarity.MYTHIC to 2.0 / 56,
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

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.cn2.cards"
}
