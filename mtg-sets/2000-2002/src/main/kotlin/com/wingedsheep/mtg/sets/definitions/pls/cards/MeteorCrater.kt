package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val MeteorCrater = card("Meteor Crater") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Choose a color of a permanent you control. Add one mana of that color."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfColorAmong(GameObjectFilter.Permanent.youControl())
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "John Avon"
        flavorText = "Legend has it that meteor craters are haunted by the ghosts of those who died on impact."
        imageUri = "https://cards.scryfall.io/normal/front/0/4/043a2299-1cfc-4732-a10a-58c773b9992c.jpg?1783945599"
        ruling("2004-10-04", "You can’t choose “colorless”. You have to choose one of the five colors.")
    }
}
