package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OrochiColony = card("Orochi Colony") {
    colorIdentity = ""
    typeLine = "Plane — Kamigawa"
    oracleText = "Whenever a creature you control deals combat damage to a player, you may search your library for a basic land card, put it onto the battlefield tapped, then shuffle.\nWhenever chaos ensues, target creature can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.May(
            Patterns.Library.searchLibrary(
                GameObjectFilter.BasicLand, destination = SearchDestination.BATTLEFIELD, entersTapped = true
            )
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, target(TargetFilter.Creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "152"
        artist = "Charles Urbach"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/12655e0d-bb32-4aff-940a-fe14675629ca.jpg?1783917211"
    }
}
