package com.wingedsheep.mtg.sets.definitions.pc2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val MassMutiny = card("Mass Mutiny") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "For each opponent, gain control of up to one target creature that player controls until end of " +
        "turn. Untap those creatures. They gain haste until end of turn."

    spell {
        targets(
            TargetFilter.CreatureOpponentControls,
            ownerDistribution = OwnerDistribution.UP_TO_ONE,
            distributeByController = true
        )
        effect = Effects.ForEachTarget(
            Effects.GainControl(EffectTarget.ContextTarget(0), Duration.EndOfTurn) then
                Effects.Untap(EffectTarget.ContextTarget(0)) then
                Effects.GrantKeyword(Keyword.HASTE, EffectTarget.ContextTarget(0))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Carl Critchlow"
        flavorText = "\"What say you, my most trusted advisors? . . . Advisors?\"\n—Edra, merfolk sovereign"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d18e6fb-e4ae-4ff4-9412-f16edb2e56c6.jpg?1783940618"
        ruling("2012-06-01", "Gaining control of a creature doesn't cause you to gain control of any Auras or Equipment attached to it. However, if you gain control of a creature enchanted by an Aura with umbra armor and that creature would be destroyed that turn, instead the Aura will be destroyed and the creature will survive.")
        ruling("2012-06-01", "The phrase \"up to one\" was inadvertently omitted from Mass Mutiny's rules text. The card has received errata to correct this.")
        ruling("2012-06-01", "You can cast Mass Mutiny even if an opponent doesn't control any creatures. You simply won't choose a target for that opponent.")
        ruling("2012-06-01", "Mass Mutiny can target untapped creatures.")
    }
}
