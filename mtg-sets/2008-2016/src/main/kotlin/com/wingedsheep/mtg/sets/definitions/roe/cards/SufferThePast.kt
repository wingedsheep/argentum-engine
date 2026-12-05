package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Suffer the Past
 * {X}{B}
 * Instant
 * Exile X target cards from target player's graveyard. For each card exiled this way, that player
 * loses 1 life and you gain 1 life.
 */
val SufferThePast = card("Suffer the Past") {
    manaCost = "{X}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Exile X target cards from target player's graveyard. For each card exiled this way, " +
        "that player loses 1 life and you gain 1 life."

    spell {
        // The player slot comes first: the card slot reads it ("from target player's graveyard").
        val player = target(Targets.Player)
        targets(
            TargetFilter(GameObjectFilter.Any.ownedByTargetPlayer(), zone = Zone.GRAVEYARD),
            exactly = DynamicAmounts.xValue(),
        )
        effect = Effects.Pipeline {
            val cards = gather(CardSource.ChosenTargets)
            val exiled = moveTracked(cards, CardDestination.ToZone(Zone.EXILE))
            val count = storeNumber(filter(exiled, GameObjectFilter.Any.currentlyIn(Zone.EXILE)).count)
            run(Effects.LoseLife(count.amount, player))
            run(Effects.GainLife(count.amount, EffectTarget.Controller))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "128"
        artist = "Trevor Claxton"
        flavorText = "Ulamog's tentacles, their touch like burning ice, rummaged through his soul and " +
            "stung his memories one by one."
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7e959ec-7ba2-429d-a5b9-b5e4d97dfd4e.jpg?1783941980"
    }
}
