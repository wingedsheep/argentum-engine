package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.ChosenSubtypeCreatures
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Extinction = card("Extinction") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy all creatures of the creature type of your choice."

    spell {
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.CREATURE_TYPE)
            run(Patterns.Group.destroyAll(GroupFilter.ChosenSubtypeCreatures(type)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Una Fricker"
        flavorText = "\"I once had an entire race killed just to listen to the rattling of their dried bones as I waded through them.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a233a244-7f84-4525-b0ce-e10db0a95385.jpg?1783946640"
    }
}
