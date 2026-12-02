package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Act of Aggression
 * {3}{R/P}{R/P}
 * Instant
 * ({R/P} can be paid with either {R} or 2 life.)
 * Gain control of target creature an opponent controls until end of turn. Untap that creature.
 * It gains haste until end of turn.
 */
val ActOfAggression = card("Act of Aggression") {
    manaCost = "{3}{R/P}{R/P}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "({R/P} can be paid with either {R} or 2 life.)\n" +
        "Gain control of target creature an opponent controls until end of turn. Untap that creature. " +
        "It gains haste until end of turn."

    spell {
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.GainControl(t, Duration.EndOfTurn) then
            Effects.Untap(t) then
            Effects.GrantKeyword(Keyword.HASTE, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "78"
        artist = "Whit Brachna"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61a9f30b-d154-49a4-ad6b-f05601992de3.jpg?1783941310"
        ruling(
            "2011-06-01",
            "A card with Phyrexian mana symbols in its mana cost is each color that appears in that mana cost, " +
                "regardless of how that cost may have been paid.",
        )
        ruling("2011-06-01", "To calculate the mana value of a card with Phyrexian mana symbols in its cost, count each Phyrexian mana symbol as 1.")
        ruling("2011-06-01", "If you're at 1 life or less, you can't pay 2 life.")
        ruling("2011-06-01", "Act of Aggression can target any creature an opponent controls, even one that's untapped.")
        ruling("2011-06-01", "Gaining control of a creature doesn't cause you to gain control of any Auras or Equipment attached to it.")
    }
}
