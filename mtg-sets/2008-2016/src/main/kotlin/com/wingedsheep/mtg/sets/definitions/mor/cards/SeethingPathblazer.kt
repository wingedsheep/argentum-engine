package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Seething Pathblazer — Morningtide #101
 * {2}{R} · Creature — Elemental Warrior · 2/2
 *
 * Sacrifice an Elemental: This creature gets +2/+0 and gains first strike until end of turn.
 */
val SeethingPathblazer = card("Seething Pathblazer") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Warrior"
    power = 2
    toughness = 2
    oracleText = "Sacrifice an Elemental: This creature gets +2/+0 and gains first strike until end of turn."

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Permanent.withSubtype(Subtype.ELEMENTAL))
        effect = Effects.ModifyStats(2, 0, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Steve Prescott"
        flavorText = "\"Flamekin death rites are elaborate and spectacular affairs. Their greatest fear is " +
            "death in obscurity.\"\n—Tollek Worldwatcher, journal"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/4971a447-29c8-47b6-863c-f13a69b4148b.jpg?1783942785"
    }
}
