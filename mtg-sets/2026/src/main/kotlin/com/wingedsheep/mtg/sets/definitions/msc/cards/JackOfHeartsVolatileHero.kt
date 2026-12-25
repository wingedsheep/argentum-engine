package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JackOfHeartsVolatileHero = card("Jack of Hearts, Volatile Hero") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Alien Human Hero"
    power = 2
    toughness = 2
    oracleText = "Flying, haste\n" +
        "When Jack of Hearts dies, he deals damage equal to his power to each creature.\n" +
        "Power-up — {4}{R}{R}: Discard your hand, then draw three cards. Put two +1/+1 counters on Jack of " +
        "Hearts. (Activate each power-up ability only once. Reduce the cost by his mana cost if he entered " +
        "this turn.)"

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.DealDamage(DynamicAmounts.sourcePower(), EffectTarget.IterationEntity))
    }

    activatedAbility {
        cost = Costs.Mana("{4}{R}{R}")
        effect = Patterns.Hand.discardHand() then Effects.DrawCards(3) then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self)
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "693"
        artist = "Gaboleps"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/7882b42b-d88f-48fe-9b30-cfb338accadb.jpg?1783903047"
    }
}
