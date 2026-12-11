package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.TextWordCategory
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mind Bend
 * {U}
 * Instant
 * Change the text of target permanent by replacing all instances of one color word with another
 * or one basic land type with another. This effect lasts indefinitely.
 *
 * Trait Doctoring's text change (both word categories, permanent target) with Sleight of Mind's
 * indefinite duration.
 */
val MindBend = card("Mind Bend") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Change the text of target permanent by replacing all instances of one color word with another " +
        "or one basic land type with another. (For example, you may change \"nonblack creature\" to " +
        "\"nongreen creature\" or \"forestwalk\" to \"islandwalk.\" This effect lasts indefinitely.)"

    spell {
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.ChangeWordInText(TextWordCategory.entries.toSet(), permanent, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Mike Dringenberg"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/952eb6ae-a530-4f4f-92f0-a6602beaa7b2.jpg?1783947106"
        ruling("2004-10-04", "Can target a card with no appropriate words on it, or even one with no words at all.")
        ruling("2004-10-04", "It can’t change a word to the same word. It must be a different word.")
        ruling("2004-10-04", "Alters all occurrences of the chosen word in the text box and the type line of the given card.")
        ruling("2004-10-04", "It only changes what is printed on the card (or set on a token when it was created or set by a copy effect). It will not change any effects that are on the permanent.")
        ruling("2004-10-04", "You choose the words to change on resolution.")
        ruling("2004-10-04", "You can’t change proper nouns (i.e. card names) such as “Island Fish Jasconius”.")
        ruling("2004-10-04", "It can be used to change a land’s type from one basic land type to another. For example, Forest can be changed to Island so it produces blue mana. It doesn’t change the name of any permanent.")
    }
}
