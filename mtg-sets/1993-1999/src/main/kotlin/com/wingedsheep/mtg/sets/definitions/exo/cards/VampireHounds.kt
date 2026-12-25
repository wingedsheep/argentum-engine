package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VampireHounds = card("Vampire Hounds") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Dog"
    power = 2
    toughness = 2
    oracleText = "Discard a creature card: This creature gets +2/+2 until end of turn."

    activatedAbility {
        cost = Costs.Discard(GameObjectFilter.Creature)
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "77"
        artist = "Kev Walker"
        flavorText = "The hounds' barks are a horrifying chorus of screams, moans, and whispers."
        imageUri = "https://cards.scryfall.io/normal/front/7/4/746bc301-9f08-4d9b-819e-690f6fce6bc8.jpg?1783946514"
    }
}
