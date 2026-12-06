package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Fledgling Griffin
 * {1}{W}
 * Creature — Griffin
 * 2/2
 * Landfall — Whenever a land you control enters, this creature gains flying until end of turn.
 */
val FledglingGriffin = card("Fledgling Griffin") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Griffin"
    power = 2
    toughness = 2
    oracleText = "Landfall — Whenever a land you control enters, this creature gains flying until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "5"
        artist = "Christopher Moeller"
        flavorText = "\"We're making progress, but its desire to explore still far exceeds its ability.\"\n" +
            "—Amadi, Halimar griffin-master"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/1739550d-3bd8-421b-b2a9-95dd3bff2ce2.jpg"
    }
}
