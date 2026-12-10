package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Madblind Mountain
 * Land — Mountain
 * ({T}: Add {R}.)
 * This land enters tapped.
 * {R}, {T}: Shuffle your library. Activate only if you control two or more red permanents.
 */
val MadblindMountain = card("Madblind Mountain") {
    manaCost = ""
    typeLine = "Land — Mountain"
    oracleText = "({T}: Add {R}.)\n" +
        "This land enters tapped.\n" +
        "{R}, {T}: Shuffle your library. Activate only if you control two or more red permanents."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        effect = Effects.ShuffleLibrary()
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.YouControlAtLeast(2, GameObjectFilter.Permanent.withColor(Color.RED))
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "274"
        artist = "Fred Fields"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/513adae2-6436-4284-9f23-87ef627e81b7.jpg"
    }
}
