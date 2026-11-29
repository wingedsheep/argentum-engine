package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Sonic Screwdriver — Doctor Who #184 (earliest printing)
 * {3} · Artifact
 *
 * {T}: Add one mana of any color.
 * {1}, {T}: Untap another target artifact.
 * {2}, {T}: Scry 1.
 * {3}, {T}: Target creature can't be blocked this turn.
 */
val SonicScrewdriver = card("Sonic Screwdriver") {
    manaCost = "{3}"
    typeLine = "Artifact"
    oracleText = "{T}: Add one mana of any color.\n" +
        "{1}, {T}: Untap another target artifact.\n" +
        "{2}, {T}: Scry 1. (Look at the top card of your library. You may put that card on the bottom.)\n" +
        "{3}, {T}: Target creature can't be blocked this turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val artifact = target(TargetFilter.Artifact.copy(excludeSelf = true))
        effect = Effects.Untap(artifact)
        description = "Untap another target artifact."
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Patterns.Library.scry(1)
        description = "Scry 1."
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, creature)
        description = "Target creature can't be blocked this turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "184"
        artist = "Thanh Tuấn"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f131027a-9776-41fa-8a5f-d9ef80e0dc2e.jpg?1783914613"
    }
}
