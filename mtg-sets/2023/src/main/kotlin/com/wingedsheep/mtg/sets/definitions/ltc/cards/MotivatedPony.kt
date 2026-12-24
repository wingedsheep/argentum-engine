package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MotivatedPony = card("Motivated Pony") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Horse"
    power = 3
    toughness = 3
    oracleText = "Trample, haste\n" +
        "Whenever this creature attacks, attacking creatures get +1/+1 until end of turn. If a Food " +
        "entered the battlefield under your control this turn, untap those creatures and they get an " +
        "additional +2/+2 until end of turn."

    keywords(Keyword.TRAMPLE, Keyword.HASTE)

    val attackers = GroupFilter(GameObjectFilter.Creature.attacking())

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Group.modifyStatsForAll(1, 1, attackers) then
            Effects.If(
                Conditions.CompareAmounts(
                    DynamicAmounts.subtypeEnteredUnderControlThisTurn(Subtype.FOOD),
                    ComparisonOperator.GTE, 1
                ),
                Effects.ForEachInGroup(attackers) { Effects.Untap(it) then Effects.ModifyStats(2, 2, it) }
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Claudiu-Antoniu Magherusan"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9be4f8b6-90ef-4c77-ae70-bffae229d243.jpg?1783916026"
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "If an effect refers to a Food, it means any Food artifact, not just a Food artifact token. For example, you can sacrifice Tough Cookie (an Artifact Creature — Food Golem) to activate Maraleaf Rider's ability (an ability with \"Sacrifice a Food\" in its cost).")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
    }
}
