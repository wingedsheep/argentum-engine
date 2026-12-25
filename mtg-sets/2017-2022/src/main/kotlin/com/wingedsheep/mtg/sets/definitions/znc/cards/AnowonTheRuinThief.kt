package com.wingedsheep.mtg.sets.definitions.znc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val AnowonTheRuinThief = card("Anowon, the Ruin Thief") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Vampire Rogue"
    power = 2
    toughness = 4
    oracleText = "Other Rogues you control get +1/+1.\n" +
        "Whenever one or more Rogues you control deal combat damage to a player, that player mills a card " +
        "for each 1 damage dealt to them. If the player mills at least one creature card this way, you " +
        "draw a card. (To mill a card, a player puts the top card of their library into their graveyard.)"

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype("Rogue").youControl(), excludeSelf = true)
        )
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.withSubtype("Rogue")).dealCombatDamageToAPlayer()
        effect = Effects.Pipeline {
            val milled = mill(DynamicAmounts.triggerDamageAmount(), Player.TriggeringPlayer)
            run(Effects.If(Conditions.CollectionContainsMatch(milled, GameObjectFilter.Creature), Effects.DrawCards(1)))
        }
        description = "Whenever one or more Rogues you control deal combat damage to a player, that player " +
            "mills a card for each 1 damage dealt to them. If the player mills at least one creature " +
            "card this way, you draw a card."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Magali Villeneuve"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bca84fc4-4710-44c8-b90a-73ef888714d8.jpg?1783929494"
        ruling("2020-09-25", "You draw just one card, no matter how many creature cards the player mills beyond the first.")
        ruling("2020-09-25", "The player dealt combat damage mills cards only for the damage dealt by your Rogues, not for any other combat damage dealt to them at the same time.")
        ruling("2020-09-25", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to other Rogues you control may become lethal if Anowon leaves the battlefield during that turn.")
        ruling("2020-09-25", "If Rogues you control deal combat damage to two players at once, Anowon’s ability triggers twice.")
    }
}
