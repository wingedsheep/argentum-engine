package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vampire Aristocrat
 * {2}{B}
 * Creature — Vampire Rogue Noble
 * 2/2
 * Sacrifice a creature: This creature gets +2/+2 until end of turn.
 */
val VampireAristocrat = card("Vampire Aristocrat") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Rogue Noble"
    power = 2
    toughness = 2
    oracleText = "Sacrifice a creature: This creature gets +2/+2 until end of turn."

    activatedAbility {
        cost = Costs.Sacrifice(Filters.Creature)
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Austin Hsu"
        flavorText = "\"I admit, I am a creature of the city. The sights, the nightly excitement, the abundance of fine drink . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bac0b9c-0077-44c8-8982-4e7b7e7ad398.jpg"
    }
}
