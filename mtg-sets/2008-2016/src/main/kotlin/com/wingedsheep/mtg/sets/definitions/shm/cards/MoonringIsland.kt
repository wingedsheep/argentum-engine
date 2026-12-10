package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Moonring Island
 * Land — Island
 * ({T}: Add {U}.)
 * This land enters tapped.
 * {U}, {T}: Look at the top card of target player's library. Activate only if you control two or
 * more blue permanents.
 */
val MoonringIsland = card("Moonring Island") {
    manaCost = ""
    typeLine = "Land — Island"
    oracleText = "({T}: Add {U}.)\n" +
        "This land enters tapped.\n" +
        "{U}, {T}: Look at the top card of target player's library. " +
        "Activate only if you control two or more blue permanents."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            gather(CardSource.TopOfLibrary(1, player.asPlayer))
        }
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.YouControlAtLeast(2, GameObjectFilter.Permanent.withColor(Color.BLUE))
            )
        )
        description = "{U}, {T}: Look at the top card of target player's library. " +
            "Activate only if you control two or more blue permanents."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "276"
        artist = "Brandon Kitkouski"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64b36993-666c-40d0-b61a-1d162bd06dcc.jpg?1783942706"
    }
}
