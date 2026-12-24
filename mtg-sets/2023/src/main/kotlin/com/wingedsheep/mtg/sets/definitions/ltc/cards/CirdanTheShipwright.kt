package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val CirdanTheShipwright = card("Círdan the Shipwright") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Elf Noble"
    power = 3
    toughness = 4
    oracleText = "Vigilance\n" +
        "Secret council — Whenever Círdan enters or attacks, each player secretly votes for a player, then " +
        "those votes are revealed. Each player draws a card for each vote they received. Each player who " +
        "received no votes may put a permanent card from their hand onto the battlefield."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.Pipeline {
            val players = collectFrom(Player.Each) { storePlayer() }
            val votes = secretVote(players)
            forEachPlayer(Player.ActivePlayerFirst) {
                run(Effects.DrawCards(DynamicAmounts.tallyIn(votes)))
            }
            // One player after another, not together (2023-06-16 ruling).
            forEachPlayer(Player.ActivePlayerFirst) {
                ifThen(Conditions.CompareAmounts(DynamicAmounts.tallyIn(votes), ComparisonOperator.EQ, 0)) {
                    val cards = gather(Zone.HAND, filter = GameObjectFilter.Permanent)
                    val chosen = chooseUpTo(1, from = cards, prompt = "Put a permanent onto the battlefield")
                    move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Filipe Pagliuso"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4f23d68-d0de-4b57-b0f9-9c0ca770c3c1.jpg?1783916021"
        ruling("2023-06-16", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2023-06-16", "Before secret votes are revealed, players may announce how they intend to vote, but they can't reveal what they actually wrote down until all votes are simultaneously revealed. Players can lie about how they intend to vote before the votes are revealed.")
        ruling("2023-06-16", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
        ruling("2023-06-16", "Abilities that trigger \"whenever players finish voting\" trigger once all players have voted or once all secret votes are revealed, but they won't go on the stack until the current spell or ability finishes resolving.")
        ruling("2023-06-16", "Each player must vote for one of the available options. They can't abstain.")
        ruling("2023-06-16", "After the votes are revealed, first the player whose turn it is draws a card for each vote they received, then each other player in turn order does so. Then, if the first player received no votes, they may put a permanent card from their hand onto the battlefield. Then each other player in turn order does the same.")
        ruling("2023-06-16", "To secretly vote, each player writes down their chosen option without showing it to anyone else. Each player then keeps their vote secret until all players simultaneously reveal their votes.")
    }
}
