package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntryCharacteristics
import com.wingedsheep.sdk.scripting.ModeOption

/**
 * Aquamorph Entity
 * {2}{U}{U}
 * Creature — Shapeshifter
 * Power/toughness: star/star
 *
 * As this creature enters or is turned face up, it becomes your choice of 5/1 or 1/5.
 * Morph {2}{U}
 *
 * One [EntersWithChoice] asked at both moments ([EntersWithChoice.alsoAsTurnedFaceUp]). The chosen
 * size is part of its copiable values, so a creature that becomes a copy of it has the same size.
 */
val AquamorphEntity = card("Aquamorph Entity") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    // Printed power/toughness are star/star: a 0/0 anywhere but the battlefield.
    power = 0
    toughness = 0
    oracleText = "As this creature enters or is turned face up, it becomes your choice of 5/1 or 1/5.\n" +
        "Morph {2}{U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time " +
        "for its morph cost.)"

    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.MODE,
            modeOptions = listOf(
                ModeOption(id = "5/1", label = "5/1", becomes = EntryCharacteristics(5, 1)),
                ModeOption(id = "1/5", label = "1/5", becomes = EntryCharacteristics(1, 5)),
            ),
            alsoAsTurnedFaceUp = true,
        )
    )

    morph = "{2}{U}"

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Brian Despain"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/9781ab73-5c79-41f3-b319-c9299b03353a.jpg?1783943165"
    }
}
