package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Snort = card("Snort") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player may discard their hand and draw five cards. Then Snort deals 5 damage to each " +
        "opponent who discarded their hand this way.\n" +
        "Flashback {5}{R} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        effect = Effects.Pipeline {
            val participants = collectFrom(Player.Each) {
                runStoringCollection { key ->
                    Effects.May(Effects.StorePlayerIn(key), prompt = "Discard your hand and draw five cards?")
                }
            }
            run(Effects.ForEachPlayer(participants.asPlayers, Patterns.Hand.discardHand() then Effects.DrawCards(5)))
            val opponents = collectFrom(Player.EachOpponent) { storePlayer() }
            val participatingOpponents = exclude(opponents, exclude(opponents, participants))
            run(Effects.DealDamage(5, EffectTarget.PlayerRef(participatingOpponents.asPlayers)))
        }
    }

    keywordAbility(KeywordAbility.flashback("{5}{R}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "ikeda_cpt"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46f1179d-6e48-46ed-ab41-abddace7b5d4.jpg?1783906354"
        ruling("2025-06-06", "You must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using flashback only when you could normally cast a sorcery.")
        ruling("2025-06-06", "If a card with flashback is put into your graveyard during your turn, you can cast it if it's legal to do so before any other player can take any actions.")
        ruling("2025-06-06", "\"Flashback [cost]\" means \"You may cast this card from your graveyard if the resulting spell is an instant or sorcery spell by paying [cost] rather than paying its mana cost\" and \"If the flashback cost was paid, exile this card instead of putting it anywhere else any time it would leave the stack.\"")
        ruling("2025-06-06", "A spell cast using flashback will always be exiled afterward, whether it resolves, is countered, or leaves the stack in some other way.")
        ruling("2025-06-06", "You can cast a spell using flashback even if it was somehow put into your graveyard without having been cast.")
        ruling("2025-06-06", "A player may choose to discard their hand even if their hand contains zero cards. Snort will still deal 5 damage to that player if they choose to discard their empty hand.")
        ruling("2025-06-06", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a flashback cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
    }
}
