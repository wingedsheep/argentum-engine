package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AcidicSoil = card("Acidic Soil") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Acidic Soil deals damage to each player equal to the number of lands they control."

    spell {
        effect = Effects.ForEachPlayer(Player.Each, Effects.DealDamage(
            DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land),
            EffectTarget.Controller
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "172"
        artist = "Scott M. Fischer"
        flavorText = "Phyrexia had tried to take Urza's soul. He was relieved that Shiv tried to claim only his soles."
        imageUri = "https://cards.scryfall.io/normal/front/7/9/790157c9-b1ed-4da5-9d50-e99e0dd807b7.jpg?1783946335"
        ruling("2004-10-04", "This counts the lands on resolution.")
    }
}
