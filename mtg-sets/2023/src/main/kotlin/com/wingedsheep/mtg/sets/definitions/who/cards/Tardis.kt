package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val Tardis = card("TARDIS") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 2
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this Vehicle attacks, if you control a Time Lord, the next spell you cast this turn has " +
        "cascade and you may planeswalk.\n" +
        "Crew 2 (Tap any number of creatures you control with total power 2 or more: This Vehicle becomes " +
        "an artifact creature until end of turn.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Time Lord"))
        effect = Effects.GrantNextSpellKeyword(Keyword.CASCADE)
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "187"
        artist = "Chris Ostrowski"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b059b1d8-3bfb-40c9-9344-addda43509ab.jpg?1783914612"
        ruling("2023-10-13", "You may planeswalk only in games using the Planechase variant. If you are instructed to planeswalk in any other game, nothing happens.")
        ruling("2023-10-13", "Due to a 2021 rules change to cascade, not only do you stop exiling cards if you exile a nonland card with lesser mana value than the spell with cascade, but the resulting spell you cast must also have lesser mana value. Previously, in cases where a card's mana value differed from the resulting spell, such as with some modal double-faced cards or cards with an Adventure, you could cast a spell with a higher mana value than the exiled card.")
        ruling("2023-10-13", "If you cast a card \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the card.")
        ruling("2023-10-13", "You may planeswalk at the time TARDIS's triggered ability resolves, not at the time you cast the next spell.")
        ruling("2023-10-13", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-10-13", "Cascade triggers when you cast the spell, meaning that it resolves before that spell. If you end up casting the exiled card, it will go on the stack above the spell with cascade.")
        ruling("2023-10-13", "If a spell with cascade is countered, the cascade ability will still resolve normally.")
        ruling("2023-10-13", "When the cascade ability resolves, you must exile cards. The only optional part of the ability is whether or not you cast the last card exiled.")
        ruling("2023-10-13", "The mana value of a split card is determined by the combined mana cost of its two halves. If cascade allows you to cast a split card, you may cast either half but not both halves.")
        ruling("2023-10-13", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
        ruling("2023-10-13", "You exile the cards face up. All players will be able to see them.")
    }
}
