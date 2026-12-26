package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Thieving Magpie
 * {2}{U}{U}
 * Creature — Bird
 * 1/3
 * Flying
 * Whenever this creature deals damage to an opponent, draw a card.
 *
 * Any damage counts, not combat only — the trigger is the same one Tandem Lookout grants.
 */
val ThievingMagpie = card("Thieving Magpie") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird"
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\nWhenever this creature deals damage to an opponent, draw a card."
    power = 1
    toughness = 3

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.Opponent)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Una Fricker"
        flavorText = "Rayne once made several unkind comparisons between the bird's naked opportunism and Urza's."
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b6b23b9-4569-40ff-988f-ad1d5d3fe573.jpg?1783946076"
    }
}
