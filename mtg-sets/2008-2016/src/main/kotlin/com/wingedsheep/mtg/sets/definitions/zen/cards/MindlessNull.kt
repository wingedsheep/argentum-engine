package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlockUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Mindless Null
 * {2}{B}
 * Creature — Zombie
 * 2/2
 *
 * This creature can't block unless you control a Vampire.
 */
val MindlessNull = card("Mindless Null") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 2
    oracleText = "This creature can't block unless you control a Vampire."

    staticAbility {
        ability = CantBlockUnless(
            Conditions.YouControl(GameObjectFilter.Permanent.withSubtype(Subtype.VAMPIRE))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Karl Kopinski"
        flavorText = "Only a bloodchief can create vampires. The rest sire nulls, who become mindless beasts in their former bodies."
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5d43b60-5bbc-4f9d-a96b-8d886b0c6dbd.jpg?1783942151"
    }
}
