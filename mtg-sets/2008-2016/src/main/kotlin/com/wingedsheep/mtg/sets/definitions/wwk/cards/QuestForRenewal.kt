package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapFilteredDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quest for Renewal
 * {1}{G}
 * Enchantment
 *
 * Whenever a creature you control becomes tapped, you may put a quest counter on this enchantment.
 * As long as there are four or more quest counters on this enchantment, untap all creatures you
 * control during each other player's untap step.
 */
val QuestForRenewal = card("Quest for Renewal") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control becomes tapped, you may put a quest counter on this enchantment.\n" +
        "As long as there are four or more quest counters on this enchantment, untap all creatures you control " +
        "during each other player's untap step."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).becomesTapped()
        optional = true
        effect = Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self)
    }

    staticAbility {
        condition = Conditions.SourceCounterCountAtLeast(CounterType.QUEST, 4)
        ability = UntapFilteredDuringOtherUntapSteps(filter = Filters.Creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "Tomasz Jedruszek"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41b7ad82-1115-4f80-886a-3f59f568423f.jpg?1783942043"
    }
}
