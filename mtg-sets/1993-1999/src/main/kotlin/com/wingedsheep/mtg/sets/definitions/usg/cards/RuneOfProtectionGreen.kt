package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val RuneOfProtectionGreen = card("Rune of Protection: Green") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{W}: The next time a green source of your choice would deal damage to you this turn, prevent that " +
        "damage.\n" +
        "Cycling {2} ({2}, Discard this card: Draw a card.)"

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.PreventDamage(
            sources = PreventionSourceFilter.Chosen(GameObjectFilter.Any.withColor(Color.GREEN)),
            nextInstanceOnly = true
        )
    }

    keywordAbility(KeywordAbility.cycling("{2}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "38"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/905712b2-3177-4935-bca1-6990439b8d78.jpg?1783946369"
        ruling("2004-10-04", "A source of damage is a permanent, a spell on the stack (including one that creates a permanent), or any object referred to by an object on the stack. A source doesn't need to be capable of dealing damage to be a legal choice.")
        ruling("2004-10-04", "Can be used even when there is no damage to prevent. It prevents the next damage (if any) from the source this turn.")
    }
}
