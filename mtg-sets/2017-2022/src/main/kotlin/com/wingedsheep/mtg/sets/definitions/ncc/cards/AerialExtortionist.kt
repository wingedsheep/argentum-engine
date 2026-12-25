package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AerialExtortionist = card("Aerial Extortionist") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird Soldier"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever this creature enters or deals combat damage to a player, exile up to one target nonland " +
        "permanent. For as long as that card remains exiled, its owner may cast it.\n" +
        "Whenever another player casts a spell from anywhere other than their hand, draw a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.dealsCombatDamage(Recipient.AnyPlayer))
        val t = target(TargetFilter.NonlandPermanent, optional = true)
        effect = Effects.ExileAndGrantOwnerPlayPermission(t)
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(requires = setOf(SpellCastPredicate.CastFromZoneOtherThan(Zone.HAND)))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Deruchenko Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/219a1d6c-e886-4d5a-a501-d5149fcd1871.jpg?1786423232"
    }
}
