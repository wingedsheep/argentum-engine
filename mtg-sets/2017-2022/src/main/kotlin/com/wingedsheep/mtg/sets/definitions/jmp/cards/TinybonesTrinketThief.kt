package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TinybonesTrinketThief = card("Tinybones, Trinket Thief") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Skeleton Rogue"
    power = 1
    toughness = 2
    oracleText = "At the beginning of each end step, if an opponent discarded a card this turn, you draw a card and you lose 1 life.\n" +
        "{4}{B}{B}: Each opponent with no cards in hand loses 10 life."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.cardsDiscardedThisTurn(Player.EachOpponent), ComparisonOperator.GTE, 1
        )
        effect = Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Mana("{4}{B}{B}")
        effect = Effects.ForEachPlayer(Player.EachOpponent,
            Effects.If(Conditions.EmptyHand, Effects.LoseLife(10, EffectTarget.Controller))
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "17"
        artist = "Jason Rainville"
        flavorText = "Big distractions mean tiny nuisances can slip by unnoticed."
        imageUri = "https://cards.scryfall.io/normal/front/4/0/4063be5b-bfd9-43c5-bc39-09a40bc793bf.jpg?1783930505"
        ruling("2020-06-23", "Tinybones checks which opponents have no cards in hand only as its last ability resolves.")
        ruling("2020-06-23", "Tinybones’s first ability has you draw just one card and lose just 1 life, no matter how many opponents discarded cards and no matter how many cards were discarded beyond the first.")
        ruling("2020-06-23", "Tinybones’s first ability triggers only if an opponent has discarded a card before the end step begins. If an opponent has more cards in hand than their maximum hand size, they’ll discard during their cleanup step, which is after the end step.")
    }
}
