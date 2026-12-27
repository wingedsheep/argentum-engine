package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.graft
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SimicBasilisk = card("Simic Basilisk") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Basilisk Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 3 (This creature enters with three +1/+1 counters on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)\n" +
        "{1}{G}: Until end of turn, target creature with a +1/+1 counter on it gains \"Whenever this creature " +
        "deals combat damage to a creature, destroy that creature at end of combat.\""

    graft(3)

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        val creature = target(TargetFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
                effect = Effects.CreateDelayedTrigger(
                    step = Step.END_COMBAT,
                    watchedTarget = EffectTarget.TriggeringEntity,
                    effect = Effects.Destroy(EffectTarget.TriggeringEntity),
                )
            },
            target = creature,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "91"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59e7af53-62d8-45b8-829f-c575dda53e25.jpg?1783943410"
    }
}
