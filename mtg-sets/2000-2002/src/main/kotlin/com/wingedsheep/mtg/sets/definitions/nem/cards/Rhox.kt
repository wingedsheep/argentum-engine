package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rhox
 * {4}{G}{G}
 * Creature — Rhino Beast
 * 5/5
 * You may have this creature assign its combat damage as though it weren't blocked.
 * {2}{G}: Regenerate this creature.
 */
val Rhox = card("Rhox") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Rhino Beast"
    power = 5
    toughness = 5
    oracleText = "You may have this creature assign its combat damage as though it weren't blocked.\n" +
        "{2}{G}: Regenerate this creature. (The next time this creature would be destroyed this turn, " +
        "instead tap it, remove it from combat, and heal all damage on it.)"

    staticAbility {
        ability = AssignCombatDamageAsUnblocked()
    }

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58388a29-b2a6-4d16-b872-f198563721d9.jpg?1783945813"
    }
}
