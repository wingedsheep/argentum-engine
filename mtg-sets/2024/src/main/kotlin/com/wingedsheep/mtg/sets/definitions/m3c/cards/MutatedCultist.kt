package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.TargetPermanentOrPlayer

val MutatedCultist = card("Mutated Cultist") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Eldrazi Horror"
    power = 1
    toughness = 3
    oracleText = "Devoid (This card has no color.)\n" +
        "When you cast this spell, remove all counters from up to one target permanent or opponent. The " +
        "next spell you cast this turn costs {1} less to cast for each counter removed this way.\n" +
        "Deathtouch"

    keywords(Keyword.DEVOID, Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.isCast()
        val t = target(TargetPermanentOrPlayer(opponentsOnly = true, optional = true))
        effect = Effects.Pipeline {
            val count = storeNumber(DynamicAmounts.countersOnTarget(null))
            run(Effects.RemoveAllCounters(t))
            run(Effects.ReduceNextSpellCost(count.amount))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Dave Kendall"
        flavorText = "It tirelessly gurgles Emrakul's blessings from inhuman mouths."
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc4bb871-cde9-43a9-8089-5987fa0dd4ef.jpg?1783911422"
        ruling("2024-06-07", "Counters that players could have include energy counters, experience counters, poison counters, rad counters, and ticket counters.")
        ruling("2024-06-07", "The triggered ability can target a permanent controlled by any player, but it can't target you. It can target a permanent or opponent with no counters. If the targeted permanent or opponent has more than one kind of counter, you must remove all of them.")
        ruling("2024-06-07", "If a card loses devoid, it will still be colorless. This is because effects that change an object's color (like the one created by devoid) are considered before the object loses devoid.")
        ruling("2024-06-07", "Other cards and abilities can give a card with devoid a color. If that happens, it's just the new color, not that color and colorless.")
        ruling("2024-06-07", "Devoid works in all zones, not just on the battlefield.")
        ruling("2024-06-07", "Devoid doesn't affect the color identity of the card for the purposes of the Commander variant. For example, while Abstruse Appropriation is colorless because it has devoid, its color identity is still white and black, and it can't be included in a Commander deck where the commander's color identity doesn't include both white and black.")
        ruling("2024-06-07", "A card with devoid is just colorless. It's not colorless and the colors of mana in its mana cost.")
        ruling("2024-06-07", "Mutated Cultist's triggered ability will resolve before Mutated Cultist does. If Mutated Cultist is countered or otherwise leaves the stack in response to that triggered ability, the triggered ability will still resolve as normal.")
        ruling("2024-06-07", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions (such as that of Mutated Cultist's second ability). The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
    }
}
