package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Subterranean Shambler — Time Spiral #178
 * {3}{R}
 * Creature — Elemental
 * 2/3
 * Echo {3}{R}
 * When this creature enters or leaves the battlefield, it deals 1 damage to each creature without flying.
 *
 * "Enters or leaves" is two triggered abilities over Thunder Dragon's sweep
 * ([Patterns.Group.dealDamageToAll] on [GroupFilter.AllCreatures] without flying). Entering, the
 * Shambler is on the battlefield and pings itself too; leaving, it is gone and the sweep only
 * reaches what's left.
 */
val SubterraneanShambler = card("Subterranean Shambler") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 2
    toughness = 3
    oracleText = "Echo {3}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters or leaves the battlefield, it deals 1 damage to each creature without flying."

    echo(ManaCost.parse("{3}{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Group.dealDamageToAll(1, GroupFilter.AllCreatures.withoutKeyword(Keyword.FLYING))
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Patterns.Group.dealDamageToAll(1, GroupFilter.AllCreatures.withoutKeyword(Keyword.FLYING))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "178"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9429ec0-ff23-494d-ab1c-b88f3a0dee1b.jpg?1783943216"
    }
}
