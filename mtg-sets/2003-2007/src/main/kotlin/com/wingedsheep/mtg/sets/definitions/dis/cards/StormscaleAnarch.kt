package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val StormscaleAnarch = card("Stormscale Anarch") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard Shaman"
    power = 2
    toughness = 2
    oracleText = "{2}{R}, Discard a card at random: This creature deals 2 damage to any target. If the discarded " +
        "card was multicolored, this creature deals 4 damage instead."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.DiscardAtRandom(1))
        val victim = target(Targets.Any)
        effect = Effects.If(
            Conditions.DiscardedCardMatches(GameObjectFilter.Multicolored),
            then = Effects.DealDamage(4, victim),
            otherwise = Effects.DealDamage(2, victim),
        )
        description = "{2}{R}, Discard a card at random: This creature deals 2 damage to any target. " +
            "If the discarded card was multicolored, this " +
            "creature deals 4 damage instead."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Ralph Horsley"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00dbd0ef-9888-4489-ba4a-65128308fb11.jpg?1783943417"
        ruling(
            "2006-05-01",
            "You can't discard a card at random, see what it is, and then decide whether or not to pay the mana. " +
                "Mana abilities must be activated before costs are paid. At the time you pay the cost of " +
                "discarding a card, you either have enough mana to pay the {2}{R}, in which case you must " +
                "continue no matter what you discarded, or you don't have enough mana to pay the {2}{R}, in " +
                "which case you must back up no matter what you discarded."
        )
    }
}
