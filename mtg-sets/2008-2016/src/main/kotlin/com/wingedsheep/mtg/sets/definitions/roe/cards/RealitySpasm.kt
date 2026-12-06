package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Reality Spasm
 * {X}{U}{U}
 * Instant
 * Choose one —
 * • Tap X target permanents.
 * • Untap X target permanents.
 *
 * Each mode takes exactly X targets (`exactly = xValue`, the Gridlock / Candelabra of Tawnos
 * shape) — the mode is chosen as the spell is cast, so the per-mode target count is read off the
 * announced X. Any permanent is a legal target whether it's tapped or untapped (2010-06-15 ruling).
 */
val RealitySpasm = card("Reality Spasm") {
    manaCost = "{X}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose one —\n• Tap X target permanents.\n• Untap X target permanents."

    spell {
        modal(chooseCount = 1) {
            mode("Tap X target permanents") {
                targets(TargetFilter.Permanent, exactly = DynamicAmounts.xValue())
                effect = Effects.TapEachTarget()
            }
            mode("Untap X target permanents") {
                targets(TargetFilter.Permanent, exactly = DynamicAmounts.xValue())
                effect = Effects.UntapEachTarget()
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "81"
        artist = "Jason Felix"
        flavorText = "From the moment the first Eldrazi spawn squirmed free, everything on Zendikar took on an adjusted meaning, a new slant toward or away from the waking giants."
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec85a97d-4f02-4d0d-ab9a-e172e327da0e.jpg?1783941993"
        ruling("2010-06-15", "You choose Reality Spasm’s mode as you cast it.")
        ruling("2010-06-15", "You may target any permanents with Reality Spasm, regardless of whether they’re tapped or untapped.")
    }
}
