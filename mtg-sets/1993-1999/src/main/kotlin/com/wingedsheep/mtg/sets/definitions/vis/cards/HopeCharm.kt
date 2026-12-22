package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HopeCharm = card("Hope Charm") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Target creature gains first strike until end of turn.\n" +
        "• Target player gains 2 life.\n" +
        "• Destroy target Aura."

    spell {
        modal(chooseCount = 1) {
            mode("Target creature gains first strike until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, creature)
            }
            mode("Target player gains 2 life") {
                val player = target(Targets.Player)
                effect = Effects.GainLife(2, player)
            }
            mode("Destroy target Aura") {
                val aura = target(TargetFilter.Enchantment.withSubtype(Subtype.AURA))
                effect = Effects.Destroy(aura)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "8"
        artist = "Greg Spalenka"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1a8980f-07ab-49b7-b83d-f394952ced57.jpg?1783947007"
    }
}
