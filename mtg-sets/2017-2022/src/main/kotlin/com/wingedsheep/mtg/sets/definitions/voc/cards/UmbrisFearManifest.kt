package com.wingedsheep.mtg.sets.definitions.voc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val UmbrisFearManifest = card("Umbris, Fear Manifest") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Nightmare Horror"
    power = 1
    toughness = 1
    oracleText = "Umbris gets +1/+1 for each card your opponents own in exile.\n" +
        "Whenever Umbris or another Nightmare or Horror you control enters, target opponent exiles cards " +
        "from the top of their library until they exile a land card."

    val count = DynamicAmounts.count(Player.EachOpponent, Zone.EXILE)

    staticAbility {
        ability = GrantDynamicStats(filter = GroupFilter.source(), powerBonus = count, toughnessBonus = count)
    }

    triggeredAbility {
        trigger = Triggers.a(
            GameObjectFilter.Any.sourceItself() or GameObjectFilter.Permanent.youControl().withAnySubtype("Nightmare", "Horror")
        ).enters()
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val (_, exiled) = gatherUntilMatch(GameObjectFilter.Land, player = t.asPlayer)
            exile(exiled, t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "38"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7aead6a8-bada-42cf-b7cc-0b730f564582.jpg?1783924994"
        ruling("2021-11-19", "Umbris, Fear Manifest's first ability counts all cards your opponents own in exile, not just cards exiled by the second ability.")
    }
}
