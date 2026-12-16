package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Heartwood Storyteller
 * {1}{G}{G}
 * Creature — Treefolk
 * 2/3
 * Whenever a player casts a noncreature spell, each of that player's opponents may draw a card.
 *
 * "Each of that player's opponents" is relative to the caster, not to Heartwood Storyteller's
 * controller: the outer player loop rebinds "you" to the casting player, so the inner
 * `Player.EachOpponent` loop visits the caster's opponents, and each of them answers their own
 * "may draw" (the gate's decision maker defaults to the rebound controller).
 */
val HeartwoodStoryteller = card("Heartwood Storyteller") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    power = 2
    toughness = 3
    oracleText = "Whenever a player casts a noncreature spell, each of that player's opponents may draw a card."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Noncreature)
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.ForEachPlayer(Player.EachOpponent, Effects.May(Effects.DrawCards(1)))
        )
        description = "Whenever a player casts a noncreature spell, each of that player's opponents may draw a card."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127"
        artist = "Anthony S. Waters"
        flavorText = "His roots reach deep, nurtured not by soil and rain, but by millennia of experience."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2216497-ce38-41fe-bde9-e8066df36d60.jpg?1783943100"
        ruling(
            "2021-03-19",
            "An ability that triggers when a player casts a spell resolves before the spell that caused it to trigger. It resolves even if that spell is countered."
        )
    }
}
