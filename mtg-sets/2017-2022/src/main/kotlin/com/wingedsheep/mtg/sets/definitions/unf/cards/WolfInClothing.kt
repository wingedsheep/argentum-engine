package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WolfInClothing = card("Wolf in _____ Clothing") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Wolf Guest"
    power = 2
    toughness = 3
    oracleText = "When this creature enters, you may put a name sticker on it. When you do, up to X target creatures each get -1/-1 until end of turn, where X is the number of unique vowels on that sticker. (The vowels are A, E, I, O, U, and Y.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PutSticker(
            StickerKind.NAME, recipient = EffectTarget.Self, storeVowelsAs = "vowels",
            whenPlaced = Effects.ReflexiveTrigger(Effects.Nothing, optional = false) {
                val creatures = targets(TargetFilter.Creature, optional = true, dynamicMaxCount = DynamicAmounts.storedNumber("vowels"))
                effect = Effects.ForEachTargetOf(creatures, Effects.ModifyStats(-1, -1, EffectTarget.IterationEntity))
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "95"
        artist = "April Prime"
        flavorText = "\"And to think, I came in here looking for someone to eat.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d009df3-4a15-4614-b365-ac42755b386f.jpg?1783920573"
        ruling("2022-10-07", "Putting a name sticker on this creature later won’t cause the reflexive triggered ability to trigger.")
        ruling("2022-10-07", "This creature’s enters-the-battlefield ability goes on the stack without any targets. As it resolves, you may put a name sticker on this creature. Doing so causes the reflexive triggered ability to trigger. You choose the targets for that ability as it goes on the stack.")
    }
}
