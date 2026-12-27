package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FiddleheadKami = card("Fiddlehead Kami") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "Whenever you cast a Spirit or Arcane spell, regenerate this creature."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "Rebecca Guay"
        flavorText = "\"Like a riddle, it unwinds. Like a green wind, it reaches out. Like a sudden guilt, it seizes.\"\n—Snow Fur, kitsune poet"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db328ac4-1b7d-4310-9798-8c8dc8740062.jpg?1783944138"
    }
}
