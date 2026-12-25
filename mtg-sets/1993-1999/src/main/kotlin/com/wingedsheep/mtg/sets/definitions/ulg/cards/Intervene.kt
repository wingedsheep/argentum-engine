package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Intervene = card("Intervene") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell that targets a creature."

    spell {
        target(TargetFilter(GameObjectFilter.Any.targetsMatching(GameObjectFilter.Creature), zone = Zone.STACK))
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Heather Hudson"
        flavorText = "\"At first I simply observed. But I found that without investment in others, life serves no purpose.\"\n—Karn, silver golem"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b0e3894-5dfe-4d03-9996-eebf96c58168.jpg?1783946246"
        ruling("2004-10-04", "If a spell is modal, use the target(s) of the current mode only for this check. Targets for the other modes are never selected.")
        ruling("2004-10-04", "Intervene can only target a spell that is currently targeting a creature.")
        ruling("2004-10-04", "It means “targeting at least one creature” not “exactly one creature”.")
        ruling("2004-10-04", "If the spell’s target leaves the battlefield before this spell resolves, Intervene won’t resolve since it no longer targets a spell that targets a creature.")
    }
}
