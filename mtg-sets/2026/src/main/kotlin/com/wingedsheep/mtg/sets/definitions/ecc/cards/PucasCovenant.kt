package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PucasCovenant = card("Puca's Covenant") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control with a counter on it dies, you may return another target " +
        "permanent card with mana value less than or equal to the number of counters on that creature from " +
        "your graveyard to your hand. Do this only once each turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withAnyCounter()).dies()
        effectOncePerTurn = true
        val t = target(
            TargetFilter(
                GameObjectFilter.Permanent.ownedByYou().manaValueAtMostDynamic(DynamicAmounts.lastKnownCounterCount()),
                zone = Zone.GRAVEYARD
            ).otherThanTriggeringEntity()
        )
        effect = Effects.May(Effects.ReturnToHandFromGraveyard(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Daria Aksenova"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/1966dbd2-963a-4d37-ab26-c0a0715f523f.jpg?1783904602"
        ruling("2025-11-17", "If a permanent card in a graveyard has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
    }
}
