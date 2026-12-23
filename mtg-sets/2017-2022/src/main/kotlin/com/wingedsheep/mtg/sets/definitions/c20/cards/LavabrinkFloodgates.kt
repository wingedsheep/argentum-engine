package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LavabrinkFloodgates = card("Lavabrink Floodgates") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Artifact"
    oracleText = "{T}: Add {R}{R}.\n" +
        "At the beginning of each player's upkeep, that player may put a doom counter on this artifact or " +
        "remove a doom counter from it. Then if it has three or more doom counters on it, sacrifice this " +
        "artifact. When you do, it deals 6 damage to each creature."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED, 2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.May(
            effect = Effects.If(
                condition = Conditions.SourceHasCounter(CounterType.DOOM),
                then = Effects.ChooseAction(
                    choices = listOf(
                        EffectChoice("Put a doom counter on it", Effects.AddCounters(CounterType.DOOM, 1, EffectTarget.Self)),
                        EffectChoice("Remove a doom counter", Effects.RemoveCounters(CounterType.DOOM, 1, EffectTarget.Self)),
                    ),
                    player = EffectTarget.PlayerRef(Player.TriggeringPlayer),
                ),
                otherwise = Effects.AddCounters(CounterType.DOOM, 1, EffectTarget.Self),
            ),
            decisionMaker = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            prompt = "Change the number of doom counters?",
        ) then Effects.If(
            condition = Conditions.SourceCounterCountAtLeast(CounterType.DOOM, 3),
            then = Effects.ReflexiveTrigger(
                action = Effects.SacrificeTarget(EffectTarget.Self),
                optional = false,
                reflexiveEffect = Patterns.Group.dealDamageToAll(6, GroupFilter.AllCreatures),
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Anastasia Ovchinnikova"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2f9a9bf-edd2-4448-bace-8bfba3ba529a.jpg?1783931213"
        ruling("2020-04-17", "The player whose upkeep it is may put a doom counter on Lavabrink Floodgates, remove one from it, or do nothing.")
        ruling("2020-04-17", "Lavabrink Floodgates’s reflexive triggered ability triggers and deals damage only if you sacrifice it while resolving its triggered ability. It won’t trigger if you sacrifice it for any other reason.")
        ruling("2020-04-17", "Lavabrink Floodgates is sacrificed for having three or more doom counters on it only while its ability is resolving. If you put a third counter on it some other way, it won’t be immediately sacrificed.")
    }
}
