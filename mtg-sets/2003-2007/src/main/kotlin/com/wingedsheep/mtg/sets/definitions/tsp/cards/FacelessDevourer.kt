package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Faceless Devourer
 * {2}{B}
 * Creature — Nightmare Horror
 * 2/1
 * Shadow
 * When this creature enters, exile another target creature with shadow.
 * When this creature leaves the battlefield, return the exiled card to the battlefield under its
 * owner's control.
 *
 * Two separate triggers rather than one "until" duration: if it leaves before the enters trigger
 * resolves, the leaves trigger finds nothing and the creature is then exiled indefinitely. Hence
 * the unconditional [Effects.ExileLinkedToSource], not [Effects.ExileUntilLeaves].
 */
val FacelessDevourer = card("Faceless Devourer") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Nightmare Horror"
    power = 2
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "When this creature enters, exile another target creature with shadow.\n" +
        "When this creature leaves the battlefield, return the exiled card to the battlefield under its owner's control."

    keywords(Keyword.SHADOW)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.OtherCreature.withKeyword(Keyword.SHADOW))
        effect = Effects.ExileLinkedToSource(creature)
        description = "When this creature enters, exile another target creature with shadow."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ReturnLinkedExileUnderOwnersControl()
        description = "When this creature leaves the battlefield, return the exiled card to the battlefield under its owner's control."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d17146f8-d517-4941-b01e-09ecf00ec8e4.jpg?1783943233"
        ruling("2021-03-19", "If Faceless Devourer leaves the battlefield before its first triggered ability has resolved, its last ability triggers. This ability does nothing when it resolves. Then its first ability resolves and exiles the target creature indefinitely.")
        ruling("2021-03-19", "Auras attached to the exiled creature will be put into their owners' graveyards. Equipment attached to the exiled creature will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist. Once the exiled creature returns, it's considered a new object with no relation to the object that it was.")
        ruling("2021-03-19", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2021-03-19", "Three Faceless Devourers entering the battlefield at separate times with no other creatures with shadow on the battlefield will result in an infinite loop. The game ends in a draw unless a player somehow interrupts the loop.")
    }
}
