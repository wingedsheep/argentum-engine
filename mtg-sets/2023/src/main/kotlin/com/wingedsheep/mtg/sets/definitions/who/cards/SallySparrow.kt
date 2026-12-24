package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType

val SallySparrow = card("Sally Sparrow") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Detective"
    power = 2
    toughness = 3
    oracleText = "You may cast creature spells as though they had flash.\n" +
        "Whenever one or more other creatures you control leave the battlefield, investigate. This ability " +
        "triggers only once each turn. (Create a Clue token. It's an artifact with \"{2}, Sacrifice this " +
        "token: Draw a card.\")"

    staticAbility {
        ability = GrantFlashToSpellType(filter = GameObjectFilter.Creature, controllerOnly = true)
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).leaves()
        oncePerTurn = true
        effect = Effects.Investigate()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "155"
        artist = "Tatiana Veryayskaya"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b33354a5-d99a-46dd-8715-34dbc5f0ec3b.jpg?1783914623"
        ruling("2023-10-13", "If Sally Sparrow leaves the battlefield at the same time as the other creatures, its last ability will trigger.")
    }
}
