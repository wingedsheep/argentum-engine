package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinLyre = card("Goblin Lyre") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Sacrifice this artifact: Flip a coin. If you win the flip, this artifact deals damage to target " +
        "opponent or planeswalker equal to the number of creatures you control. If you lose the flip, this " +
        "artifact deals damage to you equal to the number of creatures that opponent or that " +
        "planeswalker's controller controls."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val victim = target(Targets.OpponentOrPlaneswalker)
        val theirs = Player.ControllerOf("target planeswalker", victim)
        effect = Effects.FlipCoin(
            wonEffect = Effects.DealDamage(
                DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(), victim
            ),
            lostEffect = Effects.If(
                condition = Conditions.TargetMatchesFilter(GameObjectFilter.Planeswalker, victim),
                then = Effects.DealDamage(
                    DynamicAmounts.battlefield(theirs, GameObjectFilter.Creature).count(), EffectTarget.Controller
                ),
                otherwise = Effects.DealDamage(
                    DynamicAmounts.battlefield(victim.asPlayer, GameObjectFilter.Creature).count(), EffectTarget.Controller
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "319"
        artist = "Mike Kimble"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/951114fb-5ae5-4eb0-8e03-6e39b0b634b5.jpg?1783947459"
    }
}
