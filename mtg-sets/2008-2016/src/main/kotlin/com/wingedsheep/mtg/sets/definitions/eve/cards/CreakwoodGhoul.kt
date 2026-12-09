package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Creakwood Ghoul
 * {4}{B}
 * Creature — Plant Zombie
 * 3/3
 * {B/G}{B/G}: Exile target card from a graveyard. You gain 1 life.
 */
val CreakwoodGhoul = card("Creakwood Ghoul") {
    manaCost = "{4}{B}"
    colorIdentity = "BG"
    typeLine = "Creature — Plant Zombie"
    power = 3
    toughness = 3
    oracleText = "{B/G}{B/G}: Exile target card from a graveyard. You gain 1 life."

    activatedAbility {
        cost = Costs.Mana("{B/G}{B/G}")
        val exiled = target(TargetFilter.CardInGraveyard)
        effect = Effects.Move(exiled, Zone.EXILE) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Thomas M. Baxa"
        flavorText = "Some eat the living. Some eat the dead. It eats the past."
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d4e94d3-0df5-4d2b-a5d9-178fe1350ceb.jpg"
    }
}
