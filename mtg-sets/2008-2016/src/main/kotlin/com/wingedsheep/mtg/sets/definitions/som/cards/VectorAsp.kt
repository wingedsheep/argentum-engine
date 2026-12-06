package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vector Asp
 * {1}
 * Artifact Creature — Phyrexian Snake
 * 1/1
 * {B}: This creature gains infect until end of turn.
 */
val VectorAsp = card("Vector Asp") {
    manaCost = "{1}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Phyrexian Snake"
    power = 1
    toughness = 1
    oracleText = "{B}: This creature gains infect until end of turn. " +
        "(It deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.GrantKeyword(Keyword.INFECT, EffectTarget.Self)
        description = "{B}: This creature gains infect until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "219"
        artist = "Erica Yang"
        flavorText = "Phyrexia's machines take inspiration from nature. Twisted, disturbing inspiration."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7ffe86e1-ad47-4ccb-aa55-119dc681d370.jpg?1783941692"
    }
}
