package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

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
        // "Its controller" is the spell's caster, also once it is countered into its owner's
        // graveyard; the discard happens even if the spell can't be countered.
        effect = Effects.CounterSpell() then
            Effects.Discard(1, EffectTarget.PlayerRef(Player.ControllerOf("target spell")))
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
