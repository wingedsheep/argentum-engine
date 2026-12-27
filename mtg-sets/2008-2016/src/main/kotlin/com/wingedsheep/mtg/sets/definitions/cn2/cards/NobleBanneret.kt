package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftField
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val NobleBanneret = card("Noble Banneret") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 3
    toughness = 3
    oracleText = "Draft this card face up.\n" +
        "As you draft a creature card, you may reveal it, note its name, then turn this card face down.\n" +
        "As long as you control one or more creatures with a name you noted for cards named Noble Banneret, this creature and those creatures get +1/+1 and have lifelink."

    draftAbility = DraftAbility.NOBLE_BANNERET

    val noted = GameObjectFilter.Creature.youControl().inDraftRecord(DraftAbility.NOBLE_BANNERET, DraftField.NAME)
    val group = GroupFilter(GameObjectFilter.Permanent.sourceItself() or noted)
    staticAbility {
        condition = Conditions.YouControl(noted)
        ability = ModifyStats(1, 1, group)
    }
    staticAbility {
        condition = Conditions.YouControl(noted)
        ability = GrantKeyword(Keyword.LIFELINK, group)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Josu Hernaiz"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a7f0d35-b91e-461a-822c-7ae2798ca51a.jpg?1783937365"
        ruling("2016-08-23", "The creature card you reveal during the draft can be another Noble Banneret. That second Noble Banneret will then be face up for a future creature card to be revealed. If Noble Banneret is one of the names you noted, a Noble Banneret that's the only creature you control will get +1/+1 and have lifelink.")
        ruling("2016-08-23", "If you gain control of a Noble Banneret, but you didn't draft one, there will be no applicable noted names. It won't get +1/+1 or have lifelink.")
    }
}
