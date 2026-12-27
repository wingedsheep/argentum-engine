package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

val VengefulDevil = card("Vengeful Devil") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Devil"
    power = 1
    toughness = 1
    oracleText = "Haste\n" +
        "Morbid — {T}: This creature deals 1 damage to any target. Activate only if a creature died this turn."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Tap
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CreatureDiedThisTurn))
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "152"
        artist = "Jakub Kasper"
        flavorText = "Devils love adding injury to injury."
        imageUri = "https://cards.scryfall.io/normal/front/1/2/1265d65e-3f26-46d9-8b8b-e75048a02e95.jpg?1783933103"
        ruling("2019-06-14", "Vengeful Devil's ability can be activated even if a creature died only earlier in the turn before Vengeful Devil entered the battlefield.")
    }
}
