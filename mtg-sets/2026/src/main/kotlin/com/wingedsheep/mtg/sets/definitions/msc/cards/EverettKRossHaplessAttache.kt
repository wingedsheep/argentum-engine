package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EverettKRossHaplessAttache = card("Everett K. Ross, Hapless Attaché") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Advisor"
    power = 1
    toughness = 3
    oracleText = "Commander creatures you control get +1/+1 and have lifelink.\n" +
        "Whenever an opponent attacks you with two or more creatures, draw a card."

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.youControl().commander()))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK, GroupFilter(GameObjectFilter.Creature.youControl().commander()))
    }

    triggeredAbility {
        trigger = Triggers.you.isAttacked(2)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Alexander Mokhov"
        flavorText = "Everett learned from his experiences escorting Wakandan royalty. This time he brought a bigger car and an extra pair of pants."
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd33edfe-578f-4b24-bd27-5a965b6c14ad.jpg?1783903300"
    }
}
