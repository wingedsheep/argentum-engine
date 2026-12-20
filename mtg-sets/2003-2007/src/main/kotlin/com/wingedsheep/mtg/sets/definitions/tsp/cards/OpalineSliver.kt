package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Opaline Sliver
 * {1}{W}{U}
 * Creature — Sliver
 * 2/2
 * All Slivers have "Whenever this permanent becomes the target of a spell an opponent controls, you
 * may draw a card."
 *
 * "All Slivers" is every Sliver permanent, whoever controls it. "You" and "an opponent" are read from
 * the targeted Sliver's controller, so an opponent's Sliver draws for them when you target it.
 */
val OpalineSliver = card("Opaline Sliver") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "All Slivers have \"Whenever this permanent becomes the target of a spell an opponent controls, you may draw a card.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.becomesTarget(byOpponent = true, spellsOnly = true)
                effect = Effects.May(Effects.DrawCards(1))
            },
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "244"
        artist = "Dave Dorman"
        flavorText = "\"When struck, its hide shimmers through sequences of color—a signaling language I am eager to unravel.\"\n—Rukarumel, field journal"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75af1cc6-cb40-48c8-818b-91e64bdbe691.jpg?1783943201"
        ruling(
            "2013-07-01",
            "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some abilities, like flying, having more than one instance of the ability doesn't provide any additional benefit."
        )
        ruling(
            "2013-07-01",
            "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures."
        )
    }
}
