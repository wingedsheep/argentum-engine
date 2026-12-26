package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.references.Player

val MindSwords = card("Mind Swords") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "If you control a Swamp, you may sacrifice a creature rather than pay this spell's mana cost.\n" +
        "Each player exiles two cards from their hand."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(Costs.additional.SacrificePermanent(GameObjectFilter.Creature)),
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype("Swamp"))
    )

    spell {
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.ActivePlayerFirst) {
                chooseExactly(2, gather(Zone.HAND), prompt = "Choose two cards to exile")
            }
            exile(chosen)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d6d91df-008b-48f2-a84f-550702fbcdb3.jpg?1783945828"
        ruling("2004-10-04", "The active player chooses two cards, then the other player chooses two cards, then all the chosen cards are exiled simultaneously.")
    }
}
