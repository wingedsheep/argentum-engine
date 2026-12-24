package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val OyobiWhoSplitTheHeavens = card("Oyobi, Who Split the Heavens") {
    manaCost = "{6}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Spirit"
    power = 3
    toughness = 6
    oracleText = "Flying\n" +
        "Whenever you cast a Spirit or Arcane spell, create a 3/3 white Spirit creature token with flying."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Spirit"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/e/6/e6e361f5-a662-495f-a8e5-e4a647833af5.jpg?1783924703"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Christopher Moeller"
        flavorText = "Her angry call split the sky. From that rift descended her champions."
        imageUri = "https://cards.scryfall.io/normal/front/3/1/313bd276-2f69-447e-a2b1-240cf839614a.jpg?1783944211"
    }
}
