package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

/**
 * "A spell or ability on the stack that targets a permanent matching [targeted]" — the spell half
 * plus the activated/triggered-ability half, Siren Stormtamer's shape.
 */
private fun spellOrAbilityTargeting(targeted: GameObjectFilter): GameObjectFilter {
    val targets = CardPredicate.TargetsMatching(targeted)
    return GameObjectFilter(
        anyOf = listOf(
            GameObjectFilter(cardPredicates = listOf(targets)),
            GameObjectFilter(cardPredicates = listOf(CardPredicate.IsActivatedOrTriggeredAbility, targets)),
        )
    )
}

/**
 * Not of This World — Rise of the Eldrazi #8
 * {7} · Kindred Instant — Eldrazi
 *
 * Counter target spell or ability that targets a permanent you control.
 * This spell costs {7} less to cast if it targets a spell or ability that targets a creature you
 * control with power 7 or greater.
 *
 * The counter is Siren Stormtamer's target (a spell or ability on the stack with a chosen target
 * matching "permanent you control"). The discount is a [CostReductionSource.FixedIfAnyTargetMatches]
 * whose filter is the same stack-object shape narrowed to "creature you control with power 7 or
 * greater" — read against the chosen target's current targets as Not of This World is cast.
 */
val NotOfThisWorld = card("Not of This World") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Kindred Instant — Eldrazi"
    oracleText = "Counter target spell or ability that targets a permanent you control.\n" +
        "This spell costs {7} less to cast if it targets a spell or ability that targets a creature " +
        "you control with power 7 or greater."

    spell {
        target(
            TargetFilter(
                spellOrAbilityTargeting(GameObjectFilter.Permanent.youControl()),
                zone = Zone.STACK,
            )
        )
        effect = Effects.CounterSpellOrAbility()
    }

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.FixedIfAnyTargetMatches(
                    amount = 7,
                    filter = spellOrAbilityTargeting(GameObjectFilter.Creature.youControl().powerAtLeast(7)),
                ),
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "Izzy"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/569e2c39-7a49-4a3b-afe5-1862a7da8026.jpg?1783942013"
        ruling("2010-06-15", "The spell or ability you target with Not of This World may have any number of targets, as long as one of them is a permanent you control.")
        ruling("2010-06-15", "If a spell or ability targets you, but not a permanent you control, you can't cast Not of This World targeting it.")
        ruling("2010-06-15", "Not of This World's second ability checks the current state of the targets of the spell or ability it's targeting to determine whether one of them is a creature you control with power 7 or greater. This check is made as you cast Not of This World, before you activate mana abilities. It doesn't matter what the power of the creature was at the time the targeted spell or ability was cast.")
    }
}
