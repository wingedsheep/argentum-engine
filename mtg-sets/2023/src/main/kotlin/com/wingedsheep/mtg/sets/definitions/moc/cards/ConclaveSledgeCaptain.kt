package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ConclaveSledgeCaptain = card("Conclave Sledge-Captain") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant Soldier"
    power = 4
    toughness = 4
    oracleText = "Backup 1, backup 1, backup 1 (When this creature enters, put a +1/+1 counter on target creature. " +
        "If that's another creature, it gains the following abilities until end of turn. Each backup " +
        "ability triggers separately.)\n" +
        "Trample\n" +
        "Whenever this creature deals combat damage to a player, put that many +1/+1 counters on it."

    repeat(3) {
        triggeredAbility {
            trigger = Triggers.self.enters()
            isBackup = true
            val recipient = target(TargetFilter.Creature)
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, recipient) then
                Effects.If(
                    Conditions.Not(Conditions.TargetIsSource(0)),
                    Effects.GrantKeyword(Keyword.TRAMPLE, recipient) then
                    Effects.GrantTriggeredAbility(
                        grantedTriggeredAbility {
                            trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                            effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggerDamageAmount(), EffectTarget.Self)
                        }, recipient
                    )
                )
        }
    }

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggerDamageAmount(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Ilse Gort"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99ad5807-2adc-40d7-b398-d03fd2cd58b9.jpg?1783917279"
        ruling("2023-04-14", "If a backup ability causes another creature to gain abilities, the creature with backup will still have those abilities.")
        ruling("2023-04-14", "Backup confers only abilities that are actually printed below it. Any abilities that are gained by the permanent are ignored, including abilities gained due to a resolving spell or ability or copy effects.")
        ruling("2023-04-14", "If a backup ability targets the creature with backup, that creature will get +1/+1 counters, but it won’t gain additional abilities.")
        ruling("2023-04-14", "If the same creature is the target of more than one of Conclave Sledge-Captain’s backup abilities, it will get more than one instance of its triggered ability. Each of those triggered abilities triggers separately. If the creature deals combat damage to a player, it will get that many +1/+1 counters more than once. (It will also have trample more than once, but that’s way less interesting.)")
        ruling("2023-04-14", "The abilities that backup grants to the target creature are determined only once, at the time the ability triggers. They won’t change if the permanent with backup loses any abilities before the backup ability resolves.")
        ruling("2023-04-14", "If a permanent enters the battlefield as a copy of a card with a backup ability or a token is created that is a copy of that card, the order of the printed abilities is maintained.")
    }
}
