package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YukiOnna = card("Yuki-Onna") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 1
    oracleText = "When this creature enters, destroy target artifact.\n" +
        "Whenever you cast a Spirit or Arcane spell, you may return this creature to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withAnySubtype("Spirit", "Arcane"))
        effect = Effects.May(Effects.ReturnToHand(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "120"
        artist = "Hideaki Takamura"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63c6e1cd-e25d-41ff-a918-c495998376d8.jpg?1783944144"
    }
}
