package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BurdenedAerialist = card("Burdened Aerialist") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Pirate"
    power = 3
    toughness = 1
    oracleText = "When this creature enters, create a Treasure token. (It's an artifact with \"{T}, Sacrifice this token: Add one mana of any color.\")\n" +
        "Whenever you sacrifice a token, this creature gains flying until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateTreasure()
    }

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Token)
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "38"
        artist = "Zoltan Boros"
        flavorText = "\"Curse this glorious golden weight!\""
        imageUri = "https://cards.scryfall.io/normal/front/8/3/8387bc7c-2e0a-4ff2-9882-e5e7c92c8463.jpg?1783926881"
        ruling("2021-06-18", "If a blocked creature gains flying after blockers are declared, it won't cause that creature to become unblocked, even if the blocking creature doesn't have flying or reach.")
        ruling("2021-06-18", "Burdened Aerialist's ability will trigger whenever you sacrifice a token for any reason, not just when you sacrifice Treasure tokens.")
    }
}
