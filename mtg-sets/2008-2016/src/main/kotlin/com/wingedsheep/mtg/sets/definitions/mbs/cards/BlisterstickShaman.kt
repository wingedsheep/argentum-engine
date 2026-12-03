package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Blisterstick Shaman
 * {2}{R}
 * Creature — Goblin Shaman
 * 2/1
 * When this creature enters, it deals 1 damage to any target.
 */
val BlisterstickShaman = card("Blisterstick Shaman") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, it deals 1 damage to any target."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Svetlin Velinov"
        flavorText = "A productive warren requires a good deal of prodding."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8187e90-6a60-4ed0-9b3a-3a679743b7d0.jpg"
    }
}
