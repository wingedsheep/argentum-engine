package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Sootstoke Kindler — Shadowmoor #195
 * {1}{B/R} · Creature — Elemental Shaman · 1/1
 *
 * Haste
 * {T}: Target black or red creature gains haste until end of turn.
 *
 * Wilderness Hypnotist's colour-restricted tap ability, with [Effects.GrantKeyword]'s default
 * end-of-turn duration.
 */
val SootstokeKindler = card("Sootstoke Kindler") {
    manaCost = "{1}{B/R}"
    colorIdentity = "BR"
    typeLine = "Creature — Elemental Shaman"
    power = 1
    toughness = 1
    oracleText = "Haste\n{T}: Target black or red creature gains haste until end of turn."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature.withAnyColor(Color.BLACK, Color.RED))
        effect = Effects.GrantKeyword(Keyword.HASTE, creature)
        description = "{T}: Target black or red creature gains haste until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "195"
        artist = "Mark Zug"
        flavorText = "\"Nothing warms my heart better than a spirit kindled with rage.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b2260b4-c069-4f59-9bd9-35745c98c518.jpg?1783942724"
    }
}
