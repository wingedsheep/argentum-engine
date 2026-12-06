package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Stirring Wildwood
 * Land
 * This land enters tapped.
 * {T}: Add {G} or {W}.
 * {1}{G}{W}: Until end of turn, this land becomes a 3/4 green and white Elemental creature with
 * reach. It's still a land.
 */
val StirringWildwood = card("Stirring Wildwood") {
    typeLine = "Land"
    colorIdentity = "GW"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {G} or {W}.\n" +
        "{1}{G}{W}: Until end of turn, this land becomes a 3/4 green and white Elemental creature " +
        "with reach. It's still a land."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{1}{G}{W}")
        effect = Effects.BecomeCreature(
            target = EffectTarget.Self,
            power = 3,
            toughness = 4,
            keywords = setOf(Keyword.REACH),
            creatureTypes = setOf("Elemental"),
            colors = setOf(Color.GREEN.name, Color.WHITE.name),
            duration = Duration.EndOfTurn,
        )
        description = "{1}{G}{W}: Until end of turn, this land becomes a 3/4 green and white Elemental creature with reach. It's still a land."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "144"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d556d10b-83cc-4736-b269-4ce65aae2837.jpg?1783942035"

        ruling("2010-03-01", "A land that becomes a creature may be affected by \"summoning sickness.\" You can't attack with it or use any of its {T} abilities (including its mana abilities) unless it began your most recent turn on the battlefield under your control. Note that summoning sickness cares about when that permanent came under your control, not when it became a creature.")
        ruling("2010-03-01", "When a land becomes a creature, that doesn't count as having a creature enter. The permanent was already on the battlefield; it only changed its types. Abilities that trigger whenever a creature enters won't trigger.")
    }
}
