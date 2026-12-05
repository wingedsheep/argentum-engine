package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Nighthaze
 * {B}
 * Sorcery
 *
 * Target creature gains swampwalk until end of turn.
 * Draw a card.
 *
 * Rise of the Eldrazi is the card's only printing, so the canonical lives here. Swampwalk is a real
 * keyword granted until end of turn ([Effects.GrantKeyword] defaults to end of turn), followed by
 * an immediate draw. Both effects sit behind the single target: if the creature is an illegal target
 * on resolution the whole spell fizzles and no card is drawn (ruling).
 */
val Nighthaze = card("Nighthaze") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target creature gains swampwalk until end of turn. (It can't be blocked as long as " +
        "defending player controls a Swamp.)\nDraw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.SWAMPWALK, t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "118"
        artist = "Tomasz Jedruszek"
        flavorText = "\"To evade the brood lineages, one must be made dark to all the senses.\"\n" +
            "—Traga, Zulaport runner"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/290b215b-13cb-493a-83f9-f89edfa6b314.jpg?1783941984"
        ruling("2010-06-15", "If the targeted creature is an illegal target by the time the ability resolves, the ability doesn't resolve. You won't draw a card.")
    }
}
