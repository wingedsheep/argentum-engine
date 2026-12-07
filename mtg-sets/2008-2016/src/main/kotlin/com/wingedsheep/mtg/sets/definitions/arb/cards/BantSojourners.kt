package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Bant Sojourners
 * {1}{G}{W}{U}
 * Creature — Human Soldier
 * 2/4
 * When you cycle this card and when this creature dies, you may create a 1/1 white Soldier
 * creature token.
 * Cycling {2}{W}
 *
 * The oracle's "and when" is two triggers sharing one effect: [Triggers.self.isCycled] and
 * [Triggers.self.dies].
 */
val BantSojourners = card("Bant Sojourners") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "GUW"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 4
    oracleText = "When you cycle this card and when this creature dies, you may create a 1/1 white " +
        "Soldier creature token.\n" +
        "Cycling {2}{W} ({2}{W}, Discard this card: Draw a card.)"

    keywordAbility(KeywordAbility.cycling("{2}{W}"))

    triggeredAbility {
        trigger = Triggers.self.isCycled()
        effect = Effects.May(
            Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.WHITE),
                creatureTypes = setOf("Soldier"),
                imageUri = "https://cards.scryfall.io/normal/front/9/2/927580e6-353a-46bb-ac05-52a5fa78a959.jpg"
            )
        )
        description = "When you cycle this card, you may create a 1/1 white Soldier creature token."
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.May(
            Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.WHITE),
                creatureTypes = setOf("Soldier"),
                imageUri = "https://cards.scryfall.io/normal/front/9/2/927580e6-353a-46bb-ac05-52a5fa78a959.jpg"
            )
        )
        description = "When this creature dies, you may create a 1/1 white Soldier creature token."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "John Avon"
        flavorText = "\"We must spread Bant's light before we are shadowed over.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/f/eff007af-0329-4872-8621-41e90d9f06e6.jpg"
    }
}
