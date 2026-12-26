package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Submerge = card("Submerge") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "If an opponent controls a Forest and you control an Island, you may cast this spell without " +
        "paying its mana cost.\n" +
        "Put target creature on top of its owner's library."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        condition = Conditions.All(
            Conditions.OpponentControls(GameObjectFilter.Land.withSubtype("Forest")),
            Conditions.YouControl(GameObjectFilter.Land.withSubtype("Island"))
        )
    )

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Move(t, Zone.LIBRARY, ZonePlacement.Top)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Mark Romanoski"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2741fe4-37fe-427f-ae85-5107991d4eee.jpg?1783945831"
    }
}
