package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OftNabbedGoat = card("Oft-Nabbed Goat") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Goat"
    power = 0
    toughness = 5
    oracleText = "{1}: Draw a card. Gain control of this creature and put a -1/-1 counter on it. Only your " +
        "opponents may activate this ability and only as a sorcery.\n" +
        "When this creature dies, if it had one or more -1/-1 counters on it, its owner draws that many " +
        "cards and each other player loses that much life."

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.DrawCards(1) then Effects.GainControl(EffectTarget.Self) then
            Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self)
        timing = TimingRule.SorcerySpeed
        restrictions = listOf(
            ActivationRestriction.All(
                ActivationRestriction.AnyPlayerMay,
                ActivationRestriction.OnlyIfCondition(Conditions.SourceMatches(GameObjectFilter.Any.opponentControls()))
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        val amount = DynamicAmounts.lastKnownSourceCounters(CounterType.MINUS_ONE_MINUS_ONE)
        interveningIf = Conditions.CompareAmounts(amount, ComparisonOperator.GTE, 1)
        effect = Effects.ForEachPlayer(
            Player.OwnerOfSource,
            Effects.DrawCards(amount) then Effects.LoseLife(amount, EffectTarget.PlayerRef(Player.EachOtherPlayer))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Mariah Tekulve"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/4030bfab-867c-4724-904e-3e8b631f075e.jpg?1783904605"
        ruling("2025-11-17", "Only the opponents of Oft-Nabbed Goat's controller can activate its first ability. For the purposes of the first ability, it doesn't matter who owns Oft-Nabbed Goat.")
    }
}
