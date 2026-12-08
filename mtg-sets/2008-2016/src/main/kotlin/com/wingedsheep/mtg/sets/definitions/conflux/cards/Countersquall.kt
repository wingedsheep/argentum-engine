package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Countersquall — Conflux #103 (canonical / earliest printing, 2009)
 * {U}{B} · Instant
 *
 * Counter target noncreature spell. Its controller loses 2 life.
 *
 * Psychic Barrier's shape on a noncreature-spell target: the life loss resolves while the spell is
 * still on the stack so `TargetController` can read its controller (countering first moves it to the
 * graveyard). Both happen in one resolution, so the order is imperceptible to players.
 */
val Countersquall = card("Countersquall") {
    manaCost = "{U}{B}"
    colorIdentity = "UB"
    typeLine = "Instant"
    oracleText = "Counter target noncreature spell. Its controller loses 2 life."

    spell {
        target(TargetFilter.NoncreatureSpellOnStack)
        effect = Effects.LoseLife(2, EffectTarget.TargetController) then Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "103"
        artist = "Anthony Francisco"
        flavorText = "Each of the twenty-three winds of Esper is named and chronicled, and every possible interaction with the flow of magic is exhaustively detailed."
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec16e216-95e1-41f7-87e0-78b6ac3fe1df.jpg?1783942470"
    }
}
