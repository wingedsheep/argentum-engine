package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val CrumblingSanctuary = card("Crumbling Sanctuary") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "If damage would be dealt to a player, that player exiles that many cards from the top of their " +
        "library instead."

    replacementEffect(
        ReplaceDamageWith(
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.AnyPlayer),
            replacementEffect = Effects.Pipeline {
                val top = gather(
                    CardSource.TopOfLibrary(DynamicAmounts.wouldBeDamage(), Player.TriggeringPlayer),
                    lookAudience = LookAudience.None
                )
                exile(top, owner = Player.TriggeringPlayer)
            }
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "292"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8fa6d6c-c1cd-46f3-8430-94f67be55bf7.jpg?1783945913"
        ruling("2004-10-04", "If you have no cards in your library, then damage done to you will have no effect since it will get changed into a removal that can’t happen.")
        ruling("2004-10-04", "The ability affects all players.")
    }
}
