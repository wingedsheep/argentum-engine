package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ErtaisTrickery = card("Ertai's Trickery") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell if it was kicked."

    spell {
        val spell = target(TargetFilter.SpellOnStack)
        effect = Effects.If(Conditions.CastChoiceMade(ChoiceSlot.KICKED, spell), Effects.CounterSpell())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "24"
        artist = "Kev Walker"
        flavorText = "\"Don't worry, Gerrard,\" said Ertai. \"I'm sure the crew will come to your rescue as quickly as they came to mine.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/4/544e3575-9fb6-41f7-a4e6-f8460dfae344.jpg?1783945626"
        ruling("2009-10-01", "You can target any spell, but that spell will be countered only if it was kicked.")
    }
}
