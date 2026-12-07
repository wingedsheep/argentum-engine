package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Architects of Will
 * {2}{U}{B}
 * Artifact Creature — Human Wizard
 * 3/3
 * When this creature enters, look at the top three cards of target player's library, then put them
 * back in any order.
 * Cycling {U/B}
 *
 * The enters trigger is Natural Selection's look-and-reorder without the shuffle: gather the top
 * three of the *target's* library and put them back on top of that library in the order the
 * ability's controller chooses.
 */
val ArchitectsOfWill = card("Architects of Will") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "BU"
    typeLine = "Artifact Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, look at the top three cards of target player's library, " +
        "then put them back in any order.\n" +
        "Cycling {U/B} ({U/B}, Discard this card: Draw a card.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(Targets.Player)
        effect = Effects.Pipeline {
            val looked = gather(CardSource.TopOfLibrary(3, Player.TargetPlayer))
            toLibraryTop(looked, Player.TargetPlayer)
        }
        description = "When this creature enters, look at the top three cards of target player's library, " +
            "then put them back in any order."
    }

    keywordAbility(KeywordAbility.cycling("{U/B}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Matt Stewart"
        flavorText = "This secret society of mages manipulates the beliefs and opinions of others."
        imageUri = "https://cards.scryfall.io/normal/front/e/d/edd69ea7-aab6-4f30-98f4-640cb0a6046c.jpg"
    }
}
