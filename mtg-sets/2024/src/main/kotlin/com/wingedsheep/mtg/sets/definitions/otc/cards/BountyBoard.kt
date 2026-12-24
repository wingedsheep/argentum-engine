package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BountyBoard = card("Bounty Board") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add one mana of any color.\n" +
        "{1}, {T}: Put a bounty counter on target creature. Activate only as a sorcery.\n" +
        "Whenever a creature with a bounty counter on it dies, each of its controller's opponents draws a " +
        "card and gains 2 life."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.BOUNTY, 1, t)
        timing = TimingRule.SorcerySpeed
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withCounter(CounterType.BOUNTY)).dies()
        effect = Effects.Pipeline {
            val opponents = filter(Player.Each, Conditions.candidateIsOpponentOf(Player.ControllerOfTriggeringEntity))
            run(Effects.ForEachInCollection(
                opponents,
                Effects.DrawCards(1, EffectTarget.IterationEntity) then Effects.GainLife(2, EffectTarget.IterationEntity)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/2570aa04-27ac-406c-b1c8-5d84f7daf693.jpg?1783911961"
        ruling("2024-04-12", "Bounty Board’s last ability looks for any bounty counter on any creature, not just one from that Bounty Board. For example, say players A and B each control a Bounty Board and player C controls a creature with a bounty counter on it (no matter how that bounty counter got there). When that creature dies, the ability each Bounty Board will trigger. Each of those abilities will cause players A and B to draw a card and gain 2 life, for a total of two cards and 4 life for each of them. Player C is left only with a creature to mourn and revenge on their mind.")
    }
}
