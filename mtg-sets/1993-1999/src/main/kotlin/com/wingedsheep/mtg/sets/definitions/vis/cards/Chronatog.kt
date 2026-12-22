package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Chronatog = card("Chronatog") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Atog"
    power = 1
    toughness = 2
    oracleText = "{0}: This creature gets +3/+3 until end of turn. You skip your next turn. Activate only once each " +
        "turn."

    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Effects.ModifyStats(3, 3, EffectTarget.Self) then Effects.SkipNextTurn()
        restrictions = listOf(ActivationRestriction.OncePerTurn)
        description = "{0}: This creature gets +3/+3 until end of turn. You skip your next turn. Activate only once each turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Christopher Rush"
        flavorText = "For the chronatog, there is no meal like the present."
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05ada02f-04e9-4269-b04a-97a7eaac2c46.jpg?1783947001"
        ruling("2004-10-04", "You can only activate the ability once each turn for each Chronatog.")
    }
}
