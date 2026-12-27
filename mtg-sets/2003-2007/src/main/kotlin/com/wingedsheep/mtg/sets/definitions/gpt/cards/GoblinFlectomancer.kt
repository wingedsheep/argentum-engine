package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GoblinFlectomancer = card("Goblin Flectomancer") {
    manaCost = "{U}{R}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Goblin Wizard"
    power = 2
    toughness = 2
    oracleText = "Sacrifice this creature: You may change the targets of target instant or sorcery spell."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val spell = target(TargetFilter.InstantOrSorcerySpellOnStack)
        effect = Effects.ChangeTriggeringObjectTargets(spell = spell, allOrNone = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "116"
        artist = "Matt Cavotta"
        flavorText = "Rerouting magic through a goblin's brain is the surest way to throw it wildly off course."
        imageUri = "https://cards.scryfall.io/normal/front/8/1/8170c05b-826c-4879-b202-29eec6f955ea.jpg"
        ruling("2006-02-01", "The ability can target any instant or sorcery spell, even if it has no targets.")
        ruling("2006-02-01", "If the spell has multiple targets, you may either change all the targets or none of them. Each target is treated individually, and must be changed to a different legal target. For example, Seeds of Strength targeting Atog (target #1), the same Atog (target #2), and Scryb Sprites (target #3) can be changed so it targets the same Scryb Sprites (target #1), Eager Cadet (target #2), and Alpha Myr (target #3). If changing one of the targets would be impossible, then you can't change any of the others.")
        ruling("2006-02-01", "If a spell has a variable number of targets (such as Electrolyze), the number of targets chosen can't be changed.")
    }
}
