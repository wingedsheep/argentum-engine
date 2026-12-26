package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.effects.CardSource

val Unmask = card("Unmask") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "You may exile a black card from your hand rather than pay this spell's mana cost.\n" +
        "Target player reveals their hand. You choose a nonland card from it. That player discards that card."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(1, GameObjectFilter.Any.withColor(Color.BLACK), CostZone.HAND)
        )
    )

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            run(Effects.RevealHand(t))
            val hand = gather(CardSource.FromZone(Zone.HAND, t.asPlayer))
            val chosen = chooseExactly(
                1, from = hand, filter = GameObjectFilter.Nonland,
                prompt = "Choose a nonland card to discard", alwaysPrompt = true, showAllCards = true
            )
            discard(chosen, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "168"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2db7a0e6-eea5-4fa6-ac14-401411b106cc.jpg?1783945945"
        ruling("2014-02-01", "If you target yourself with this spell, you must reveal your entire hand to the other players just as any other player would.")
    }
}
