package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SoldeviAdnate = card("Soldevi Adnate") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 2
    oracleText = "{T}, Sacrifice a black or artifact creature: Add an amount of {B} equal to the sacrificed " +
        "creature's mana value."

    activatedAbility {
        manaAbility = true
        cost = Costs.Composite(
            Costs.Tap,
            Costs.Sacrifice(GameObjectFilter.Creature.withColor(Color.BLACK) or (GameObjectFilter.Artifact and GameObjectFilter.Creature))
        )
        effect = Effects.AddMana(Color.BLACK, DynamicAmounts.sacrificedManaValue())
        description = "{T}, Sacrifice a black or artifact creature: Add an amount of {B} equal to the sacrificed creature's mana value."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60a"
        artist = "Christopher Rush"
        flavorText = "\"People love to follow fools; they don't feel so alone then.\"\n—Sorine Relicbane, Soldevi Heretic"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b2651b0-1ab2-4d7e-834f-7505797da474.jpg?1783947183"
    }
}
