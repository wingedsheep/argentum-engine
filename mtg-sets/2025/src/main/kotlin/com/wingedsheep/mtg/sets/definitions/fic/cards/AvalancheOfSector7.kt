package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AvalancheOfSector7 = card("Avalanche of Sector 7") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rebel"
    toughness = 3
    oracleText = "Menace\n" +
        "Avalanche of Sector 7's power is equal to the number of artifacts your opponents control.\n" +
        "Whenever an opponent activates an ability of an artifact they control, Avalanche of Sector 7 " +
        "deals 1 damage to that player."

    keywords(Keyword.MENACE)

    dynamicPower(DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Artifact).count())

    triggeredAbility {
        trigger = Triggers.anOpponent.activatesAbility(GameObjectFilter.Artifact.opponentControls(), includeManaAbilities = true)
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Arif Wijaya"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20a87dbc-5deb-42ae-9097-806e9a27466f.jpg?1783906357"
        ruling("2025-06-06", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keyword abilities (such as equip) are activated abilities and will have a colon in their reminder text.")
        ruling("2025-06-06", "The ability that defines Avalanche of Sector 7's power applies in all zones, not just the battlefield.")
    }
}
