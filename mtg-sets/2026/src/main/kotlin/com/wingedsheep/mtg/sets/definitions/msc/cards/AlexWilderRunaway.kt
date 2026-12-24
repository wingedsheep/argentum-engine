package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AlexWilderRunaway = card("Alex Wilder, Runaway") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Hero Villain"
    power = 1
    toughness = 3
    oracleText = "Whenever Alex Wilder or another creature you control enters, if you cast it from anywhere other " +
        "than your hand, it gets +2/+0 and gains haste until end of turn.\n" +
        "Escape—{2}{R}, Exile three other cards from your graveyard. (You may cast this card from your " +
        "graveyard for its escape cost.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        interveningIf = Conditions.All(
            Conditions.YouCastTriggeringEntity(),
            Conditions.Not(Conditions.YouCastTriggeringEntity(Zone.HAND))
        )
        effect = Effects.ModifyStats(2, 0, EffectTarget.TriggeringEntity) then Effects.GrantKeyword(Keyword.HASTE, EffectTarget.TriggeringEntity)
    }

    keywordAbility(KeywordAbility.escape("{2}{R}", Costs.additional.ExileOtherCards(3)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "677"
        artist = "Tyler Walpole"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78ba8bef-5b36-4e63-b708-d77250ebaf62.jpg?1783903056"
    }
}
