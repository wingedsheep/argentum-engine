package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.TextWordCategory
import com.wingedsheep.sdk.scripting.targets.TargetSpellOrPermanent

/**
 * Alter Reality — Torment #22
 * {1}{U} · Instant
 *
 * Change the text of target spell or permanent by replacing all instances of one color word with
 * another. (This effect lasts indefinitely.)
 * Flashback {1}{U}
 *
 * Both words are chosen as it resolves, and they must differ.
 */
val AlterReality = card("Alter Reality") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Change the text of target spell or permanent by replacing all instances of one color word " +
        "with another. (This effect lasts indefinitely.)\n" +
        "Flashback {1}{U} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val subject = target(TargetSpellOrPermanent())
        effect = Effects.ChangeWordInText(setOf(TextWordCategory.COLOR_WORD), subject, Duration.Permanent)
    }

    keywordAbility(KeywordAbility.flashback("{1}{U}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64cd68be-6e6a-4577-8465-a892463b6d6c.jpg?1783945166"
        ruling("2004-10-04", "You choose the words to change on resolution.")
        ruling(
            "2004-10-04",
            "If you change the text of a spell which is to become a permanent, the permanent will retain the " +
                "text change until the effect wears off."
        )
        ruling(
            "2004-10-04",
            "Can target a card with no appropriate words on it, or even one with no words at all."
        )
        ruling("2004-10-04", "It can't change a word to the same word. It must be a different word.")
        ruling(
            "2004-10-04",
            "It only changes what is printed on the card (or set on a token when it was created or set by a " +
                "copy effect). It will not change any effects that are on the permanent."
        )
        ruling(
            "2004-10-04",
            "Changing the text of a spell will not allow you to change the targets of the spell because the " +
                "targets were chosen when the spell was cast. The text change will (probably) cause it to be " +
                "countered since the targets will be illegal."
        )
    }
}
