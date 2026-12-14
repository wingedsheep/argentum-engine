package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntryCharacteristics
import com.wingedsheep.sdk.scripting.ModeOption

/**
 * Primal Plasma
 * {3}{U}
 * Creature — Elemental Shapeshifter
 * Power/toughness: star/star
 *
 * As this creature enters, it becomes your choice of a 3/3 creature, a 2/2 creature with flying, or
 * a 1/6 creature with defender.
 *
 * Each [EntersWithChoice] MODE option `becomes` its shape: the chosen size and keyword are part of
 * its copiable values. A creature that becomes a copy of it is that shape without choosing; one
 * entering as a copy makes its own choice on top, keeping the copied flying or defender.
 */
val PrimalPlasma = card("Primal Plasma") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental Shapeshifter"
    // Printed power/toughness are star/star: a 0/0 anywhere but the battlefield.
    power = 0
    toughness = 0
    oracleText = "As this creature enters, it becomes your choice of a 3/3 creature, a 2/2 creature with " +
        "flying, or a 1/6 creature with defender."

    replacementEffect(
        EntersWithChoice(
            choiceType = ChoiceType.MODE,
            modeOptions = listOf(
                ModeOption(id = "3/3", label = "3/3 creature", becomes = EntryCharacteristics(3, 3)),
                ModeOption(
                    id = "2/2 flying", label = "2/2 creature with flying",
                    becomes = EntryCharacteristics(2, 2, keywords = setOf(Keyword.FLYING)),
                ),
                ModeOption(
                    id = "1/6 defender", label = "1/6 creature with defender",
                    becomes = EntryCharacteristics(1, 6, keywords = setOf(Keyword.DEFENDER)),
                ),
            )
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59"
        artist = "Luca Zontini"
        flavorText = "Tocasia brushed the gears and cogs from the table. There, before two wide-eyed brothers, she began a lesson on raw elemental magic."
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bbdd96b-e740-43d0-a1b6-7b9b92cc7993.jpg?1783943158"
        ruling("2021-03-19", "While not on the battlefield, Primal Plasma is a 0/0 creature card. It doesn't have flying or defender.")
        ruling("2021-03-19", "If an object on the battlefield becomes a copy of Primal Plasma, it copies the values determined by its enters-the-battlefield replacement effect.")
        ruling("2021-03-19", "If an object enters the battlefield as a copy of Primal Plasma, it copies the values determined by its enters-the-battlefield replacement effect, but its power and toughness are determined by the copy's own enters-the-battlefield replacement effect. This can cause you to have a 3/3 creature with flying, or a 1/6 creature with flying and defender, for example.")
    }
}
