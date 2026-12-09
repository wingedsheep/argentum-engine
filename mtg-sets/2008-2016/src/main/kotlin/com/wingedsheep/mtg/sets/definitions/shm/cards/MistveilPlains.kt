package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mistveil Plains
 * Land — Plains
 * ({T}: Add {W}.)
 * This land enters tapped.
 * {W}, {T}: Put target card from your graveyard on the bottom of your library. Activate only if you
 * control two or more white permanents.
 */
val MistveilPlains = card("Mistveil Plains") {
    manaCost = ""
    typeLine = "Land — Plains"
    oracleText = "({T}: Add {W}.)\n" +
        "This land enters tapped.\n" +
        "{W}, {T}: Put target card from your graveyard on the bottom of your library. Activate only if you control two or more white permanents."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.LIBRARY, ZonePlacement.Bottom)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.YouControlAtLeast(2, GameObjectFilter.Permanent.withColor(Color.WHITE))
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "275"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af06f923-0c89-42ae-a4a8-618be7f39cce.jpg"
    }
}
