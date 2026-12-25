package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Dwell on the Past — Torment #124
 * {G} · Sorcery
 *
 * Target player shuffles up to four target cards from their graveyard into their library.
 *
 * The player is a target of its own, and the cards must come from that player's graveyard. With no
 * cards chosen, or none left, that player still shuffles (CR 701.24c-d). The player is the one who
 * acts, so if they have become an illegal target nothing moves (CR 608.2b): illegal targets are
 * dropped at resolution, which is what [Conditions.TargetIsPlayer] on the first target asks.
 */
val DwellOnThePast = card("Dwell on the Past") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Target player shuffles up to four target cards from their graveyard into their library."

    spell {
        val player = target(Targets.Player)
        val cards = targets(
            TargetFilter(GameObjectFilter.Any.ownedByTargetPlayer(), zone = Zone.GRAVEYARD),
            count = 4,
            optional = true,
        )
        effect = Effects.If(
            Conditions.TargetIsPlayer(0),
            Effects.ForEachTargetOf(cards, Effects.Move(EffectTarget.IterationEntity, Zone.LIBRARY)) then
                Effects.ShuffleLibrary(player),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "124"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77ac905a-839b-4fb5-8c17-7fd6c2c0c492.jpg?1783945143"
    }
}
