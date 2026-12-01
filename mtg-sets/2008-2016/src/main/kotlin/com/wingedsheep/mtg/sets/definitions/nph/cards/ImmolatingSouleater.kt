package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Immolating Souleater
 * {2}
 * Artifact Creature — Phyrexian Dog
 * 1/1
 * {R/P}: This creature gets +1/+0 until end of turn. ({R/P} can be paid with either {R} or 2 life.)
 */
val ImmolatingSouleater = card("Immolating Souleater") {
    manaCost = "{2}"
    colorIdentity = "R"
    typeLine = "Artifact Creature — Phyrexian Dog"
    power = 1
    toughness = 1
    oracleText = "{R/P}: This creature gets +1/+0 until end of turn. ({R/P} can be paid with either {R} or 2 life.)"

    activatedAbility {
        cost = Costs.Mana("{R/P}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "139"
        artist = "Austin Hsu"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abbaf916-067d-4834-a55c-b400fe0d8c1f.jpg?1783941296"
    }
}
