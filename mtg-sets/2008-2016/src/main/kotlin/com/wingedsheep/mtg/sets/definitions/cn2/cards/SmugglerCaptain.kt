package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftField
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SmugglerCaptain = card("Smuggler Captain") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Pirate"
    power = 2
    toughness = 2
    oracleText = "Draft this card face up.\n" +
        "As you draft a card, you may reveal it, note its name, then turn this card face down.\n" +
        "When this creature enters, you may search your library for a card with a name you noted for cards named Smuggler Captain, reveal it, put it into your hand, then shuffle."

    draftAbility = DraftAbility.SMUGGLER_CAPTAIN

    triggeredAbility {
        trigger = Triggers.self.enters()
        val noted = GameObjectFilter.Any.inDraftRecord(DraftAbility.SMUGGLER_CAPTAIN, DraftField.NAME)
        effect = Effects.May(Patterns.Library.searchLibrary(filter = noted, reveal = true))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "47"
        artist = "Winona Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b10ce284-c994-429c-ad61-ffe1ca88d691.jpg?1783937352"
        ruling("2016-08-23", "If a Smuggler Captain enters the battlefield under your control, but you didn't draft one, there will be no applicable noted names. You may search and shuffle your library, but you can't find any cards.")
    }
}
