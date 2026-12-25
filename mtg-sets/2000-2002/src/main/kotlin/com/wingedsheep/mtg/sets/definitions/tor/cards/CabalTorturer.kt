package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cabal Torturer — Torment #53
 * {1}{B}{B} · Creature — Human Minion · 1/1
 *
 * {B}, {T}: Target creature gets -1/-1 until end of turn.
 * Threshold — {3}{B}{B}, {T}: Target creature gets -2/-2 until end of turn. Activate only if there
 * are seven or more cards in your graveyard.
 *
 * "Threshold" is an ability word (CR 207.2c); the ability it labels is a plain activation
 * restriction.
 */
val CabalTorturer = card("Cabal Torturer") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Minion"
    power = 1
    toughness = 1
    oracleText = "{B}, {T}: Target creature gets -1/-1 until end of turn.\n" +
        "Threshold — {3}{B}{B}, {T}: Target creature gets -2/-2 until end of turn. Activate only if there are seven or more cards in your graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-1, -1, creature)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{B}{B}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-2, -2, creature)
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/ebcf8dd7-f45c-4ac2-9507-fa175fe89887.jpg?1783945158"
    }
}
