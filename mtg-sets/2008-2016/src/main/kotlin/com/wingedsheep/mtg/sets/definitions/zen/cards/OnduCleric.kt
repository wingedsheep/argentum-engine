package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Ondu Cleric
 * {1}{W}
 * Creature — Kor Cleric Ally
 * 1/1
 *
 * Whenever this creature or another Ally you control enters, you may gain life equal to the number of Allies you control.
 *
 * Rally (ability word): an ANY-bound enters trigger over Allies you control. "The number of Allies
 * you control" is counted on resolution and counts Ally permanents.
 */
val OnduCleric = card("Ondu Cleric") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Cleric Ally"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature or another Ally you control enters, you may gain life equal to the number of Allies you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        effect = Effects.GainLife(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Ally")).count(),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Jim Murray"
        flavorText = "A cleric's true balm is the confidence he inspires in his compatriots."
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ced43447-fefc-482a-b8fa-33b9616aa532.jpg?1783942169"
    }
}
