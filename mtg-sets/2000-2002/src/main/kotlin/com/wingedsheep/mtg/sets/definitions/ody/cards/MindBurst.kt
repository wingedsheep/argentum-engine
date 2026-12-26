package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val MindBurst = card("Mind Burst") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player discards X cards, where X is one plus the number of cards named Mind Burst in all " +
        "graveyards."

    spell {
        val t = target(Targets.Player)
        val count = 1 + DynamicAmounts.count(
            Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.named("Mind Burst")
        )
        effect = Effects.Discard(count, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "148"
        artist = "Marc Fishman"
        flavorText = "As haunting as a zombie's curse."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c07889a1-1582-4f14-8925-fa21a1a5fd65.jpg?1783945243"
    }
}
