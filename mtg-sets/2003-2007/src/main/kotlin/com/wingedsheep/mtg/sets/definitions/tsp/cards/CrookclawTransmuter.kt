package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Crookclaw Transmuter — Time Spiral #55
 * {3}{U}
 * Creature — Bird Wizard
 * 3/1
 * Flash
 * Flying
 * When this creature enters, switch target creature's power and toughness until end of turn.
 *
 * The entry trigger targets any creature, the Transmuter itself included. Flashed in after damage,
 * the switch can turn marked nonlethal damage lethal (see rulings).
 */
val CrookclawTransmuter = card("Crookclaw Transmuter") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird Wizard"
    power = 3
    toughness = 1
    oracleText = "Flash\n" +
        "Flying\n" +
        "When this creature enters, switch target creature's power and toughness until end of turn."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.Creature)
        effect = Effects.SwitchPowerToughness(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2266726-1832-4b7b-92e1-9bb0c43b7d5d.jpg?1783943245"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
    }
}
