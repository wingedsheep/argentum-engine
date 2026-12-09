package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Heartlash Cinder
 * {1}{R}
 * Creature — Elemental Warrior
 * 1/1
 *
 * Haste
 * Chroma — When this creature enters, it gets +X/+0 until end of turn, where X is the number of
 * red mana symbols in the mana costs of permanents you control.
 *
 * X is counted once, on resolution, so the Cinder's own {R} counts while it is still on the battlefield.
 */
val HeartlashCinder = card("Heartlash Cinder") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Warrior"
    power = 1
    toughness = 1
    oracleText = "Haste\nChroma — When this creature enters, it gets +X/+0 until end of turn, where X is " +
        "the number of red mana symbols in the mana costs of permanents you control."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ModifyStats(
            DynamicAmounts.battlefield(Player.You).sumManaSymbols(Color.RED),
            DynamicAmounts.fixed(0),
            EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Steve Prescott"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1c38e02-5df3-4655-a18f-a7be2c352b7b.jpg?1783942682"

        ruling("2008-08-01", "Chroma abilities check only mana costs, which are found in a card's upper right corner. They don't count mana symbols that appear in a card's text box.")
        ruling("2008-08-01", "Chroma abilities count hybrid mana symbols of the appropriate color. For example, a card with mana cost {3}{U/R}{U/R} has two red mana symbols in its mana cost.")
        ruling("2008-08-01", "The effect counts the mana symbols in this cards mana cost as well.")
    }
}
