package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Frenzy Sliver
 * {1}{B}
 * Creature — Sliver
 * 1/1
 *
 * All Sliver creatures have frenzy 1. (Whenever a Sliver attacks and isn't blocked, it gets
 * +1/+0 until end of turn.)
 *
 * Frenzy has no keyword of its own here; it is its reminder text, granted to every Sliver creature
 * (any controller's) as a triggered ability. Each Frenzy Sliver grants a separate instance, so two
 * of them give an unblocked Sliver +2/+0.
 */
val FrenzySliver = card("Frenzy Sliver") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Sliver"
    power = 1
    toughness = 1
    oracleText = "All Sliver creatures have frenzy 1. (Whenever a Sliver attacks and isn't blocked, " +
        "it gets +1/+0 until end of turn.)"

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.attacksAndIsntBlocked()
                effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
            },
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "85"
        artist = "Glen Angus"
        flavorText = "The Arturan conjurers took the strange, alien fossil and patterned their own " +
            "twisted creations in its image."
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d796119a-f1eb-4de9-a9ca-d322017e9c5e.jpg?1783943110"
        ruling("2013-07-01", "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some abilities, like flying, having more than one instance of the ability doesn't provide any additional benefit.")
        ruling("2013-07-01", "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures.")
        ruling("2013-04-15", "An ability that triggers when something \"attacks and isn't blocked\" triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
