package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HaruOnna = card("Haru-Onna") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, draw a card.\n" +
        "Whenever you cast a Spirit or Arcane spell, you may return this creature to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.May(Effects.ReturnToHand(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "132"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ceaacab4-f13b-4189-ac78-89fc4cdbaa55.jpg?1783944138"
    }
}
