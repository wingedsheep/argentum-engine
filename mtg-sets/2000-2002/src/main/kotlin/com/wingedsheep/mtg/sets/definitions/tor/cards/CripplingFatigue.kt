package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Crippling Fatigue — Torment #58
 * {1}{B}{B} · Sorcery
 *
 * Target creature gets -2/-2 until end of turn.
 * Flashback—{1}{B}, Pay 3 life.
 */
val CripplingFatigue = card("Crippling Fatigue") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target creature gets -2/-2 until end of turn.\n" +
        "Flashback—{1}{B}, Pay 3 life. (You may cast this card " +
        "from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-2, -2, t)
    }

    keywordAbility(KeywordAbility.flashback("{1}{B}", Costs.additional.PayLife(3)))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0bb53a87-ba48-4c77-b284-3be321c8836e.jpg?1783945158"
    }
}
