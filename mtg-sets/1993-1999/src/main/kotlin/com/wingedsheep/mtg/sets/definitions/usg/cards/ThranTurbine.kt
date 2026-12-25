package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

val ThranTurbine = card("Thran Turbine") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, you may add {C}{C}. This mana can't be spent to cast spells."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddColorlessMana(2, restriction = ManaRestriction.CannotCastSpellsOtherThan(emptySet())))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "311"
        artist = "Brian Snõddy"
        flavorText = "When Urza asked the viashino what it did, they answered: \"It hums.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/9/791c310f-b50d-4993-9add-9f585f6172af.jpg?1783946303"
        ruling("2011-01-25", "Any of this mana that isn’t spent during your upkeep step will be removed before your draw step begins. You cannot save it to be spent on the card you will draw this turn.")
    }
}
