package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Call to Mind
 * {2}{U}
 * Sorcery
 * Return target instant or sorcery card from your graveyard to your hand.
 */
val CallToMind = card("Call to Mind") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return target instant or sorcery card from your graveyard to your hand."

    spell {
        val t = target(
            TargetFilter(
                GameObjectFilter.Instant.ownedByYou().or(GameObjectFilter.Sorcery.ownedByYou()),
                zone = Zone.GRAVEYARD
            ),
        )
        effect = Effects.Move(t, Zone.HAND)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "47"
        artist = "Terese Nielsen"
        flavorText = "\"It's hard to say which is more satisfying: the search for that missing piece or fitting that piece into place.\"\n—Evo Ragus"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7f570b1-e221-468c-a809-a79a56a51ced.jpg"
    }
}
