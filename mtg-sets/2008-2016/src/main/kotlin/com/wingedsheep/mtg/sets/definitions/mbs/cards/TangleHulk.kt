package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Tangle Hulk
 * {5}
 * Artifact Creature — Phyrexian Beast
 * 5/3
 * {2}{G}: Regenerate this creature.
 */
val TangleHulk = card("Tangle Hulk") {
    manaCost = "{5}"
    colorIdentity = "G"
    typeLine = "Artifact Creature — Phyrexian Beast"
    power = 5
    toughness = 3
    oracleText = "{2}{G}: Regenerate this creature."

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "139"
        artist = "Mark Zug"
        flavorText = "\"A true Phyrexian predator. It will never know death, just as nature intended.\"\n—Vorinclex, Voice of Hunger"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8ed3c301-8d8e-45fe-902a-af03a79525be.jpg?1783941363"
    }
}
