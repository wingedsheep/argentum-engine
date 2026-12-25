package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WorldgorgerDragon = card("Worldgorger Dragon") {
    manaCost = "{3}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Nightmare Dragon"
    power = 7
    toughness = 7
    oracleText = "Flying, trample\n" +
        "When this creature enters, exile all other permanents you control.\n" +
        "When this creature leaves the battlefield, return the exiled cards to the battlefield under their owners' control."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        // ExileGroupAndLink excludes the source and records the cards for the separate return trigger.
        effect = Effects.ExileGroupAndLink(GroupFilter.AllPermanentsYouControl)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99783a2b-a95a-457b-82d6-001933aee5ec.jpg"
        ruling("2022-12-08", "If the Dragon leaves before its first ability resolves, its return trigger resolves first. The other permanents you control are then exiled indefinitely.")
        ruling("2022-12-08", "A returning Aura's controller chooses what it enchants without targeting. It cannot enchant a permanent returning at the same time and stays in exile if there is no legal choice.")
    }
}
