package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YusriFortunesFlame = card("Yusri, Fortune's Flame") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "RU"
    typeLine = "Legendary Creature — Efreet"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever Yusri attacks, choose a number between 1 and 5. Flip that many coins. For each flip you win, draw a card. For each flip you lose, Yusri deals 2 damage to you. If you won five flips this way, you may cast spells from your hand this turn without paying their mana costs."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val count = DynamicAmounts.xValue()
        effect = Effects.ChooseNumberThen(
            minValue = 1, maxValue = 5, prompt = "How many coins will you flip?",
            then = Effects.Pipeline {
                val wins = runStoringNumber { Effects.FlipCoins(count, it, hasWinner = true) }
                run(Effects.DrawCards(wins.amount))
                run(Effects.Repeat(count - wins.amount, Effects.DealDamage(2, EffectTarget.Controller)))
                ifThen(Conditions.CompareAmounts(wins.amount, ComparisonOperator.EQ, 5)) {
                    run(Effects.GrantFreeCastThisTurn(fromZones = setOf(Zone.HAND)))
                }
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "218"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfab9e33-0d07-46e6-be06-1eaffe26cbfd.jpg?1783926808"
        ruling("2021-06-18", "If an effect allows you to cast a spell with {X} in its cost without paying its mana cost, you must choose 0 for the value of X.")
        ruling("2021-06-18", "When you cast a spell without paying its mana cost, you may still pay additional costs. If any additional costs are required, you must pay them.")
    }
}
