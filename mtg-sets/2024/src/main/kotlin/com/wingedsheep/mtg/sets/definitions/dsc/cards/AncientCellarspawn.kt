package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val AncientCellarspawn = card("Ancient Cellarspawn") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment Creature — Horror"
    power = 3
    toughness = 3
    oracleText = "Each spell you cast that's a Demon, Horror, or Nightmare costs {1} less to cast.\n" +
        "Whenever you cast a spell, if the amount of mana spent to cast it was less than its mana value, " +
        "target opponent loses life equal to the difference."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withAnySubtype("Demon", "Horror", "Nightmare")),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    val discount = DynamicAmounts.triggeringSpellManaValue() - DynamicAmounts.manaSpentOnTriggeringSpell()

    triggeredAbility {
        trigger = Triggers.you.casts()
        interveningIf = Conditions.CompareAmounts(discount, ComparisonOperator.GT, 0)
        val t = target(Targets.Opponent)
        effect = Effects.LoseLife(discount, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Alexandre Honoré"
        flavorText = "Where it treads, plants wither. Where it breathes, poison spreads."
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27e2477d-4f04-408d-8c39-8a886ac81f44.jpg?1783909661"
        ruling("2024-09-20", "If the spell is no longer on the stack when Ancient Cellarspawn's last ability resolves, use its mana value as it last existed on the stack.")
        ruling("2024-09-20", "Ancient Cellarspawn's last ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
        ruling("2024-09-20", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-09-20", "For spells with {X} in their mana costs, use the value chosen for X to determine the spell's mana value.")
    }
}
