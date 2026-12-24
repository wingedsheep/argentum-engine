package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.NoMaximumHandSize
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PriceOfKnowledge = card("Price of Knowledge") {
    manaCost = "{6}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Players have no maximum hand size.\n" +
        "At the beginning of each opponent's upkeep, this enchantment deals damage to that player equal to " +
        "the number of cards in that player's hand."

    staticAbility {
        ability = NoMaximumHandSize(Player.Each)
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(
            DynamicAmounts.count(Player.TriggeringPlayer, Zone.HAND),
            EffectTarget.PlayerRef(Player.TriggeringPlayer),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97f536be-7836-4c9a-befc-94590e602f26.jpg?1783939673"
        ruling("2013-10-17", "Count the number of cards in that opponent’s hand when the ability resolves to determine how much damage is dealt.")
    }
}
