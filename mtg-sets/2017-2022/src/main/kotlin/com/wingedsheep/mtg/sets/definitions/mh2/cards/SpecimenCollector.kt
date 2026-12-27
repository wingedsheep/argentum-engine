package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpecimenCollector = card("Specimen Collector") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Wizard"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, create a 1/1 green Squirrel creature token and a 0/3 blue Crab creature token.\n" +
        "When this creature dies, create a token that's a copy of target token you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateTokensTogether(
            Effects.CreateToken(
                power = 1, toughness = 1, colors = setOf(Color.GREEN), creatureTypes = setOf("Squirrel"),
                imageUri = "https://cards.scryfall.io/normal/front/9/7/977ddd05-1aae-46fc-95ce-866710d1c5c6.jpg?1783926589"
            ),
            Effects.CreateToken(
                power = 0, toughness = 3, colors = setOf(Color.BLUE), creatureTypes = setOf("Crab"),
                imageUri = "https://cards.scryfall.io/normal/front/7/e/7ef7f37a-b7f5-45a1-8f2b-7097089ca2e5.jpg?1783926593"
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        val x = target(TargetFilter(GameObjectFilter.Token.youControl()))
        effect = Effects.CreateTokenCopyOfTarget(x)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "64"
        artist = "Ravenna Tran"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bdfaed69-bc4c-4c73-abc3-00dce5e0177e.jpg?1783926871"
        ruling("2021-06-18", "For Specimen Collector's last ability, the target token can be any token you control, not necessarily one of the token creatures you created due to its first ability, and not necessarily even a creature.")
    }
}
