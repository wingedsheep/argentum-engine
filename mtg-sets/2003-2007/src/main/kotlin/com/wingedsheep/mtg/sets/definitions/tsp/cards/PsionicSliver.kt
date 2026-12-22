package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Psionic Sliver
 * {4}{U}
 * Creature — Sliver
 * 2/2
 * All Sliver creatures have "{T}: This creature deals 2 damage to any target and 3 damage to itself."
 *
 * Both halves are one damage event from the Sliver that was tapped: a Sliver that targets itself is
 * dealt 5 damage at once, and one with lifelink gains its controller 5 life in one gain.
 */
val PsionicSliver = card("Psionic Sliver") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "All Sliver creatures have \"{T}: This creature deals 2 damage to any target and 3 damage to itself.\""

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val victim = target(Targets.Any)
                effect = Effects.DealDamage(2, victim) then Effects.DealDamage(3, EffectTarget.Self)
            },
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Wayne England"
        flavorText = "They evolved the ability to concentrate their neural activity into a single pulse, causing a disruptive but usually suicidal blast of psionic energy."
        imageUri = "https://cards.scryfall.io/normal/front/2/5/2559ca03-4442-47c5-bd6e-84e71cfa6ca5.jpg?1783943242"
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
