package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Word of Seizing — Time Spiral #188
 * {3}{R}{R}
 * Instant
 * Split second
 * Untap target permanent and gain control of it until end of turn. It gains haste until end of turn.
 */
val WordOfSeizing = card("Word of Seizing") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or " +
        "activate abilities that aren't mana abilities.)\n" +
        "Untap target permanent and gain control of it until end of turn. It gains haste until end of turn."

    keywords(Keyword.SPLIT_SECOND)

    spell {
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.Untap(permanent) then
            Effects.GainControl(permanent, Duration.EndOfTurn) then
            Effects.GrantKeyword(Keyword.HASTE, permanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "188"
        artist = "Vance Kovacs"
        flavorText = "\"Obey!\""
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6db3c98-ec84-4686-bc21-c8572a736e62.jpg?1783943214"
        ruling("2021-03-19", "Players still get priority while a card with split second is on the stack; their options are just limited to mana abilities and certain special actions.")
        ruling("2021-03-19", "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the Void. If one does, its controller puts it on the stack and chooses targets for it, if any. Those abilities will resolve as normal.")
        ruling("2021-03-19", "After a spell with split second resolves (or otherwise leaves the stack), players may again cast spells and activate abilities before the next object on the stack resolves.")
    }
}
