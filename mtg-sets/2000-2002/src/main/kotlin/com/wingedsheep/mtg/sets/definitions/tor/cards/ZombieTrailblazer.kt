package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Zombie Trailblazer — Torment #89
 * {B}{B}{B} · Creature — Zombie Scout · 2/2
 *
 * Tap an untapped Zombie you control: Target land becomes a Swamp until end of turn.
 * Tap an untapped Zombie you control: Target creature gains swampwalk until end of turn. (It can't
 * be blocked as long as defending player controls a Swamp.)
 *
 * The costs have no {T} symbol, so any untapped Zombie can pay them the turn it arrives, this one
 * included (CR 302.6). "Becomes a Swamp" replaces the land's types and rules-text abilities
 * (CR 305.7), hence [Effects.SetLandType] rather than the additive `AddSubtype`.
 */
val ZombieTrailblazer = card("Zombie Trailblazer") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Scout"
    power = 2
    toughness = 2
    oracleText = "Tap an untapped Zombie you control: Target land becomes a Swamp until end of turn.\n" +
        "Tap an untapped Zombie you control: Target creature gains swampwalk until end of turn. " +
        "(It can't be blocked as long as defending player controls a Swamp.)"

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Permanent.withSubtype(Subtype.ZOMBIE))
        val land = target(TargetFilter.Land)
        effect = Effects.SetLandType(landType = "Swamp", target = land, duration = Duration.EndOfTurn)
        description = "Tap an untapped Zombie you control: Target land becomes a Swamp until end of turn."
    }

    activatedAbility {
        cost = Costs.TapPermanents(1, GameObjectFilter.Permanent.withSubtype(Subtype.ZOMBIE))
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.SWAMPWALK, creature)
        description = "Tap an untapped Zombie you control: Target creature gains swampwalk until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82e4675f-ebec-483f-a111-b505629760fd.jpg?1783945151"
    }
}
