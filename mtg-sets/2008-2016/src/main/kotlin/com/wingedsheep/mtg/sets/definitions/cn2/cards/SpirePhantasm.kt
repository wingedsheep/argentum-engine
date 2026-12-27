package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.dsl.DynamicAmounts

val SpirePhantasm = card("Spire Phantasm") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Gargoyle Illusion"
    power = 3
    toughness = 2
    oracleText = "Reveal this card as you draft it. The next time a player drafts a card from this booster pack, guess that card's name. Then that player reveals the drafted card.\n" +
        "Flying\n" +
        "When this creature enters, if you guessed correctly for a card named Spire Phantasm, draw a card."

    draftAbility = DraftAbility.SPIRE_PHANTASM

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.draftCount(DraftAbility.SPIRE_PHANTASM), ComparisonOperator.GTE, 1
        )
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b6b39d3-b98f-4e52-bf67-a0782b175f55.jpg?1783937355"
        ruling("2016-08-23", "If Spire Phantasm is the last card drafted from a booster pack, no guessing game will be played.")
        ruling("2016-08-23", "Typically, the next player will set aside the card they intend to draft, you'll make your guess, then the card will be revealed. You can make your guess before the player drafts a card to make things weird more interesting.")
    }
}
