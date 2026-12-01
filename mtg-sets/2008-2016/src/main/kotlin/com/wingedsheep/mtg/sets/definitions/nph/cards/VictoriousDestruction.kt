package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Victorious Destruction
 * {4}{R}
 * Sorcery
 * Destroy target artifact or land. Its controller loses 1 life.
 */
val VictoriousDestruction = card("Victorious Destruction") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy target artifact or land. Its controller loses 1 life."

    spell {
        val t = target(TargetFilter.ArtifactOrLand)
        effect = Effects.Destroy(t) then Effects.LoseLife(1, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "99"
        artist = "Jung Park"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b81cb30-e9f8-41f3-a10b-26e0ba2503aa.jpg?1783941304"
    }
}
