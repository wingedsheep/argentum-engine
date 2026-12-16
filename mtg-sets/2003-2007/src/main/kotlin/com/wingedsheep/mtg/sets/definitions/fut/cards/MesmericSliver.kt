package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Mesmeric Sliver
 * {3}{U}
 * Creature — Sliver
 * 2/2
 *
 * All Slivers have "When this permanent enters, you may fateseal 1." (To fateseal 1, its
 * controller looks at the top card of an opponent's library, then they may put that card on the
 * bottom of that library.)
 *
 * "All Slivers" is every Sliver permanent, any controller's (Dormant Sliver's shape). The granted
 * trigger's controller is the entering Sliver's controller, so it is *they* who choose an opponent
 * of theirs and fateseal — not necessarily Mesmeric Sliver's controller.
 */
val MesmericSliver = card("Mesmeric Sliver") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "All Slivers have \"When this permanent enters, you may fateseal 1.\" " +
        "(To fateseal 1, its controller looks at the top card of an opponent's library, then they " +
        "may put that card on the bottom of that library.)"

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.enters()
                effect = Effects.May(Patterns.Library.fateseal(1))
            },
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Michael Bruinsma"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8bf083e-d0ec-4df9-a17a-8a28ad13d594.jpg?1783943118"
        ruling("2007-05-01", "This ability triggers when Mesmeric Sliver itself enters.")
        ruling("2013-07-01", "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some abilities, like flying, having more than one instance of the ability doesn't provide any additional benefit.")
        ruling("2013-07-01", "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures.")
    }
}
