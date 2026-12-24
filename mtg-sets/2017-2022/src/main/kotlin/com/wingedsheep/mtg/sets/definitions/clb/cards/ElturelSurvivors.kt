package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val ElturelSurvivors = card("Elturel Survivors") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Tiefling Peasant"
    power = 0
    toughness = 4
    oracleText = "Trample, myriad (Whenever this creature attacks, for each opponent other than defending player, " +
        "you may create a token copy that's tapped and attacking that player or a planeswalker they " +
        "control. Exile the tokens at end of combat.)\n" +
        "As long as this creature is attacking, it gets +X/+0, where X is the number of lands defending " +
        "player controls."

    keywords(Keyword.TRAMPLE, Keyword.MYRIAD)

    staticAbility {
        ability = GrantDynamicStats(GroupFilter.source(), DynamicAmounts.battlefield(Player.DefendingPlayer, GameObjectFilter.Land).count(), DynamicAmounts.fixed(0))
        condition = Conditions.SourceIsAttacking
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "172"
        artist = "Zoltan Boros"
        flavorText = "They fought with the desperate courage of those who have nothing left to lose."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e376b59a-5702-4706-b713-01cab4e253cc.jpg?1783922740"
        ruling("2022-06-10", "Each token copies exactly what was printed on the original creature and nothing else. It doesn’t copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2022-06-10", "You choose whether each token is attacking the player or a planeswalker they control as the token is created. If it’s attacking a planeswalker, you choose which one.")
        ruling("2022-06-10", "The tokens all enter the battlefield at the same time.")
        ruling("2022-06-10", "If myriad creates more than one token for any given player (due to an effect such as the one Doubling Season creates), you may choose separately for each token whether it’s attacking the player or a planeswalker they control.")
        ruling("2022-06-10", "The term “defending player” in the myriad rules (or any other ability of an attacking creature) refers to the player the creature with myriad was attacking or the controller of the planeswalker it was attacking at the time the ability resolves. If that creature is no longer attacking, it refers to the player it was last attacking or the controller of the planeswalker it was last attacking.")
        ruling("2022-06-10", "Although the tokens enter the battlefield attacking, they were never declared as attackers. Abilities that trigger whenever a creature attacks won’t trigger, including the myriad ability of the tokens. If there are any costs to have a creature attack, those costs won’t apply to the tokens.")
        ruling("2022-06-10", "Any enters-the-battlefield abilities of the copied creature will trigger when the tokens enter the battlefield. Any “as [this permanent] enters the battlefield” or “[this permanent] enters the battlefield with” abilities of the copied creature will also work.")
        ruling("2022-06-10", "If the defending player is your only opponent, no tokens are put onto the battlefield.")
    }
}
