package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BlizzardStrix = card("Blizzard Strix") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Snow Creature — Bird"
    power = 3
    toughness = 2
    oracleText = "Flash\n" +
        "Flying\n" +
        "When this creature enters, if you control another snow permanent, exile target permanent other than this creature. Return that card to the battlefield under its owner's control at the beginning of the next end step."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouControl(GameObjectFilter.Permanent.snow(), excludeSelf = true)
        val t = target(TargetFilter.Permanent.other())
        effect = Patterns.Exile.exileUntilEndStep(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "42"
        artist = "Suzanne Helmigh"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/217dfa26-d3ad-4fe8-9db4-ddd753a4b679.jpg?1783933150"
        ruling("2019-06-14", "If a token is exiled this way, it will cease to exist and won’t return to the battlefield.")
        ruling("2019-06-14", "Auras attached to the exiled permanent will be put into their owners’ graveyards. Equipment attached to the exiled permanent will become unattached and remain on the battlefield. Any counters on the exiled permanent will cease to exist. Once the exiled permanent returns, it’s considered a new object with no relation to the object that it was.")
        ruling("2019-06-14", "If Blizzard Strix enters the battlefield during a player’s end step, the exiled permanent will remain exiled until the next turn’s end step.")
    }
}
