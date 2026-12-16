package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.transmute
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Tolaria West — Future Sight #173
 * Land
 *
 * This land enters tapped.
 * {T}: Add {U}.
 * Transmute {1}{U}{U}
 *
 * A land has no mana cost, so its mana value is 0 and the shared `transmute` helper compiles the
 * search to "a card with mana value 0" — which finds lands as well as {0}-cost and X-cost cards.
 */
val TolariaWest = card("Tolaria West") {
    manaCost = ""
    colorIdentity = "U"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {U}.\n" +
        "Transmute {1}{U}{U} ({1}{U}{U}, Discard this card: Search your library for a card with mana value 0, " +
        "reveal it, put it into your hand, then shuffle. Transmute only as a sorcery.)"

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    transmute("{1}{U}{U}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "173"
        artist = "Khang Le"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9e80f06-ea05-4151-920f-7ddc88952169.jpg?1783943089"
        ruling("2021-03-19", "Cards with mana cost {0} (like Pact of Negation) and cards with no mana cost (like Ancestral Vision and Tolaria West itself) have mana value 0.")
        ruling("2021-03-19", "Cards with mana cost {X}, {X}{X}, or {X}{X}{X} have mana value 0.")
    }
}
