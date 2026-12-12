package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Bonded Fetch
 * {2}{U}
 * Creature — Homunculus
 * 0/2
 *
 * Defender, haste
 * {T}: Draw a card, then discard a card.
 */
val BondedFetch = card("Bonded Fetch") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Homunculus"
    power = 0
    toughness = 2
    oracleText = "Defender, haste\n" +
        "{T}: Draw a card, then discard a card."

    keywords(Keyword.DEFENDER, Keyword.HASTE)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.DrawCards(1) then Patterns.Hand.discardCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Brandon Kitkouski"
        flavorText = "A well-made homunculus grooms the mind of its master, pruning the thoughts that lead to madness. Few loredelvers survive the study of the infinite without one."
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76ced470-97c3-4683-b97f-9ebb8c3fbd11.jpg"
    }
}
