package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val KeldonChampion = card("Keldon Champion") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Barbarian"
    power = 3
    toughness = 2
    oracleText = "Haste\n" +
        "Echo {2}{R}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, it deals 3 damage to target player or planeswalker."

    keywords(Keyword.HASTE)

    echo(ManaCost.parse("{2}{R}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(3, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "90"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1eee4d2-fe28-418e-a81f-73a66e831b05.jpg?1783946066"
    }
}
