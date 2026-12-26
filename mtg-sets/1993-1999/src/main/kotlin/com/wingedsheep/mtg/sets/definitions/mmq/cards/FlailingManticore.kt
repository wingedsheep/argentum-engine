package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FlailingManticore = card("Flailing Manticore") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Manticore"
    power = 3
    toughness = 3
    oracleText = "Flying, first strike\n" +
        "{1}: This creature gets +1/+1 until end of turn. Any player may activate this ability.\n" +
        "{1}: This creature gets -1/-1 until end of turn. Any player may activate this ability."

    keywords(Keyword.FLYING, Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.ModifyStats(-1, -1, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "187"
        artist = "Roger Raupp"
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6eee8c2e-bda7-4bf9-80fe-87d96024ca8b.jpg?1783945939"
    }
}
