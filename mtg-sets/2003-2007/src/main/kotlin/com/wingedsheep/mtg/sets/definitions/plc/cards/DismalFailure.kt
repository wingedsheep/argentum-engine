package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Dismal Failure
 * {2}{U}{U}
 * Instant
 *
 * Counter target spell. Its controller discards a card.
 */
val DismalFailure = card("Dismal Failure") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. Its controller discards a card."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.Pipeline {
            val spell = gather(CardSource.ChosenTargets)
            // Snapshot "its controller" while the spell is still on the stack: a countered card only
            // knows its owner, who is someone else when the spell was cast from another player's zone.
            val controllers = captureControllers(spell)
            run(Effects.CounterSpell())
            // The discard happens even if the spell can't be countered.
            forEachCaptured(spell, spell, controllers) {
                run(Effects.Discard(1))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Dan Murayama Scott"
        flavorText = "\"Two magi could trade spells all day and never crown a victor. The real battle is not one of power but of will. If your confidence breaks, so too shall you.\"\n" +
            "—Venser"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35786a7a-faa6-457d-9b92-da560b93a43a.jpg?1783943163"
    }
}
