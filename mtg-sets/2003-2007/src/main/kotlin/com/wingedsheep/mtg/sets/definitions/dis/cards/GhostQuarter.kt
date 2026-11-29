package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Ghost Quarter
 * Land
 * {T}: Add {C}.
 * {T}, Sacrifice this land: Destroy target land. Its controller may search their library for a
 * basic land card, put it onto the battlefield, then shuffle.
 *
 * The Demolition Field shape without the second fetch: [Player.ControllerOf] reads the target's
 * controller after the destroy, so the search still happens when the land survives (indestructible,
 * regenerated), and an illegal target fizzles the whole ability (including targeting itself, since
 * it was sacrificed as a cost).
 */
val GhostQuarter = card("Ghost Quarter") {
    manaCost = ""
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{T}, Sacrifice this land: Destroy target land. Its controller may search their library " +
        "for a basic land card, put it onto the battlefield, then shuffle."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val land = target(TargetFilter.Land)
        effect = Effects.Destroy(land) then
            Effects.ForEachPlayer(
                Player.ControllerOf("the destroyed land"),
                listOf(
                    Effects.May(
                        Patterns.Library.searchLibrary(
                            filter = GameObjectFilter.BasicLand,
                            count = 1,
                            destination = SearchDestination.BATTLEFIELD
                        )
                    )
                )
            )
        description = "{T}, Sacrifice this land: Destroy target land. Its controller may search " +
            "their library for a basic land card, put it onto the battlefield, then shuffle."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "173"
        artist = "Heather Hudson"
        flavorText = "Where wasted life cries out to be reborn."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/893eb7e4-5d8d-477b-aaa7-fb85ef2a54fc.jpg?1783943377"
        ruling(
            "2013-07-01",
            "The target land's controller gets to search for a basic land card even if that land " +
                "wasn't destroyed by Ghost Quarter's ability. This may happen because the land has " +
                "indestructible or because it was regenerated."
        )
        ruling(
            "2011-09-22",
            "If the targeted land is an illegal target by the time Ghost Quarter's ability resolves, " +
                "it won't resolve and none of its effects will happen. The land's controller won't " +
                "get to search for a basic land card."
        )
        ruling(
            "2006-05-01",
            "If you target Ghost Quarter with its own ability, the ability won't resolve because its " +
                "target is no longer on the battlefield. You won't get to search for a land card."
        )
    }
}
