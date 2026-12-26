package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.AnyTarget

val Embolden = card("Embolden") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent the next 4 damage that would be dealt this turn to any number of targets, divided as you " +
        "choose.\n" +
        "Flashback {1}{W} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    keywordAbility(KeywordAbility.flashback("{1}{W}"))

    spell {
        targets(AnyTarget(count = 4, minCount = 0, optional = true))
        effect = Effects.PreventDamage(amount = DynamicAmounts.fixed(4), dividedAmongTargets = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "22"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/36848fb0-4070-40cf-b24a-2e8f47c5ebc3.jpg?1783945279"
        ruling("2021-03-19", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
        ruling("2021-03-19", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2021-03-19", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2021-03-19", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2021-03-19", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2021-03-19", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
    }
}
