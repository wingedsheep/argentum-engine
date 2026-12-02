package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ogre Menial
 * {3}{R}
 * Creature — Phyrexian Ogre
 * 0/4
 *
 * Infect
 * {R}: This creature gets +1/+0 until end of turn.
 */
val OgreMenial = card("Ogre Menial") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phyrexian Ogre"
    power = 0
    toughness = 4
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)\n" +
        "{R}: This creature gets +1/+0 until end of turn."

    keywords(Keyword.INFECT)

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "89"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/6271c5c1-5f39-4908-b838-0f34c74e912e.jpg?1783941307"
    }
}
