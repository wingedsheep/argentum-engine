package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Twitch
 * {2}{U}
 * Instant
 * You may tap or untap target artifact, creature, or land.
 * Draw a card.
 *
 * Twiddle's resolution-time may tap-or-untap choice (not a modal spell), then a cantrip draw.
 */
val Twitch = card("Twitch") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "You may tap or untap target artifact, creature, or land.\nDraw a card."

    spell {
        val permanent = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land))
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(
                    Mode.noTarget(Effects.Tap(permanent)),
                    Mode.noTarget(Effects.Untap(permanent))
                ),
                countsAsModalSpell = false
            )
        ) then Effects.DrawCards(1)
    }

    metadata {
        ruling("2010-03-01", "If the targeted permanent is an illegal target by the time Twitch resolves, the entire spell doesn't resolve. You don't draw a card.")
        rarity = Rarity.COMMON
        collectorNumber = "99"
        artist = "DiTerlizzi"
        flavorText = "Battles are won in nuance."
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cba021eb-3d8b-41bf-aec4-af211e0860ad.jpg?1783946647"
    }
}
