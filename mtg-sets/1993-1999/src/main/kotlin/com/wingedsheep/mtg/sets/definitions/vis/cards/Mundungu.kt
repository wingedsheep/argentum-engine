package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val Mundungu = card("Mundungu") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{T}: Counter target spell unless its controller pays {1} and 1 life."

    activatedAbility {
        cost = Costs.Tap
        target(TargetFilter.SpellOnStack)
        effect = Effects.ForEachPlayer(
            Player.ControllerOf("target spell"),
            Effects.MayPay(
                cost = Effects.PayMana("{1}") then Effects.PayLife(1),
                then = Effects.Nothing,
                otherwise = Effects.CounterSpell(),
                descriptionOverride = "Pay {1} and 1 life to keep your spell from being countered?"
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "132"
        artist = "Terese Nielsen"
        flavorText = "\"Our buried kings silently await the revolt of dead peasants.\"\n—Tuwile, mundungu of Aku"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6e320ca-848b-4743-93f1-ec04ef1ce402.jpg?1783946978"
    }
}
