package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Nantuko Shaman
 * {2}{G}
 * Creature — Insect Shaman
 * 3 / 2
 * When this creature enters, if you control no tapped lands, draw a card.
 * Suspend 1—{2}{G}{G}
 */
val NantukoShaman = card("Nantuko Shaman") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect Shaman"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, if you control no tapped lands, draw a card.\n" +
        "Suspend 1—{2}{G}{G} (Rather than cast this card from your hand, you may pay {2}{G}{G} and exile it with a time counter on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost. It has haste.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControl(GameObjectFilter.Land.tapped(), negate = true)
        effect = Effects.DrawCards(1)
    }

    keywordAbility(KeywordAbility.suspend("{2}{G}{G}", 1))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "208"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e75970f-b41e-406a-9c22-f5df871e70e6.jpg?1783943209"
        ruling("2021-03-19", "If you control any tapped lands immediately after Nantuko Shaman enters the battlefield, its ability doesn't trigger at all. If you control any tapped lands as the ability resolves, you don't draw a card. Your lands could become tapped and then untapped again in between, however.")
    }
}
