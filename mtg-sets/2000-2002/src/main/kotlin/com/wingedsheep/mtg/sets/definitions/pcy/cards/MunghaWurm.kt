package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep
import com.wingedsheep.sdk.scripting.references.Player

val MunghaWurm = card("Mungha Wurm") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 6
    toughness = 5
    oracleText = "You can't untap more than one land during your untap step."

    staticAbility {
        ability = UntapLimitPerStep(GameObjectFilter.Land, 1, Player.You)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Greg Staples"
        flavorText = "Cities have crumbled under its weight."
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6addc915-2997-4b81-a026-97d4421cf17d.jpg?1783945772"
    }
}
