package com.wingedsheep.mtg.sets.definitions.drc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.references.Player

val AdaptiveOmnitool = card("Adaptive Omnitool") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+1 for each artifact you control.\n" +
        "Whenever equipped creature attacks, look at the top six cards of your library. You may reveal an " +
        "artifact card from among them and put it into your hand. Put the rest on the bottom of your " +
        "library in a random order.\n" +
        "Equip {3}"

    val artifacts = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count()

    staticAbility {
        ability = GrantDynamicStats(Filters.EquippedCreature, artifacts, artifacts)
    }

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Patterns.Library.lookAtTopRevealMatchingToHand(
            6, GameObjectFilter.Artifact,
            "You may reveal an artifact card and put it into your hand"
        )
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Adrián Rodríguez Pérez"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1603aab8-731c-407a-bb44-625c36ace43e.jpg?1783907750"
    }
}
