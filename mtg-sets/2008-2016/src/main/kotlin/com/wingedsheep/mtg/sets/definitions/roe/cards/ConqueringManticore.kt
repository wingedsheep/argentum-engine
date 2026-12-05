package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Conquering Manticore — Rise of the Eldrazi #139
 * {4}{R}{R} · Creature — Manticore · 5/5
 *
 * Flying
 * When this creature enters, gain control of target creature an opponent controls until end of
 * turn. Untap that creature. It gains haste until end of turn.
 *
 * The classic Threaten body (Keldon Overseer's kicked trigger) on an opponent-controlled target.
 */
val ConqueringManticore = card("Conquering Manticore") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Manticore"
    power = 5
    toughness = 5
    oracleText = "Flying\nWhen this creature enters, gain control of target creature an opponent controls " +
        "until end of turn. Untap that creature. It gains haste until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Creature.opponentControls()))
        effect = Effects.GainControl(t, Duration.EndOfTurn) then
            Effects.Untap(t) then
            Effects.GrantKeyword(Keyword.HASTE, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "139"
        artist = "Chris Rahn"
        flavorText = "It speaks no commands but is always obeyed."
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf1dc898-bf60-406f-922a-aa50cbffe5b0.jpg?1783941978"
    }
}
