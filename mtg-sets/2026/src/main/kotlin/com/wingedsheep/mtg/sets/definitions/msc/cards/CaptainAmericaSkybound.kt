package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CaptainAmericaSkybound = card("Captain America, Skybound") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier Hero"
    power = 3
    toughness = 5
    oracleText = "Flying, vigilance\n" +
        "Battalion — Whenever Captain America and at least two other creatures attack, put a +1/+1 counter " +
        "on each attacking creature. They gain indestructible until end of turn. (Damage and effects that " +
        "say \"destroy\" don't destroy them.)"

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.AttackerCountAtLeast(3)))
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.attacking()), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)) then
            Patterns.Group.grantKeywordToAll(Keyword.INDESTRUCTIBLE, GroupFilter(GameObjectFilter.Creature.attacking()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "588"
        artist = "Ron Lemen"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49d952d9-8584-435a-bf45-62bf13887083.jpg?1783903086"
    }
}
