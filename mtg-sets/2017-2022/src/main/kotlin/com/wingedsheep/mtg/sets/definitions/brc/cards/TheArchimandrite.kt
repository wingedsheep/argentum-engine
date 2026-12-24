package com.wingedsheep.mtg.sets.definitions.brc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheArchimandrite = card("The Archimandrite") {
    manaCost = "{2}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Advisor"
    power = 0
    toughness = 5
    oracleText = "At the beginning of your upkeep, you gain X life, where X is the number of cards in your hand " +
        "minus 4.\n" +
        "Whenever you gain life, each Advisor, Artificer, and Monk you control gains vigilance and gets " +
        "+X/+0 until end of turn, where X is the amount of life you gained.\n" +
        "Tap three untapped Advisors, Artificers, and/or Monks you control: Draw a card."

    val scholars = GameObjectFilter.Creature.withAnySubtype("Advisor", "Artificer", "Monk")

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.GainLife(DynamicAmounts.nonNegative(DynamicAmounts.cardsInYourHand() - 4))
    }

    triggeredAbility {
        trigger = Triggers.you.gainsLife()
        effect = Effects.ForEachInGroup(
            GroupFilter(scholars.youControl()),
            Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.IterationEntity) then
                Effects.ModifyStats(DynamicAmounts.triggerLifeGained(), DynamicAmounts.fixed(0), EffectTarget.IterationEntity)
        )
    }

    activatedAbility {
        cost = Costs.TapPermanents(3, scholars)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Cristi Balanescu"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54fb3f4c-44fb-4afe-9fab-204ef98995c3.jpg?1783919713"
        ruling("2022-10-14", "You can’t gain negative amounts of life. If you have fewer than four cards in hand as the first ability resolves, you won’t gain any life, but you won’t lose any life either.")
        ruling("2022-10-14", "Since The Archimandrite’s activated ability doesn’t have a tap symbol in its cost, you can tap creatures that haven’t been under your control since your most recent turn began (including The Archimandrite itself) to pay the cost.")
    }
}
