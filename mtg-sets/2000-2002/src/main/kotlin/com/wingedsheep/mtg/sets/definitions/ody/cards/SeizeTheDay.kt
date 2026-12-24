package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SeizeTheDay = card("Seize the Day") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Untap target creature. After this main phase, there is an additional combat phase followed by an " +
        "additional main phase.\n" +
        "Flashback {2}{R} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Untap(t) then Effects.If(
            Conditions.IsInPhase(Phase.PRECOMBAT_MAIN, Phase.POSTCOMBAT_MAIN, yoursOnly = false),
            Effects.AddCombatPhase then Effects.AddMainPhase
        )
    }

    keywordAbility(KeywordAbility.flashback("{2}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "220"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98d03ec3-2279-4266-a3bd-4cebdcb04d70.jpg?1783945223"
        ruling("2018-12-07", "If you somehow cast Seize the Day during an opponent's main phase, that opponent attacks during the resulting combat phase, since it's still that player's turn. If you somehow cast it not during a main phase at all, all that happens is you untap the target creature.")
        ruling("2018-12-07", "Seize the Day can target a creature that's already untapped.")
        ruling("2018-12-07", "If the target creature becomes an illegal target for Seize the Day, the spell doesn't resolve. There isn't an additional combat phase or main phase.")
        ruling("2021-03-19", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2021-03-19", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2021-03-19", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2021-03-19", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2021-03-19", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2021-03-19", "\"Flashback [cost]\" means \"You may cast this card from your graveyard by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
    }
}
