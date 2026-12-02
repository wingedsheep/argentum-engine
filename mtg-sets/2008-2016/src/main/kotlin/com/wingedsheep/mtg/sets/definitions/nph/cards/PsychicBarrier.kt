package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Psychic Barrier — New Phyrexia #43 (canonical / only printing, 2011)
 * {U}{U} · Instant
 *
 * Counter target creature spell. Its controller loses 1 life.
 *
 * Undermine's shape on a creature-spell target: the life loss resolves while the spell is still on
 * the stack so `TargetController` can read its controller (countering first moves it to the
 * graveyard). Both happen in one resolution, so the order is imperceptible to players.
 */
val PsychicBarrier = card("Psychic Barrier") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target creature spell. Its controller loses 1 life."

    spell {
        target(TargetFilter.CreatureSpellOnStack)
        effect = Effects.LoseLife(1, EffectTarget.TargetController) then Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "43"
        artist = "Dan Murayama Scott"
        flavorText = "\"I tolerate Phyrexians because the dragon requires it. But I have no patience for uninvited guests.\"\n—Tezzeret"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1cba7d67-5c6c-4738-8907-7cce503e3180.jpg?1783941318"
    }
}
