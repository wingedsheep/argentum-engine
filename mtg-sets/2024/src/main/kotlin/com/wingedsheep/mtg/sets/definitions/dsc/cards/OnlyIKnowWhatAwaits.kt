package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val OnlyIKnowWhatAwaits = card("Only I Know What Awaits") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, for each card type among permanents your opponents control, you may put a permanent card of that type from your hand onto the battlefield."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND)
            var remaining = hand
            val types = listOf(
                GameObjectFilter.Artifact, GameObjectFilter.Battle, GameObjectFilter.Creature,
                GameObjectFilter.Enchantment, GameObjectFilter.Land, GameObjectFilter.Planeswalker,
                GameObjectFilter.Kindred and GameObjectFilter.Permanent
            )
            // Make all choices before putting the cards onto the battlefield together.
            for (type in types) {
                val available = DynamicAmounts.conditional(Conditions.OpponentControls(type), 1, 0)
                val pick = chooseUpTo(available, remaining, filter = type, selectedLabel = "Put onto the battlefield")
                remaining = exclude(remaining, pick)
            }
            move(exclude(hand, remaining), CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "350"
        artist = "Samuel Araya"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/624565f0-41c1-4df5-a95e-d3e4a1a29618.jpg?1783909547"
        ruling("2024-09-20", "The card types in Magic include artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Legendary, basic, and snow are supertypes, not card types; Horror and Room are subtypes, not card types. Schemes are not permanents.")
    }
}
