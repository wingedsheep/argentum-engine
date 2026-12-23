package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val InsidiousBookworms = card("Insidious Bookworms") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Worm"
    power = 1
    toughness = 1
    oracleText = "When this creature dies, you may pay {1}{B}. If you do, target player discards a card at random."

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(Targets.Player)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}{B}"),
            then = Patterns.Hand.discardRandom(1, t)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51a"
        artist = "Greg Simanson"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4bfb7c7e-5a0a-4d4d-be98-ffed0386592b.jpg?1783947189"
    }
}
