package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * The search is not contingent on the sacrifice (ruling), and "that player" is the creature's
 * controller as it left the battlefield, not its owner. Declining the search skips the shuffle too.
 */
val ArcumDagsson = card("Arcum Dagsson") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Artificer"
    power = 2
    toughness = 2
    oracleText = "{T}: Target artifact creature's controller sacrifices it. That player may search their library " +
        "for a noncreature artifact card, put it onto the battlefield, then shuffle."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        effect = Effects.SacrificeTarget(creature, sacrificedByItsController = true) then
            Effects.ForEachPlayer(
                Player.ControllerOf("the sacrificed creature"),
                Effects.May(
                    Patterns.Library.searchLibrary(
                        filter = GameObjectFilter.Artifact.notCreature(),
                        destination = SearchDestination.BATTLEFIELD,
                    )
                )
            )
        description = "{T}: Target artifact creature's controller sacrifices it. That player may search their " +
            "library for a noncreature artifact card, put it onto the battlefield, then shuffle."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Pete Venters"
        flavorText = "\"Artifice sundered the world. It shall not again wreak such sorrow.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd9d3ce7-53db-4808-88bc-03c120211f81.jpg?1783943364"
        ruling("2020-08-07", "Arcum Dagsson's ability targets an artifact creature, not the player who controls it.")
        ruling("2020-08-07", "If the target artifact creature is an illegal target by the time Arcum's ability tries to resolve, the ability won't resolve. No player searches their library. If the target is legal but not sacrificed (most likely because of an effect such as that of Sigarda, Host of Herons), its controller does search their library for a noncreature artifact card.")
        ruling("2020-08-07", "Any triggered abilities that trigger when the creature is sacrificed will be put onto the stack at the same time as any triggered abilities that trigger when the noncreature artifact enters the battlefield.")
    }
}
