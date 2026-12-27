package com.wingedsheep.mtg.sets.definitions.acr.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.freerunning
import com.wingedsheep.sdk.model.Rarity

val BrotherhoodAmbushers = card("Brotherhood Ambushers") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Assassin"
    power = 6
    toughness = 3
    oracleText = "Freerunning {3}{B} (You may cast this spell for its freerunning cost if you dealt combat damage to a player this turn with an Assassin or commander.)"

    freerunning("{3}{B}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "285"
        artist = "Alexandre Honoré"
        flavorText = "The ones you can see are just a distraction. There are many others, hidden in the shadows, waiting for the perfect moment to strike unseen."
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91ef922e-81b4-47e6-bd37-8ec0cb29700a.jpg?1783910896"
        ruling("2024-07-05", "Once an Assassin creature or commander you control deals combat damage to a player in a turn, you can cast spells for their freerunning costs for the rest of that turn. It doesn’t matter what happens to that Assassin or commander after that.")
    }
}
