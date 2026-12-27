package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.effects.TokenTemplateSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TarmogoyfNest = card("Tarmogoyf Nest") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Kindred Enchantment — Lhurgoyf Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land has \"{1}{G}, {T}: Create a Tarmogoyf token.\" (It's a {1}{G} Lhurgoyf creature with " +
        "\"Tarmogoyf's power is equal to the number of card types among cards in all graveyards and its " +
        "toughness is equal to that number plus 1.\")"

    auraTarget = TargetObject(filter = TargetFilter.Land)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                cost = Costs.Composite(Costs.Mana("{1}{G}"), Costs.Tap),
                effect = Effects.CreateToken(
                    name = "Tarmogoyf",
                    imageUri = "https://cards.scryfall.io/normal/front/f/2/f26e1f55-284c-4540-bf5c-ebc7ab9687ab.jpg?1783911122",
                    power = 0, toughness = 1,
                    colors = setOf(Color.GREEN),
                    creatureTypes = setOf("Lhurgoyf"),
                    manaCost = ManaCost.parse("{1}{G}"),
                    characteristicStats = CreatureStats(
                        CharacteristicValue.dynamic(DynamicAmounts.zone(Player.Each, Zone.GRAVEYARD).distinctTypes()),
                        CharacteristicValue.dynamic(DynamicAmounts.zone(Player.Each, Zone.GRAVEYARD).distinctTypes(), 1),
                    ),
                    templateSource = TokenTemplateSource.NOT_PRINTED,
                ),
            ),
            filter = GroupFilter.attachedCreature()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Filipe Pagliuso"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eafd7838-faf2-4216-9ff6-8b98e58d69c5.jpg?1783911418"
        ruling("2024-06-07", "While it appears only on cards that already have other card types, kindred is a card type and will be counted by effects that refer to the number of card types among cards in a zone.")
        ruling("2024-06-07", "Tarmogoyf Nest's activated ability creates a token that's a copy of the card Tarmogoyf in the Oracle card reference. Official text for Tarmogoyf can be found using the Gatherer card database at Gatherer.Wizards.com.  ")
        ruling("2024-06-07", "Kindred is a card type that allows noncreature cards to have creature types. For example, Echoes of Eternity is an Eldrazi (although not a creature) while on the battlefield and an Eldrazi card (although not a creature card) in zones other than the battlefield.")
    }
}
