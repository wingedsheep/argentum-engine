package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Moltensteel Dragon
 * {4}{R/P}{R/P}
 * Artifact Creature — Phyrexian Dragon
 * 4/4
 * ({R/P} can be paid with either {R} or 2 life.)
 * Flying
 * {R/P}: This creature gets +1/+0 until end of turn.
 */
val MoltensteelDragon = card("Moltensteel Dragon") {
    manaCost = "{4}{R/P}{R/P}"
    colorIdentity = "R"
    typeLine = "Artifact Creature — Phyrexian Dragon"
    power = 4
    toughness = 4
    oracleText = "({R/P} can be paid with either {R} or 2 life.)\n" +
        "Flying\n" +
        "{R/P}: This creature gets +1/+0 until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{R/P}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "88"
        artist = "James Ryman"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13b78018-bfbe-43fa-809f-9b52a155e11c.jpg?1783941307"
    }
}
