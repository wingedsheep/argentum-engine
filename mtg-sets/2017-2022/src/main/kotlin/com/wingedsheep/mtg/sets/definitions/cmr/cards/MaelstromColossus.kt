package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity


/**
 * Maelstrom Colossus
 * {8}
 * Artifact Creature — Golem
 * 7/7
 * Cascade (When you cast this spell, exile cards from the top of your library until you exile a nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards on the bottom in a random order.)
 */
val MaelstromColossus = card("Maelstrom Colossus") {
    manaCost = "{8}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    oracleText = "Cascade (When you cast this spell, exile cards from the top of your library until you exile a nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards on the bottom in a random order.)"
    power = 7
    toughness = 7
    keywords(Keyword.CASCADE)

    // Cascade: the cast trigger the keyword abbreviates (CR 702.85a).
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Cascade
        description = "Cascade"
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "322"
        artist = "Svetlin Velinov"
        flavorText = "\"Nothing of the Maelstrom is quiet or easy.\"\n—Ajani Goldmane"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/322491d2-d082-4d38-8d81-8588c011e725.jpg"
    }
}
