package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Order of Whiteclay
 * {1}{W}{W}
 * Creature — Kithkin Cleric
 * 1/4
 * {1}{W}{W}, {Q}: Return target creature card with mana value 3 or less from your graveyard to the
 * battlefield. ({Q} is the untap symbol.)
 *
 * `{Q}` is [Costs.Untap]: the Order must already be tapped, and summoning sickness gates it like {T}.
 */
val OrderOfWhiteclay = card("Order of Whiteclay") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Cleric"
    power = 1
    toughness = 4
    oracleText = "{1}{W}{W}, {Q}: Return target creature card with mana value 3 or less from your " +
        "graveyard to the battlefield. ({Q} is the untap symbol.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}{W}"), Costs.Untap)
        val t = target(TargetFilter(GameObjectFilter.Creature.ownedByYou().manaValueAtMost(3), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Steven Belledin"
        flavorText = "Made from the clay of burial mounds, the face paint of the priests is a sign of their respect for those whose rest they interrupt."
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06eb5f06-7f9c-4240-bbbb-6c59a49a5f0c.jpg"
    }
}
