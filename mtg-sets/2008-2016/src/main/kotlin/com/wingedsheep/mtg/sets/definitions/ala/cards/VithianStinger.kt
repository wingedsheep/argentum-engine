package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity

/**
 * Vithian Stinger
 * {2}{R}
 * Creature — Human Shaman
 * 0/1
 * {T}: This creature deals 1 damage to any target.
 * Unearth {1}{R}
 */
val VithianStinger = card("Vithian Stinger") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Shaman"
    power = 0
    toughness = 1
    oracleText = "{T}: This creature deals 1 damage to any target.\n" +
        "Unearth {1}{R} ({1}{R}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    unearth("{1}{R}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "120"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf290e2f-2c78-4cf5-8925-0c598ec0d60e.jpg?1783942556"
    }
}
