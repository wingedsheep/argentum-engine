package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SidarJabariOfZhalfir = card("Sidar Jabari of Zhalfir") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Human Knight"
    power = 4
    toughness = 3
    oracleText = "Eminence — Whenever you attack with one or more Knights, if Sidar Jabari is in the command zone " +
        "or on the battlefield, draw a card, then discard a card.\n" +
        "Flying, first strike\n" +
        "Whenever Sidar Jabari deals combat damage to a player, return target Knight creature card from " +
        "your graveyard to the battlefield."

    keywords(Keyword.FLYING, Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.withSubtype("Knight"))
        triggerZones = setOf(Zone.BATTLEFIELD, Zone.COMMAND)
        interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD, Zone.COMMAND)
        effect = Effects.DrawCards(1) then Effects.Discard(1)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter(GameObjectFilter.Creature.withSubtype("Knight").ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.PutOntoBattlefield(t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fc707be-9286-4ba1-90f6-475265d19ed2.jpg?1783917294"
        ruling("2023-04-14", "Sidar Jabari must be on the battlefield or in the command zone at the moment you attack with one or more Knights and also as the triggered ability tries to resolve. Notably, if Sidar Jabari is on the battlefield and its eminence ability triggers, but it's put into the command zone before that ability resolves, that ability won't do anything as it resolves. This is because an object that changes zones is considered a new object.")
    }
}
