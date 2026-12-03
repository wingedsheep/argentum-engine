package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Solitude = card("Solitude") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elemental Incarnation"
    power = 3
    toughness = 2
    oracleText = "Flash\nLifelink\nWhen this creature enters, exile up to one other target creature. That " +
        "creature's controller gains life equal to its power.\nEvoke—Exile a white card from your hand."

    keywords(Keyword.FLASH, Keyword.LIFELINK)
    keywordAbility(
        KeywordAbility.Evoke(
            cost = ManaCost.ZERO,
            additionalCost = Costs.additional.ExileCards(
                count = 1,
                filter = GameObjectFilter.Any.withColor(Color.WHITE),
                fromZone = CostZone.HAND,
            ),
        )
    )

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.Creature.other(), optional = true)
        effect = Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Creature, creature),
            Effects.GainLife(DynamicAmounts.powerOf(creature), EffectTarget.TargetController) then
                Effects.Exile(creature),
        )
        description = "When this creature enters, exile up to one other target creature. That creature's " +
            "controller gains life equal to its power."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "32"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/4/7/47a6234f-309f-4e03-9263-66da48b57153.jpg?1783926885"
        ruling("2021-06-18", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an evoke cost), add any cost increases, then apply any cost reductions. The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
        ruling("2021-06-18", "If you pay the evoke cost, you can have the creature's own triggered ability resolve before the evoke triggered ability. You can cast spells after that ability resolves but before you have to sacrifice the creature.")
    }
}
