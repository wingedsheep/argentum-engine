package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

/**
 * No Rest for the Wicked
 * {1}{B}
 * Enchantment
 * Sacrifice this enchantment: Return to your hand all creature cards in your graveyard that were
 * put there from the battlefield this turn.
 *
 * Twilight Shepherd's gather (your graveyard, from-the-battlefield-this-turn marker) narrowed to
 * creature cards, behind a sacrifice-self cost. The marker lives on the card in the graveyard, so
 * who controlled the creature doesn't matter, and cards that died before this entered still count.
 */
val NoRestForTheWicked = card("No Rest for the Wicked") {
    manaCost = "{1}{B}"
    typeLine = "Enchantment"
    oracleText = "Sacrifice this enchantment: Return to your hand all creature cards in your graveyard " +
        "that were put there from the battlefield this turn."

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.Pipeline {
            val fallen = gather(
                CardSource.FromZone(
                    zone = Zone.GRAVEYARD,
                    player = Player.You,
                    filter = GameObjectFilter.Creature.putIntoGraveyardFromBattlefieldThisTurn(),
                )
            )
            move(fallen, CardDestination.ToZone(Zone.HAND))
        }
        description = "Sacrifice this enchantment: Return to your hand all creature cards in your graveyard " +
            "that were put there from the battlefield this turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "142"
        artist = "Carl Critchlow"
        flavorText = "\"The soul? Here, we have no use for such frivolities.\"\n—Sitrik, birth priest"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9f9b2b0-65aa-42a1-b9f8-563b194ca5b1.jpg?1783946344"
        ruling(
            "2007-07-15",
            "It doesn't matter who controlled the creature cards when they were on the battlefield. As long " +
                "as they were put into your graveyard, you get to put them into your hand."
        )
        ruling(
            "2007-07-15",
            "If you sacrifice No Rest for the Wicked on the same turn you cast it, all creature cards that " +
                "were put into your graveyard from the battlefield that turn will be returned to your hand, " +
                "including any that were put into your graveyard before No Rest for the Wicked entered the " +
                "battlefield."
        )
    }
}
