package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DonorCards
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards
import com.wingedsheep.sdk.scripting.RevealTopOfLibrary

/**
 * Skill Borrower
 * {2}{U}
 * Artifact Creature — Human Wizard
 * 1/3
 * Play with the top card of your library revealed.
 * As long as the top card of your library is an artifact or creature card, this creature has all
 * activated abilities of that card. (If any of the abilities use that card's name, use this
 * creature's name instead.)
 *
 * The Conspicuous Snoop shape: the `TOP_OF_YOUR_LIBRARY` pool of [HasAllActivatedAbilitiesOfCards],
 * narrowed to artifact or creature cards and re-read live as the top card changes.
 */
val SkillBorrower = card("Skill Borrower") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Human Wizard"
    power = 1
    toughness = 3
    oracleText = "Play with the top card of your library revealed.\n" +
        "As long as the top card of your library is an artifact or creature card, this creature has all " +
        "activated abilities of that card. (If any of the abilities use that card's name, use this " +
        "creature's name instead.)"

    staticAbility { ability = RevealTopOfLibrary }

    staticAbility {
        ability = HasAllActivatedAbilitiesOfCards(
            donors = DonorCards.TOP_OF_YOUR_LIBRARY,
            cardFilter = GameObjectFilter.CreatureOrArtifact,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Shelly Wan"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac7ac7c8-8e01-4f80-a3fa-d533cb594d7c.jpg?1783942571"
        ruling("2008-10-01", "If an effect tells you to draw several cards, reveal each one before you draw it. Skill Borrower will momentarily gain the activated abilities of artifact and creature cards revealed this way, but you won't be able to activate those abilities while the effect is still happening.")
        ruling("2008-10-01", "If the top card of your library changes while you're activating one of Skill Borrower's activated abilities gained from that card, the ability will still be activated and will resolve normally even though Skill Borrower has lost that ability.")
        ruling("2008-10-01", "Skill Borrower may gain activated abilities that it can't use. For example, if the top card of your library is an artifact or creature card with cycling, Skill Borrower will have cycling. However, since cycling can't be activated from the battlefield, this won't have any significant benefit. The same is true for unearth.")
    }
}
