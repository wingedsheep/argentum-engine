package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Repay in Kind
 * {5}{B}{B}
 * Sorcery
 * Each player's life total becomes the lowest life total among all players.
 *
 * The mirror of Arbiter of Knollridge: [DynamicAmount.LeastAmongPlayers] measures each seat's
 * `LifeTotal(Player.You)` and takes the minimum. The amount is re-read per player as the effect
 * walks the seats, which is safe because setting everyone to the minimum can only lower a life
 * total — the minimum is a fixed point, so every player lands on the same number in any order.
 * Per the ruling, lowering a life total is life loss, which `SetLifeTotal` models.
 */
val RepayInKind = card("Repay in Kind") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player's life total becomes the lowest life total among all players."

    spell {
        effect = Effects.SetLifeTotal(
            amount = DynamicAmounts.leastAmongPlayers(DynamicAmounts.lifeTotal(Player.You), players = Player.Each),
            target = EffectTarget.PlayerRef(Player.Each)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "125"
        artist = "Vance Kovacs"
        flavorText = "Sorin has gathered grudges for centuries, patiently awaiting the day he can " +
            "exact the perfect vengeance."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90d1db4c-1e79-410a-92ab-c9d58c5e58a6.jpg?1783941981"
        ruling("2010-06-15", "For a player's life total to become a certain number that's lower than their current life total, what actually happens is that the player loses the appropriate amount of life. For example, if the lowest life total in the game is 5 and another player has 12 life, Repay in Kind will cause that player to lose 7 life. Abilities that interact with life loss will interact with this effect accordingly.")
        ruling("2010-06-15", "In a Two-Headed Giant game, anything that cares about a player's life total checks the life total of that player's team. In addition, if an effect would cause the life total of each member of a team to become a certain number, that team chooses one of its members. On that team, only that player is affected, then the life total change is applied to the entire team. For example, if one team has 13 life and another team has 21 life, the team with the higher life total chooses one of its members and Repay in Kind causes that player to lose 8 life, thus causing that team's life total to also be 13.")
    }
}
