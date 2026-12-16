package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Judge Unworthy
 * {1}{W}
 * Instant
 *
 * Choose target attacking or blocking creature. Scry 3, then reveal the top card of your library.
 * Judge Unworthy deals damage equal to that card's mana value to that creature.
 *
 * The revealed card stays on top of the library (revealing doesn't move it). If the target is
 * illegal on resolution the spell doesn't resolve at all, so there's no scry or reveal.
 */
val JudgeUnworthy = card("Judge Unworthy") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose target attacking or blocking creature. Scry 3, then reveal the top card of your library. Judge Unworthy deals damage equal to that card's mana value to that creature."

    spell {
        val t = target(TargetFilter.AttackingOrBlockingCreature)
        effect = Effects.Scry(3) then Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, Player.You))
            reveal(top)
            run(Effects.DealDamage(DynamicAmounts.manaValueOf(top), t))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46b0f9cb-f848-460e-94cc-d85b23133d6e.jpg?1783943129"
        ruling("2021-03-19", "If the target creature is an illegal target by the time Judge Unworthy tries to resolve, the spell doesn't resolve. You don't scry 3 or reveal any card.")
        ruling("2021-03-19", "Destroying a blocking creature won't cause any of the creatures it was blocking to become unblocked. They won't deal combat damage to the defending player or planeswalker (unless they have trample).")
    }
}
