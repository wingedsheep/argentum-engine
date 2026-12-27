package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NeurokProdigy = card("Neurok Prodigy") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "Discard an artifact card: Return this creature to its owner's hand."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Discard(GameObjectFilter.Artifact)
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "Puddnhead"
        flavorText = "\"Why should I be bound by rules when I can see so far beyond them?\""
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb179448-5e1f-4ef3-858c-ba7a9ea05a78.jpg?1783944448"
    }
}
