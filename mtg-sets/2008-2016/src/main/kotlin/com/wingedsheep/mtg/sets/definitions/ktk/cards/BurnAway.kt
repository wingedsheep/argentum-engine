package com.wingedsheep.mtg.sets.definitions.ktk.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Burn Away
 * {4}{R}
 * Instant
 * Burn Away deals 6 damage to target creature. When that creature dies this turn,
 * exile its controller's graveyard.
 */
val BurnAway = card("Burn Away") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Burn Away deals 6 damage to target creature. When that creature dies this turn, exile its controller's graveyard."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(6, t) then Effects.CreateDelayedTrigger(
            effect = Effects.Pipeline {
                val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.ControllerOfTriggeringEntity))
                exile(graveyard, Player.ControllerOfTriggeringEntity)
            },
            trigger = Triggers.self.dies(),
            watchedTarget = t,
            expiry = DelayedTriggerExpiry.EndOfTurn,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "104"
        artist = "Vincent Proce"
        flavorText = "\"Your corruption will burn, serpent, until there is nothing left to defile.\"\n—Asmala, bloodfire mystic"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4b24e40-c0f0-4472-973e-d3b0e88fc93e.jpg?1562795996"
    }
}
