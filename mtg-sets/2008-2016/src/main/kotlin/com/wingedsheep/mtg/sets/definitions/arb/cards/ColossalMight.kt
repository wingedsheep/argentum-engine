package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Colossal Might
 * {R}{G}
 * Instant
 * Target creature gets +4/+2 and gains trample until end of turn.
 */
val ColossalMight = card("Colossal Might") {
    manaCost = "{R}{G}"
    colorIdentity = "RG"
    typeLine = "Instant"
    oracleText = "Target creature gets +4/+2 and gains trample until end of turn."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(4, 2, t) then Effects.GrantKeyword(Keyword.TRAMPLE, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "Justin Sweet"
        flavorText = "\"Never corner a barbarian. You become the path of least resistance.\"\n—Sarkhan Vol"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/294330bb-3e77-4524-be2c-3299cf6f841f.jpg"
    }
}
