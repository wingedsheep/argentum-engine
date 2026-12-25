package com.wingedsheep.mtg.sets.definitions.unk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JovenAndChandler = card("Joven and Chandler") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rogue"
    power = 3
    toughness = 3
    oracleText = "Backup 2 (When this creature enters the battlefield, put two +1/+1 counters on target creature. " +
        "If that's another creature, it gains the following abilities until end of turn.)\n" +
        "Haste\n" +
        "Whenever this creature deals combat damage to an opponent, destroy target artifact that player " +
        "controls."

    triggeredAbility {
        trigger = Triggers.self.enters()
        isBackup = true
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, t) then Effects.If(
            Conditions.Not(Conditions.TargetIsSource(0)),
            Effects.GrantKeyword(Keyword.HASTE, t) then
                Effects.GrantTriggeredAbility(grantedTriggeredAbility {
                    trigger = Triggers.self.dealsCombatDamage(Recipient.Opponent)
                    val t = target(TargetFilter(GameObjectFilter.Artifact.controlledByTriggeringPlayer()))
                    effect = Effects.Destroy(t)
                }, t)
        )
    }

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.Opponent)
        val t = target(TargetFilter(GameObjectFilter.Artifact.controlledByTriggeringPlayer()))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20230525"
        artist = ""
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75e3523c-7cd0-4b7f-b39c-4326ae4641cf.jpg?1784397957"
    }
}
