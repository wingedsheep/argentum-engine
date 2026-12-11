package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Cream of the Crop
 * {1}{G}
 * Enchantment
 *
 * Whenever a creature you control enters, you may look at the top X cards of your library, where X
 * is that creature's power. If you do, put one of those cards on top of your library and the rest
 * on the bottom of your library in any order.
 *
 * X reads the entering creature's power as the ability resolves, falling back to last-known
 * information if it has left the battlefield. With 0 power nothing is looked at; with 1 power the
 * single card is forced back on top.
 */
val CreamOfTheCrop = card("Cream of the Crop") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control enters, you may look at the top X cards of your library, " +
        "where X is that creature's power. If you do, put one of those cards on top of your library and " +
        "the rest on the bottom of your library in any order."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        optional = true
        effect = Effects.Pipeline {
            val looked = gather(
                CardSource.TopOfLibrary(
                    count = DynamicAmounts.powerOf(EffectTarget.TriggeringEntity),
                    player = Player.You
                )
            )
            val split = chooseExactlySplit(
                count = 1,
                from = looked,
                prompt = "Put one card on top of your library",
                selectedLabel = "Put on top of library",
                remainderLabel = "Put on the bottom in any order"
            )
            toLibraryTop(split.selected)
            toLibraryBottom(split.remainder, order = CardOrder.ControllerChooses)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Howard Lyon"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/030b0a9d-d0cf-4f3a-97b3-3e1d59226ee6.jpg?1783942781"
        ruling("2008-04-01", "If the creature has 0 power, this ability has no effect.")
        ruling(
            "2008-04-01",
            "The creature's power is checked as this ability resolves. If the creature has left the " +
                "battlefield, use its last known information."
        )
        ruling(
            "2008-04-01",
            "If the creature has 1 power, this ability lets you look at the top card of your library, then " +
                "you'll have to leave it there."
        )
    }
}
