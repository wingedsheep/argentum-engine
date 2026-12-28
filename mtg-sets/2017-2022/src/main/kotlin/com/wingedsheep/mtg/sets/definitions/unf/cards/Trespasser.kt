package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val Trespasser = card("_____ _____ _____ Trespasser") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Rogue Guest"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, you may put a name sticker on it.\n" +
        "{3}{U}: This creature gets +1/+0 until end of turn for each name sticker on it. It can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PutSticker(StickerKind.NAME, recipient = EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{U}")
        val count = DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.NameStickers())
        effect = Effects.ModifyStats(count, DynamicAmounts.fixed(0), EffectTarget.Self) then
            Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "61"
        artist = "Igor Grechanyi"
        flavorText = "\"All you gotta do is walk with purpose. And run with purpose. And clear a five-foot gate with purpose.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1cacc52b-9e52-42d3-a152-0c96ff55ab44.jpg?1783920591"
        ruling("2022-10-07", "You can activate this creature’s last ability even if it doesn’t have any name stickers on it.")
        ruling("2022-10-07", "Activating the last ability after blockers have been declared won’t change or undo any blocks.")
    }
}
