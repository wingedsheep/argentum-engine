package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockingAssumption
import com.wingedsheep.sdk.scripting.CanBlockAsThough
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WallOfDiffusion = card("Wall of Diffusion") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 5
    oracleText = "Defender (This creature can't attack.)\n" +
        "This creature can block creatures with shadow as though it had shadow."

    keywords(Keyword.DEFENDER)

    staticAbility {
        ability = CanBlockAsThough(
            GameObjectFilter.Creature.withKeyword(Keyword.SHADOW),
            BlockingAssumption.BlockerHas(Keyword.SHADOW)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "211"
        artist = "DiTerlizzi"
        flavorText = "\"The injury was being caught between this world and our own; the insult was to find walls within.\"\n—Lyna, Soltari emissary"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e6a469e-3d67-4edf-a735-03dcd626f858.jpg?1783946622"
    }
}
