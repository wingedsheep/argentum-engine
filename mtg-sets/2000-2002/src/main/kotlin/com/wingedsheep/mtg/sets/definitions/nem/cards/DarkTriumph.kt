package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DarkTriumph = card("Dark Triumph") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "If you control a Swamp, you may sacrifice a creature rather than pay this spell's mana cost.\n" +
        "Creatures you control get +2/+0 until end of turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.SacrificePermanent(GameObjectFilter.Creature)
        ),
        condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype(Subtype.SWAMP))
    )

    spell {
        effect = Patterns.Group.modifyStatsForAll(2, 0, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "55"
        artist = "Adam Rex"
        flavorText = "All that's left is the coronation."
        imageUri = "https://cards.scryfall.io/normal/front/7/9/794657cd-b292-41d7-a4a6-3f3dd20dc07a.jpg?1783945830"
    }
}
