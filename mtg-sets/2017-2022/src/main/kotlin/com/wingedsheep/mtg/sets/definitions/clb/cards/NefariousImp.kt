package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val NefariousImp = card("Nefarious Imp") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Imp"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever one or more permanents you control leave the battlefield, scry 1. (Look at the top card " +
        "of your library. You may put that card on the bottom.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Permanent.youControl()).leave()
        effect = Effects.Scry(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "137"
        artist = "Konstantin Porubov"
        flavorText = "It listens to all of their plans and plots creative ways to turn them to ruin."
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0dc61b93-b87a-47f4-b5b5-eedb1db48288.jpg?1783922758"
    }
}
