package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.ShareStickerAbilities
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PinCollection = card("Pin Collection") {
    manaCost = "{X}{W}"
    colorIdentity = "W"
    typeLine = "Artifact — Equipment"
    oracleText = "When this Equipment enters, you may put an ability sticker with ticket cost X or less on it without paying that sticker's ticket cost.\n" +
        "Equipped creature gets +1/+1 and has all abilities of ability stickers on this Equipment.\n" +
        "Equip {2}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PutSticker(StickerKind.ABILITY, recipient = EffectTarget.Self, freeUpTo = DynamicAmounts.xValue())
    }

    staticAbility { ability = ModifyStats(1, 1) }
    staticAbility { ability = ShareStickerAbilities(equippedCreature = true) }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Ben Maier"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54f0d7ac-8145-46e3-a594-dd2668e30c0c.jpg?1783920608"
        ruling("2022-10-07", "Pin Collection will also have the abilities of the ability stickers that are on it. If one of them is an activated ability, both the instance on Pin Collection and the instance the equipped creature has can be activated. If one of them is a triggered ability, each of the two instances (Pin Collection's and equipped creature's) will trigger separately.")
    }
}
