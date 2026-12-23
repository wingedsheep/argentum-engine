package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Mode

val EssenceFilter = card("Essence Filter") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Destroy all enchantments or all nonwhite enchantments."

    spell {
        effect = Effects.Modal(
            modes = listOf(
                Mode.noTarget(Effects.DestroyAll(GameObjectFilter.Enchantment), "Destroy all enchantments"),
                Mode.noTarget(
                    Effects.DestroyAll(GameObjectFilter.Enchantment.notColor(Color.WHITE)),
                    "Destroy all nonwhite enchantments"
                )
            ),
            countsAsModalSpell = false
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "233"
        artist = "Rick Emond"
        flavorText = "\"Freyalise has cleansed our bodies and minds of the plagues of Kjeldor; all she asks in return is that we keep pure our newly given home in Fyndhorn.\"\n—Kolbjörn, Elder Druid of the Juniper Order"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b610103-dafd-4248-9d79-ce57f84b9e03.jpg?1783947479"
    }
}
