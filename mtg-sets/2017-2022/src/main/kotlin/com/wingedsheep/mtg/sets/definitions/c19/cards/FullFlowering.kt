package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val FullFlowering = card("Full Flowering") {
    manaCost = "{X}{X}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Populate X times. (To populate, create a token that's a copy of a creature token you control. Do " +
        "this X times.)"

    spell {
        effect = Effects.Repeat(DynamicAmounts.xValue(), Effects.CreateTokenCopyOfChosenPermanent(GameObjectFilter.Creature.token()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Sidharth Chaturvedi"
        flavorText = "A swirl of light, a whisper through the leaves, and all at once the forest came to life."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea2e9f4c-b6b4-4199-93ae-10df75590715.jpg?1783932804"
        ruling("2019-08-23", "Any abilities that trigger while you're populating won't be put onto the stack until after you've finished populating X times.")
        ruling("2019-08-23", "Each time you populate, you can pick any creature token you control to copy. You don't have to create X tokens that are all copies of the same creature token.")
        ruling("2019-08-23", "If X is 0, you don't populate at all.")
        ruling("2019-08-23", "The tokens enter the battlefield one at a time.")
        ruling("2024-01-12", "If you control no creature tokens when you populate, nothing will happen.")
        ruling("2024-01-12", "The new creature token copies the characteristics of the original token as stated by the effect that created the original token.")
        ruling("2024-01-12", "Populate doesn't target the creature token you're copying. You choose that creature token as you're taking the populate action. You can choose any creature token you control. If a spell or ability causes you to create a creature token and then instructs you to populate, you may choose to copy the token you just created, or you may choose to copy another creature token you control.")
        ruling("2024-01-12", "If you choose to copy a creature token that's a copy of another creature, the new creature token will copy the characteristics of whatever the original token is copying.")
        ruling("2024-01-12", "The new token doesn't copy whether the original token is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any noncopy effects that have changed its power, toughness, color, and so on.")
        ruling("2024-01-12", "Any enters-the-battlefield abilities of the copied token will trigger when the new token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the copied token will also work.")
    }
}
