package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ScytheSpecter = card("Scythe Specter") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Specter"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, each opponent discards a card. Each " +
        "player who discarded a card with the greatest mana value among cards discarded this way loses " +
        "life equal to that mana value."

    keywords(Keyword.FLYING)
    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val discarded = discardTogether(Player.EachOpponent)
            val greatest = filter(discarded, CollectionFilter.GreatestManaValue)
            run(Effects.ForEachInCollection(
                greatest,
                Effects.LoseLife(
                    DynamicAmounts.manaValueOf(EffectTarget.IterationEntity),
                    EffectTarget.PlayerRef(Player.OwnerOf("that card", EffectTarget.IterationEntity))
                )
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "97"
        artist = "Vincent Proce"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf9643cb-de43-4382-a4d7-26561d4dff00.jpg?1783941219"
        ruling("2011-09-22", "Each opponent in turn order chooses a card to discard without revealing it, then all the chosen cards are discarded simultaneously. No one sees what the other players are discarding before deciding which card to discard.")
        ruling("2011-09-22", "If Scythe Specter deals combat damage to multiple players simultaneously (perhaps because some of the combat damage was redirected to another player), its ability will trigger for each of those players.")
        ruling("2011-09-22", "If there are multiple cards tied for the highest mana value, each player who discarded one of those cards will lose life equal to that mana value.")
        ruling("2011-09-22", "In a Two-Headed Giant game, each member of the opposing team will be able to see the other's hand before deciding what to discard. If each member discards a card with the same mana value, each player will lose that much life, resulting in the team losing life equal to twice that mana value.")
    }
}
