package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ChooseCreatureTypeEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AndTheyShallKnowNoFear = card("And They Shall Know No Fear") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose a creature type. Creatures you control of the chosen type get +1/+0 and gain " +
        "indestructible until end of turn."

    spell {
        effect = ChooseCreatureTypeEffect then
            Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl(), chosenSubtypeKey = "chosenCreatureType"),
                Effects.ModifyStats(1, 0, EffectTarget.IterationEntity) then Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.IterationEntity)
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9★"
        artist = "Games Workshop"
        flavorText = "\"They are my bulwark against the Terror. They are the Defenders of Humanity. They are my Space Marines.\"\n—The Emperor of Mankind"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/3881c9af-e5a5-4159-bdfe-fb523a82a515.jpg?1783920948"
        ruling("2022-10-07", "To choose a creature type, you must choose an existing creature type, such as Vampire or Knight. You can't choose multiple creature types, such as \"Vampire Knight.\" Card types such as artifact can't be chosen, nor can subtypes that aren't creature types, such as Jace, Vehicle, or Treasure.")
    }
}
