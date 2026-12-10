package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Brighthearth Banneret
 * {1}{R}
 * Creature — Elemental Warrior
 * 1/1
 *
 * Elemental spells and Warrior spells you cast cost {1} less to cast.
 * Reinforce 1—{1}{R} ({1}{R}, Discard this card: Put a +1/+1 counter on target creature.)
 *
 * Reinforce is a hand-zone activated ability with a discard-self + mana cost — the same
 * shape Fowl Strike (MH3) uses.
 */
val BrighthearthBanneret = card("Brighthearth Banneret") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Warrior"
    power = 1
    toughness = 1
    oracleText = "Elemental spells and Warrior spells you cast cost {1} less to cast.\n" +
        "Reinforce 1—{1}{R} ({1}{R}, Discard this card: Put a +1/+1 counter on target creature.)"

    staticAbility {
        // A spell qualifies if it has EITHER subtype — an OR over the two subtypes.
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(
                GameObjectFilter.Any.withAnySubtype("Elemental", "Warrior")
            ),
            modification = CostModification.ReduceGeneric(1),
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.DiscardSelf)
        activateFromZone = Zone.HAND
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
        description = "Reinforce 1—{1}{R}: Put a +1/+1 counter on target creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88"
        artist = "Ralph Horsley"
        flavorText = "The banner symbolizes the goodwill of the Brighthearth. Their emissaries bring the mastery of fire to other races."
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb44df5b-6c89-46ae-b068-5056b8c4c189.jpg?1783942787"
    }
}
