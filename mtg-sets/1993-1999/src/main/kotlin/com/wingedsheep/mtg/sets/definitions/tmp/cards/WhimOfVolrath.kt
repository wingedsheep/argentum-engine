package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.TextWordCategory
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WhimOfVolrath = card("Whim of Volrath") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Buyback {2} (You may pay an additional {2} as you cast this spell. If you do, put this card into " +
        "your hand as it resolves.)\n" +
        "Change the text of target permanent by replacing all instances of one color word with another or " +
        "one basic land type with another until end of turn. (For example, you may change \"nonred " +
        "creature\" to \"nongreen creature\" or \"plainswalk\" to \"swampwalk.\")"

    keywordAbility(KeywordAbility.buyback("{2}"))

    spell {
        val t = target(TargetFilter.Permanent)
        effect = Effects.ChangeWordInText(
            setOf(TextWordCategory.COLOR_WORD, TextWordCategory.BASIC_LAND_TYPE),
            t
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "102"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e259da60-c8bc-4a77-98ed-e529dc067732.jpg?1783946647"
        ruling("2004-10-04", "Can target a card with no appropriate words on it, or even one with no words at all.")
        ruling("2004-10-04", "It can’t change a word to the same word. It must be a different word.")
        ruling("2004-10-04", "Alters all occurrences of the chosen word in the text box and the type line of the given card.")
        ruling("2004-10-04", "It only changes what is printed on the card (or set on a token when it was created or set by a copy effect). It will not change any effects that are on the permanent.")
        ruling("2004-10-04", "You choose the words to change on resolution.")
        ruling("2004-10-04", "You can’t change proper nouns (i.e. card names) such as “Island Fish Jasconius”.")
        ruling("2004-10-04", "It can be used to change a land’s type from one basic land type to another. For example, Forest can be changed to Island so it produces blue mana. It doesn’t change the name of any permanent.")
    }
}
