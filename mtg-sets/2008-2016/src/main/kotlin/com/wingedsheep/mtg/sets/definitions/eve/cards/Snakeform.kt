package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Snakeform — Eventide #161 (canonical printing)
 * {2}{G/U} · Instant
 *
 * Until end of turn, target creature loses all abilities and becomes a green Snake with base power
 * and toughness 1/1.
 * Draw a card.
 *
 * Turn to Frog's composition in green: [Effects.SetCreatureSubtypes] (Layer 4, replaces creature
 * types but keeps other card types and supertypes), [Effects.ChangeColor] (Layer 5),
 * [Effects.RemoveAllAbilities] (Layer 6 — a changeling stops being every type, ruling) and
 * [Effects.SetBasePowerAndToughness] (Layer 7b, so counters, pumps and switches still apply on
 * top), all until end of turn; then the draw.
 */
val Snakeform = card("Snakeform") {
    manaCost = "{2}{G/U}"
    colorIdentity = "GU"
    typeLine = "Instant"
    oracleText = "Until end of turn, target creature loses all abilities and becomes a green Snake with base " +
        "power and toughness 1/1.\nDraw a card."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.RemoveAllAbilities(creature, Duration.EndOfTurn) then
            Effects.SetCreatureSubtypes(setOf("Snake"), creature, Duration.EndOfTurn) then
            Effects.ChangeColor(creature, setOf(Color.GREEN), Duration.EndOfTurn) then
            Effects.SetBasePowerAndToughness(1, 1, creature, Duration.EndOfTurn) then
            Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "161"
        artist = "Jim Nelson"
        flavorText = "Losing his possessions distressed him, but the lack of limbs was strangely liberating."
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d96d4f2-7f19-4687-927a-5b840254a4f9.jpg?1783942658"
        ruling("2009-10-01", "The power/toughness-setting effect overwrites other effects that set power and toughness only if those effects existed before this spell resolved. It will not overwrite effects that modify power or toughness (whether from a static ability, counters, or a resolved spell or ability), nor will it overwrite effects that set power and toughness which come into existence after this spell resolves. Effects that switch the creature's power and toughness are always applied after any other power or toughness changing effects, including this one, regardless of the order in which they are created.")
        ruling("2008-08-01", "Snakeform doesn't counter abilities that have already triggered or been activated. In particular, there is no way to cast this to stop a creature's \"At the beginning of your upkeep\" or \"When this creature enters\" abilities from triggering.")
        ruling("2008-08-01", "If the affected creature gains an ability after Snakeform resolves, it will keep that ability.")
        ruling("2008-08-01", "If Snakeform affects a creature with changeling, the creature will lose its changeling ability, and will no longer be all creature types.")
    }
}
