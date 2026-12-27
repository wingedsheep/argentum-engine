package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WireflyHive = card("Wirefly Hive") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Flip a coin. If you win the flip, create a 2/2 colorless Insect artifact creature token " +
        "with flying named Wirefly. If you lose the flip, destroy all permanents named Wirefly."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.FlipCoin(
            wonEffect = Effects.CreateToken(
                power = 2, toughness = 2, creatureTypes = setOf("Insect"), name = "Wirefly",
                keywords = setOf(Keyword.FLYING), artifactToken = true
            ),
            lostEffect = Effects.DestroyAll(GameObjectFilter.Permanent.named("Wirefly"))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "161"
        artist = "Nottsuo"
        flavorText = "\"The lifespan of a wirefly can be precisely described as 'short.'\"\n—Bruenna, Neurok leader"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bdb7e06-748c-4fc0-adc5-f8f2ec62029a.jpg?1783944414"
    }
}
