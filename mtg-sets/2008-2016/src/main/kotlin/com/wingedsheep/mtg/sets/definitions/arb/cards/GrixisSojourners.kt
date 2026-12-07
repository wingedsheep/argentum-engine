package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Grixis Sojourners
 * {1}{U}{B}{R}
 * Creature — Zombie Ogre
 * 4/3
 * When you cycle this card and when this creature dies, you may exile target card from a graveyard.
 * Cycling {2}{B}
 *
 * The oracle's "and when" is two triggers sharing one effect: [Triggers.self.isCycled] and
 * [Triggers.self.dies].
 */
val GrixisSojourners = card("Grixis Sojourners") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "BRU"
    typeLine = "Creature — Zombie Ogre"
    power = 4
    toughness = 3
    oracleText = "When you cycle this card and when this creature dies, you may exile target card from a graveyard.\n" +
        "Cycling {2}{B} ({2}{B}, Discard this card: Draw a card.)"

    keywordAbility(KeywordAbility.cycling("{2}{B}"))

    triggeredAbility {
        trigger = Triggers.self.isCycled()
        val card = target(TargetFilter.CardInGraveyard)
        effect = Effects.May(Effects.Exile(card))
        description = "When you cycle this card, you may exile target card from a graveyard."
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        val card = target(TargetFilter.CardInGraveyard)
        effect = Effects.May(Effects.Exile(card))
        description = "When this creature dies, you may exile target card from a graveyard."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "112"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cde5f43-0b91-45c9-9382-20ea6328266f.jpg"
    }
}
