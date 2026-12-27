package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KayaGhostAssassin = card("Kaya, Ghost Assassin") {
    manaCost = "{2}{W}{B}"
    colorIdentity = "BW"
    typeLine = "Legendary Planeswalker — Kaya"
    oracleText = "0: Exile Kaya or up to one target creature. Return that card to the battlefield under its owner's control at the beginning of your next upkeep. You lose 2 life.\n" +
        "−1: Each opponent loses 2 life and you gain 2 life.\n" +
        "−2: Each opponent discards a card and you draw a card."

    startingLoyalty = 5

    loyaltyAbility(0) {
        description = "Exile Kaya or up to one target creature. Return that card to the battlefield under its owner's control at the beginning of your next upkeep. You lose 2 life."
        val t = target(TargetFilter.Creature, optional = true)
        fun blink(who: EffectTarget.SingleEntity) = Effects.Pipeline {
            val present = filter(gather(CardSource.Entity(who)), GameObjectFilter.Any.currentlyIn(Zone.BATTLEFIELD))
            val exiled = moveTracked(present, CardDestination.ToZone(Zone.EXILE))
            run(Effects.CreateDelayedTrigger(
                step = Step.UPKEEP, fireOnPlayer = EffectTarget.Controller,
                carry = listOf(exiled),
                effect = Effects.Pipeline {
                    move(
                        exiled, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true,
                        filter = GameObjectFilter.Any.currentlyIn(Zone.EXILE)
                    )
                }
            ))
        }
        effect = Effects.Pipeline {
            ifNotEmpty(gather(CardSource.ChosenTargets)) {
                val kaya = filter(gather(CardSource.Entity(EffectTarget.Self)), GameObjectFilter.Any.currentlyIn(Zone.BATTLEFIELD))
                ifNotEmpty(kaya) {
                    run(Effects.May(blink(EffectTarget.Self), otherwise = blink(t), prompt = "Exile Kaya instead of the target creature?"))
                } orElse { run(blink(t)) }
            } orElse { run(blink(EffectTarget.Self)) }
            run(Effects.LoseLife(2, EffectTarget.Controller))
        }
    }

    loyaltyAbility(-1) {
        description = "Each opponent loses 2 life and you gain 2 life."
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(2)
    }

    loyaltyAbility(-2) {
        description = "Each opponent discards a card and you draw a card."
        effect = Effects.EachOpponentDiscards(1) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "75"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e969921c-251a-4469-9578-e243d37dc9a7.jpg?1783937339"
        ruling("2016-08-23", "As the last ability resolves, each opponent will choose a card to discard and set it aside. Then all those cards are revealed and discarded simultaneously.")
        ruling("2016-08-23", "You choose whether or not to target a creature as you activate the first ability. If you chose a target creature, you choose whether to exile Kaya or that creature as the ability resolves. If you chose a creature and that creature is no longer a legal target as the ability tries to resolve, the ability doesn't resolve and none of its effects happen. You won't exile Kaya or lose 2 life.")
        ruling("2016-08-23", "If you didn't choose a target creature for the first ability, and Kaya isn't on the battlefield as the ability resolves, you'll just lose 2 life. No card will be exiled or returned to the battlefield.")
    }
}
