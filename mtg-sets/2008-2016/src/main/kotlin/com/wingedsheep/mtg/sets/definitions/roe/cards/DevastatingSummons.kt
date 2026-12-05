package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Devastating Summons — Rise of the Eldrazi #140
 * {R} · Sorcery
 *
 * As an additional cost to cast this spell, sacrifice X lands.
 * Create two X/X red Elemental creature tokens.
 *
 * X isn't in the mana cost — the sacrifice cost defines it (Eliminate the Competition's
 * `Costs.additional.SacrificeX`). The caster announces X, sacrifices exactly X lands, and the
 * tokens' size is read from X at resolution and fixed then (`dynamicPower`/`dynamicToughness`).
 * X = 0 is legal: two 0/0 tokens enter and die to state-based actions.
 */
val DevastatingSummons = card("Devastating Summons") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, sacrifice X lands.\n" +
        "Create two X/X red Elemental creature tokens."

    additionalCost(Costs.additional.SacrificeX(GameObjectFilter.Land))

    spell {
        effect = Effects.CreateToken(
            power = 0,
            toughness = 0,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Elemental"),
            count = 2,
            dynamicPower = DynamicAmounts.xValue(),
            dynamicToughness = DynamicAmounts.xValue(),
            imageUri = "https://cards.scryfall.io/normal/front/f/d/fd0c9fb3-5f4c-47f9-a9b3-369d4936de60.jpg?1783941946",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Jung Park"
        flavorText = "Things born in magma are always angry."
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15b09784-8e89-4013-975d-57e4d26cc926.jpg?1783941977"
        ruling("2010-06-15", "You may sacrifice zero lands as you cast Devastating Summons. If you do, you'll put two 0/0 creature tokens onto the battlefield as the spell resolves. Unless some effect (such as the one from Glorious Anthem) is boosting their toughness, they'll be put into the graveyard as a state-based action. Abilities that trigger when a creature enters will trigger, as will those that trigger when a creature leaves the battlefield.")
    }
}
