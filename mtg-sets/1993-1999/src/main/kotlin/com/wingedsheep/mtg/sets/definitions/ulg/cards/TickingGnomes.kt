package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val TickingGnomes = card("Ticking Gnomes") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Gnome"
    power = 3
    toughness = 3
    oracleText = "Echo {3} (At the beginning of your upkeep, if this came under your control since the beginning of " +
        "your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "Sacrifice this creature: It deals 1 damage to any target."

    echo(ManaCost.parse("{3}"))

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Henry Van Der Linde"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/6241755c-ff3d-44db-a99d-960bea54633e.jpg?1783946220"
    }
}
