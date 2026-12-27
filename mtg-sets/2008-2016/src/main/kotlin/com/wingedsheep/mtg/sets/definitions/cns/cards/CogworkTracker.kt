package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.MustAttackDefender

val CogworkTracker = card("Cogwork Tracker") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Dog Construct"
    power = 4
    toughness = 4
    oracleText = "Reveal this card as you draft it and note the player who passed it to you.\n" +
        "This creature attacks each combat if able.\n" +
        "This creature attacks a player you noted for cards named Cogwork Tracker each combat if able."

    draftAbility = DraftAbility.COGWORK_TRACKER

    staticAbility { ability = MustAttack() }
    staticAbility { ability = MustAttack(defender = MustAttackDefender.NotedPlayer) }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "60"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2ad996e5-f3b4-4aca-8b37-d20632245b4e.jpg?1783939368"
        ruling("2014-05-29", "If the noted player isn't in the game, Cogwork Tracker's last ability won't do anything, although it must still attack each turn if able. This is also true if there is no noted player because Cogwork Tracker was the first card drafted from a booster pack.")
        ruling("2014-05-29", "If, during your declare attackers step, Cogwork Tracker is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under your control continuously since the turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having a creature attack, you're not forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2014-05-29", "If the last ability doesn't apply, you choose which player or planeswalker Cogwork Tracker attacks.")
        ruling("2014-05-29", "If your draft is breaking up into multiple games, you and the noted player(s) aren't required to be in the same game.")
        ruling("2014-05-29", "If there are multiple noted players, perhaps because the players on both your left and right passed a Cogwork Tracker to you, you choose which of those players each Cogwork Tracker attacks. If you control more than one, they can each attack a different noted player.")
    }
}
