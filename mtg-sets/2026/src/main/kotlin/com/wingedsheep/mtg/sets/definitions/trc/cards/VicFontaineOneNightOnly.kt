package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VicFontaineOneNightOnly = card("Vic Fontaine, One Night Only") {
    manaCost = "{1}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Artifact Creature — Illusion Performer"
    power = 3
    toughness = 3
    oracleText = "Seek out — Whenever you draw your second card each turn, one or two target creatures each get " +
        "+2/+0 and gain lifelink until end of turn."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.ForEachTargetOf(targets(TargetFilter.Creature, count = 2, minCount = 1),
            Effects.ModifyStats(2, 0, EffectTarget.IterationEntity) then Effects.GrantKeyword(Keyword.LIFELINK, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108"
        artist = "Tony Foti"
        flavorText = "\"If this doesn't raise your temperature, you'd better check the obituary column, because chances are you're in it, pally!\""
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41887da1-5ff0-4785-a3ab-95fff12ca79e.jpg?1793111803"
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
    }
}
