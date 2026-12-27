package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Tallowisp = card("Tallowisp") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 3
    oracleText = "Whenever you cast a Spirit or Arcane spell, you may search your library for an Aura card with enchant creature, reveal it, put it into your hand, then shuffle."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.May(
            Patterns.Library.searchLibrary(
                GameObjectFilter.Any.withSubtype("Aura").withEnchantAbility(GameObjectFilter.Creature),
                reveal = true
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "25"
        artist = "Ron Spears"
        flavorText = "Isolated on its little candlewick, the kami never heard of the crime that drove its comrades to war."
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a018aa51-d75e-4d94-b4b3-0cd14fc87d44.jpg?1783944210"
    }
}
