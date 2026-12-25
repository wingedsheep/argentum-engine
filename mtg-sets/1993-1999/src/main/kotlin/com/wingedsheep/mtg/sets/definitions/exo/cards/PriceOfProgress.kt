package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PriceOfProgress = card("Price of Progress") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Price of Progress deals damage to each player equal to twice the number of nonbasic lands that " +
        "player controls."

    spell {
        effect = Effects.ForEachPlayer(Player.Each, Effects.DealDamage(
            DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land.nonbasic()) * 2,
            EffectTarget.Controller
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "95"
        artist = "Richard Kane Ferguson"
        flavorText = "Man versus nature is not a fair fight."
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e5283db-3e22-4862-9d95-56d03d09c2ae.jpg?1783946510"
    }
}
