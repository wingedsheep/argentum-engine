package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword

val SkyriderTrainee = card("Skyrider Trainee") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "This creature has flying as long as it's enchanted."

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.enchanted())
        ability = GrantKeyword(Keyword.FLYING, Filters.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Adam Rex"
        flavorText = "\"Of course I plan on going up. Kang here is the most trusted 'fin on the squad. Afraid? Me? No, I'm just . . . waiting for the right wind conditions.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d760a01-d6c4-462b-b66c-cfd0f594e13a.jpg"
    }
}
