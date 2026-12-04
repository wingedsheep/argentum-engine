package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Corpse Cur — Scars of Mirrodin #147
 * {4} · Artifact Creature — Phyrexian Dog · 2/2
 *
 * Infect
 * When this creature enters, you may return target creature card with infect from your graveyard
 * to your hand.
 */
val CorpseCur = card("Corpse Cur") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Dog"
    power = 2
    toughness = 2
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to " +
        "players in the form of poison counters.)\n" +
        "When this creature enters, you may return target creature card with infect from your graveyard " +
        "to your hand."

    keywords(Keyword.INFECT)

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        val t = target(
            TargetFilter(GameObjectFilter.Creature.withKeyword(Keyword.INFECT).ownedByYou(), zone = Zone.GRAVEYARD)
        )
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "147"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c6e19a1-b9ea-4724-96d6-63c4b4967257.jpg?1783941711"
    }
}
