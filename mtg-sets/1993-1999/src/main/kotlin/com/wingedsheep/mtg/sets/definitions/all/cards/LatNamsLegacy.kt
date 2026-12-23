package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val LatNamsLegacy = card("Lat-Nam's Legacy") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Shuffle a card from your hand into your library. If you do, draw two cards at the beginning of " +
        "the next turn's upkeep."

    spell {
        effect = Effects.Pipeline {
            val card = chooseExactly(1, gather(Zone.HAND), prompt = "Choose a card to shuffle into your library")
            ifNotEmpty(card) {
                move(card, CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Shuffled))
                run(Effects.CreateDelayedTrigger(
                    step = Step.UPKEEP,
                    timing = DelayedTriggerTiming.NEXT_TURN,
                    effect = Effects.DrawCards(2),
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30a"
        artist = "Tom Wänerstrand"
        flavorText = "\"Lat-Nam has bequeathed us its secrets. With them we shall attain true enlightenment.\"\n—Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3b3420b-424e-4c30-b329-bc4447f121d3.jpg?1783947195"
        ruling("2008-10-01", "Shuffling a card from your hand into your library is mandatory. The effect says “if you do” because performing that action might have been impossible. If you fail to shuffle a card into your library because your hand was empty, you won’t draw any cards.")
    }
}
