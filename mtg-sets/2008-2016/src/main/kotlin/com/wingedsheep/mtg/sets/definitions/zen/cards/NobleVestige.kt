package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Noble Vestige — Zendikar #29
 * {2}{W} · Creature — Spirit · 1/2
 *
 * Flying
 * {T}: Prevent the next 1 damage that would be dealt to target player or planeswalker this turn.
 *
 * Sanctum Custodian's tap shield, narrowed to [Targets.PlayerOrPlaneswalker] per the current Oracle
 * wording ("target player" was errata'd to include planeswalkers).
 */
val NobleVestige = card("Noble Vestige") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    oracleText = "Flying\n{T}: Prevent the next 1 damage that would be dealt to target player or planeswalker this turn."
    power = 1
    toughness = 2

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.PreventNextDamage(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Jason Chan"
        flavorText = "Most spirits are chained to this world by their despair, but he remains tethered by his hope for better days."
        imageUri = "https://cards.scryfall.io/normal/front/d/a/dae1e55c-bdf2-4327-9f97-032c2c3c7d0c.jpg?1783942170"
    }
}
