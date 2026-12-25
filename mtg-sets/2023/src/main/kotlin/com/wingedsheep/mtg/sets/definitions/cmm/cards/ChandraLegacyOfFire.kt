package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChandraLegacyOfFire = card("Chandra, Legacy of Fire") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Planeswalker — Chandra"
    oracleText = "At the beginning of your end step, Chandra deals X damage to each opponent, where X is the number " +
        "of planeswalkers you control.\n" +
        "+1: Add {R} for each planeswalker you control.\n" +
        "0: Remove a loyalty counter from each of any number of permanents you control. Exile that many " +
        "cards from the top of your library. You may play them this turn."

    startingLoyalty = 3

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.DealDamage(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Planeswalker).count(), EffectTarget.PlayerRef(Player.EachOpponent))
    }

    loyaltyAbility(1) {
        effect = Effects.AddMana(Color.RED, DynamicAmounts.battlefield(Player.You, GameObjectFilter.Planeswalker).count())
    }

    loyaltyAbility(0) {
        effect = Effects.Pipeline {
            val sources = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Permanent.withCounter(CounterType.LOYALTY)))
            val chosen = chooseAnyNumber(sources, prompt = "Remove a loyalty counter from each chosen permanent")
            run(Effects.ForEachInCollection(chosen, Effects.RemoveCounters(CounterType.LOYALTY, 1, EffectTarget.IterationEntity)))
            run(Patterns.Exile.impulse(chosen.count))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "735"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b764e0d-ded0-4036-83b1-de49c6ee8f7e.jpg?1783915480"
        ruling("2023-07-28", "You must pay all costs and follow all normal timing rules for cards played with Chandra, Legacy of Fire's last ability. For example, you may only play a land from exile this way during your main phase while the stack is empty, and only if you haven't played a land yet this turn.")
    }
}
