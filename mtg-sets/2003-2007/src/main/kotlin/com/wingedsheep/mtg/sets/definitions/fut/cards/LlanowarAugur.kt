package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Llanowar Augur
 * {G}
 * Creature — Elf Shaman
 * 0/3
 *
 * Sacrifice this creature: Target creature gets +3/+3 and gains trample until end of turn. Activate only during your upkeep.
 */
val LlanowarAugur = card("Llanowar Augur") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Shaman"
    power = 0
    toughness = 3
    oracleText = "Sacrifice this creature: Target creature gets +3/+3 and gains trample until end of turn. Activate only during your upkeep."

    activatedAbility {
        cost = Costs.SacrificeSelf
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.OnlyDuringYourTurn,
                ActivationRestriction.DuringStep(Step.UPKEEP)
            )
        )
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(3, 3, t) then Effects.GrantKeyword(Keyword.TRAMPLE, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "129"
        artist = "Tsutomu Kawade"
        flavorText = "\"I am irrelevant. The future I hold in my hands is everything.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c8c9473-97f4-4875-8f06-d3a70d4cbe6d.jpg"
    }
}
