package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sighted-Caste Sorcerer — Shards of Alara #26 (canonical printing)
 * {1}{W} · Creature — Human Wizard Sorcerer · 1/1
 *
 * Exalted
 * {U}: This creature gains shroud until end of turn.
 */
val SightedCasteSorcerer = card("Sighted-Caste Sorcerer") {
    manaCost = "{1}{W}"
    colorIdentity = "WU"
    typeLine = "Creature — Human Wizard Sorcerer"
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)\n" +
        "{U}: This creature gains shroud until end of turn. (It can't be the target of spells or abilities.)"
    power = 1
    toughness = 1

    keywords(Keyword.EXALTED)

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.GrantKeyword(Keyword.SHROUD, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d07e2d4c-a33b-42b1-9576-2269d137a868.jpg?1783942578"
    }
}
