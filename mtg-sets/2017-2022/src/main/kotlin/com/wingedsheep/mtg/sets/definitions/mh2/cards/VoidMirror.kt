package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val VoidMirror = card("Void Mirror") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever a player casts a spell, if no colored mana was spent to cast it, counter that spell."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.colorsSpentOnTriggeringSpell(), ComparisonOperator.EQ, 0)
        effect = Effects.CounterTriggeringSpell()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "242"
        artist = "Colin Boyer"
        flavorText = "\"A mirror does more than reflect reality—it shapes it.\"\n—Niko Aris"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f906219-7a6a-427b-93c4-4d958cbd171c.jpg?1783926799"
    }
}
