package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PulseOfTheForge = card("Pulse of the Forge") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Pulse of the Forge deals 4 damage to target player or planeswalker. Then if that player or that " +
        "planeswalker's controller has more life than you, return Pulse of the Forge to its owner's hand."

    spell {
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(4, t) then Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.lifeTotal(Player.ControllerOf("target player or planeswalker", t)),
                ComparisonOperator.GT,
                DynamicAmounts.lifeTotal(Player.You)
            ),
            then = Effects.ReturnToHand(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Paolo Parente"
        flavorText = "Before wars or weapons, there was anger."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea3ed9c8-b552-4a9a-b77a-8b148638b4f0.jpg?1783944438"
    }
}
