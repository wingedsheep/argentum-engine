package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MobVerdict = card("Mob Verdict") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Secret council — Each player secretly votes for another player, then those votes are revealed. " +
        "For each vote an opponent received, Mob Verdict deals 2 damage to that player and each creature " +
        "that player controls. For each vote you received, draw a card."

    spell {
        effect = Effects.Pipeline {
            val players = collectFrom(Player.Each) { storePlayer() }
            val ballots = secretVote(players, excludeVoter = true)
            forEachPlayer(Player.EachOpponent) {
                val amount = DynamicAmounts.tallyIn(ballots) * 2
                run(Effects.DealDamage(amount, EffectTarget.Controller))
                run(Patterns.Group.dealDamageToAll(amount, GroupFilter.AllCreaturesYouControl))
            }
            run(Effects.DrawCards(DynamicAmounts.tallyIn(ballots)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Domenico Cava"
        flavorText = "The court of public opinion doesn't hear appeals."
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9bdc40b-ab7a-44a4-afb5-41b6fc2dffdc.jpg?1783913043"
        ruling("2024-02-02", "To secretly vote, each player writes down their chosen option without showing it to anyone else. Each player then keeps their vote secret until all players simultaneously reveal their votes.")
        ruling("2024-02-02", "Each player must vote for another player. They can’t abstain.")
        ruling("2024-02-02", "Votes are cast during the resolution of Mob Verdict, so any responses to Mob Verdict must be made without knowing the outcome of the vote.")
        ruling("2024-02-02", "Before secret votes are revealed, players may announce how they intend to vote, but they can’t reveal what they actually wrote down until all votes are simultaneously revealed. Players can lie about how they intend to vote before the votes are revealed.")
        ruling("2024-02-02", "Abilities that trigger “whenever players finish voting” trigger once all players have voted or once all secret votes are revealed, but they won’t go on the stack until the current spell or ability finishes resolving.")
    }
}
