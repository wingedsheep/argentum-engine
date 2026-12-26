package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EngulfingFlames = card("Engulfing Flames") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Engulfing Flames deals 1 damage to target creature. It can't be regenerated this turn.\n" +
        "Flashback {3}{R} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, t) then Effects.CantBeRegenerated(t)
    }

    keywordAbility(KeywordAbility.flashback("{3}{R}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "191"
        artist = "Marc Fishman"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/164a92ac-0788-4238-a2ed-1ebd3dd0dd88.jpg?1783945231"
        ruling("2021-03-19", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
        ruling("2021-03-19", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2021-03-19", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2021-03-19", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2021-03-19", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2021-03-19", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
    }
}
