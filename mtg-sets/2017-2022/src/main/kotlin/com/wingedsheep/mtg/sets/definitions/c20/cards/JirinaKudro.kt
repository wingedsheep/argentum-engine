package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val JirinaKudro = card("Jirina Kudro") {
    manaCost = "{1}{R}{W}{B}"
    colorIdentity = "WBR"
    typeLine = "Legendary Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "When Jirina Kudro enters, create a 1/1 white Human Soldier creature token for each time you've " +
        "cast a commander from the command zone this game.\n" +
        "Other Humans you control get +2/+0."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.WHITE),
                creatureTypes = setOf("Human", "Soldier"),
                count = DynamicAmounts.commanderCastCount(),
                imageUri = "https://cards.scryfall.io/normal/front/6/0/6007af81-4541-4b55-90ea-03d365362ae5.jpg?1785497653",
            )
    }

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter(GameObjectFilter.Permanent.withSubtype("Human").youControl(), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Magali Villeneuve"
        flavorText = "\"Strength is what keeps us alive. Compassion is what keeps us human.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6e660d42-f5d3-452a-9662-74e18a1ae9e4.jpg?1783931232"
        ruling("2020-04-17", "If Jirina is your commander, the number of times you cast it includes the time you cast Jirina just before it entered the battlefield.")
        ruling("2020-04-17", "Jirina’s last ability gives +2/+0 to all Humans you control other than Jirina, including the Human tokens created by its triggered ability.")
    }
}
