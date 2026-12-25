package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val RuneOfProtectionArtifacts = card("Rune of Protection: Artifacts") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{W}: The next time an artifact source of your choice would deal damage to you this turn, prevent " +
        "that damage.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(GameObjectFilter.Artifact),
            nextInstanceOnly = true
        )
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e18cce33-92be-4189-9f99-cb47bd617fd2.jpg?1783946370"
        ruling("2004-10-04", "A source of damage is a permanent, a spell on the stack (including one that creates a permanent), or any object referred to by an object on the stack. A source doesn't need to be capable of dealing damage to be a legal choice.")
        ruling("2004-10-04", "Can be used even when there is no damage to prevent. It prevents the next damage (if any) from the source this turn.")
    }
}
