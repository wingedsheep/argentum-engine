package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EnslavedScout = card("Enslaved Scout") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Scout"
    power = 2
    toughness = 2
    oracleText = "{2}: This creature gains mountainwalk until end of turn. (It can't be blocked as long as " +
        "defending player controls a Mountain.)"

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.GrantKeyword(Keyword.MOUNTAINWALK, EffectTarget.Self)
        description = "{2}: This creature gains mountainwalk until end of turn. (It can't be blocked as long as defending player controls a Mountain.)"
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71a"
        artist = "Rebecca Guay"
        flavorText = "\"Her soldiers' hatred for the Goblins is tempered only by their need for what the Goblins alone hold: knowledge of their mountain home.\"\n—King Darien of Kjeldor"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea21414e-65f7-4d65-b0dc-7fec7b9b416d.jpg?1783947179"
    }
}
