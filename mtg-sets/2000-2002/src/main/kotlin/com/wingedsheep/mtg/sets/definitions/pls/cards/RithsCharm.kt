package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RithsCharm = card("Rith's Charm") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Destroy target nonbasic land.\n" +
        "• Create three 1/1 green Saproling creature tokens.\n" +
        "• Prevent all damage a source of your choice would deal this turn."

    spell {
        modal(chooseCount = 1) {
            mode("Destroy target nonbasic land") {
                val t = target(TargetFilter.Land.nonbasic())
                effect = Effects.Destroy(t)
            }
            mode("Create three 1/1 green Saproling creature tokens") {
                effect = Effects.CreateToken(
                    power = 1, toughness = 1, colors = setOf(Color.GREEN),
                    creatureTypes = setOf("Saproling"), count = 3
                )
            }
            mode("Prevent all damage a source of your choice would deal this turn") {
                effect = Effects.PreventDamage(
                    direction = PreventionDirection.FromTarget,
                    sources = PreventionSourceFilter.Chosen(GameObjectFilter.Any)
                )
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd30f389-bac8-4b82-a8a7-6948d43a9f60.jpg?1783945603"
    }
}
