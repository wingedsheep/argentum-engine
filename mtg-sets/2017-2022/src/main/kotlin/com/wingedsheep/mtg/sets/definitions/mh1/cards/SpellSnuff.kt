package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpellSnuff = card("Spell Snuff") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell.\n" +
        "Fateful hour — If you have 5 or less life, draw a card."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpell() then Effects.If(Conditions.LifeAtMost(5), Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "Nic Klein"
        flavorText = "\"Good night.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/f/efadce19-07f4-47af-abc0-a436bafcdd65.jpg?1783933137"
        ruling("2019-06-14", "A spell that can’t be countered is a legal target for Spell Snuff. The spell won’t be countered when Spell Snuff resolves, but if you have 5 or less life, you’ll still draw a card.")
    }
}
