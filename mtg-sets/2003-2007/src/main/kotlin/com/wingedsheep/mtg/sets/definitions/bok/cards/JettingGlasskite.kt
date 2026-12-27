package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val JettingGlasskite = card("Jetting Glasskite") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature becomes the target of a spell or ability for the first time each turn, counter that spell or ability."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.becomesTarget(firstTimeEachTurn = true)
        effect = Effects.CounterTargetingSource()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "38"
        artist = "Shishizaru"
        flavorText = "The bolt struck with a flash and there was a terrible sound, as of glass shattering, but the creature was unharmed."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3015369-df39-44cb-ba16-533f7ad5824d.jpg?1783944206"
    }
}
