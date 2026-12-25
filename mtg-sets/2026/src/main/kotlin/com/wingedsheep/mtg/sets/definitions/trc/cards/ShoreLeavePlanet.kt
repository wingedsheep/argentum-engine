package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShoreLeavePlanet = card("Shore Leave Planet") {
    colorIdentity = "U"
    typeLine = "Land — Planet"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {U}.\n" +
        "{4}{U}: This land becomes a copy of target creature you control until end of turn, except it " +
        "isn't legendary and it's a Robot artifact in addition to its other types."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{4}{U}")
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.EachPermanentBecomesCopyOfTarget(
            target = t, affected = EffectTarget.Self, duration = Duration.EndOfTurn,
            exceptions = CopyExceptions(
                removedSupertypes = setOf(Supertype.LEGENDARY),
                addedCardTypes = setOf(CardType.ARTIFACT),
                addedSubtypes = setOf(Subtype("Robot"))
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "130"
        artist = "Arthur Haas"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54cbe3ca-9a18-4297-aff4-9d13670fefb0.jpg?1793021044"
        ruling("2026-10-07", "Planet is a land subtype with no special meaning. It doesn't grant the land any intrinsic abilities.")
        ruling("2026-10-07", "If the copied creature is copying something else, then Shore Leave Planet becomes a copy of whatever that creature copied (with the listed exceptions).")
        ruling("2026-10-07", "If the copied creature is a token, then Shore Leave Planet copies the original characteristics of that token as stated by the effect that created that token, with the listed exceptions.")
        ruling("2026-10-07", "Shore Leave Planet copies exactly what was printed on the original creature and nothing else, with the listed exceptions (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2026-10-07", "Because Shore Leave Planet isn't entering the battlefield when it becomes a copy of another creature, any \"When [this creature] enters\" or \"[This creature] enters with\" abilities of the copied creature won't apply.")
        ruling("2026-10-07", "If the copied creature has {X} in its mana cost, X is 0.")
    }
}
