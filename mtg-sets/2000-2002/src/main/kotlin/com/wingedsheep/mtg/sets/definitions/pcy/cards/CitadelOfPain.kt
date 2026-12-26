package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Citadel of Pain
 * {2}{R}
 * Enchantment
 * At the beginning of each player's end step, this enchantment deals X damage to that player, where X is the number of untapped lands they control.
 */
val CitadelOfPain = card("Citadel of Pain") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's end step, this enchantment deals X damage to that player, where X is the number of untapped lands they control."
    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.DealDamage(
            DynamicAmounts.battlefield(Player.TriggeringPlayer, GameObjectFilter.Land.untapped()).count(),
            EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "86"
        artist = "Darrell Riche"
        flavorText = "\"Battle is our religion. This fortress is our temple.\"\n—Latulla, Keldon overseer"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/66585109-77cb-42f1-9c14-3dac1d493b71.jpg"
    }
}
