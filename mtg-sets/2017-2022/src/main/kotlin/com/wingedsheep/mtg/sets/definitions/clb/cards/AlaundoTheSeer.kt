package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AlaundoTheSeer = card("Alaundo the Seer") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Human Shaman"
    power = 3
    toughness = 5
    oracleText = "{T}: Draw a card, then exile a card from your hand and put a number of time counters on it equal " +
        "to its mana value. It gains \"When the last time counter is removed from this card, if it's " +
        "exiled, you may cast it without paying its mana cost. If you cast a creature spell this way, it " +
        "gains haste until end of turn.\" Then remove a time counter from each other card you own in exile."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            run(Effects.DrawCards(1))
            val chosen = chooseExactly(1, gather(Zone.HAND))
            val card = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
            ifThen(whenMatches(card)) {
                run(Effects.AddDynamicCounters(CounterType.TIME, DynamicAmounts.manaValueOf(card.asTarget), card.asTarget))
                run(Effects.GrantTriggeredAbility(TriggeredAbility.create(
                            trigger = Triggers.self.losesCounters(CounterType.TIME, lastRemoved = true),
                            activeZones = setOf(Zone.EXILE),
                            interveningIf = Conditions.SourceInZone(Zone.EXILE),
                            effect = Effects.May(Effects.Pipeline {
                                val card = storeEntity(EffectTarget.Self)
                                val cast = runStoringCollection { key ->
                                    Effects.CastFromCollectionWithoutPayingCost(card, storeCastTo = key)
                                }
                                ifThen(whenMatches(cast, GameObjectFilter.Creature)) { run(Effects.GrantKeyword(Keyword.HASTE, cast.asTarget)) }
                            })
                        ), card.asTarget, Duration.Permanent))
            }
            val others = exclude(gather(Zone.EXILE, Player.You, GameObjectFilter.Any.withCounter(CounterType.TIME)), card)
            run(Effects.ForEachInCollection(others, Effects.RemoveCounters(CounterType.TIME, 1, EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "264"
        artist = "Aurore Folny"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b22c33bb-47fe-4334-9105-00f4b87811bd.jpg?1783922697"
        ruling("2022-06-10", "If you exile a card with a mana value of 0, such as a land card, no time counters will be placed on it. Unless you find a way to put time counters on it in exile, the triggered ability it gains from Alaundo will never trigger.")
        ruling("2022-06-10", "Alaundo's ability is not the same as the suspend ability. However, if you exile a card with suspend this way, the suspend ability will also cause you to remove time counters from it.")
        ruling("2022-06-10", "Alaundo's ability will remove time counters from all cards you own in exile, even ones that were put there another way, such as with the suspend ability.")
    }
}
