package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WeeChampion = card("Wee Champion") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Child Guest"
    power = 0
    toughness = 1
    oracleText = "Whenever you place a sticker, this creature gets +1/+1 until end of turn. If it's an art sticker, instead put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.you.placesSticker(excludeKind = StickerKind.ART)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.placesSticker(StickerKind.ART)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Raluca Marinescu"
        flavorText = "Nobody had ever won the bear, but then again, nobody had ever wanted it quite as much."
        imageUri = "https://cards.scryfall.io/normal/front/7/3/7338aa7e-09d0-485c-a223-9395ed9704e3.jpg?1783920559"
    }
}
