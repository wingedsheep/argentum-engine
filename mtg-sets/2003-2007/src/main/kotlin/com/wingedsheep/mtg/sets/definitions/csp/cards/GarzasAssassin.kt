package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.divRoundedUp
import com.wingedsheep.sdk.dsl.recover
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Garza's Assassin
 * {B}{B}{B}
 * Creature — Human Assassin
 * 2/2
 *
 * Sacrifice this creature: Destroy target nonblack creature.
 * Recover—Pay half your life, rounded up.
 *
 * Sacrificed as a cost, the Assassin is in the graveyard by the time its ability destroys the
 * target — so destroying a creature you own does trigger its recover.
 */
val GarzasAssassin = card("Garza's Assassin") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Assassin"
    power = 2
    toughness = 2
    oracleText = "Sacrifice this creature: Destroy target nonblack creature.\n" +
        "Recover—Pay half your life, rounded up. (When another creature is put into your graveyard from the " +
        "battlefield, you may pay half your life, rounded up. If you do, return this card from your graveyard " +
        "to your hand. Otherwise, exile this card.)"

    activatedAbility {
        cost = Costs.SacrificeSelf
        val creature = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Destroy(creature)
    }

    recover(Effects.PayDynamicLife(DynamicAmounts.lifeTotal(Player.You) divRoundedUp 2), "Pay half your life, rounded up")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/3407ccbd-788d-4fe3-a039-0497724a94b5.jpg?1783943351"
    }
}
