package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DiscourtesyClerk = card("Discourtesy Clerk") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Employee"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)\n" +
        "At the beginning of your end step, if you control three or more Attractions, you draw a card and you lose 1 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouControlAtLeast(3, GameObjectFilter.Permanent.withSubtype("Attraction"))
        effect = Effects.DrawCards(1) then Effects.LoseLife(1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Vladimir Krisetskiy"
        flavorText = "Myra doesn't pay the vampires to smile—but only because guests found it off-putting."
        imageUri = "https://cards.scryfall.io/normal/front/2/6/2658ceab-8d96-44d2-b443-ef671deca928.jpg?1783920584"
    }
}
