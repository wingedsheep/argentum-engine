package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Death-Hood Cobra
 * {1}{G}
 * Creature — Phyrexian Snake
 * 2/2
 * {1}{G}: This creature gains reach until end of turn.
 * {1}{G}: This creature gains deathtouch until end of turn.
 */
val DeathHoodCobra = card("Death-Hood Cobra") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Snake"
    power = 2
    toughness = 2
    oracleText = "{1}{G}: This creature gains reach until end of turn.\n" +
        "{1}{G}: This creature gains deathtouch until end of turn."

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.GrantKeyword(Keyword.REACH, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.GrantKeyword(Keyword.DEATHTOUCH, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "108"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/5279ac25-8175-44ad-ab7b-dfa17e359a10.jpg?1783941303"
    }
}
