package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.references.Player

val SanctifierEnVec = card("Sanctifier en-Vec") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "Protection from black and from red\n" +
        "When this creature enters, exile all cards that are black or red from all graveyards.\n" +
        "If a black or red permanent, spell, or card not on the battlefield would be put into a graveyard, exile it instead."

    keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))

    keywordAbility(KeywordAbility.protectionFrom(Color.RED))

    val affected = GameObjectFilter.Any.withAnyColor(Color.BLACK, Color.RED)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val cards = gather(Zone.GRAVEYARD, Player.Each, affected)
            exile(cards)
        }
    }

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.EXILE,
            appliesTo = EventPattern.ZoneChangeEvent(filter = affected, to = Zone.GRAVEYARD)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Michael C. Hayes"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8c3cca4-23c0-4c14-ab56-51ba011f5974.jpg?1783926886"
        ruling("2021-06-18", "If a black or red permanent would go to the graveyard at the same time as Sanctifier en-Vec, that permanent will be exiled instead.")
        ruling("2021-06-18", "If a black or red spell causes Sanctifier en-Vec to have lethal damage marked on it or causes it to have 0 toughness, Sanctifier en-Vec will not be put into a graveyard until the next time state-based actions are checked after the spell has finished resolving. In this case, the spell will be exiled instead of going to its owner's graveyard.")
        ruling("2021-06-18", "If a black or red spell causes Sanctifier en-Vec to leave the battlefield as part of its resolution, that spell will go to its owner's graveyard and won't be exiled instead.")
        ruling("2021-11-19", "Sanctifier En-Vec's last ability cares only what the color of the card would be in the zone it's moving from, not what it would be in the graveyard. For example, if a Clone is a copy of a red creature on the battlefield and then dies, the Clone will be exiled. Conversely, if you cast Order, the white half of the split card Order//Chaos, it will not be exiled as it resolves because it is not red before it goes to the graveyard.")
    }
}
