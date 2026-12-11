package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Beacon of Unrest — Fifth Dawn #41
 * {3}{B}{B} · Sorcery
 *
 * Put target artifact or creature card from a graveyard onto the battlefield under your control.
 * Shuffle Beacon of Unrest into its owner's library.
 *
 * The reanimation mirrors Reanimate (any graveyard, under your control); the tail mirrors Beacon of
 * Destruction — `selfShuffleIntoLibrary()` replaces the graveyard destination, and a Beacon whose
 * target became illegal is countered and stays in the graveyard (ruling 2020-08-07).
 */
val BeaconOfUnrest = card("Beacon of Unrest") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Put target artifact or creature card from a graveyard onto the battlefield under your control. " +
        "Shuffle Beacon of Unrest into its owner's library."

    spell {
        val t = target(
            TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature, zone = Zone.GRAVEYARD)
        )
        effect = Effects.Move(
            t,
            Zone.BATTLEFIELD,
            controllerOverride = EffectTarget.Controller,
            fromZone = Zone.GRAVEYARD
        )
        selfShuffleIntoLibrary()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Alan Pollack"
        flavorText = "A vertical scream pierces the night air and echoes doom through the clouds."
        imageUri = "https://cards.scryfall.io/normal/front/2/4/246a0e0c-cf75-46ec-a65b-e6d3d371f28a.jpg?1783944401"
        ruling(
            "2020-08-07",
            "If the target card is an illegal target by the time Beacon of Unrest tries to resolve, the spell " +
                "won't resolve. You won't shuffle it into your library."
        )
    }
}
