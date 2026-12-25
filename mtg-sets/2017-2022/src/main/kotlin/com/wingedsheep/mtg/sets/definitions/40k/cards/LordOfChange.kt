package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost

val LordOfChange = card("Lord of Change") {
    manaCost = "{6}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Demon"
    power = 6
    toughness = 6
    oracleText = "Flying, ward {3}\n" +
        "Architect of Deception — When this creature enters, draw three cards."

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{3}")))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Games Workshop"
        flavorText = "The Lords of Change are Tzeentch's greatest servants. The most powerful of them wield fragments of his power over destiny."
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9099d82-c13a-480d-b4bc-ecf8b810427c.jpg?1783920935"
    }
}
