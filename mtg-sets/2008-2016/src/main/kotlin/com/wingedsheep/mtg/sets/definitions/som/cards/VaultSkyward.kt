package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vault Skyward — Scars of Mirrodin #51
 * {U} · Instant
 *
 * Target creature gains flying until end of turn. Untap it.
 */
val VaultSkyward = card("Vault Skyward") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target creature gains flying until end of turn. Untap it."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FLYING, creature) then Effects.Untap(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "Dan Murayama Scott"
        flavorText = "\"The edges of the Quicksilver Sea run dark with the spread of the Mephidross. " +
            "Two more aerial passes before I can be sure what I'm seeing . . .\"\n—Lafarius, Neurok sky agent"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e934192-2ea3-48fe-a2a9-42c2ee9b22f7.jpg?1783941734"
    }
}
