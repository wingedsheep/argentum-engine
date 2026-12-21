package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.AnyTarget

/**
 * Conflagrate — Time Spiral #151
 * {X}{X}{R} · Sorcery · Uncommon
 *
 * Conflagrate deals X damage divided as you choose among any number of targets.
 * Flashback—{R}{R}, Discard X cards.
 *
 * X is announced, then the targets and the division (each target at least 1, so X caps the
 * target count — Aurelia's Fury's shape). The flashback cost carries no `{X}`: "discard X cards"
 * announces the spell's X (CR 107.3a), the payment must discard exactly that many, and the
 * damage and target cap read the same X (Summons of Saruman's exile-X flashback, with the
 * discard variant Nahiri's Wrath uses).
 */
val Conflagrate = card("Conflagrate") {
    manaCost = "{X}{X}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Conflagrate deals X damage divided as you choose among any number of targets.\n" +
        "Flashback—{R}{R}, Discard X cards. (You may cast this card from your graveyard for its " +
        "flashback cost. Then exile it.)"

    spell {
        targets(
            AnyTarget(
                minCount = 0,
                unlimited = true,
                dynamicMaxCount = DynamicAmounts.xValue(),
            )
        )
        effect = Effects.DividedDamage(total = 0, dynamicTotal = DynamicAmounts.xValue())
    }

    keywordAbility(KeywordAbility.flashback("{R}{R}", Costs.additional.DiscardVariableCards()))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "151"
        artist = "Warren Mahy"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/efc5f7fb-b7a6-433d-a0bb-240c7aa0a720.jpg?1783943223"
        ruling(
            "2021-03-19",
            "You divide the damage as you cast Conflagrate, not as it resolves. Each target must be assigned " +
                "at least 1 damage. You can't choose more than X targets and assign 0 damage to a target."
        )
        ruling("2021-03-19", "If X is 0, Conflagrate has no targets and deals no damage.")
        ruling(
            "2021-03-19",
            "If some of the targets become illegal for Conflagrate, the original division of damage still " +
                "applies, but the damage that would have been dealt to illegal targets isn't dealt at all."
        )
        ruling(
            "2021-03-19",
            "If a spell has {X} in its mana cost, include the value chosen for that X when determining the " +
                "mana value of that spell, even if it was cast with flashback and no mana was spent on X."
        )
    }
}
