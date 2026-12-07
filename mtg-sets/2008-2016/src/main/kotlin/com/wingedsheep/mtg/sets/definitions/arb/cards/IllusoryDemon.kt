package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

/**
 * Illusory Demon
 * {1}{U}{B}
 * Creature — Demon Illusion
 * 4/3
 * Flying
 * When you cast a spell, sacrifice this creature.
 */
val IllusoryDemon = card("Illusory Demon") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Demon Illusion"
    power = 4
    toughness = 3
    oracleText = "Flying\nWhen you cast a spell, sacrifice this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = SacrificeSelfEffect
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "Nils Hamm"
        flavorText = "In the Maelstrom, a trick of the light can feast on human flesh."
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4d69f7f-ac70-477b-9246-8d81fef7d335.jpg?1783942438"
    }
}
