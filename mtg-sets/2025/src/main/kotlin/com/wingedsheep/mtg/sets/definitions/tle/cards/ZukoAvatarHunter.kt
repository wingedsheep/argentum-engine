package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ZukoAvatarHunter = card("Zuko, Avatar Hunter") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Noble"
    power = 4
    toughness = 5
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Whenever you cast a red spell, create a 2/2 red Soldier creature token."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.RED))
        effect = Effects.CreateToken(2, 2, setOf(Color.RED), setOf("Soldier"), count = 1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "246"
        artist = "Rafater"
        flavorText = "\"Once I deliver the Avatar to my father, he will welcome me home with honor and restore my rightful place on the throne.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a2330fa-a1e1-41d9-bb7b-8aa9b03a0543.jpg?1783904775"
    }
}
