package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MultanisPresence = card("Multani's Presence") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a spell you've cast is countered, draw a card."

    triggeredAbility {
        trigger = Triggers.you.hasSpellCountered()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "109"
        artist = "Scott M. Fischer"
        flavorText = "When a tree falls in the forest, Multani hears it."
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38bfa984-5fe9-44ad-b13f-3276951f9f10.jpg?1783946229"
        ruling("2018-04-27", "A spell that doesn’t resolve because its targets are illegal isn’t countered, so this ability won’t trigger. This is a change from previous rules.")
    }
}
