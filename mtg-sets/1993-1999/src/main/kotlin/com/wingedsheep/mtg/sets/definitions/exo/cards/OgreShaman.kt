package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val OgreShaman = card("Ogre Shaman") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre Shaman"
    power = 3
    toughness = 3
    oracleText = "{2}, Discard a card at random: This creature deals 2 damage to any target."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.DiscardAtRandom(1))
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Paolo Parente"
        flavorText = "Ogre shamans must be bright enough to learn their invocations and dim enough to use them."
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb3224ac-9b60-48cf-9734-86768fd370ac.jpg?1783946511"
    }
}
