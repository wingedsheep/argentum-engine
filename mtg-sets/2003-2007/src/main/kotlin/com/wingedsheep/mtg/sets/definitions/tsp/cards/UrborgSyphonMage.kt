package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Urborg Syphon-Mage
 * {2}{B}
 * Creature — Human Spellshaper
 * 2/2
 * {2}{B}, {T}, Discard a card: Each other player loses 2 life. You gain life equal to the life lost this way.
 */
val UrborgSyphonMage = card("Urborg Syphon-Mage") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Spellshaper"
    power = 2
    toughness = 2
    oracleText = "{2}{B}, {T}, Discard a card: Each other player loses 2 life. " +
        "You gain life equal to the life lost this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.DrainLife(2, from = EffectTarget.PlayerRef(Player.EachOtherPlayer))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "139"
        artist = "Greg Staples"
        flavorText = "\"I have become a gourmet of sorts. Each soul has its own distinctive flavor. " +
            "The art is in inviting the right company to the feast.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e8376f6-5c26-4b87-b226-960466e16cb0.jpg?1783943226"
    }
}
