package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.TokenTemplateSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DisaTheRestless = card("Disa the Restless") {
    manaCost = "{2}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Human Scout"
    power = 5
    toughness = 6
    oracleText = "Whenever a Lhurgoyf permanent card is put into your graveyard from anywhere other than the " +
        "battlefield, put it onto the battlefield.\n" +
        "Whenever one or more creatures you control deal combat damage to a player, create a Tarmogoyf token."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.ownedByYou().withSubtype("Lhurgoyf"))
            .changesZone(to = Zone.GRAVEYARD, excludeFrom = Zone.BATTLEFIELD)
        effect = Effects.PutOntoBattlefield(EffectTarget.TriggeringEntity, fromZone = Zone.GRAVEYARD)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).dealCombatDamageToAPlayer()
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
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Jana Schirmer"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c976edeb-0fa1-4647-a16c-870d8a3c30c6.jpg?1783911438"
        ruling("2024-06-07", "Disa the Restless's last ability creates a token that's a copy of the card Tarmogoyf in the Oracle card reference. Official text for Tarmogoyf can be found using the Gatherer card database at Gatherer.Wizards.com.  ")
    }
}
