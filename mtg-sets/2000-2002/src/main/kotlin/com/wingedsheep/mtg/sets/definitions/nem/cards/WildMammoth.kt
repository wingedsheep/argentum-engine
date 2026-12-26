package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WildMammoth = card("Wild Mammoth") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elephant"
    power = 3
    toughness = 4
    oracleText = "At the beginning of your upkeep, if a player controls more creatures than each other player, the " +
        "player who controls the most creatures gains control of this creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val hasMost = Conditions.PlayerHasMost(
            Player.You, DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(),
            includeTies = false
        )
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.countPlayersWith(Player.Each, hasMost), ComparisonOperator.EQ, 1
        )
        effect = Effects.ForEachPlayer(
            Player.Each, Effects.If(hasMost, Effects.GainControl(EffectTarget.Self))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "124"
        artist = "Bradley Williams"
        flavorText = "\"Sit. Heel! Down! HELP!\""
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d927fdb-11c0-42b6-95d4-7af051e45213.jpg?1783945810"
    }
}
