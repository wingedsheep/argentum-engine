package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LoAndLiRoyalAdvisors = card("Lo and Li, Royal Advisors") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Advisor"
    power = 3
    toughness = 3
    oracleText = "Whenever an opponent discards a card or mills one or more cards, put a +1/+1 counter on each " +
        "Advisor you control.\n" +
        "{2}{U/B}: Target player mills four cards. (They put the top four cards of their library into their " +
        "graveyard.)"

    triggeredAbility {
        trigger = Triggers.anOpponent.discards()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withSubtype("Advisor").youControl()),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.mills(batch = true)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withSubtype("Advisor").youControl()),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    activatedAbility {
        cost = Costs.Mana("{2}{U/B}")
        val t = target(Targets.Player)
        effect = Patterns.Library.mill(4, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108"
        artist = "Kieran Yanner"
        flavorText = "\"Azula, we are concerned for you and your well-being.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/9/0992a8a7-e992-4fbd-bafd-e28761d2f677.jpg?1783904824"
    }
}
