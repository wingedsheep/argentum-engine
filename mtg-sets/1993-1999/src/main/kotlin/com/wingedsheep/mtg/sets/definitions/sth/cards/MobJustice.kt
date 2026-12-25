package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val MobJustice = card("Mob Justice") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Mob Justice deals damage to target player or planeswalker equal to the number of creatures you " +
        "control."

    spell {
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(), t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "Ron Spencer"
        flavorText = "A single stone can start an avalanche."
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b790d789-bb21-4119-a0e3-43af9bef8acc.jpg?1783946554"
        ruling("2004-10-04", "Creatures are counted on resolution.")
    }
}
