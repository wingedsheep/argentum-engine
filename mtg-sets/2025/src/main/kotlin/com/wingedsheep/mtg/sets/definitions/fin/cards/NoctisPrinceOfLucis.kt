package com.wingedsheep.mtg.sets.definitions.fin.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard

/**
 * Noctis, Prince of Lucis — Final Fantasy #235
 * {1}{W}{U}{B} · Legendary Creature — Human Noble · 4/3
 *
 * Lifelink
 * You may cast artifact spells from your graveyard by paying 3 life in addition to paying their
 * other costs. If you cast a spell this way, that artifact enters with a finality counter on it.
 *
 * The artifact analogue of Leonardo, Sewer Samurai: one [MayCastFromGraveyard] permission, filtered
 * to artifacts, that owes 3 life and puts the finality counter on what is cast through it. The
 * counter rides on the cast, so it arrives even if Noctis has left or the spell changed hands. The
 * counter's die→exile replacement is engine-intrinsic.
 */
val NoctisPrinceOfLucis = card("Noctis, Prince of Lucis") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human Noble"
    power = 4
    toughness = 3
    oracleText = "Lifelink\n" +
        "You may cast artifact spells from your graveyard by paying 3 life in addition to paying " +
        "their other costs. If you cast a spell this way, that artifact enters with a finality counter on it."

    keywords(Keyword.LIFELINK)

    staticAbility {
        ability = MayCastFromGraveyard(
            filter = GameObjectFilter.Artifact,
            lifeCost = 3,
            entersWithCounter = CounterType.FINALITY
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "235"
        artist = "Jeremy Chong"
        flavorText = "Many sacrificed all for the King; so must the King sacrifice himself for all."
        imageUri = "https://cards.scryfall.io/normal/front/1/8/1881a66b-956d-4bab-b578-5b2d3407c972.jpg?1782686412"
    }
}
