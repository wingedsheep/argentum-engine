package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Punish Ignorance — Shards of Alara #183 (canonical printing)
 * {W}{U}{U}{B} · Instant
 *
 * Counter target spell. Its controller loses 3 life and you gain 3 life.
 *
 * Same shape as Undermine: the life loss resolves while the spell is still on the stack so
 * `TargetController` can read its controller; countering first would move it to the graveyard.
 * All three happen within one resolution, so the order is imperceptible to players.
 */
val PunishIgnorance = card("Punish Ignorance") {
    manaCost = "{W}{U}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Instant"
    oracleText = "Counter target spell. Its controller loses 3 life and you gain 3 life."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.LoseLife(3, EffectTarget.TargetController) then
            Effects.CounterSpell() then
            Effects.GainLife(3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "183"
        artist = "Shelly Wan"
        flavorText = "\"Amateurish. Nearsighted. A waste of my time and everyone else's.\"\n—Indra, nullmage of Vectis"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bc37d01-ffe5-4dfe-b59e-204df82d1d36.jpg?1783942541"
    }
}
