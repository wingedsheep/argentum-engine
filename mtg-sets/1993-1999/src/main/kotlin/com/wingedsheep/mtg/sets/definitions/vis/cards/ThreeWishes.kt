package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.LookAudience
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThreeWishes = card("Three Wishes") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Exile the top three cards of your library face down. You may look at those cards for as long as " +
        "they remain exiled. Until your next turn, you may play those cards. At the beginning of your next " +
        "upkeep, put any of those cards you didn't play into your graveyard."

    spell {
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(3), lookAudience = LookAudience.None)
            val exiled = moveTracked(
                cards,
                CardDestination.ToZone(Zone.EXILE),
                faceDown = FaceDownMode.HIDDEN,
                lookableInExile = true
            )
            run(Effects.GrantMayPlayFromExile(
                exiled,
                expiry = MayPlayExpiry.UntilControllerStep(Step.UNTAP, includeCurrentTurn = false)
            ))
            run(Effects.CreateDelayedTrigger(
                step = Step.UPKEEP,
                fireOnPlayer = EffectTarget.Controller,
                timing = DelayedTriggerTiming.NEXT_TURN,
                carry = listOf(exiled),
                effect = Effects.Pipeline { toGraveyard(exiled) }
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "George Pratt"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/dbb2b253-7023-44d1-963b-eae98d48f498.jpg?1783946998"
        ruling("2004-10-04", "You can only play them before the start of your upkeep. Between the start of your upkeep and putting the extra cards into the graveyard, you can’t play them.")
        ruling("2004-10-04", "To “play a card” is to either cast a spell or to put a land onto the battlefield using the main phase special action.")
        ruling("2004-10-04", "You can look at the three exiled cards at any time.")
    }
}
