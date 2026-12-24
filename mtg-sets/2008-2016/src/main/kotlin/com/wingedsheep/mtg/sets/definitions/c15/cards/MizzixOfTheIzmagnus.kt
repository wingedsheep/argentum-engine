package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MizzixOfTheIzmagnus = card("Mizzix of the Izmagnus") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Goblin Wizard"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast an instant or sorcery spell with mana value greater than the number of " +
        "experience counters you have, you get an experience counter.\n" +
        "Instant and sorcery spells you cast cost {1} less to cast for each experience counter you have."

    val experience = DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.triggeringSpellManaValue(),
            ComparisonOperator.GT,
            experience,
        )
        effect = Effects.AddCounters(CounterType.EXPERIENCE, 1, EffectTarget.Controller)
    }

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.InstantOrSorcery),
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(experience)),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "50"
        artist = "Cliff Childs"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0ea2c3a-c36d-44e8-bc46-5361f5f9d0e7.jpg?1783938107"
        ruling("2015-11-04", "If there are additional costs to cast a spell, or if the cost to cast a spell is increased by an effect (such as the one created by Thalia, Guardian of Thraben's ability), apply those increases before applying cost reductions.")
        ruling("2015-11-04", "Experience counters are the second kind of counters a player can have, joining poison.")
        ruling("2015-11-04", "If an instant or sorcery spell you cast has {X} in its mana cost, you choose the value of X before calculating the spell's total cost. For example, if that spell's mana cost is {X}{R} and you have one experience counter, you could choose 5 as the value of X and pay {4}{R} to cast the spell.")
        ruling("2015-11-04", "All experience counters are identical, no matter how you got them. For example, the last ability will count experience counters that you got from the first ability, from another ability, from proliferating, and so on.")
        ruling("2015-11-04", "You finish casting a spell, including paying its costs, before Mizzix's first ability triggers. The ability that gives you the experience counter will resolve before the spell that caused it to trigger.")
        ruling("2015-11-04", "Mizzix's last ability doesn't change the mana cost or mana value of any spell. It changes only the total cost you pay.")
        ruling("2015-11-04", "Each game pack includes a card labeled \"Experience\" with the suggestion \"Place your experience counters here.\" This card isn't required for play. It's simply a convenient spot to put your experience counters, which can be represented with dice, glass beads, or other small items.")
        ruling("2015-11-04", "Mizzix's last ability can't reduce the amount of colored mana you pay for a spell. It reduces only the generic component of that cost.")
        ruling("2015-11-04", "The cost reduction can apply to alternative costs such as flashback costs.")
    }
}
