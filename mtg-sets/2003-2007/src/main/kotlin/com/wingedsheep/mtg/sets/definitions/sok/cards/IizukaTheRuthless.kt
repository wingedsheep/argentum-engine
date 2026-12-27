package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val IizukaTheRuthless = card("Iizuka the Ruthless") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Samurai"
    power = 3
    toughness = 3
    oracleText = "Bushido 2 (Whenever this creature blocks or becomes blocked, it gets +2/+2 until end of turn.)\n" +
        "{2}{R}, Sacrifice a Samurai: Samurai creatures you control gain double strike until end of turn."

    keywordAbility(KeywordAbility.bushido(2))

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}{R}"),
            Costs.Sacrifice(GameObjectFilter.Permanent.withSubtype("Samurai"))
        )
        effect = Patterns.Group.grantKeywordToAll(
            Keyword.DOUBLE_STRIKE,
            GroupFilter(GameObjectFilter.Creature.withSubtype("Samurai").youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "104"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9ce461f7-385d-4379-83de-49571247c30d.jpg?1783944146"
    }
}
