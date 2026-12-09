package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

/**
 * Dream Thief
 * {2}{U}
 * Creature — Faerie Rogue
 * 2/1
 * Flying
 * When this creature enters, draw a card if you've cast another blue spell this turn.
 *
 * Not an intervening "if": the check happens at resolution. "Another" drops Dream Thief's own
 * cast record — the permanent keeps the entity id it had as a spell, which is what
 * `excludeSelf` matches against.
 */
val DreamThief = card("Dream Thief") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Rogue"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "When this creature enters, draw a card if you've cast another blue spell this turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.spellsCastThisTurn(
                    filter = GameObjectFilter.Any.withColor(Color.BLUE),
                    excludeSelf = true,
                ),
                ComparisonOperator.GTE,
                1,
            ),
            then = Effects.DrawCards(1),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20"
        artist = "Howard Lyon"
        flavorText = "Awylla's salvaged dreams would finally be put to good use."
        imageUri = "https://cards.scryfall.io/normal/front/8/1/811026ed-1bae-4464-bdfe-dcec76259152.jpg?1783942691"
    }
}
