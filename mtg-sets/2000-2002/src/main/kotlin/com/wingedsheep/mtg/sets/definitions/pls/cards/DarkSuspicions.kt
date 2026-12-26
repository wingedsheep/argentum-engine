package com.wingedsheep.mtg.sets.definitions.pls.cards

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

val DarkSuspicions = card("Dark Suspicions") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each opponent's upkeep, that player loses X life, where X is the number of " +
        "cards in that player's hand minus the number of cards in your hand."

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
        val theirs = DynamicAmounts.count(Player.TriggeringPlayer, Zone.HAND)
        val ours = DynamicAmounts.count(Player.You, Zone.HAND)
        effect = Effects.LoseLife(
            DynamicAmounts.nonNegative(theirs - ours),
            EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Matt Cavotta"
        flavorText = "\"After four thousand years, you learn to plan for betrayal.\"\n—Urza"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d518e2fd-7767-43d7-92e3-62a4a465154c.jpg?1783945622"
    }
}
