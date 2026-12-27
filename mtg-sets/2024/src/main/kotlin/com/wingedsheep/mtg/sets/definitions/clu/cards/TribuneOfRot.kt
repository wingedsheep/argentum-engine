package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TribuneOfRot = card("Tribune of Rot") {
    manaCost = "{1}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Creature — Elf Shaman"
    power = 3
    toughness = 3
    oracleText = "Whenever this creature attacks, mill two cards. For each creature card milled this way, create a 1/1 green Saproling creature token."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val creatures = filter(mill(2), GameObjectFilter.Creature)
            run(Effects.CreateToken(count = creatures.count, power = 1, toughness = 1, colors = setOf(Color.GREEN), creatureTypes = setOf("Saproling")))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Diana Cearley"
        flavorText = "\"I bestow upon you a great honor—your flesh alone will nourish a new generation of saprolings.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e60890ef-daf7-4542-9813-6c6a6e0ab222.jpg?1783912570"
    }
}
