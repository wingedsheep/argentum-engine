package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrimitiveJustice = card("Primitive Justice") {
    manaCost = "{1}{R}"
    colorIdentity = "RG"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, you may pay {1}{R} and/or {1}{G} any number of times.\n" +
        "Destroy target artifact. For each additional {1}{R} you paid, destroy another target artifact. " +
        "For each additional {1}{G} you paid, destroy another target artifact, and you gain 1 life."

    for (cost in listOf("{1}{R}", "{1}{G}")) {
        keywordAbility(KeywordAbility.OptionalAdditionalCost(
            manaCost = ManaCost.parse(cost),
            multi = true,
            declaredSlot = ChoiceSlot.ADDITIONAL_COST_PAID
        ))
    }

    spell {
        val extraTargets = DynamicAmounts.castChoice(ChoiceSlot.ADDITIONAL_COST_PAID)
        val greenPayments = DynamicAmounts.castChoice(ChoiceSlot.SECOND_ADDITIONAL_COST_PAID)
        targets(TargetFilter.Artifact, exactly = extraTargets + 1)
        effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0))) then
            Effects.Repeat(greenPayments, Effects.GainLife(1))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6b7829b-2a10-47e7-9cf9-8ae49d2b398a.jpg?1783947177"
        ruling("2004-10-04", "Primitive Justice can't target the same artifact more than once.")
    }
}
