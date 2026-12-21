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
 * Vampiric Sliver
 * {3}{B}
 * Creature — Sliver
 * 3/3
 * All Sliver creatures have "Whenever a creature dealt damage by this creature this turn dies, put
 * a +1/+1 counter on this creature."
 *
 * Sengir Vampire's trigger granted to every Sliver creature, whoever controls it. The dies trigger
 * looks back in time (CR 603.10a), so a Vampiric Sliver dying alongside a creature another Sliver
 * damaged still grants that Sliver the ability (2006-09-25 ruling).
 */
val VampiricSliver = card("Vampiric Sliver") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Sliver"
    power = 3
    toughness = 3
    oracleText = "All Sliver creatures have \"Whenever a creature dealt damage by this creature this " +
        "turn dies, put a +1/+1 counter on this creature.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.damagedCreatureDies()
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
            },
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "140"
        artist = "Thomas M. Baxa"
        flavorText = "They draw upon the strength of their hive and of their victims."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28c56db1-bb2d-4383-90aa-72d00fe476b2.jpg?1783943225"
        ruling(
            "2006-09-25",
            "If a Sliver has this ability when it deals damage, but not when the damaged creature is put into a graveyard, nothing happens."
        )
        ruling(
            "2006-09-25",
            "If a Sliver doesn't have this ability when it deals damage, but does have it when the damaged creature is put into a graveyard, the ability will trigger."
        )
        ruling(
            "2006-09-25",
            "If Vampiric Sliver is put into a graveyard from the battlefield at the same time as a creature dealt damage by another Sliver, the Vampiric Sliver's ability will trigger for the other Sliver. That Sliver will get a +1/+1 counter."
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
