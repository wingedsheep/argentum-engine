package com.wingedsheep.mtg.sets.definitions.anb.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TinStreetCadet = card("Tin Street Cadet") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature becomes blocked, create a 1/1 red Goblin creature token."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.CreateToken(1, 1, setOf(Color.RED), setOf("Goblin"), count = 1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Jarel Threat"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26307e83-66ae-4def-9532-dd874fd39efc.jpg?1783929798"
    }
}
