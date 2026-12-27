package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val YourMistakeIsMyTriumph = card("Your Mistake Is My Triumph") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, each player mills three cards. Then you put a permanent card from among the milled cards onto the battlefield under your control."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Pipeline {
            val milled = collectFrom(Player.ActivePlayerFirst) {
                val cards = gather(CardSource.TopOfLibrary(3, Player.You, isMill = true))
                moveTracked(cards, CardDestination.ToZone(Zone.GRAVEYARD, Player.You))
            }
            val permanent = chooseExactly(
                1, milled,
                filter = GameObjectFilter.Permanent.currentlyIn(Zone.GRAVEYARD),
                prompt = "Choose a permanent card to put onto the battlefield"
            )
            move(permanent, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "364"
        artist = "Eli Minaya"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b7b3cd0-aff1-4830-bc86-9f6f74c7fa15.jpg?1783909530"
        ruling("2024-09-20", "If an Aura is put onto the battlefield without being cast, the Aura's controller-to-be chooses what it will enchant as it comes back onto the battlefield. An Aura put onto the battlefield this way doesn't target anything (so it could be attached to an opponent's permanent with hexproof, for example), but the Aura's enchant ability restricts what it can be attached to. If the Aura can't legally be attached to anything, it remains in its current zone.")
    }
}
