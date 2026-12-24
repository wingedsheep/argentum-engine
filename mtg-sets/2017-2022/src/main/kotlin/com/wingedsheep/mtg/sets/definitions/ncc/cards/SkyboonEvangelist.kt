package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkyboonEvangelist = card("Skyboon Evangelist") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird Advisor"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, support 6. (Put a +1/+1 counter on each of up to six other target " +
        "creatures.)\n" +
        "Whenever a creature with a counter on it attacks one of your opponents, that creature gains " +
        "flying until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter.Creature.other(), count = 6, minCount = 0)
        effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.ContextTarget(0)))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withAnyCounter().attackingAnOpponent()).attacks()
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Rudy Siswanto"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a776f162-5ac4-444a-8254-ff6915932358.jpg?1783923374"
    }
}
