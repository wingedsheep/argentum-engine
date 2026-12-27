package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ExplosiveShot = card("Explosive Shot") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Explosive Shot deals 4 damage to target creature."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(4, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "236"
        artist = "Slawek Fedorczuk"
        flavorText = "\"You're not to blow the dam until I give the signal.\"\n—Jet"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4ba682a6-1045-4ed6-ae95-bd5af8bd7224.jpg?1783904779"
    }
}
