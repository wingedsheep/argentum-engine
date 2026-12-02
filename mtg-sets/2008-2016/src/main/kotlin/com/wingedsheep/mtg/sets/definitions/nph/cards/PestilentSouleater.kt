package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Pestilent Souleater — New Phyrexia #149
 * {5} · Artifact Creature — Phyrexian Insect · 3/3
 */
val PestilentSouleater = card("Pestilent Souleater") {
    manaCost = "{5}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Phyrexian Insect"
    power = 3
    toughness = 3
    oracleText = "{B/P}: This creature gains infect until end of turn. ({B/P} can be paid with either {B} or 2 life. A creature with infect deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    activatedAbility {
        cost = Costs.Mana("{B/P}")
        effect = Effects.GrantKeyword(Keyword.INFECT, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "149"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a069cc07-55eb-4ddb-a548-cbf463d078d3.jpg?1783941293"
        ruling("2011-06-01", "Multiple instances of infect are redundant.")
    }
}
