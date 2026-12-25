package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ReignOfThePit = card("Reign of the Pit") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player sacrifices a creature of their choice. Create an X/X black Demon creature token with " +
        "flying, where X is the total power of the creatures sacrificed this way."

    spell {
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.Each)) then
            Effects.CreateDynamicToken(
                dynamicPower = DynamicAmounts.totalPowerSacrificedThisWay(),
                dynamicToughness = DynamicAmounts.totalPowerSacrificedThisWay(),
                creatureTypes = setOf("Demon"), colors = setOf(Color.BLACK),
                keywords = setOf(Keyword.FLYING)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/6184cdb2-1cf8-4b41-ace1-b3e58c314ee8.jpg?1783939375"
        ruling("2014-05-29", "Use the powers of the creatures as they last existed on the battlefield to determine the value of X, even if they were negative. For example, if the sacrificed creatures were 3/3, 5/5, 0/4, and -2/2, the Demon will be 6/6.")
        ruling("2014-05-29", "You choose which creature you are sacrificing first, then each other player in turn order does the same. The creatures are all sacrificed simultaneously.")
    }
}
