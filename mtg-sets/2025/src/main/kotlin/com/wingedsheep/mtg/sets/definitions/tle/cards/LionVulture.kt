package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LionVulture = card("Lion Vulture") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Cat Bird"
    power = 2
    toughness = 2
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "At the beginning of your end step, if an opponent lost life this turn, put a +1/+1 counter on this " +
        "creature and draw a card. (Damage causes loss of life.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.OpponentLostLifeThisTurn
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "232"
        artist = "Nathaniel Himawan"
        flavorText = "Fire Nation circuses captivate audiences with even more captive animals."
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae735220-413d-4309-8e31-38ff27ead5ee.jpg?1783904781"
    }
}
