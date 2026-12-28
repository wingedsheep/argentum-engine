package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val Rocketship = card("_____ _____ Rocketship") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "When this Vehicle enters, you may put up to two name stickers on it.\n" +
        "Whenever this Vehicle attacks, choose a letter. This Vehicle gets +1/+1 until end of turn for each name sticker on it that begins with the chosen letter.\n" +
        "Crew 2"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PutSticker(StickerKind.NAME, recipient = EffectTarget.Self, whenPlaced = Effects.PutSticker(StickerKind.NAME, EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val letters = ('A'..'Z').map { letter ->
            val count = DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.NameStickers(initial = letter.toString()))
            EffectChoice(letter.toString(), Effects.ModifyStats(count, count, EffectTarget.Self))
        }
        effect = Effects.ChooseAction(letters, prompt = "Choose a letter")
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "191"
        artist = "Ralph Horsley"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97957307-f8ec-412f-a720-9b03b93fac56.jpg?1783920530"
        ruling("2022-10-07", "When determining what a name begins with, ignore all spaces and punctuation, including blank lines.")
    }
}
