package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Onyx Mage
 * {1}{B}
 * Creature — Human Wizard
 * 2 / 1
 *
 * {1}{B}: Target creature you control gains deathtouch until end of turn. (Any amount of damage it deals to a creature is enough to destroy it.)
 */
val OnyxMage = card("Onyx Mage") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    oracleText = "{1}{B}: Target creature you control gains deathtouch until end of turn. (Any amount of damage it deals to a creature is enough to destroy it.)"
    power = 2
    toughness = 1

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.GrantKeyword(Keyword.DEATHTOUCH, creature)
        description = "{1}{B}: Target creature you control gains deathtouch until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "103"
        artist = "Izzy"
        flavorText = "\"We wield death and darkness, powers that make lesser mages tremble in fear.\"\n—Onyx creed"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eabd38e6-1e59-42d2-bd1a-555c77cf6747.jpg"
    }
}
