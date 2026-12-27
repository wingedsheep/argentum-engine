package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LoamDweller = card("Loam Dweller") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a Spirit or Arcane spell, you may put a land card from your hand onto the battlefield tapped."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Patterns.Hand.putFromHand(filter = GameObjectFilter.Land, entersTapped = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Paolo Parente"
        flavorText = "\"You know its mood by the plants that spring up around it. When it is placid, fields of lilies flow in its wake; when it is angry, every stem has a thorn.\"\n—Isao, Enlightened Bushi"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f635b35-48c8-43e8-9d74-c01d3c0c74e1.jpg?1783944182"
    }
}
