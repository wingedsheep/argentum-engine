package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val QueenMotherRamonda = card("Queen Mother Ramonda") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Noble"
    power = 3
    toughness = 5
    oracleText = "When Queen Mother Ramonda enters, you become the monarch.\n" +
        "As long as you're the monarch, creatures with power 2 or less can't attack you."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.BecomeMonarch()
    }

    staticAbility {
        ability = CantAttackYou(GroupFilter(GameObjectFilter.Creature.powerAtMost(2)))
        condition = Conditions.YouAreTheMonarch
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Michael Machira"
        flavorText = "\"T'Challa may not be of my blood, but he is my son. I will suffer no threats to his kingdom.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b971f0b-42de-46bc-8e26-51eb5be447ec.jpg?1796744797"
    }
}
