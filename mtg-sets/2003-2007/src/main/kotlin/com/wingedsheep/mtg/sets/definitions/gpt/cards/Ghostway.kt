package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Ghostway = card("Ghostway") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile each creature you control. Return those cards to the battlefield under their owner's control at the beginning of the next end step."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GroupFilter.AllCreaturesYouControl)
            val exiled = moveTracked(creatures, CardDestination.ToZone(Zone.EXILE))
            run(Effects.CreateDelayedTrigger(
                step = Step.END,
                carry = listOf(exiled),
                effect = Effects.Pipeline {
                    move(exiled, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
                }
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Jim Murray"
        flavorText = "\"I watched its blade swing through me, but I was hollow, empty. I saw its face contort in rage but could not hear it snarl.\"\n—Klattic, Boros legionnaire"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b83d750-16d9-41e4-b823-3295c5f6b319.jpg"
        ruling("2024-01-12", "If a creature token is exiled, it ceases to exist. It won't be returned to the battlefield.")
        ruling("2024-01-12", "Auras attached to the exiled creatures will be put into their owners' graveyards. Equipment attached to the exiled creatures will become unattached and remain on the battlefield. Any counters on the exiled creatures will cease to exist.")
    }
}
