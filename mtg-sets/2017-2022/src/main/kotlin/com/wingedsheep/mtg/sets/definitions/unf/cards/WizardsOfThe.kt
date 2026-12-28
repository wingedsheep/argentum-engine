package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WizardsOfThe = card("Wizards of the _____") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard Performer"
    power = 3
    toughness = 1
    oracleText = "When this creature enters, you may put a name sticker on it, then look at the top X cards of your library, where X is the number of unique vowels on that sticker. Put one of those cards into your hand and the rest on the bottom of your library in any order. (The vowels are A, E, I, O, U, and Y.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val vowels = DynamicAmounts.storedNumber("vowels")
        effect = Effects.PutSticker(StickerKind.NAME, recipient = EffectTarget.Self, storeVowelsAs = "vowels") then
            Effects.Pipeline {
                val cards = gather(CardSource.TopOfLibrary(vowels))
                val (chosen, rest) = chooseExactlySplit(1, cards, prompt = "Choose a card to put into your hand")
                toHand(chosen)
                toLibraryBottom(rest)
            }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "64"
        artist = "Anna Christenson"
        flavorText = "Magic is the name of the game."
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd0df840-e050-42b9-8f81-6682fe16d377.jpg?1783920587"
    }
}
