package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Vedalken Heretic
 * {G}{U}
 * Creature — Vedalken Rogue
 * 1/1
 * Whenever this creature deals damage to an opponent, you may draw a card.
 */
val VedalkenHeretic = card("Vedalken Heretic") {
    manaCost = "{G}{U}"
    colorIdentity = "GU"
    typeLine = "Creature — Vedalken Rogue"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature deals damage to an opponent, you may draw a card."

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.Opponent)
        effect = Effects.May(Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Greg Staples"
        flavorText = "\"Etherium clouded my eyes, clogged my ears, desensitized my skin. Now that I can feel, I can begin to learn.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5ab2ba75-e52e-46f5-8a34-3fe1e07446fd.jpg?1783942419"
        ruling("2009-05-01", "Vedalken Heretic's ability triggers when it deals any damage to an opponent, not just combat damage.")
    }
}
