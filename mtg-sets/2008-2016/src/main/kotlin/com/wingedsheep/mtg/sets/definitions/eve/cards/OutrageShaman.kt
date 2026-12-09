package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Outrage Shaman
 * {3}{R}{R}
 * Creature — Goblin Shaman
 * 2/2
 *
 * Chroma — When this creature enters, it deals damage to target creature equal to the number of
 * red mana symbols in the mana costs of permanents you control.
 *
 * Counted on resolution, so the Shaman's own {R}{R} counts while it is still on the battlefield.
 */
val OutrageShaman = card("Outrage Shaman") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 2
    toughness = 2
    oracleText = "Chroma — When this creature enters, it deals damage to target creature equal to the " +
        "number of red mana symbols in the mana costs of permanents you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.battlefield(Player.You).sumManaSymbols(Color.RED), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "Cole Eastburn"
        flavorText = "A boggart's mind is a tinderbox of volatile thoughts, hungry for a spark."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bf2b2fb-d521-42ea-a6de-f80054b8a4a6.jpg?1783942683"

        ruling("2008-08-01", "Chroma abilities check only mana costs, which are found in a card's upper right corner. They don't count mana symbols that appear in a card's text box.")
        ruling("2008-08-01", "Chroma abilities count hybrid mana symbols of the appropriate color. For example, a card with mana cost {3}{U/R}{U/R} has two red mana symbols in its mana cost.")
        ruling("2008-08-01", "The effect counts the mana symbols in this cards mana cost as well.")
    }
}
