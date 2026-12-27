package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ShimmeringGlasskite = card("Shimmering Glasskite") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever this creature becomes the target of a spell or ability for the first time each turn, counter that spell or ability."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.becomesTarget(firstTimeEachTurn = true)
        effect = Effects.CounterTargetingSource()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "John Avon"
        flavorText = "A child's whisper could crack its shell, but not even an oni's scream could penetrate it."
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94bfedca-5a85-41e9-94be-67ed16bd634e.jpg?1783944203"
    }
}
