package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spell Syphon — Shadowmoor #52
 * {1}{U} · Instant
 *
 * Counter target spell unless its controller pays {1} for each blue permanent you control.
 *
 * "You" is Spell Syphon's controller, so the tax counts *your* blue permanents (Spell Syphon itself
 * is on the stack, not a permanent, so it never counts). The amount is read when the counter
 * resolves; with no blue permanents the tax is {0} and the spell resolves untouched.
 */
val SpellSyphon = card("Spell Syphon") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell unless its controller pays {1} for each blue permanent you control."

    spell {
        val spell = target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessDynamicPays(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withColor(Color.BLUE)).count()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "John Avon"
        flavorText = "Warrik Brutehexer felt betrayed that his aura favored the depths of the Wanderbrine River over its rightful place, hovering around him."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b883113c-e52b-4633-b4a4-016093327b6a.jpg?1783942758"
    }
}
