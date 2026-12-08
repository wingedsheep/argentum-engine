package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Steelclad Serpent — Shards of Alara #59 (canonical printing)
 * {5}{U} · Artifact Creature — Serpent · 4/5
 *
 * This creature can't attack unless you control another artifact.
 *
 * "Another" excludes the Serpent itself, the same condition Magitek Infantry reads.
 */
val SteelcladSerpent = card("Steelclad Serpent") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Serpent"
    oracleText = "This creature can't attack unless you control another artifact."
    power = 4
    toughness = 5

    staticAbility {
        ability = CantAttackUnless(Conditions.YouControl(GameObjectFilter.Artifact, excludeSelf = true))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Carl Critchlow"
        flavorText = "\"From the highest towers to the deepest sea, all life must be touched by etherium.\"\n" +
            "—Lodus of the Ethersworn"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71b02044-f3b4-425c-8e6c-697fff2c4ef7.jpg?1783942571"
    }
}
