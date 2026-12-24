package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val BlitzballStadium = card("Blitzball Stadium") {
    manaCost = "{X}{U}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "When this artifact enters, support X. (Put a +1/+1 counter on each of up to X target creatures.)\n" +
        "Go for the Goal! — {3}, {T}: Until end of turn, target creature gains \"Whenever this creature " +
        "deals combat damage to a player, draw a card for each kind of counter on it\" and it can't be " +
        "blocked this turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        target = TargetObject(
            filter = TargetFilter.Creature.other(), optional = true,
            dynamicMaxCount = DynamicAmounts.castX()
        )
        effect = Effects.ForEachTarget(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.ContextTarget(0)))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantTriggeredAbility(
            grantedTriggeredAbility {
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                effect = Effects.DrawCards(DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Any.sourceItself()).distinctCounterTypes())
            }, t
        ) then Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Piotr Dura"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/771808d9-d0c8-418b-ab6c-1ae6fc07ca20.jpg?1783906363"
    }
}
