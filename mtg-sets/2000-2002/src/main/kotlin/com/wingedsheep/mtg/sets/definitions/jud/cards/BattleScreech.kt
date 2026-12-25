package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val BattleScreech = card("Battle Screech") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Create two 1/1 white Bird creature tokens with flying.\n" +
        "Flashback—Tap three untapped white creatures you control. (You may cast this card from your " +
        "graveyard for its flashback cost. Then exile it.)"

    spell {
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Bird"),
            colors = setOf(Color.WHITE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/4/5/456832f6-60b5-46d7-b37e-4fb44e60e792.jpg?1783902809"
        )
    }

    keywordAbility(
        KeywordAbility.flashback(
            "",
            Costs.additional.TapPermanents(count = 3, filter = GameObjectFilter.Creature.withColor(Color.WHITE))
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "3"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3c38264-0d79-47d4-bca2-a20a991bbac9.jpg?1783945137"
        ruling("2021-03-19", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2021-03-19", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2021-03-19", "“Flashback [cost]” means “You may cast this card from your graveyard by paying [cost] rather than paying its mana cost” and “If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.”")
        ruling("2021-03-19", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2021-03-19", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2021-03-19", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2022-12-08", "You can tap any untapped white creatures you control to pay for Battle Screech’s flashback cost, even ones you haven’t controlled continuously since the beginning of your most recent turn.")
    }
}
