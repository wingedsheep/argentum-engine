package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Spelljack = card("Spelljack") {
    manaCost = "{3}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. If that spell is countered this way, exile it instead of putting it into its owner's graveyard. You may play it without paying its mana cost for as long as it remains exiled. (If it has X in its mana cost, X is 0.)"

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpellToExile(grantFreeCast = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3eda8c7b-ce35-482a-bece-52a30cc78a9a.jpg"
    }
}
