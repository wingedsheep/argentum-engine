package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EmergentWoodwurm = card("Emergent Woodwurm") {
    manaCost = "{6}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 4
    toughness = 4
    oracleText = "Backup 3 (When this creature enters, put three +1/+1 counters on target creature. If that's " +
        "another creature, it gains the following ability until end of turn.)\n" +
        "Whenever this creature attacks, look at the top X cards of your library, where X is its power. " +
        "You may put a permanent card with mana value X or less from among them onto the battlefield. Put " +
        "the rest on the bottom of your library in a random order."

    triggeredAbility {
        trigger = Triggers.self.enters()
        isBackup = true
        val recipient = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, recipient) then
            Effects.If(
                Conditions.Not(Conditions.TargetIsSource(0)),
                Effects.GrantTriggeredAbility(
                    grantedTriggeredAbility {
                        trigger = Triggers.self.attacks()
                        effect = Patterns.Library.lookAtTopAndTakeMatching(
                            count = DynamicAmounts.sourcePower(),
                            filter = GameObjectFilter.Permanent.manaValueAtMostDynamic(DynamicAmounts.sourcePower()),
                            prompt = "Put up to one permanent onto the battlefield",
                            keepDestination = CardDestination.ToZone(Zone.BATTLEFIELD)
                        )
                    }, recipient
                )
            )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Library.lookAtTopAndTakeMatching(
            count = DynamicAmounts.sourcePower(),
            filter = GameObjectFilter.Permanent.manaValueAtMostDynamic(DynamicAmounts.sourcePower()),
            prompt = "Put up to one permanent onto the battlefield",
            keepDestination = CardDestination.ToZone(Zone.BATTLEFIELD)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Mathias Kollros"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af1b9c3d-5700-4298-a6a5-9379cad8726e.jpg?1783917277"
        ruling("2023-04-14", "The abilities that backup grants to the target creature are determined only once, at the time the ability triggers. They won’t change if the permanent with backup loses any abilities before the backup ability resolves.")
        ruling("2023-04-14", "If a backup ability targets the creature with backup, that creature will get +1/+1 counters, but it won’t gain additional abilities.")
        ruling("2023-04-14", "Backup confers only abilities that are actually printed below it. Any abilities that are gained by the permanent are ignored, including abilities gained due to a resolving spell or ability or copy effects.")
        ruling("2023-04-14", "If a permanent enters the battlefield as a copy of a card with a backup ability or a token is created that is a copy of that card, the order of the printed abilities is maintained.")
        ruling("2023-04-14", "Use the power of the creature as the triggered ability resolves to determine the value of X. If the creature is no longer on the battlefield at that time, use its power from when it was last on the battlefield.")
        ruling("2023-04-14", "If a backup ability causes another creature to gain abilities, the creature with backup will still have those abilities.")
    }
}
