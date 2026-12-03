package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Gust-Skimmer
 * {2}
 * Artifact Creature — Insect
 * 2/1
 * {U}: This creature gains flying until end of turn.
 */
val GustSkimmer = card("Gust-Skimmer") {
    manaCost = "{2}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Insect"
    power = 2
    toughness = 1
    oracleText = "{U}: This creature gains flying until end of turn."

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
        description = "{U}: This creature gains flying until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "108"
        artist = "Dan Murayama Scott"
        flavorText = "Phyrexian smog clouds choked the skies, threatening creatures who couldn't comprehend the menace below."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/5970d053-e2e8-471b-b342-2e9b9177724c.jpg"
    }
}
