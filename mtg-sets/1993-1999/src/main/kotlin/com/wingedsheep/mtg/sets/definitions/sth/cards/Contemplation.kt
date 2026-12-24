package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Contemplation = card("Contemplation") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast a spell, you gain 1 life."

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "4"
        artist = "Brom"
        flavorText = "\"How fascinating it is to watch the machinations of one's own mind play themselves out.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/848672be-b1cd-40ef-a7ed-ce1620aebd2e.jpg?1783946574"
    }
}
