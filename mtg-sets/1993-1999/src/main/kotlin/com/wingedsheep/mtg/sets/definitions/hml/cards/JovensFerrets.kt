package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JovensFerrets = card("Joven's Ferrets") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ferret"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature attacks, it gets +0/+2 until end of turn.\n" +
        "At end of combat, tap all creatures that blocked this creature this turn. They don't untap during " +
        "their controller's next untap step."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(0, 2, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END_COMBAT)
        effect = Effects.ForEachInGroup(
            filter = GroupFilter(GameObjectFilter.Creature.blockedThisTurn(EffectTarget.Self)),
            effect = Effects.Tap(EffectTarget.IterationEntity) then
                Effects.GrantKeyword(
                    AbilityFlag.DOESNT_UNTAP,
                    EffectTarget.IterationEntity,
                    Duration.UntilAfterAffectedControllersNextUntap()
                )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "89"
        artist = "Amy Weber"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f95eda2-f791-46e9-bb82-31422b8c5ce4.jpg?1783947279"
        ruling("2008-10-01", "The second ability will trigger only if Joven’s Ferrets is still on the battlefield at end of combat. If it’s been dealt lethal combat damage and destroyed during that combat (or has left the battlefield during that combat by any other means), its ability won’t trigger and the creatures that blocked it won’t be affected.")
        ruling("2008-10-01", "If a creature affected by the second ability is untapped at the time its controller’s next untap step begins, the “doesn’t untap” effect doesn’t do anything. It won’t apply at some later time when that creature is tapped.")
        ruling("2008-10-01", "The second ability doesn’t track the creatures’ controllers. If an affected creature changes controllers before its old controller’s next untap step, Joven’s Ferrets will prevent it from being untapped during its new controller’s next untap step.")
    }
}
