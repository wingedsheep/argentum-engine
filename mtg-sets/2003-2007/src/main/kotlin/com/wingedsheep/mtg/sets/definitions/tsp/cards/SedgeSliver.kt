package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sedge Sliver
 * {2}{B}
 * Creature — Sliver
 * 2/2
 * All Sliver creatures have "This creature gets +1/+1 as long as you control a Swamp."
 * All Slivers have "{B}: Regenerate this permanent."
 *
 * Each Sliver creature has the pump as its own ability, so "you" is that Sliver's controller: a
 * Sliver an opponent controls gets +1/+1 while *they* control a Swamp.
 */
val SedgeSliver = card("Sedge Sliver") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "All Sliver creatures have \"This creature gets +1/+1 as long as you control a Swamp.\"\n" +
        "All Slivers have \"{B}: Regenerate this permanent.\" (The next time it would be destroyed this turn, " +
        "instead tap it, remove it from combat, and heal all damage on it.)"

    staticAbility {
        ability = GrantStaticAbility(
            ability = ConditionalStaticAbility(
                ability = ModifyStats(1, 1, Filters.Self),
                condition = Exists(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land.withSubtype("Swamp")),
            ),
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER))
        )
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Mana("{B}")
                effect = Effects.Regenerate(EffectTarget.Self)
            },
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "177"
        artist = "Richard Kane Ferguson"
        flavorText = "Their flesh is as sodden as the fens in which they live, oozing to fill any wound and " +
            "squishing to absorb any blow."
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18dc8d7e-745c-46ba-842c-526f1beb89a7.jpg?1783943216"
        ruling(
            "2021-03-19",
            "Because damage remains marked on a creature until the damage is removed as the turn ends, " +
                "nonlethal damage dealt to a Sliver may become lethal if Sedge Sliver leaves the battlefield during that turn."
        )
        ruling(
            "2013-07-01",
            "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some " +
                "abilities, like flying, having more than one instance of the ability doesn't provide any additional benefit."
        )
        ruling(
            "2013-07-01",
            "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by " +
                "its own ability. Its ability will continue to affect other Sliver creatures."
        )
    }
}
