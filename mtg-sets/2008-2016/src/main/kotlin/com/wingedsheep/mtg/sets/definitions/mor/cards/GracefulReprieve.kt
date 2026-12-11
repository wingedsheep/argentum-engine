package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Graceful Reprieve — Morningtide #11 (canonical printing)
 * {1}{W} · Instant
 *
 * When target creature dies this turn, return that card to the battlefield under its owner's
 * control.
 *
 * A delayed trigger watching the targeted creature (not a granted ability, so it still fires if the
 * creature loses its abilities). It fires once and expires at end of turn; the return is gated on
 * `fromZone = GRAVEYARD` and `MoveToZoneEffect` returns under the owner's control by default — the
 * same composition as Melira, the Living Cure.
 */
val GracefulReprieve = card("Graceful Reprieve") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "When target creature dies this turn, return that card to the battlefield under its owner's control."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.self.dies(),
            watchedTarget = creature,
            fireOnce = true,
            expiry = DelayedTriggerExpiry.EndOfTurn,
            effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "11"
        artist = "William O'Connor"
        flavorText = "\"In my moment of death, I had a vision of the world, dark and unwelcoming. I wanted " +
            "to hide in the deepest meander, but the light pulled me back.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38748fbe-0d3e-4697-b9c4-d93a4ac59f9a.jpg?1783942806"
        ruling(
            "2017-03-14",
            "Graceful Reprieve's effect works only once. If the targeted creature leaves the battlefield and " +
                "is then returned to the battlefield, it's considered to be a new creature. If that new " +
                "creature is put into a graveyard, it won't come back a second time."
        )
        ruling(
            "2017-03-14",
            "Graceful Reprieve can target a token creature, but since tokens cease to exist after they " +
                "leave the battlefield, it won't be returned to the battlefield."
        )
    }
}
