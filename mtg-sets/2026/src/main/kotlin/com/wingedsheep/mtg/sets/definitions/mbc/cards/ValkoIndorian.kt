package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CommanderDeckRule
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ValkoIndorian = card("Valko Indorian") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Wizard"
    power = 2
    toughness = 4
    oracleText = "Rulebreaker — A deck with this commander can have Phyrexian cards of any color identity and any " +
        "basic land cards.\n" +
        "Phyrexian creatures you control have menace and lifelink."

    commanderDeckRule = CommanderDeckRule(offIdentity = GameObjectFilter.BasicLand or GameObjectFilter.Any.withSubtype("Phyrexian"))

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Phyrexian")))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Phyrexian")))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Paolo Parente"
        flavorText = "\"xe [being organic pl 2:4] 'št[mother pl 2:2] [weep 2:3], loxuφ [being mixed organic/inorganic pl 2:4] φl[phyrexia-eternal-love] [comfort 1:2]. ^'elš norn."
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0b51fb8-6e5a-479d-aa3a-17cf603dd05c.jpg?1792741851"
    }
}
