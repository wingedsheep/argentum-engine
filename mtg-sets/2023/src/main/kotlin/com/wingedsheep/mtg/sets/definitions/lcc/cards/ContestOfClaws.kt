package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val ContestOfClaws = card("Contest of Claws") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Target creature you control deals damage equal to its power to another target creature. If excess " +
        "damage was dealt this way, discover X, where X is that excess damage. (Exile cards from the top " +
        "of your library until you exile a nonland card with that mana value or less. Cast it without " +
        "paying its mana cost or put it into your hand. Put the rest on the bottom in a random order.)"

    spell {
        val source = target(TargetFilter.CreatureYouControl)
        val victim = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.Pipeline {
            val excess = runStoringNumber {
                Effects.DealDamage(DynamicAmounts.powerOf(source), victim, damageSource = source, excessDamageVariable = it)
            }
            run(Effects.If(
                Conditions.CompareAmounts(excess.amount, ComparisonOperator.GT, 0),
                Effects.Discover(excess.amount)
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Cristi Balanescu"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6679e01-acd1-460a-a4c6-096059510288.jpg?1783913932"
        ruling("2023-11-10", "Some spells and abilities that cause you to discover may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve and you won't discover.")
        ruling("2023-11-10", "If the discovered card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-11-10", "The mana value of a split card is determined by the combined mana cost of its two halves. If discover allows you to cast a split card, you may cast either half (as long as its mana value is less than or equal to the effect's discover value) but not both halves.")
        ruling("2023-11-10", "Excess damage has been dealt to a creature if the damage dealt to it is greater than lethal damage. Usually, this means damage greater than its toughness, although damage already marked on the creature is taken into account.")
        ruling("2023-11-10", "If you can't cast the discovered card (perhaps because there are no legal targets for the spell), you'll put it into your hand.")
        ruling("2023-11-10", "When you discover, you must exile cards. The only optional part of the ability is whether you cast the exiled card or put it into your hand.")
        ruling("2023-11-10", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
        ruling("2023-11-10", "You exile the cards face up. All players will be able to see them.")
        ruling("2023-11-10", "If you cast a spell \"without paying its mana cost\", you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the spell has any mandatory additional costs, you must pay those to cast it.")
        ruling("2023-11-10", "If you discover an adventurer card, split card, or modal double-faced card, you might be able to cast that card with either set of characteristics depending on the effect's discover value. For example, if you discover 4 and reveal Galvanic Giant (an adventurer card from Wilds of Eldraine with a mana value of 4), you could cast Galvanic Giant, but not Storm Reading (its Adventure, which has a mana value of 7). If you discover 7 and reveal Galvanic Giant, you could cast either Galvanic Giant or Storm Reading.")
    }
}
