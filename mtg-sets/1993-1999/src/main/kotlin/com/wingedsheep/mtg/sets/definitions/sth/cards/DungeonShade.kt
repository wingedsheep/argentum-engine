package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DungeonShade = card("Dungeon Shade") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Shade Spirit"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "{B}: This creature gets +1/+1 until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Jason Alexander Behnke"
        flavorText = "A sickness stirs in its eyes, a nightmare born in darkened wails."
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a818483-de47-454d-bb24-3410aa95289c.jpg?1783946562"
    }
}
