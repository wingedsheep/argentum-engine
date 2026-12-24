package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VaziKeenNegotiator = card("Vazi, Keen Negotiator") {
    manaCost = "{2}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Human Advisor"
    power = 3
    toughness = 3
    oracleText = "Haste\n" +
        "{T}: Target opponent creates X Treasure tokens, where X is the number of Treasure tokens you " +
        "created this turn.\n" +
        "Whenever an opponent casts a spell or activates an ability, if mana from a Treasure was spent to " +
        "cast it or activate it, put a +1/+1 counter on target creature, then draw a card."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Opponent)
        effect = Effects.CreatePredefinedToken(
            "Treasure",
            DynamicAmounts.permanentsEnteredUnderControlThisTurn(GameObjectFilter.Artifact.token().withSubtype("Treasure")),
            controller = t
        )
    }

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.anOpponent.casts(requires = setOf(SpellCastPredicate.PaidWithManaFromSubtype(Subtype.TREASURE))),
            Triggers.anOpponent.activatesAbility(paidWithManaFrom = Subtype.TREASURE, includeManaAbilities = true)
        )
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "José Parodi"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/551a6ff5-0f6e-4925-98c7-4d426358e959.jpg?1783923340"
    }
}
