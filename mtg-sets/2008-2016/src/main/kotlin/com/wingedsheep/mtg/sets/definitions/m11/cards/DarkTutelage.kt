package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dark Tutelage
 * {2}{B}
 * Enchantment
 *
 * At the beginning of your upkeep, reveal the top card of your library and put
 * that card into your hand. You lose life equal to its mana value.
 *
 * Canonical printing lives here (Magic 2011, 2010 — earliest real printing).
 */
val DarkTutelage = card("Dark Tutelage") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, reveal the top card of your library and put that card into your hand. You lose life equal to its mana value."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val revealed = gather(CardSource.TopOfLibrary(1, Player.You))
            toHand(revealed, revealed = true)
            run(Effects.LoseLife(
                DynamicAmounts.manaValueOf(revealed),
                EffectTarget.Controller
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "James Ryman"
        flavorText = "\"It is a rough road that leads to the heights of greatness.\"\n" +
            "—Seneca, *Epistles*, trans. Gummere"
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ec3dd9f-3969-4fd7-97f7-e9868eb19a64.jpg?1783941817"
    }
}
