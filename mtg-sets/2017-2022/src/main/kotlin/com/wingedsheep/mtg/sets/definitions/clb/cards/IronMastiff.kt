package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IronMastiff = card("Iron Mastiff") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Dog"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature attacks, roll a d20 for each player being attacked and ignore all but the " +
        "highest roll.\n" +
        "1—9 | This creature deals damage equal to its power to you.\n" +
        "10—19 | This creature deals damage equal to its power to defending player.\n" +
        "20 | This creature deals damage equal to its power to each opponent."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val result = rollDiceResult(sides = 20, count = DynamicAmounts.playerCount(Player.EachAttackedPlayer), keepHighestOnly = true)
            // Attacking only a planeswalker rolls no die, so there is no result to read.
            ifThen(Conditions.CompareAmounts(result.amount, ComparisonOperator.GTE, DynamicAmounts.fixed(1))) { run(Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(9)), Effects.DealDamage(DynamicAmounts.sourcePower(), EffectTarget.Controller), Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(19)), Effects.DealDamage(DynamicAmounts.sourcePower(), EffectTarget.PlayerRef(Player.DefendingPlayer)), Effects.DealDamage(DynamicAmounts.sourcePower(), EffectTarget.PlayerRef(Player.EachOpponent))))) }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "317"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9633151-d704-42a4-b1c6-66446bf48bee.jpg?1783922674"
        ruling("2022-06-10", "Once Iron Mastiff's triggered ability begins to resolve, no player may cast spells or activate abilities until it finishes resolving. Notably, this means that players may not take actions that would change Iron Mastiff's power after they know the result of the rolls but before players are dealt damage.")
    }
}
