package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Antagonism = card("Antagonism") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's end step, this enchantment deals 2 damage to that player unless " +
        "one of their opponents was dealt damage this turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.ForEachPlayer(Player.ActivePlayer, Effects.If(
            Conditions.CompareAmounts(
                DynamicAmounts.damageReceivedThisTurn(Player.EachOpponent),
                ComparisonOperator.EQ, DynamicAmounts.fixed(0)
            ),
            Effects.DealDamage(2, EffectTarget.Controller)
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "173"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b9db511-089e-413f-8005-ccb05ec3b06e.jpg?1783946334"
        ruling("2004-10-04", "It looks back over the entire turn even if this card was not on the battlefield at the time.")
    }
}
