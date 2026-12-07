package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MustAttack

/**
 * Monstrous Carabid
 * {3}{B}{R}
 * Creature — Insect
 * 4/4
 * This creature attacks each combat if able.
 * Cycling {B/R}
 */
val MonstrousCarabid = card("Monstrous Carabid") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Insect"
    power = 4
    toughness = 4
    oracleText = "This creature attacks each combat if able.\n" +
        "Cycling {B/R} ({B/R}, Discard this card: Draw a card.)"

    staticAbility {
        ability = MustAttack()
    }

    keywordAbility(KeywordAbility.cycling("{B/R}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "43"
        artist = "Pete Venters"
        flavorText = "What happens when a plane of predators collides with four planes of prey?"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b09e668d-02ca-4164-88ee-c7ea6c665975.jpg"
    }
}
