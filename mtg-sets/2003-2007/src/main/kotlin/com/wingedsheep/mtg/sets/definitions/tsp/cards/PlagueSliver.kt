package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Step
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
 * Plague Sliver
 * {2}{B}{B}
 * Creature — Sliver
 * 5/5
 * All Slivers have "At the beginning of your upkeep, this permanent deals 1 damage to you."
 *
 * "All Slivers" is every Sliver permanent, whoever controls it. Each one triggers on its own
 * controller's upkeep and is itself the source of the damage dealt to that player.
 */
val PlagueSliver = card("Plague Sliver") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Sliver"
    power = 5
    toughness = 5
    oracleText = "All Slivers have \"At the beginning of your upkeep, this permanent deals 1 damage to you.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.you.beginningOf(Step.UPKEEP)
                effect = Effects.DealDamage(1, EffectTarget.Controller, damageSource = EffectTarget.Self)
            },
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Dave Allsop"
        flavorText = "A sliver shares everything with its hive—even its afflictions."
        imageUri = "https://cards.scryfall.io/normal/front/7/0/703d491e-b25f-44fa-8b76-b955a4e75ba5.jpg?1783943230"
        ruling(
            "2006-09-25",
            "Each Sliver deals damage to its controller (not to Plague Sliver's controller)."
        )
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
