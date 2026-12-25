package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BrightPalmSoulAwakener = card("Bright-Palm, Soul Awakener") {
    manaCost = "{1}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Fox Shaman"
    power = 4
    toughness = 3
    oracleText = "Backup 1 (When this creature enters, put a +1/+1 counter on target creature. If that's another " +
        "creature, it gains the following ability until end of turn.)\n" +
        "Whenever this creature attacks, double the number of +1/+1 counters on target creature. That " +
        "creature can't be blocked by creatures with power 2 or less this turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        isBackup = true
        val recipient = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, recipient) then
            Effects.If(
                Conditions.Not(Conditions.TargetIsSource(0)),
                Effects.GrantTriggeredAbility(
                    grantedTriggeredAbility {
                        trigger = Triggers.self.attacks()
                        val t = target(TargetFilter.Creature)
                        effect = Effects.DoubleCounters(CounterType.PLUS_ONE_PLUS_ONE, t) then
                            Effects.GrantCantBeBlockedExceptBy(t, GameObjectFilter.Creature.powerAtLeast(3))
                    }, recipient
                )
            )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature)
        effect = Effects.DoubleCounters(CounterType.PLUS_ONE_PLUS_ONE, t) then
            Effects.GrantCantBeBlockedExceptBy(t, GameObjectFilter.Creature.powerAtLeast(3))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Mila Pesic"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a485c2c3-c90b-43b4-bb00-c1b811b4b392.jpg?1783917295"
        ruling("2023-04-14", "If a backup ability causes another creature to gain abilities, the creature with backup will still have those abilities.")
        ruling("2023-04-14", "The abilities that backup grants to the target creature are determined only once, at the time the ability triggers. They won’t change if the permanent with backup loses any abilities before the backup ability resolves.")
        ruling("2023-04-14", "Backup confers only abilities that are actually printed below it. Any abilities that are gained by the permanent are ignored, including abilities gained due to a resolving spell or ability or copy effects.")
        ruling("2023-04-14", "If a permanent enters the battlefield as a copy of a card with a backup ability or a token is created that is a copy of that card, the order of the printed abilities is maintained.")
        ruling("2023-04-14", "If a backup ability targets the creature with backup, that creature will get +1/+1 counters, but it won’t gain additional abilities.")
    }
}
