package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.LoyaltyActivationPermission
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TeferiTemporalArchmage = card("Teferi, Temporal Archmage") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Planeswalker — Teferi"
    oracleText = "+1: Look at the top two cards of your library. Put one of them into your hand and the other on " +
        "the bottom of your library.\n" +
        "−1: Untap up to four target permanents.\n" +
        "−10: You get an emblem with \"You may activate loyalty abilities of planeswalkers you control on " +
        "any player's turn any time you could cast an instant.\"\n" +
        "Teferi, Temporal Archmage can be your commander."

    startingLoyalty = 5

    loyaltyAbility(+1) {
        effect = Patterns.Library.lookAtTopAndKeep(
            count = 2,
            keepCount = 1,
            restDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
        )
        description = "Look at the top two cards of your library. Put one of them into your hand and the other on the bottom of your library."
    }

    loyaltyAbility(-1) {
        targets(TargetFilter.Permanent, count = 4, optional = true)
        effect = Effects.ForEachTarget(Effects.Untap(EffectTarget.ContextTarget(0)))
        description = "Untap up to four target permanents."
    }

    loyaltyAbility(-10) {
        val emblem = "You may activate loyalty abilities of planeswalkers you control on any player's turn any time you could cast an instant."
        effect = Effects.CreatePermanentEmblem(
            ownedStaticAbilities = listOf(LoyaltyActivationPermission(instantSpeed = true)),
            emblemDescription = emblem,
        )
        description = "You get an emblem with \"$emblem\""
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "19"
        artist = "Tyler Jacobson"
        imageUri = "https://cards.scryfall.io/normal/front/8/0/80eec0bd-9eb4-4360-b97b-9c7985a63343.jpg?1783938870"
        ruling("2014-11-07", "If you control The Chain Veil (from the Magic 2015 core set) and its activated ability has resolved, and you also control Teferi’s emblem, for each planeswalker you control, you can activate one of its loyalty abilities during that turn any time you could cast an instant, and then you may activate a loyalty ability again that turn (choosing the same loyalty ability or a different one) any time you could cast an instant.")
        ruling("2014-11-07", "If you control Teferi’s emblem, the rule that says you can activate a loyalty ability only if none of that permanent’s loyalty abilities have been activated that turn still applies. In other words, you could activate a planeswalker’s loyalty ability once on your turn and once on each of your opponents’ turns.")
    }
}
