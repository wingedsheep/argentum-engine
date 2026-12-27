package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DoggedHunter = card("Dogged Hunter") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Nomad"
    power = 1
    toughness = 1
    oracleText = "{T}: Destroy target creature token."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter(GameObjectFilter.Creature.token()))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "rk post"
        flavorText = "The relationship between hunter and hunted knows nothing of alliances."
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b50d4337-9b71-429b-b6bc-2d70299a6e76.jpg?1783945279"
    }
}
