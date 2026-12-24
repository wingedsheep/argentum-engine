package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val GnollWarBand = card("Gnoll War Band") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Gnoll"
    power = 5
    toughness = 5
    oracleText = "This spell costs {1} less to cast for each opponent who was dealt damage this turn.\n" +
        "Menace\n" +
        "Myriad (Whenever this creature attacks, for each opponent other than defending player, you may " +
        "create a token copy that's tapped and attacking that player or a planeswalker they control. Exile " +
        "the tokens at end of combat.)"

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.countPlayersWith(Player.EachOpponent, Conditions.CompareAmounts(DynamicAmounts.damageReceivedThisTurn(Player.Candidate), ComparisonOperator.GTE, DynamicAmounts.fixed(1)))))
        )
    }

    keywords(Keyword.MENACE, Keyword.MYRIAD)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "178"
        artist = "Ben Wootten"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/acfecffd-33af-43a9-b26c-f1ff193c6323.jpg?1783922738"
        ruling("2022-06-10", "The term “defending player” in the myriad rules (or any other ability of an attacking creature) refers to the player the creature with myriad was attacking or the controller of the planeswalker it was attacking at the time the ability resolves. If that creature is no longer attacking, it refers to the player it was last attacking or the controller of the planeswalker it was last attacking.")
        ruling("2022-06-10", "You choose whether each token is attacking the player or a planeswalker they control as the token is created. If it’s attacking a planeswalker, you choose which one.")
        ruling("2022-06-10", "The tokens all enter the battlefield at the same time.")
        ruling("2022-06-10", "Each token copies exactly what was printed on the original creature and nothing else. It doesn’t copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2022-06-10", "Opponents who have left the game will not be counted when determining how many opponents have been dealt damage this turn.")
        ruling("2022-06-10", "Although the tokens enter the battlefield attacking, they were never declared as attackers. Abilities that trigger whenever a creature attacks won’t trigger, including the myriad ability of the tokens. If there are any costs to have a creature attack, those costs won’t apply to the tokens.")
        ruling("2022-06-10", "If the defending player is your only opponent, no tokens are put onto the battlefield.")
        ruling("2022-06-10", "If myriad creates more than one token for any given player (due to an effect such as the one Doubling Season creates), you may choose separately for each token whether it’s attacking the player or a planeswalker they control.")
        ruling("2022-06-10", "Any enters-the-battlefield abilities of the copied creature will trigger when the tokens enter the battlefield. Any “as [this permanent] enters the battlefield” or “[this permanent] enters the battlefield with” abilities of the copied creature will also work.")
    }
}
