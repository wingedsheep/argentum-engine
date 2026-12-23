package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NightmareUnmaking = card("Nightmare Unmaking") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Exile each creature with power greater than the number of cards in your hand.\n" +
        "• Exile each creature with power less than the number of cards in your hand."

    spell {
        val larger = GameObjectFilter.Creature.withCardPredicate(CardPredicate.Not(CardPredicate.PowerAtMostDynamic(DynamicAmounts.cardsInYourHand())))
        val smaller = GameObjectFilter.Creature.powerAtMostDynamic(DynamicAmounts.cardsInYourHand() - 1)
        effect = ModalEffect.chooseOne(
            Mode.noTarget(
                Effects.ForEachInGroup(GroupFilter(larger), Effects.Exile(EffectTarget.IterationEntity)),
                "Exile each creature with power greater than the number of cards in your hand",
            ),
            Mode.noTarget(
                Effects.ForEachInGroup(GroupFilter(smaller), Effects.Exile(EffectTarget.IterationEntity)),
                "Exile each creature with power less than the number of cards in your hand",
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Izzy"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95c0ff1b-bd97-4115-8486-62a18bab2610.jpg?1783932808"
        ruling("2019-08-23", "The power of creatures and the number of cards in your hand are checked only as Nightmare Unmaking resolves. Players may respond to the spell knowing the chosen mode to try to save or doom a creature.")
        ruling("2019-08-23", "Because Nightmare Unmaking is on the stack while it's resolving, it won't be counted among the cards in your hand.")
    }
}
