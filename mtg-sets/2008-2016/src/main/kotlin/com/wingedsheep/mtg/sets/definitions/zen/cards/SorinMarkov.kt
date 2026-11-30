package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Sorin Markov
 * {3}{B}{B}{B}
 * Legendary Planeswalker — Sorin · Starting loyalty 4
 *
 * +2: Sorin Markov deals 2 damage to any target and you gain 2 life.
 * −3: Target opponent's life total becomes 10.
 * −7: You control target player during that player's next turn.
 */
val SorinMarkov = card("Sorin Markov") {
    manaCost = "{3}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Planeswalker — Sorin"
    startingLoyalty = 4
    oracleText = "+2: Sorin Markov deals 2 damage to any target and you gain 2 life.\n" +
        "−3: Target opponent's life total becomes 10.\n" +
        "−7: You control target player during that player's next turn."

    loyaltyAbility(+2) {
        val any = target(Targets.Any)
        effect = Effects.DealDamage(2, any) then Effects.GainLife(2)
        description = "Sorin Markov deals 2 damage to any target and you gain 2 life."
    }

    loyaltyAbility(-3) {
        val opponent = target(Targets.Opponent)
        effect = Effects.SetLifeTotal(10, opponent)
        description = "Target opponent's life total becomes 10."
    }

    loyaltyAbility(-7) {
        val player = target(Targets.Player)
        effect = Effects.HijackNextTurn(player)
        description = "You control target player during that player's next turn."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "111"
        artist = "Michael Komarck"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/29606aca-f23f-4dfe-b685-2065193109c8.jpg?1783942148"

        ruling("2009-10-01", "If the targeted permanent or player is an illegal target by the time Sorin's first ability resolves, the entire ability doesn't resolve. You won't gain life.")
        ruling("2009-10-01", "For a player's life total to become 10, what actually happens is that the player gains or loses the appropriate amount of life. For example, if the targeted opponent's life total is 4 when this ability resolves, it will cause that player to gain 6 life; alternately, if the targeted player's life total is 17 when this ability resolves, it will cause that player to lose 7 life. Other cards that interact with life gain or life loss will interact with this effect accordingly.")
        ruling("2009-10-01", "The player who is being controlled is still the active player.")
        ruling("2009-10-01", "You only control the player. You don't control any of the other player's permanents, spells, or abilities.")
        ruling("2009-10-01", "If the player affected by Sorin's third ability skips their next turn, the ability will wait. You'll control the next turn the affected player actually takes.")
        ruling("2009-10-01", "Multiple player-controlling effects that affect the same player overwrite each other. The last one to be created is the one that works.")
        ruling("2009-10-01", "You can use only the affected player's resources (cards, mana, and so on) to pay costs for that player; you can't use your own. Similarly, you can use the affected player's resources only to pay that player's costs; you can't spend them on your costs.")
    }
}
