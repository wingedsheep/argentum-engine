package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val PettingZookeeper = card("Petting Zookeeper") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Employee"
    power = 0
    toughness = 4
    oracleText = "Reach\n" +
        "When this creature enters, open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)"

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "150"
        artist = "Sebastian Giacobino"
        flavorText = "Calling it a \"petting zoo\" really saved on the cages."
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bb72280-0544-450a-afc6-afec159e6c1f.jpg?1783920549"
    }
}
