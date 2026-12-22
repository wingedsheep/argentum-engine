package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.CounterType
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
 * Fungus Sliver
 * {3}{G}
 * Creature — Fungus Sliver
 * 2/2
 * All Sliver creatures have "Whenever this creature is dealt damage, put a +1/+1 counter on it."
 * (It must survive the damage to get the counter.)
 *
 * Fungusaur's trigger granted to every Sliver creature, whoever controls it. Simultaneous damage
 * from several sources is one event, so one counter; each Fungus Sliver grants its own instance.
 */
val FungusSliver = card("Fungus Sliver") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Fungus Sliver"
    power = 2
    toughness = 2
    oracleText = "All Sliver creatures have \"Whenever this creature is dealt damage, put a +1/+1 " +
        "counter on it.\" (It must survive the damage to get the counter.)"

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.isDealtDamage()
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
            },
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "195"
        artist = "Daniel Gelon"
        flavorText = "\"When a sliver of this breed enters the hive, the others claw each other in frenzied fits, thereby ensuring their rapid growth.\"\n—Rukarumel, field journal"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4c0486a-288d-443a-bb07-62dc1dddaed7.jpg?1783943212"
        ruling(
            "2021-03-19",
            "If multiple sources deal damage to a Sliver at the same time and that Sliver survives the damage, it gets only one +1/+1 counter despite its impressive efforts."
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
