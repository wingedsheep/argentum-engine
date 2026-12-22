package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Stampeding Wildebeests — Visions #121
 * {2}{G}{G}
 * Creature — Antelope Beast
 * 5/4
 * Trample
 * At the beginning of your upkeep, return a green creature you control to its owner's hand.
 *
 * The return is a choice on resolution, not a target (Roaring Primadox's shape, narrowed to green).
 */
val StampedingWildebeests = card("Stampeding Wildebeests") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Antelope Beast"
    power = 5
    toughness = 4
    oracleText = "Trample (This creature can deal excess combat damage to the player or planeswalker it's attacking.)\nAt the beginning of your upkeep, return a green creature you control to its owner's hand."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val creatures = gather(
                CardSource.BattlefieldMatching(
                    filter = GameObjectFilter.Creature.withColor(Color.GREEN),
                    player = Player.You,
                )
            )
            val returned = chooseExactly(
                1,
                from = creatures,
                prompt = "Return a green creature you control to its owner's hand",
                useTargetingUI = true
            )
            toHand(returned)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "Randy Gallegos"
        flavorText = "Prayers for rain are answered with the thunder of hooves."
        imageUri = "https://cards.scryfall.io/normal/front/d/d/ddb5f524-fad6-4a63-b20f-3348a844fefa.jpg?1783946980"
        ruling("2004-10-04", "The ability that returns a creature doesn’t target anything. You can return a creature with shroud or protection from green, for example. You don’t decide which creature to return until the ability resolves. If you control no other green creatures, you must return Stampeding Wildebeests itself.")
        ruling("2004-10-04", "You choose a creature and return it all during resolution of the triggered ability. This means that if you have two Wildebeests, there is no way to end up returning only one creature.")
    }
}
