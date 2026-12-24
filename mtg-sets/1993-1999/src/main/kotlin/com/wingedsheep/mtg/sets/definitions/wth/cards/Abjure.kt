package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Abjure = card("Abjure") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, sacrifice a blue permanent.\n" +
        "Counter target spell."

    additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Permanent.withColor(Color.BLUE)))
    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "31"
        artist = "Ted Naifeh"
        flavorText = "Mirri's hackles rose as Ertai continued expounding his virtues. \"If that arrogant brat doesn't shut up soon,\" she growled to herself, \"I'm going to have to kill him.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fbad9449-d09c-4fd0-b2ad-2aa3a29e03bf.jpg?1783946744"
        ruling("2009-10-01", "You can't sacrifice more than one permanent.")
    }
}
