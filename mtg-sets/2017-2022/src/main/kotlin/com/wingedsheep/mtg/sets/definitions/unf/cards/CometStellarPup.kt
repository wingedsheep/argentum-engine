package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CometStellarPup = card("Comet, Stellar Pup") {
    startingLoyalty = 5
    manaCost = "{2}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Legendary Planeswalker — Comet"
    oracleText = "0: Roll a six-sided die.\n" +
        "1 or 2 — [+2], then create two 1/1 green Squirrel creature tokens. They gain haste until end of turn.\n" +
        "3 — [−1], then return a card with mana value 2 or less from your graveyard to your hand.\n" +
        "4 or 5 — Comet deals damage equal to the number of loyalty counters on him to a creature or player, then [−2].\n" +
        "6 — [+1], and you may activate Comet's loyalty ability two more times this turn."

    val instructions = oracleText
    loyaltyAbility(0) {
        description = instructions
        effect = Effects.Pipeline {
            val roll = rollDiceResult()
            fun rolled(low: Int, high: Int = low) = Conditions.All(
                Conditions.CompareAmounts(roll.amount, ComparisonOperator.GTE, low),
                Conditions.CompareAmounts(roll.amount, ComparisonOperator.LTE, high)
            )
            ifThen(rolled(1, 2)) {
                run(Effects.AddCounters(CounterType.LOYALTY, 2, EffectTarget.Self))
                run(Effects.CreateToken(
                    power = 1, toughness = 1, count = 2,
                    colors = setOf(Color.GREEN), creatureTypes = setOf("Squirrel")
                ))
                run(Effects.ForEachInCollection(
                    CollectionSlot.CreatedTokens, Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)
                ))
            }
            ifThen(rolled(3)) {
                run(Effects.RemoveCounters(CounterType.LOYALTY, 1, EffectTarget.Self))
                val cards = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Any.manaValueAtMost(2))
                toHand(chooseExactly(1, cards, prompt = "Return a card with mana value 2 or less"))
            }
            ifThen(rolled(4, 5)) {
                val recipient = selectTarget(Targets.CreatureOrPlayer, nonTargeting = true)
                run(Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.LOYALTY), recipient.asTarget))
                run(Effects.RemoveCounters(CounterType.LOYALTY, 2, EffectTarget.Self))
            }
            ifThen(rolled(6)) {
                run(Effects.AddCounters(CounterType.LOYALTY, 1, EffectTarget.Self))
                run(Effects.AdditionalUsesOfThisLoyaltyAbility(2))
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "166"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a76fa8d4-923d-4afc-ba47-ba10fc0fe46e.jpg?1789040645"
        ruling("2022-10-07", "Each + loyalty symbol in Comet's abilities means to put the indicated number of loyalty counters on him. Each – loyalty symbol in Comet's abilities means to remove the indicated number of loyalty counters from him. The only difference is Comet uses these symbols in the effects of his abilities rather than the costs. Good boy, Comet.")
        ruling("2022-10-07", "In some unusual cases, Comet may gain loyalty abilities other than the one he normally has. In those cases, the effect of rolling a 6 applies only to his normal ability.")
        ruling("2022-10-07", "If you roll a 3 but there aren't any cards with mana value 2 or less in your graveyard, you'll just remove one loyalty counter from Comet. Sorry, boy.")
        ruling("2022-10-07", "None of Comet's abilities require a target. All choices for cards, creatures, or players are made as the abilities resolve.")
        ruling("2022-10-07", "If you roll a 4 or 5 while Comet has one loyalty counter on him, Comet will deal 1 damage to a creature or player and then that loyalty counter will be removed. Comet will then go live on a farm, where he'll be very happy but will miss you terribly.")
    }
}
