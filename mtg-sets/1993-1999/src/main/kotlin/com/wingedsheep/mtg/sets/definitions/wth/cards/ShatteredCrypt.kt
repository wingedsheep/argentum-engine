package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShatteredCrypt = card("Shattered Crypt") {
    manaCost = "{X}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Return X target creature cards from your graveyard to your hand. You lose X life."

    spell {
        targets(TargetFilter.CreatureInYourGraveyard, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.ReturnToHandFromGraveyard(EffectTarget.ContextTarget(0))) then
            Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Gary Leach"
        flavorText = "\"You must be mad to want one such as I aboard the *Weatherlight*. But I would be mad to remain here with my rotting family. I accept.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/117df45d-4500-459b-96b5-ca41952580c1.jpg?1783946733"
    }
}
