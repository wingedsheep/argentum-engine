package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Fencer Clique — Morningtide #33
 * {2}{U}{U} · Creature — Faerie Soldier · 3/2
 *
 * Flying
 * {U}: Put this creature on top of its owner's library.
 */
val FencerClique = card("Fencer Clique") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Soldier"
    power = 3
    toughness = 2
    oracleText = "Flying\n{U}: Put this creature on top of its owner's library."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.PutOnTopOfLibrary(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "William O'Connor"
        flavorText = "You may as well try to swat a faerie\n—Flamekin expression meaning \"that's impossible\""
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77c0929f-bee6-416d-8571-6540ae4f6e4f.jpg"
    }
}
