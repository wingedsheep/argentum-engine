package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Past in Flames
 * {3}{R}
 * Sorcery
 * Each instant and sorcery card in your graveyard gains flashback until end of turn. The flashback
 * cost is equal to its mana cost.
 * Flashback {4}{R}
 *
 * The instants and sorceries are gathered from your graveyard as the spell resolves, and each one
 * gets Archmage's Newt's per-card [Effects.GrantFlashback] (null cost = its own mana cost) — the
 * same composition as Will of the Jeskai's flashback mode. Because the set is fixed at resolution,
 * instants and sorceries put into your graveyard later in the turn don't gain flashback (ruling).
 * Past in Flames itself is on the stack while it resolves, so it never grants itself anything; it
 * carries its own printed Flashback {4}{R}.
 */
val PastInFlames = card("Past in Flames") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each instant and sorcery card in your graveyard gains flashback until end of turn. " +
        "The flashback cost is equal to its mana cost.\n" +
        "Flashback {4}{R} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        effect = Effects.Pipeline {
            val spells = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.InstantOrSorcery))
            run(Effects.ForEachInCollection(spells, Effects.GrantFlashback(EffectTarget.IterationEntity)))
        }
    }

    keywordAbility(KeywordAbility.flashback("{4}{R}"))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "155"
        artist = "Anthony Jones"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/23af6033-4930-48e4-821d-14cbbe1754b4.jpg?1783940931"
        ruling(
            "2021-03-19",
            "Past in Flames affects only cards in your graveyard at the time it resolves. Instant and sorcery " +
                "cards put into your graveyard later in the turn won't gain flashback."
        )
        ruling(
            "2021-03-19",
            "If a card with no mana cost gains flashback, it has no flashback cost. It can't be cast this way."
        )
    }
}
