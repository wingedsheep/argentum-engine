package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Tezzeret, Agent of Bolas
 * {2}{U}{B}
 * Legendary Planeswalker — Tezzeret
 * Loyalty 3
 * +1: Look at the top five cards of your library. You may reveal an artifact card from among them
 *     and put it into your hand. Put the rest on the bottom of your library in any order.
 * −1: Target artifact becomes an artifact creature with base power and toughness 5/5.
 * −4: Target player loses X life and you gain X life, where X is twice the number of artifacts you
 *     control.
 *
 * −1 has no duration, so the animation is [Duration.Permanent]; `BecomeCreature` adds the creature
 * type and keeps the artifact's other types. −4 is a separate loss and gain (not "life lost this
 * way"), so you gain X even if the target can't lose life; X is counted on resolution.
 */
val TezzeretAgentOfBolas = card("Tezzeret, Agent of Bolas") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Planeswalker — Tezzeret"
    startingLoyalty = 3
    oracleText = "+1: Look at the top five cards of your library. You may reveal an artifact card from among them and put it into your hand. Put the rest on the bottom of your library in any order.\n" +
        "−1: Target artifact becomes an artifact creature with base power and toughness 5/5.\n" +
        "−4: Target player loses X life and you gain X life, where X is twice the number of artifacts you control."

    loyaltyAbility(+1) {
        effect = Patterns.Library.lookAtTopRevealMatchingToHand(
            count = 5,
            filter = GameObjectFilter.Artifact,
            prompt = "You may reveal an artifact card from among them and put it into your hand",
            restDestination = CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Bottom),
            restOrder = CardOrder.ControllerChooses,
        )
        description = "Look at the top five cards of your library. You may reveal an artifact card and put it into your hand."
    }

    loyaltyAbility(-1) {
        val artifact = target(TargetFilter.Artifact)
        effect = Effects.BecomeCreature(
            target = artifact,
            power = 5,
            toughness = 5,
            duration = Duration.Permanent,
        )
        description = "Target artifact becomes an artifact creature with base power and toughness 5/5."
    }

    loyaltyAbility(-4) {
        val player = target(Targets.Player)
        val x = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count() * 2
        effect = Effects.LoseLife(x, player) then Effects.GainLife(x, EffectTarget.Controller)
        description = "Target player loses X life and you gain X life, where X is twice the number of artifacts you control."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "97"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f3c8470-1cc8-4383-8782-c022867d46e8.jpg?1783941371"
        ruling("2011-06-01", "The artifact targeted by the second ability will retain any types, subtypes, or supertypes it has. Notably, if an Equipment becomes an artifact creature, it usually can't be attached to another creature. If it was attached to a creature, it becomes unattached.")
        ruling("2011-06-01", "If the target of the second ability is already an artifact creature, its power and toughness will each become 5. This overwrites all previous effects that set the creature's power and toughness to specific values. Any power- or toughness-setting effects that start to apply after this ability resolves will overwrite this effect.")
        ruling("2011-06-01", "Effects that modify that creature's power or toughness, such as the effects of Giant Growth, will apply to it no matter when they started to take effect. The same is true for counters that change the creature's power or toughness (such as -1/-1 counters) and effects that switch its power and toughness.")
        ruling("2011-06-01", "The number of artifacts you control is counted when the last ability resolves, not when it is activated.")
    }
}
