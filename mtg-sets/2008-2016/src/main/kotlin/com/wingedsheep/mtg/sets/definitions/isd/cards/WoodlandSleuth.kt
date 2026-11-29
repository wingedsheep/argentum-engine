package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Woodland Sleuth
 * {3}{G}
 * Creature — Human Scout
 * 2/3
 * Morbid — When this creature enters, if a creature died this turn, return a creature card at
 * random from your graveyard to your hand.
 */
val WoodlandSleuth = card("Woodland Sleuth") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Scout"
    oracleText =
        "Morbid — When this creature enters, if a creature died this turn, return a creature card at random from your graveyard to your hand."
    power = 2
    toughness = 3

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.CreatureDiedThisTurn
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature))
            val chosen = chooseRandom(1, from = creatures)
            toHand(chosen)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "210"
        artist = "Tomasz Jedruszek"
        flavorText = "\"Whatever did this is near. Death reversion has not yet occurred. Be alert!\""
        imageUri =
            "https://cards.scryfall.io/normal/front/3/0/3088a924-58c6-4ab7-baf0-842d6688fcec.jpg?1783940907"
        ruling("2011-09-22", "The creature card isn't chosen at random until the ability resolves.")
        ruling("2011-09-22", "Woodland Sleuth could die in response to its own morbid ability. If this happens, the ability could return Woodland Sleuth to its owner's hand.")
    }
}
