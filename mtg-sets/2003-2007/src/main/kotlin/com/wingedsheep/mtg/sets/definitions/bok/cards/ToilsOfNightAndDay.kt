package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ToilsOfNightAndDay = card("Toils of Night and Day") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant — Arcane"
    oracleText = "You may tap or untap target permanent, then you may tap or untap another target permanent."

    spell {
        val first = target(TargetFilter.Permanent)
        val second = target(TargetFilter.Permanent.otherThan(first))
        fun tapOrUntap(permanent: EffectTarget) = Effects.May(Effects.Modal(
            modes = listOf(
                Mode.noTarget(Effects.Tap(permanent), "Tap"),
                Mode.noTarget(Effects.Untap(permanent), "Untap")
            ),
            countsAsModalSpell = false
        ))
        effect = tapOrUntap(first) then tapOrUntap(second)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Matt Cavotta"
        flavorText = "\"The war sent Kamigawa into turmoil. Here it was spring and there winter. For some, time stood still, while for others, moments flashed past like minnows in a pond.\"\n—*Observations of the Kami War*"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/0881f8bf-5c28-4f54-9080-9612790ffa83.jpg?1783944202"
        ruling("2005-02-01", "You must choose two different targets when you cast Toils of Night and Day. The targets are chosen on announcement. The tap or untap choice is made on resolution.")
    }
}
