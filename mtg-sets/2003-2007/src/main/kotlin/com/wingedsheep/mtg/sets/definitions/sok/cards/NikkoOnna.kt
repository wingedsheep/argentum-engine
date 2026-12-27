package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NikkoOnna = card("Nikko-Onna") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, destroy target enchantment.\n" +
        "Whenever you cast a Spirit or Arcane spell, you may return this creature to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Enchantment)
        effect = Effects.Destroy(t)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.May(Effects.ReturnToHand(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "Shishizaru"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd7ecd0c-9cfb-4cf3-be62-d949b58b19a4.jpg?1783944169"
    }
}
