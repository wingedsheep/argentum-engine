package com.wingedsheep.mtg.sets.definitions.dom.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TemporalMachinations = card("Temporal Machinations") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return target creature to its owner's hand. If you control an artifact, draw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ReturnToHand(t) then
            Effects.If(Conditions.YouControl(GameObjectFilter.Artifact), Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "271"
        artist = "Zack Stella"
        flavorText = "The Cabal soldier blinked and found day had become night, he had a face full of thistle seeds, and the old man was nowhere to be seen."
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9ba8df17-ab81-4e28-b274-ad38aa2899b3.jpg?1783934938"
        ruling("2018-04-27", "If the target creature is an illegal target by the time Temporal Machinations tries to resolve, the spell doesn’t resolve. You won’t draw a card.")
        ruling("2018-04-27", "Whether you control an artifact is checked only after returning the target creature to its owner’s hand. If the target creature is the only artifact you control, you won’t draw a card.")
    }
}
