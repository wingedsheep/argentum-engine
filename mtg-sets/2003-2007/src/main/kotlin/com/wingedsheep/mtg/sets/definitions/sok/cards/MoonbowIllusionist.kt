package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MoonbowIllusionist = card("Moonbow Illusionist") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Moonfolk Wizard"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "{2}, Return a land you control to its owner's hand: Target land becomes the basic land type of your choice until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.ReturnToHand(GameObjectFilter.Land))
        val land = target(TargetFilter.Land)
        effect = Effects.Pipeline {
            val landType = chooseOption(OptionType.BASIC_LAND_TYPE)
            run(Effects.SetLandType(target = land, fromChosen = landType))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4960789-1a45-4273-b2f2-34713f19d697.jpg?1783944162"
        ruling("2005-06-01", "The land’s name as well as any supertype it might have (such as legendary) remains unchanged.")
        ruling("2005-06-01", "Only the targeted land is affected.")
    }
}
