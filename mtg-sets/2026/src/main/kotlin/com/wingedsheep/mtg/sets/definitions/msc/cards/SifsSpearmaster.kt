package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SifsSpearmaster = card("Sif's Spearmaster") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — God Warrior Hero"
    power = 1
    toughness = 4
    oracleText = "{T}: This creature deals damage equal to its power to target opponent."

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Opponent)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "765"
        artist = "Mintautas Šukys"
        flavorText = "\"Strike now for honor! For glory! For Asgard!\"\n—Sif"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fed8476-176b-47a4-a646-368ca4b52f41.jpg?1783903024"
    }
}
