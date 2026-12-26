package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val QuestingPhelddagrif = card("Questing Phelddagrif") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Creature — Phelddagrif"
    power = 4
    toughness = 4
    oracleText = "{G}: This creature gets +1/+1 until end of turn. Target opponent creates a 1/1 green Hippo " +
        "creature token.\n" +
        "{W}: This creature gains protection from black and from red until end of turn. Target opponent " +
        "gains 2 life.\n" +
        "{U}: This creature gains flying until end of turn. Target opponent may draw a card."

    activatedAbility {
        cost = Costs.Mana("{G}")
        val t = target(Targets.Opponent)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self) then
            Effects.CreateToken(
                power = 1, toughness = 1, colors = setOf(Color.GREEN),
                creatureTypes = setOf("Hippo"), controller = t
            )
    }

    activatedAbility {
        cost = Costs.Mana("{W}")
        val t = target(Targets.Opponent)
        effect = Effects.GrantProtectionFromColor(Color.BLACK, EffectTarget.Self) then
            Effects.GrantProtectionFromColor(Color.RED, EffectTarget.Self) then
            Effects.GainLife(2, t)
    }

    activatedAbility {
        cost = Costs.Mana("{U}")
        val t = target(Targets.Opponent)
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self) then
            Effects.May(Effects.DrawCards(1, t), decisionMaker = t, descriptionOverride = "Draw a card?")
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/cea4cfef-6736-42a5-9f3e-10de8d0cd8d3.jpg?1783945603"
    }
}
