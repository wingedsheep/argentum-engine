package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Ignite Memories
 * {4}{R}
 * Sorcery
 * Target player reveals a card at random from their hand. Ignite Memories deals damage to that
 * player equal to that card's mana value.
 * Storm
 *
 * An empty hand reveals nothing and the empty pile's mana value sums to 0, so no damage is dealt.
 */
val IgniteMemories = card("Ignite Memories") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Target player reveals a card at random from their hand. Ignite Memories deals damage to that player equal to that card's mana value.\n" +
        "Storm (When you cast this spell, copy it for each spell cast before it this turn. You may choose new targets for the copies.)"

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val hand = gather(CardSource.FromZone(Zone.HAND, player = player.asPlayer))
            val revealed = chooseRandom(1, from = hand)
            reveal(revealed)
            run(Effects.DealDamage(DynamicAmounts.manaValueSumOf(revealed), player))
        }
    }

    keywords(Keyword.STORM)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "164"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f7b7831-27a1-4c0a-8ed1-6dddf2754d65.jpg?1783943220"
        ruling("2022-12-08", "You may choose new targets for any of the copies. You can make different choices for each copy.")
    }
}
