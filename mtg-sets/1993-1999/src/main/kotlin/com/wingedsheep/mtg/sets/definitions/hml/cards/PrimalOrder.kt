package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrimalOrder = card("Primal Order") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each player's upkeep, this enchantment deals damage to that player equal to " +
        "the number of nonbasic lands they control."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(
            DynamicAmounts.count(Player.TriggeringPlayer, Zone.BATTLEFIELD, GameObjectFilter.NonbasicLand),
            EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Rob Alexander"
        flavorText = "\"It's strange, but I can feel it when the land is corrupted. I understand why the Autumn Willow is so protective.\"\n—Daria"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21a3b8f7-c794-40ef-9ebd-dec5357260d4.jpg?1783947278"
    }
}
