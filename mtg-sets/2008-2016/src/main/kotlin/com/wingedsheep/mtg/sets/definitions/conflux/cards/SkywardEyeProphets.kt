package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Skyward Eye Prophets
 * {3}{G}{W}{U}
 * Creature — Human Wizard
 * 3/3
 * Vigilance
 * {T}: Reveal the top card of your library. If it's a land card, put it onto the battlefield.
 * Otherwise, put it into your hand.
 *
 * Same reveal-then-branch pipeline as Thrasios, Triton Hero: the nonland branch moves the
 * revealed card to hand (not a draw), and the land enters untapped.
 */
val SkywardEyeProphets = card("Skyward Eye Prophets") {
    manaCost = "{3}{G}{W}{U}"
    colorIdentity = "GWU"
    typeLine = "Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "Vigilance\n" +
        "{T}: Reveal the top card of your library. If it's a land card, put it onto the battlefield. Otherwise, put it into your hand."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            reveal(top, fromZone = Zone.LIBRARY)
            ifNotEmpty(top, filter = GameObjectFilter.Land) {
                move(top, CardDestination.ToZone(Zone.BATTLEFIELD))
            } orElse {
                move(top, CardDestination.ToZone(Zone.HAND))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "125"
        artist = "Matt Stewart"
        flavorText = "They lament the doom that is coming to Bant without realizing the part their own leaders have played in it."
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8125473-a296-4032-bacd-1c1b96819cf9.jpg?1783942464"
    }
}
