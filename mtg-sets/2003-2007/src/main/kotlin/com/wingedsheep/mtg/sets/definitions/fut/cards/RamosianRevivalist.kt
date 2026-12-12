package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Ramosian Revivalist
 * {3}{W}
 * Creature — Human Rebel Cleric
 * 2/2
 *
 * {6}, {T}: Return target Rebel permanent card with mana value 5 or less from your graveyard to the battlefield.
 */
val RamosianRevivalist = card("Ramosian Revivalist") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel Cleric"
    power = 2
    toughness = 2
    oracleText = "{6}, {T}: Return target Rebel permanent card with mana value 5 or less from your graveyard to the battlefield."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{6}"), Costs.Tap)
        val t = target(
            TargetFilter(
                GameObjectFilter.Permanent.withSubtype("Rebel").manaValueAtMost(5).ownedByYou(),
                zone = Zone.GRAVEYARD
            )
        )
        effect = Effects.PutOntoBattlefieldFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "30"
        artist = "Matt Stewart"
        flavorText = "The Ramosian tradition is alive, but its namesake has long since been forgotten."
        imageUri = "https://cards.scryfall.io/normal/front/2/5/250ee8d2-6f03-44a5-8f4c-ced4eaa4cdea.jpg"
    }
}
