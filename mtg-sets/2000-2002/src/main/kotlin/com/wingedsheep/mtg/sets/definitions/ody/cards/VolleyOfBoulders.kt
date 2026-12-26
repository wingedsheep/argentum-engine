package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.AnyTarget

val VolleyOfBoulders = card("Volley of Boulders") {
    manaCost = "{8}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Volley of Boulders deals 6 damage divided as you choose among any number of targets.\n" +
        "Flashback {R}{R}{R}{R}{R}{R} (You may cast this card from your graveyard for its flashback cost. " +
        "Then exile it.)"

    spell {
        target = AnyTarget(count = 6, minCount = 0, optional = true)
        effect = Effects.DividedDamage(total = 6, minTargets = 0, maxTargets = 6)
    }

    keywordAbility(KeywordAbility.flashback("{R}{R}{R}{R}{R}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "227"
        artist = "Tony Szczudlo"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4f663979-a778-4fb2-97c4-67ab82926f13.jpg?1783945221"
        ruling("2021-03-19", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
        ruling("2021-03-19", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2021-03-19", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2021-03-19", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2021-03-19", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2021-03-19", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
    }
}
