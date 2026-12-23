package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Phelddagrif = card("Phelddagrif") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Phelddagrif"
    power = 4
    toughness = 4
    oracleText = "{G}: Phelddagrif gains trample until end of turn. Target opponent creates a 1/1 green Hippo " +
        "creature token.\n" +
        "{W}: Phelddagrif gains flying until end of turn. Target opponent gains 2 life.\n" +
        "{U}: Return Phelddagrif to its owner's hand. Target opponent may draw a card."

    activatedAbility {
        cost = Costs.Mana("{G}")
        val opponent = target(Targets.Opponent)
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self) then
            Effects.CreateToken(
                power = 1, toughness = 1, colors = setOf(Color.GREEN),
                creatureTypes = setOf("Hippo"), controller = opponent,
            )
    }

    activatedAbility {
        cost = Costs.Mana("{W}")
        val opponent = target(Targets.Opponent)
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self) then Effects.GainLife(2, opponent)
    }

    activatedAbility {
        cost = Costs.Mana("{U}")
        val opponent = target(Targets.Opponent)
        effect = Effects.ReturnToHand(EffectTarget.Self) then Effects.May(
            effect = Effects.DrawCards(1, opponent),
            decisionMaker = opponent,
            descriptionOverride = "Draw a card?",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "115"
        artist = "Amy Weber"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9631cb2-d53b-4401-b53b-29d27bdefc44.jpg?1783947164"
        ruling("2005-11-01", "All three abilities are now targeted.")
    }
}
