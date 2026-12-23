package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Traitor's Clutch
 * {4}{B}
 * Instant
 * Target creature gets +1/+0, becomes black, and gains shadow until end of turn.
 * Flashback {1}{B}
 */
val TraitorsClutch = card("Traitor's Clutch") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target creature gets +1/+0, becomes black, and gains shadow until end of turn. " +
        "(It can block or be blocked by only creatures with shadow.)\n" +
        "Flashback {1}{B} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 0, creature) then
            Effects.ChangeColor(creature, setOf(Color.BLACK)) then
            Effects.GrantKeyword(Keyword.SHADOW, creature)
    }

    keywordAbility(KeywordAbility.flashback("{1}{B}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "137"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/6313a601-5d26-487b-a70c-2c7184b7cc91.jpg?1783943226"
    }
}
