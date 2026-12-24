package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AttackerCountLimit
import com.wingedsheep.sdk.scripting.references.Player

val Crawlspace = card("Crawlspace") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "No more than two creatures can attack you each combat."

    staticAbility {
        ability = AttackerCountLimit(maxAttackers = 2, defendingPlayers = Player.You)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Douglas Shuler"
        flavorText = "The goblins did not understand their attraction to the mana rig. They simply knew it was where they belonged."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/4913a54f-f4d0-483a-a181-716007f65658.jpg?1783946225"
        ruling("2022-12-08", "Your opponents can still attack planeswalkers you control with any number of creatures each combat.")
    }
}
