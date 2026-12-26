package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CelestialConvergence = card("Celestial Convergence") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "This enchantment enters with seven omen counters on it.\n" +
        "At the beginning of your upkeep, remove an omen counter from this enchantment. If there are no " +
        "omen counters on this enchantment, the player with the highest life total wins the game. If two " +
        "or more players are tied for highest life total, the game is a draw."

    replacementEffect(EntersWithCounters(counterType = CounterType.OMEN, count = 7, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val leads = Conditions.PlayerHasMostLife(Player.You)
        val leaders = DynamicAmounts.countPlayersWith(Player.Each, leads)
        effect = Effects.RemoveCounters(CounterType.OMEN, 1, EffectTarget.Self) then
            Effects.If(
                Conditions.SourceCounterCountAtMost(CounterType.OMEN, 0),
                then = Effects.If(
                    Conditions.CompareAmounts(leaders, ComparisonOperator.GT, 1),
                    then = Effects.GameIsDraw(),
                    otherwise = Effects.ForEachPlayer(Player.Each, Effects.If(leads, Effects.WinGame()))
                )
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Ray Lago"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8e5c9ca-b453-488b-8702-fc74907a8335.jpg?1783945799"
    }
}
