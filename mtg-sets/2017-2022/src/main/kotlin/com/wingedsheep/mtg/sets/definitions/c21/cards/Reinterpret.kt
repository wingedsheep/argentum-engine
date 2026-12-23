package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Reinterpret = card("Reinterpret") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Instant"
    oracleText = "Counter target spell. You may cast a spell with equal or lesser mana value from your hand without " +
        "paying its mana cost."

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.Pipeline {
            val value = storeNumber(DynamicAmounts.manaValueOf(t))
            run(Effects.CounterSpell())
            castOneForFree(gather(Zone.HAND), GameObjectFilter.Nonland.manaValueAtMostDynamic(value.amount))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Olena Richards"
        flavorText = "\"With just a little added flair, your work could be truly spectacular. Let me show you.\"\n—Nassari, Prismari dean"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/765e64ae-699c-46bd-a8cc-c8c1075d644f.jpg?1783927584"
        ruling("2021-04-16", "If you target a spell that can’t be countered, like Heated Debate, you won’t counter the spell, but you will get to cast a spell with an equal or lesser mana value.")
        ruling("2021-04-16", "If the spell you cast has {X} in its mana cost, you must choose 0 as the value of X.")
        ruling("2021-04-16", "This can be used to cast either face of a modal double-faced card, but only if the face you are casting has an equal or lesser mana value than the target spell.")
        ruling("2021-04-16", "If you cast a spell “without paying its mana cost,” you can’t pay any alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, you must pay those.")
        ruling("2021-04-16", "If a spell with {X} in its mana cost is countered this way, {X} is the value chosen as the spell was cast.")
    }
}
