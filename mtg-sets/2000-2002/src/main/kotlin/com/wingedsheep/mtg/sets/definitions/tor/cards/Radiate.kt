package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Radiate — Torment #113
 * {3}{R}{R} · Instant
 *
 * Choose target instant or sorcery spell that targets only a single permanent or player. Copy that
 * spell for each other permanent or player the spell could target. Each copy targets a different one
 * of those permanents and players.
 *
 * A spell with several targets qualifies if they are all the same permanent or player (CR 115.9c).
 * You control the copies, so what the spell "could target" is judged with you as its controller, for
 * every instance of the word "target", and you choose the order they go on the stack (CR 707.10d).
 */
val Radiate = card("Radiate") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Choose target instant or sorcery spell that targets only a single permanent or player. Copy that " +
        "spell for each other permanent or player the spell could target. Each copy targets a different one " +
        "of those permanents and players."

    spell {
        val copied = target(
            TargetFilter.InstantOrSorcerySpellOnStack.targetsOnly(GameObjectFilter.Permanent, includePlayers = true)
        )
        effect = Effects.CopyForEachOtherPossibleTarget(
            candidates = GameObjectFilter.Permanent,
            target = copied,
            includePlayers = true,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "113"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/2562c25a-999e-4fb5-a595-f376c8abf1ff.jpg?1783945145"
    }
}
