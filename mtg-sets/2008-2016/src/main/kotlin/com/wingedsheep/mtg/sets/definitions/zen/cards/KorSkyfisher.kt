package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Kor Skyfisher
 * {1}{W}
 * Creature — Kor Soldier
 * 2/3
 *
 * Flying
 * When this creature enters, return a permanent you control to its owner's hand.
 *
 * The return is not targeted: the permanent is chosen on resolution, and Kor Skyfisher itself is a
 * legal choice.
 */
val KorSkyfisher = card("Kor Skyfisher") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Soldier"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, return a permanent you control to its owner's hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val yourPermanents = gather(CardSource.BattlefieldMatching(filter = GameObjectFilter.Permanent, player = Player.You))
            val returned = chooseExactly(
                1,
                from = yourPermanents,
                prompt = "Return a permanent you control to its owner's hand",
                useTargetingUI = true,
            )
            toHand(returned)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23"
        artist = "Dan Murayama Scott"
        flavorText = "\"Sometimes I snare the unexpected, but I know its purpose will be revealed in time.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb2e9465-f5ba-4c7b-9f03-d40dc8394acd.jpg?1783942172"
    }
}
