package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val MakeASplash = card("Make a _____ Splash") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Flash\n" +
        "When this enchantment enters, you may put a name sticker on it.\n" +
        "Whenever you put a sticker on this enchantment, tap up to X target creatures, where X is the number of u's in name stickers on this enchantment."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PutSticker(StickerKind.NAME, recipient = EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.placesSticker(onSelf = true)
        val count = DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.NameStickers(countLetter = "u"))
        targets(TargetFilter.Creature, optional = true, dynamicMaxCount = count)
        effect = Effects.TapEachTarget()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Leonardo Santanna"
        flavorText = "The largest dunk tank in forty-seven galaxies."
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a10b13c-ad97-49a7-9026-dcbd3599ce4c.jpg?1783920593"
        ruling("2022-10-07", "Once the last ability triggers and targets are chosen, changing the number of u’s in name stickers on this enchantment won’t change the number of targets.")
        ruling("2022-10-07", "The last ability will trigger whenever you put any kind of sticker on this enchantment, not just name stickers, although only u’s in name stickers will count toward the number of targets. Notably, u’s in ability and art stickers won’t count.")
    }
}
