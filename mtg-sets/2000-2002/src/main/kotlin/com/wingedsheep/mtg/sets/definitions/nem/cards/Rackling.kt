package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Rackling
 * {4}
 * Artifact Creature — Phyrexian Construct
 * 2/2
 * At the beginning of each opponent's upkeep, this creature deals X damage to that player, where X is 3 minus the number of cards in their hand.
 */
val Rackling = card("Rackling") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Construct"
    oracleText = "At the beginning of each opponent's upkeep, this creature deals X damage to that player, where X is 3 minus the number of cards in their hand."
    power = 2
    toughness = 2
    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
        val handSize = DynamicAmounts.count(Player.TriggeringPlayer, Zone.HAND)
        effect = Effects.DealDamage(
            DynamicAmounts.nonNegative(3 - handSize),
            EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "D. Alexander Gregory"
        flavorText = "\"This may hurt a little.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10f82f2e-a6db-491b-b253-82c34cd6c940.jpg"
    }
}
