package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hell-Bent Raider — Torment #101
 * {1}{R}{R} · Creature — Human Barbarian · 2/2
 *
 * First strike, haste
 * Discard a card at random: This creature gains protection from white until end of turn.
 */
val HellBentRaider = card("Hell-Bent Raider") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Barbarian"
    power = 2
    toughness = 2
    oracleText = "First strike, haste\n" +
        "Discard a card at random: This creature gains protection from white until end of turn."

    keywords(Keyword.FIRST_STRIKE, Keyword.HASTE)

    activatedAbility {
        cost = Costs.DiscardAtRandom(1)
        effect = Effects.GrantProtectionFromColor(Color.WHITE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Mike Ploog"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f41ac1c-2603-4234-8963-cd47bb894024.jpg?1783945149"
    }
}
