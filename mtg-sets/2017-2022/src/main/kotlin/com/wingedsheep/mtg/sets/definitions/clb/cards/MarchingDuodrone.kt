package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MarchingDuodrone = card("Marching Duodrone") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks, each player creates a Treasure token. (It's an artifact with " +
        "\"{T}, Sacrifice this token: Add one mana of any color.\")"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachPlayer(Player.Each, Effects.CreateTreasure(controller = EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "321"
        artist = "Sean Murray"
        flavorText = "\"One-two! One-two! One-two! One-two!\""
        imageUri = "https://cards.scryfall.io/normal/front/8/2/822e46fc-1ebc-4151-bfd3-333fa6b77816.jpg?1783922671"
    }
}
