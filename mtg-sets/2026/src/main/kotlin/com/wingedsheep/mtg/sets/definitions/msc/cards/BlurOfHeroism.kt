package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType

val BlurOfHeroism = card("Blur of Heroism") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, draw a card.\n" +
        "You may cast Hero spells as though they had flash."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    staticAbility {
        ability = GrantFlashToSpellType(filter = GameObjectFilter.Any.withSubtype("Hero"), controllerOnly = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "585"
        artist = "Jeff Dekal"
        flavorText = "\"I haven't always been the best hero. But I've always been the fastest!\"\n—Blur, Stanley Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca94680f-d46c-4b0f-a40f-635a0fcb16f5.jpg?1783903086"
    }
}
