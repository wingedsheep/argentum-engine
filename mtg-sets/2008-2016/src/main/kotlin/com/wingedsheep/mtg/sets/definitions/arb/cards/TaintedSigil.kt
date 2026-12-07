package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Tainted Sigil — Alara Reborn #83 (canonical printing)
 * {1}{W}{B} · Artifact
 *
 * {T}, Sacrifice this artifact: You gain life equal to the total life lost by all players this turn.
 *
 * Sums every player's per-turn life-lost amount (`LIFE_LOST_AMOUNT` over `Player.Each`) — damage,
 * "lose N life" and life paid all count, and life gained never nets against it (rulings).
 */
val TaintedSigil = card("Tainted Sigil") {
    manaCost = "{1}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Artifact"
    oracleText = "{T}, Sacrifice this artifact: You gain life equal to the total life lost by all players " +
        "this turn. (Damage causes loss of life.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.GainLife(DynamicAmounts.lifeLostThisTurn(Player.Each))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "83"
        artist = "Chippy"
        flavorText = "Sigils corrupted by outsiders do not lose their power, only their purity."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abcf3694-d6b0-459d-8c3a-1532237b487a.jpg?1783942424"
        ruling("2009-05-01", "Tainted Sigil's ability counts the life lost by all players, including you.")
        ruling(
            "2009-05-01",
            "When Tainted Sigil's ability resolves, it checks how much life each player lost over the course of " +
                "the turn, then it totals that number and you gain that much life in one shot. It doesn't matter " +
                "how a player lost life or what caused it. It also doesn't matter if Tainted Sigil wasn't on the " +
                "battlefield when some or all of the life was lost."
        )
        ruling(
            "2009-05-01",
            "If you lose enough life to lower your life total to 0 or less, you'll lose the game as a state-based " +
                "actions before you activate Tainted Sigil's ability."
        )
        ruling(
            "2009-05-01",
            "Tainted Sigil's ability checks only whether life was lost. It doesn't care whether life was also " +
                "gained. For example, say one player lost 4 life during the turn and no one else lost any, but " +
                "that same player also gained 6 life that turn. That player has a higher life total than they " +
                "started the turn with — but Tainted Sigil's ability counts only the life loss, so you'll gain 4 life."
        )
    }
}
