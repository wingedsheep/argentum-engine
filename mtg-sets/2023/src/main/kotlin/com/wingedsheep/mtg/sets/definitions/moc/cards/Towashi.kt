package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val Towashi = card("Towashi") {
    colorIdentity = ""
    typeLine = "Plane — Kamigawa"
    oracleText = "Modified creatures you control have trample and \"Whenever this creature deals combat damage to a player or planeswalker, draw a card.\" (Equipment, Auras you control, and counters are modifications.)\nWhenever chaos ensues, distribute three +1/+1 counters among one, two, or three target creatures you control."

    val modified = GroupFilter(GameObjectFilter.Creature.youControl().withStatePredicate(StatePredicate.IsModified))

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, modified)
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayerOrPlaneswalker),
                effect = Effects.DrawCards(1)
            ),
            filter = modified
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        targets(TargetFilter.CreatureYouControl, count = 3, minCount = 1)
        effect = Effects.DistributeCountersAmongTargets(3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Kamila Szutenberg"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d37cf73-e128-4367-b030-313d987fda7a.jpg?1783917264"
        ruling("2023-04-14", "You choose how many targets the chaos ability has and how the counters are distributed as you put the ability onto the stack. Each target must receive at least one counter.")
        ruling("2023-04-14", "If some of the creatures are illegal targets as the chaos ability tries to resolve, the original distribution of counters still applies and the counters that would have been put on the illegal targets are lost. They won’t be put instead on a legal target.")
    }
}
