package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CrimePunishment = card("Crime // Punishment") {
    colorIdentity = "WBG"

    layout = CardLayout.SPLIT

    face("Crime") {
        manaCost = "{3}{W}{B}"
        typeLine = "Sorcery"
        oracleText = "Put target creature or enchantment card from an opponent's graveyard onto the battlefield " +
            "under your control."

        spell {
            val t = target(
                TargetFilter(GameObjectFilter.CreatureOrEnchantment.ownedByOpponent(), zone = Zone.GRAVEYARD)
            )
            effect = Effects.PutOntoBattlefieldUnderYourControl(t)
        }
    }

    face("Punishment") {
        manaCost = "{X}{B}{G}"
        typeLine = "Sorcery"
        oracleText = "Destroy each artifact, creature, and enchantment with mana value X."

        spell {
            effect = Effects.DestroyAll(GameObjectFilter.ArtifactCreatureOrEnchantment.manaValueEqualsX())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "150"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2edeab08-86eb-4fa8-ba24-23dacb32e0fd.jpg?1783943387"
    }
}
