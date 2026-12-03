package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Phyrexian Rebirth
 * {4}{W}{W}
 * Sorcery
 * Destroy all creatures, then create an X/X colorless Phyrexian Horror artifact creature token,
 * where X is the number of creatures destroyed this way.
 *
 * Decree of Pain's shape: [Effects.DestroyAll] with `storeDestroyedAs` records only the creatures
 * actually destroyed (indestructible / regenerated ones stay out), and that collection's count is
 * the token's base power and toughness.
 */
val PhyrexianRebirth = card("Phyrexian Rebirth") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Destroy all creatures, then create an X/X colorless Phyrexian Horror artifact creature token, " +
        "where X is the number of creatures destroyed this way."

    spell {
        effect = Effects.Pipeline {
            val destroyed = runStoringCollection {
                Effects.DestroyAll(GameObjectFilter.Creature, storeDestroyedAs = it)
            }
            run(
                Effects.CreateToken(
                    power = 0,
                    toughness = 0,
                    creatureTypes = setOf("Phyrexian", "Horror"),
                    artifactToken = true,
                    dynamicPower = destroyed.count,
                    dynamicToughness = destroyed.count,
                    imageUri = "https://cards.scryfall.io/normal/front/a/a/aa53489d-7e4e-461c-9eed-406ecf7c7abc.jpg?1783916641"
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Scott Chou"
        flavorText = "As long as one drop of the oil exists, the joyous work continues."
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36b7536d-6b0b-4906-ba88-7fcfe9b854ee.jpg?1783941390"
        ruling("2013-07-01", "If a creature regenerates or has indestructible, it won't be counted when determining the value of X.")
        ruling(
            "2011-06-01",
            "Any triggered abilities that trigger because a creature was destroyed won't be put onto the stack until " +
                "after Phyrexian Rebirth finishes resolving. This means the Horror creature token can be targeted by " +
                "those abilities, if applicable."
        )
    }
}
