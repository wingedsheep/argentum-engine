package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Hunting Triad — Morningtide #127 (canonical printing)
 * {3}{G}
 * Kindred Sorcery — Elf
 *
 * Create three 1/1 green Elf Warrior creature tokens.
 * Reinforce 3—{3}{G} ({3}{G}, Discard this card: Put three +1/+1 counters on target creature.)
 *
 * Reinforce is the Burrenton Bombardier shape: an activated ability from hand with [Costs.DiscardSelf].
 */
val HuntingTriad = card("Hunting Triad") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Kindred Sorcery — Elf"
    oracleText = "Create three 1/1 green Elf Warrior creature tokens.\n" +
        "Reinforce 3—{3}{G} ({3}{G}, Discard this card: Put three +1/+1 counters on target creature.)"

    spell {
        effect = Effects.CreateToken(
            count = 3,
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Elf", "Warrior"),
            imageUri = "https://cards.scryfall.io/normal/front/2/7/27b171ac-b2ef-4a80-92d1-6d9e71f3e3ca.jpg?1783942838",
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{G}"), Costs.DiscardSelf)
        activateFromZone = Zone.HAND
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, t)
        description = "Reinforce 3—{3}{G}: Put three +1/+1 counters on target creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "127"
        artist = "Jim Nelson"
        flavorText = "\"Eyeblights are easy to track. Just follow the imperfections.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/9/093f039a-47af-4284-a7ab-67971c2bc5b2.jpg?1783942778"
        ruling("2024-06-07", "This cards was originally printed with the \"tribal\" card type. That card type has been replaced with \"kindred\". This change does not affect the gameplay function of this card.")
        ruling("2024-06-07", "Kindred is a card type that allows noncreature cards to have creature types. For example, Echoes of Eternity is an Eldrazi (although not a creature) while on the battlefield and an Eldrazi card (although not a creature card) in zones other than the battlefield.")
        ruling("2024-06-07", "While it appears only on cards that already have other card types, kindred is a card type and will be counted by effects that refer to the number of card types among cards in a zone.")
    }
}
