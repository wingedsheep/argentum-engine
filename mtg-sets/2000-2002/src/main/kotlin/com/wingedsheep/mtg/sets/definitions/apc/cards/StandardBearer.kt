package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.OpponentsMustTargetSubtype

val StandardBearer = card("Standard Bearer") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Flagbearer"
    power = 1
    toughness = 1
    oracleText = "While an opponent is choosing targets as part of casting a spell they control or activating an " +
        "ability they control, that player must choose at least one Flagbearer on the battlefield if able."

    staticAbility {
        ability = OpponentsMustTargetSubtype("Flagbearer")
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "18"
        artist = "Ron Spencer"
        flavorText = "The standard was a rallying point for the army and a target for the enemy."
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0f8e16a-55f0-4147-a01a-dba7938f31c4.jpg?1783945354"
    }
}
