package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val BallsOfFire = card("_____ Balls of Fire") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, you may put a name sticker on it.\n" +
        "Whenever you put a sticker on this enchantment, it deals damage equal to the number of o's in name stickers on this enchantment to any target."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PutSticker(StickerKind.NAME, recipient = EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.placesSticker(onSelf = true)
        val count = DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.NameStickers(countLetter = "o"))
        effect = Effects.DealDamage(count, target(Targets.Any))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "David Sladek"
        flavorText = "Employees were instructed to refer to meteor showers as \"impromptu fireworks.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb567441-1880-4b34-9c48-6d2c45062eb0.jpg?1783920572"
        ruling("2022-10-07", "The last ability will trigger whenever you put any kind of sticker on this enchantment, not just name stickers, although only o’s in name stickers will count towards the amount of damage dealt. Notably, o’s in ability and art stickers won’t count.")
        ruling("2022-10-07", "Count the number of o’s in name stickers on this enchantment as the last ability resolves to determine how much damage is dealt. If this enchantment is no longer on the battlefield at that time, use the number of o’s its name stickers had when it was last on the battlefield.")
    }
}
