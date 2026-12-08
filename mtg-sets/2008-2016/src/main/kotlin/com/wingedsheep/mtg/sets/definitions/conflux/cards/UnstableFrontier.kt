package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Unstable Frontier
 * Land
 * {T}: Add {C}.
 * {T}: Target land you control becomes the basic land type of your choice until end of turn.
 *
 * Same land-type ability as Grixis Illusionist: the basic land type is chosen on resolution
 * (ruling), and [Effects.SetLandType] replaces the land's existing land subtypes. It may target
 * Unstable Frontier itself.
 */
val UnstableFrontier = card("Unstable Frontier") {
    typeLine = "Land"
    colorIdentity = ""
    oracleText = "{T}: Add {C}.\n{T}: Target land you control becomes the basic land type of your choice until end of turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        val land = target(TargetFilter.Land.youControl())
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val landType = chooseOption(OptionType.BASIC_LAND_TYPE)
            run(Effects.SetLandType(target = land, fromChosen = landType, duration = Duration.EndOfTurn))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "145"
        artist = "John Avon"
        flavorText = "The goblins went to sleep in Jund and awoke in Grixis. They'd never seen a zombie before. They would never see one again."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d97e739f-8675-488e-be2b-4e455fbe390b.jpg?1783942460"
        ruling("2009-02-01", "You choose a basic land type as the ability resolves.")
        ruling("2009-02-01", "The affected land loses its existing land types and any abilities printed on it. It becomes the chosen basic land type and now has the ability to tap to add one mana of the appropriate color. Unstable Frontier's ability doesn't change the affected land's name or whether it's legendary or basic.")
    }
}
