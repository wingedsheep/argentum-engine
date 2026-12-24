package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BlightMound = card("Blight Mound") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Attacking Pests you control get +1/+0 and have menace.\n" +
        "Whenever a nontoken creature you control dies, create a 1/1 black and green Pest creature token " +
        "with \"When this token dies, you gain 1 life.\""

    staticAbility {
        ability = ModifyStats(1, 0, GroupFilter(GameObjectFilter.Creature.withSubtype("Pest").attacking().youControl()))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter(GameObjectFilter.Creature.withSubtype("Pest").attacking().youControl()))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().youControl()).dies()
        effect = Effects.CreatePest()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Oriana Menendez"
        flavorText = "Pests feed on carrion, mud, and one another."
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41b4171c-9518-404f-ad42-f3115fb5abe9.jpg?1783927600"
    }
}
