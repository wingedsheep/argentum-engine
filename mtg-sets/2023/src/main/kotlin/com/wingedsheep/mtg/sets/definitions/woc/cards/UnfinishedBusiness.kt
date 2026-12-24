package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val UnfinishedBusiness = card("Unfinished Business") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Return target creature card from your graveyard to the battlefield, then return up to two target " +
        "Aura and/or Equipment cards from your graveyard to the battlefield attached to that creature. (If " +
        "the Auras can't enchant that creature, they remain in your graveyard.)"

    spell {
        val creature = target(TargetFilter.CreatureInYourGraveyard)
        targets(
            TargetFilter(GameObjectFilter.Any.ownedByYou().withAnySubtype("Aura", "Equipment"), zone = Zone.GRAVEYARD),
            count = 2, minCount = 0
        )
        effect = Effects.Pipeline {
            val host = storeEntity(creature)
            val attachments = exclude(gather(CardSource.ChosenTargets), host)
            move(host, CardDestination.ToZone(Zone.BATTLEFIELD))
            move(attachments, CardDestination.ToZone(Zone.BATTLEFIELD), attachTo = host.asTarget)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Mark Zug"
        flavorText = "\"My story ends when I say so.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08f320ca-d039-4e91-bf64-810d10d4cc8b.jpg?1783914989"
        ruling("2023-09-01", "Any target Equipment cards that can't legally be attached to the creature will enter the battlefield unattached.")
    }
}
