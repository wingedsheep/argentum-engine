package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ChakraMeditation = card("Chakra Meditation") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, return up to one target instant or sorcery card from your graveyard " +
        "to your hand.\n" +
        "Whenever you cast an instant or sorcery spell, draw a card. Then discard a card unless there are " +
        "three or more Lesson cards in your graveyard."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.InstantOrSorceryInYourGraveyard, optional = true)
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.DrawCards(1) then
            Effects.If(
                Conditions.CompareAmounts(
                    DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Any.withSubtype("Lesson")),
                    ComparisonOperator.LT,
                    3
                ),
                Effects.Discard(1)
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Hori Airi"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98392aac-2c1c-4cff-ad14-0e2f51439012.jpg?1783904829"
        ruling("2025-10-02", "Chakra Meditation's second triggered ability will trigger and resolve before the instant or sorcery spell that triggered it. Notably, if you cast a Lesson spell while you have two Lesson cards in your graveyard, you will still have to discard a card to Chakra Meditation's ability because the Lesson you cast is still on the stack.")
    }
}
