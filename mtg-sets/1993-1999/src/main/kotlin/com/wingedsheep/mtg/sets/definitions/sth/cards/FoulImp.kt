package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FoulImp = card("Foul Imp") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Imp"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, you lose 2 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.LoseLife(2, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Jim Nelson"
        flavorText = "The imp, unaware of its own odor, paused to catch its breath . . . and promptly died."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e35ab62e-d6c6-448c-bbe0-42abe5780adc.jpg?1783946563"
        ruling("2004-10-04", "You can cast this if you have less than 2 life, since the life is lost as an effect and not a payment.")
    }
}
