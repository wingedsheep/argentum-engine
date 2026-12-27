package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val OrcishHellraiser = card("Orcish Hellraiser") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc Warrior"
    power = 3
    toughness = 2
    oracleText = "Echo {R} (At the beginning of your upkeep, if this came under your control since the beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature dies, it deals 2 damage to target player or planeswalker."

    echo(ManaCost.parse("{R}"))

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "136"
        artist = "Darren Tan"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56ea32e5-b164-4a8d-9312-c35ae5cd8b2a.jpg?1783933109"
        ruling("2019-06-14", "A permanent’s echo ability will trigger during your upkeep if it entered the battlefield since the beginning of your last upkeep, if you gained control of it since the beginning of your last upkeep, or if another player took control of it and it returned to your control since the beginning of your last upkeep.")
    }
}
