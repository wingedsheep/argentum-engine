package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ArborealAlliance = card("Arboreal Alliance") {
    manaCost = "{X}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, create an X/X green Treefolk creature token.\n" +
        "Whenever you attack with one or more Elves, populate. (Create a token that's a copy of a creature " +
        "token you control.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 0, toughness = 0, count = 1,
            creatureTypes = setOf("Treefolk"),
            colors = setOf(Color.GREEN),
            dynamicPower = DynamicAmounts.castX(), dynamicToughness = DynamicAmounts.castX(),
            imageUri = "https://cards.scryfall.io/normal/front/b/f/bf661b43-53eb-4e51-8152-420f6d8c925f.jpg?1783916059"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.attacks(GameObjectFilter.Creature.withSubtype("Elf"))
        effect = Effects.CreateTokenCopyOfChosenPermanent(GameObjectFilter.Creature.token().youControl())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "497"
        artist = "Alexander Mokhov"
        flavorText = "\"First name the four, the free peoples:\nEldest of all, the elf-children . . .\"\n—*Long List of the Ents*"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/107f9fbf-4111-41a8-8e5d-9889fa2e3047.jpg?1783914199"
        ruling("2023-11-03", "Arboreal Alliance's last ability triggers whenever you attack with at least one Elf. You populate exactly once as it resolves, no matter how many Elves you attacked with.")
        ruling("2023-11-03", "If Arboreal Alliance enters the battlefield without being cast, or if you cast it with X equal to 0, you'll create a 0/0 green Treefolk creature token. Unless something else is raising its toughness, it will immediately die.")
        ruling("2024-01-12", "If you choose to copy a creature token that's a copy of another creature, the new creature token will copy the characteristics of whatever the original token is copying.")
        ruling("2024-01-12", "Populate doesn't target the creature token you're copying. You choose that creature token as you're taking the populate action. You can choose any creature token you control. If a spell or ability causes you to create a creature token and then instructs you to populate, you may choose to copy the token you just created, or you may choose to copy another creature token you control.")
        ruling("2024-01-12", "If you control no creature tokens when you populate, nothing will happen.")
        ruling("2024-01-12", "Any enters-the-battlefield abilities of the copied token will trigger when the new token enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the copied token will also work.")
        ruling("2024-01-12", "The new creature token copies the characteristics of the original token as stated by the effect that created the original token.")
        ruling("2024-01-12", "The new token doesn't copy whether the original token is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any noncopy effects that have changed its power, toughness, color, and so on.")
    }
}
