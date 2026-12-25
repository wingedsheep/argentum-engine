package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArdbertWarriorOfDarkness = card("Ardbert, Warrior of Darkness") {
    manaCost = "{1}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Spirit Warrior"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a white spell, put a +1/+1 counter on each legendary creature you control. They " +
        "gain vigilance until end of turn.\n" +
        "Whenever you cast a black spell, put a +1/+1 counter on each legendary creature you control. They " +
        "gain menace until end of turn."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.WHITE))
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().legendary()), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)) then
            Patterns.Group.grantKeywordToAll(Keyword.VIGILANCE, GroupFilter(GameObjectFilter.Creature.youControl().legendary()))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLACK))
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().legendary()), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)) then
            Patterns.Group.grantKeywordToAll(Keyword.MENACE, GroupFilter(GameObjectFilter.Creature.youControl().legendary()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Thanh Tuấn"
        flavorText = "\"Always we took the burden of fighting upon ourselves. That's what heroes do, isn't it?\""
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9fc1ac8a-bbd4-4d17-81d9-fd04876084b1.jpg?1783906348"
        ruling("2025-06-06", "Each of Ardbert's abilities resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack.")
    }
}
