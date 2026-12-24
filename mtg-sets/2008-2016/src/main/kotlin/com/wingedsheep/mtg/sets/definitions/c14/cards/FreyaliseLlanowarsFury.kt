package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val FreyaliseLlanowarsFury = card("Freyalise, Llanowar's Fury") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Planeswalker — Freyalise"
    oracleText = "+2: Create a 1/1 green Elf Druid creature token with \"{T}: Add {G}.\"\n" +
        "−2: Destroy target artifact or enchantment.\n" +
        "−6: Draw a card for each green creature you control.\n" +
        "Freyalise, Llanowar's Fury can be your commander."

    startingLoyalty = 3

    loyaltyAbility(+2) {
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Elf", "Druid"),
            activatedAbilities = listOf(
                ActivatedAbility(
                    cost = Costs.Tap,
                    effect = Effects.AddMana(Color.GREEN),
                    isManaAbility = true,
                    timing = TimingRule.ManaAbility,
                    descriptionOverride = "{T}: Add {G}.",
                )
            ),
            imageUri = "https://cards.scryfall.io/normal/front/0/1/01b1f130-2e12-4e57-876b-fc81619ff01f.jpg?1783938794",
        )
        description = "Create a 1/1 green Elf Druid creature token with \"{T}: Add {G}.\""
    }

    loyaltyAbility(-2) {
        val permanent = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.Destroy(permanent)
        description = "Destroy target artifact or enchantment."
    }

    loyaltyAbility(-6) {
        effect = Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.withColor(Color.GREEN)).count())
        description = "Draw a card for each green creature you control."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "43"
        artist = "Adam Paquette"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c6ef042-1a69-4b16-abae-4f436dbadbbd.jpg?1783938866"
    }
}
