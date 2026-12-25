package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HappyHoganBodyguard = card("Happy Hogan, Bodyguard") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Advisor"
    power = 3
    toughness = 3
    oracleText = "Vigilance\n" +
        "When Happy Hogan enters, the owner of target creature an opponent controls puts it into their " +
        "library second from the top or on the bottom."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.PutSecondFromTopOrBottomOfLibrary(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "622"
        artist = "Darius Zablockis"
        flavorText = "\"Move along folks. Move along.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9711fc5-7878-4d38-ac65-46bd720879ab.jpg?1783903075"
    }
}
