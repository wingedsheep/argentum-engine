package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Mycoid Shepherd
 * {1}{G}{G}{W}
 * Creature — Fungus
 * 5/4
 * Whenever this creature or another creature you control with power 5 or greater dies, you may
 * gain 5 life.
 *
 * Two dies triggers: the power condition qualifies only "another creature", so the Shepherd's own
 * death triggers whatever its power was (Scryfall ruling 2009-05-01). Another creature's power is
 * read from last-known information.
 */
val MycoidShepherd = card("Mycoid Shepherd") {
    manaCost = "{1}{G}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Fungus"
    power = 5
    toughness = 4
    oracleText = "Whenever this creature or another creature you control with power 5 or greater dies, " +
        "you may gain 5 life."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.May(Effects.GainLife(5))
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().powerAtLeast(5)).dies()
        effect = Effects.May(Effects.GainLife(5))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Trevor Claxton"
        flavorText = "As pure mana flooded across the shards, it brought a sense of unity even to Jund's " +
            "vicious food chain."
        imageUri = "https://cards.scryfall.io/normal/front/8/3/8331079e-0193-4243-9db9-ec7762a27633.jpg"
    }
}
