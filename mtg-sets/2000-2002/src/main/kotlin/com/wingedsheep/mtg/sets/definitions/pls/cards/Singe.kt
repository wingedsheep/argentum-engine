package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Singe = card("Singe") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Singe deals 1 damage to target creature. That creature becomes black until end of turn."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, creature) then Effects.ChangeColor(creature, setOf(Color.BLACK))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "John Avon"
        flavorText = "Burnt flesh. Blackened soul."
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32323277-db9a-48a7-b9a4-8e6914386e26.jpg?1783945615"
    }
}
