package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MirrorStyleMaster = card("Mirror-Style Master") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    power = 3
    toughness = 3
    oracleText = "Backup 1 (When this creature enters, put a +1/+1 counter on target creature. If that's another " +
        "creature, it gains the following ability until end of turn.)\n" +
        "Whenever this creature attacks, for each attacking modified creature you control, create a tapped " +
        "and attacking token that's a copy of that creature. Exile those tokens at end of combat. " +
        "(Equipment, Auras you control, and counters are modifications.)"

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
                        effect = Effects.ForEachInGroup(
                            GroupFilter(GameObjectFilter.Creature.youControl().attacking().withStatePredicate(StatePredicate.IsModified)),
                            Effects.CreateTokenCopyOfTarget(
                                EffectTarget.IterationEntity, tapped = true, attacking = true,
                                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
                                exileAtStep = Step.END_COMBAT
                            )
                        )
                    }, recipient
                )
            )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl().attacking().withStatePredicate(StatePredicate.IsModified)),
            Effects.CreateTokenCopyOfTarget(
                EffectTarget.IterationEntity, tapped = true, attacking = true,
                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
                exileAtStep = Step.END_COMBAT
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3481424-444e-4f13-881e-339e9c353988.jpg?1783917282"
        ruling("2023-04-14", "Backup confers only abilities that are actually printed below it. Any abilities that are gained by the permanent are ignored, including abilities gained due to a resolving spell or ability or copy effects.")
        ruling("2023-04-14", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2023-04-14", "If a backup ability targets the creature with backup, that creature will get +1/+1 counters, but it won’t gain additional abilities.")
        ruling("2023-04-14", "Although the tokens enter the battlefield attacking, they were never declared as attacking creatures (for the purposes of abilities that trigger whenever a creature attacks, for example).")
        ruling("2023-04-14", "If the copied creature is copying something else, then the token enters the battlefield as whatever that creature copied.")
        ruling("2023-04-14", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any “as [this creature] enters the battlefield” or “[this creature] enters the battlefield with” abilities of the copied creature will also work.")
        ruling("2023-04-14", "If a permanent enters the battlefield as a copy of a card with a backup ability or a token is created that is a copy of that card, the order of the printed abilities is maintained.")
        ruling("2023-04-14", "The abilities that backup grants to the target creature are determined only once, at the time the ability triggers. They won’t change if the permanent with backup loses any abilities before the backup ability resolves.")
        ruling("2023-04-14", "Each of the tokens copy exactly what was printed on the original creature and nothing else (unless that creature is copying something else or is a token; see below). It doesn’t copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on. (Basically, it won’t copy anything that made it modified in the first place. C’est la vie.)")
        ruling("2023-04-14", "If the copied creature is a token, the token that’s created copies the original characteristics of that token as stated by the effect that created that token.")
        ruling("2023-04-14", "All of the tokens enter the battlefield at the same time.")
        ruling("2023-04-14", "If a backup ability causes another creature to gain abilities, the creature with backup will still have those abilities.")
    }
}
