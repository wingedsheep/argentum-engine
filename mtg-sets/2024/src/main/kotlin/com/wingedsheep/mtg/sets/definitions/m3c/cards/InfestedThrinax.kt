package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val InfestedThrinax = card("Infested Thrinax") {
    manaCost = "{3}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Creature — Lizard"
    power = 4
    toughness = 4
    oracleText = "Flash\n" +
        "When this creature enters, until end of turn, whenever a nontoken creature you control dies, " +
        "create a number of 1/1 green Saproling creature tokens equal to that creature's power."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.a(GameObjectFilter.Creature.youControl().nontoken()).dies(),
            effect = Effects.CreateToken(
                count = DynamicAmounts.nonNegative(DynamicAmounts.triggeringPower()),
                power = 1, toughness = 1,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Saproling"),
                imageUri = "https://cards.scryfall.io/normal/front/3/e/3ef1b559-ec63-4775-824f-bef0b3094807.jpg?1783911122"
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "David Astruga"
        flavorText = "Jund doesn't have a food chain so much as a mass feeding frenzy."
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59c6c82f-6b14-4cbe-a11c-26642112d308.jpg?1783911416"
        ruling("2024-06-07", "Use the power of the creature that died as it last existed on the battlefield to determine how many Saproling tokens to create.")
    }
}
