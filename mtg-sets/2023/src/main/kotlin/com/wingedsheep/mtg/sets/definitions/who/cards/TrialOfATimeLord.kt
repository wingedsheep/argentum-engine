package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TrialOfATimeLord = card("Trial of a Time Lord") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after IV.)\n" +
        "I, II, III — Exile target nontoken creature an opponent controls until this Saga leaves the " +
        "battlefield.\n" +
        "IV — Starting with you, each player votes for innocent or guilty. If guilty gets more votes, the " +
        "owner of each card exiled with this Saga puts that card on the bottom of their library."

    sagaChapter(1) {
        val t = target(TargetFilter(GameObjectFilter.Creature.opponentControls().nontoken()))
        effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
    }

    sagaChapter(2) {
        val t = target(TargetFilter(GameObjectFilter.Creature.opponentControls().nontoken()))
        effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
    }

    sagaChapter(3) {
        val t = target(TargetFilter(GameObjectFilter.Creature.opponentControls().nontoken()))
        effect = Effects.MoveUntilSourceLeaves(t, Zone.EXILE)
    }

    sagaChapter(4) {
        effect = Effects.Pipeline {
            val (innocent, guilty) = vote("Innocent", "Guilty")
            ifThen(Conditions.CompareAmounts(guilty.amount, ComparisonOperator.GT, innocent.amount)) {
                val cards = gather(CardSource.FromLinkedExile())
                toLibraryBottom(cards)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Audrey Benjaminsen"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52b68ed3-0d26-4334-8d0c-2d28ced8ee4c.jpg?1783914675"
        ruling("2023-10-13", "The cards that didn't get put on the bottom of their owners' libraries will return to the battlefield as Trial of a Time Lord leaves the battlefield.")
    }
}
