package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Walk the Aeons — Time Spiral #93 (canonical printing)
 * {4}{U}{U} · Sorcery
 *
 * Buyback—Sacrifice three Islands.
 * Target player takes an extra turn after this one.
 *
 * The buyback cost is non-mana: three permanents with the Island land subtype are sacrificed as
 * the spell is cast, on top of {4}{U}{U}. Declaring it stamps BOUGHT_BACK, so the card returns to
 * its owner's hand as it resolves (and goes to the graveyard instead if the spell fizzles).
 */
val WalkTheAeons = card("Walk the Aeons") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Buyback—Sacrifice three Islands. (You may sacrifice three Islands in addition to any other costs as you cast this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Target player takes an extra turn after this one."

    keywordAbility(
        KeywordAbility.buyback(
            Costs.additional.SacrificePermanent(GameObjectFilter.Land.withSubtype(Subtype.ISLAND), count = 3)
        )
    )

    spell {
        val player = target(Targets.Player)
        effect = Effects.TakeExtraTurn(target = player)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Jeremy Jarvis"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9db567cf-3d26-4216-932b-53ca4cfeb5b7.jpg?1783943237"
    }
}
