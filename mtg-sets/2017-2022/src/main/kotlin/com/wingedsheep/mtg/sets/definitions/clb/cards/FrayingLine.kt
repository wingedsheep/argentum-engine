package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FrayingLine = card("Fraying Line") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When this artifact enters, put a rope counter on target creature you control.\n" +
        "At the beginning of each player's upkeep, that player may pay {2}. If they do, they put a rope " +
        "counter on a creature they control. Otherwise, exile this artifact and each creature without a " +
        "rope counter on it, then remove all rope counters from all creatures."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AddCounters(CounterType.ROPE, 1, t)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.MayPay(Effects.PayDynamicMana(DynamicAmounts.fixed(2), Player.ActivePlayer), Effects.Pipeline {
            val chosen = chooseExactly(1, gather(GameObjectFilter.Creature.controlledByActivePlayer()), chooser = Chooser.ControllerOfSelection, useTargetingUI = true)
            run(Effects.AddCounters(CounterType.ROPE, 1, chosen.asTarget))
        }, Effects.Pipeline { move(gather(GameObjectFilter.Creature.withoutCounter(CounterType.ROPE)), CardDestination.ToZone(Zone.EXILE)) } then Effects.Exile(EffectTarget.Self) then Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.RemoveAllCountersOfType(CounterType.ROPE, EffectTarget.IterationEntity)), decisionMaker = EffectTarget.PlayerRef(Player.ActivePlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "314"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75bf7702-c97d-4b88-b815-769c4906e014.jpg?1783922674"
    }
}
