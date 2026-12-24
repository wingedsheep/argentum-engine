package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TitanHunter = card("Titan Hunter") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Warrior"
    power = 4
    toughness = 5
    oracleText = "At the beginning of each player's end step, if no creatures died this turn, this creature deals 4 " +
        "damage to that player.\n" +
        "{1}{B}, Sacrifice a creature: You gain 4 life."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.creaturesDiedThisTurn(Player.Each), ComparisonOperator.EQ, 0)
        effect = Effects.DealDamage(4, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.GainLife(4)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Matt Stewart"
        flavorText = "\"Monster or human, my rate's the same.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb564473-7416-4cf7-971a-e6dc5eb10445.jpg?1783931216"
        ruling("2020-04-17", "Titan Hunter’s triggered ability triggers at the beginning of each player’s end step, including yours, if no creatures died during that turn.")
        ruling("2020-04-17", "If a creature dies while Titan Hunter’s triggered ability is on the stack, Titan Hunter won’t deal damage to that player.")
        ruling("2020-04-17", "You can sacrifice Titan Hunter to pay the cost of its activated ability.")
    }
}
