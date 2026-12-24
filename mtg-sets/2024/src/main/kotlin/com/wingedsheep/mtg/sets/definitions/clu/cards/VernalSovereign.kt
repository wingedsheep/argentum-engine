package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.Rarity

val VernalSovereign = card("Vernal Sovereign") {
    manaCost = "{4}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Elemental Elk"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature enters or attacks, create a green and white Elemental creature token with " +
        "\"This token's power and toughness are each equal to the number of creatures you control.\""

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val size = CharacteristicValue.dynamic(DynamicAmounts.creaturesYouControl())
        effect = Effects.CreateToken(
            power = 0, toughness = 0, count = 1,
            creatureTypes = setOf("Elemental"),
            colors = setOf(Color.GREEN, Color.WHITE),
            characteristicStats = CreatureStats(size, size),
            imageUri = "https://cards.scryfall.io/normal/front/7/e/7ec88cb2-7a77-45ae-b2c8-f8d09452d619.jpg?1783904328",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Aaron Miller"
        flavorText = "It is spring incarnate, its gentle warmth chasing away the last of winter's bite."
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d4ebe8b-8d2f-4534-994e-e387f23cbe1d.jpg?1783912569"
    }
}
