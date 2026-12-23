package com.wingedsheep.mtg.sets.definitions.mir.cards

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

val RazorPendulum = card("Razor Pendulum") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of each player's end step, if that player has 5 or less life, this artifact " +
        "deals 2 damage to that player."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.lifeTotal(Player.TriggeringPlayer), ComparisonOperator.LTE, 5
        )
        effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "317"
        artist = "Zak Plucinski"
        flavorText = "\"Amazing thing, gravity. It seems to work every time.\"\n—Telim'Tor"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72562860-6097-4c63-9858-ae130805f4d6.jpg?1783947041"
    }
}
