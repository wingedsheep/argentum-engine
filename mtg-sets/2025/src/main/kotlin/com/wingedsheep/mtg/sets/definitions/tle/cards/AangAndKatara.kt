package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val AangAndKatara = card("Aang and Katara") {
    manaCost = "{3}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Human Avatar Ally"
    power = 5
    toughness = 5
    oracleText = "Whenever Aang and Katara enter or attack, create X 1/1 white Ally creature tokens, where X is the " +
        "number of tapped artifacts and/or creatures you control."

    val tapped = DynamicAmounts.battlefield(Player.You, GameObjectFilter.CreatureOrArtifact.tapped()).count()

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Ally"),
            count = tapped
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Ally"),
            count = tapped
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Brian Yuen"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f333ea01-124f-4125-87ab-609be40e774c.jpg?1783904838"
    }
}
