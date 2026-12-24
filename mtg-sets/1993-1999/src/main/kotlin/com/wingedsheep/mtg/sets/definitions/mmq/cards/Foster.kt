package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder

val Foster = card("Foster") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control dies, you may pay {1}. If you do, reveal cards from the top of " +
        "your library until you reveal a creature card. Put that card into your hand and the rest into " +
        "your graveyard."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dies()
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}"),
            then = Patterns.Library.revealUntilMatchToHand(
                filter = GameObjectFilter.Creature,
                restDestination = CardDestination.ToZone(Zone.GRAVEYARD),
                restOrder = CardOrder.ControllerChooses
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "247"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be54e1d7-1388-4184-ad0d-dde4b0a3d02d.jpg?1783945926"
    }
}
