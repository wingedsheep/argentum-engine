package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlackCarriage = card("Black Carriage") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horse"
    power = 4
    toughness = 4
    oracleText = "Trample\n" +
        "This creature doesn't untap during your untap step.\n" +
        "Sacrifice a creature: Untap this creature. Activate only during your upkeep."

    keywords(Keyword.TRAMPLE)
    flags(AbilityFlag.DOESNT_UNTAP)

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Creature)
        effect = Effects.Untap(EffectTarget.Self)
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP)
            )
        )
        description = "Sacrifice a creature: Untap this creature. Activate only during your upkeep."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "David A. Cherry"
        flavorText = "\"The Baron's drivers are also driven.\"\n—Chandler"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87068116-6000-44ee-b47f-f5cb8c233bb2.jpg?1783947293"
        ruling("2008-05-01", "The ability that untaps it during your upkeep has been returned to an activated ability. There is no restriction on how many times it can be untapped during your upkeep with this ability.")
    }
}
