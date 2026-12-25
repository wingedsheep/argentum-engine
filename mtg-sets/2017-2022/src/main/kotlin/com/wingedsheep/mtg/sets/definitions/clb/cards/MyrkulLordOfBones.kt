package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MyrkulLordOfBones = card("Myrkul, Lord of Bones") {
    manaCost = "{4}{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Creature — God"
    power = 7
    toughness = 5
    oracleText = "As long as your life total is less than or equal to half your starting life total, Myrkul has " +
        "indestructible.\n" +
        "Whenever another nontoken creature you control dies, you may exile it. If you do, create a token " +
        "that's a copy of that card, except it's an enchantment and loses all other card types."

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter.source())
        condition = Conditions.CompareAmounts(DynamicAmounts.lifeTotal(Player.You) + DynamicAmounts.lifeTotal(Player.You), ComparisonOperator.LTE, DynamicAmounts.startingLifeTotal())
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl().nontoken()).dies()
        effect = Effects.May(Effects.IfYouDo(Effects.Exile(EffectTarget.TriggeringEntity), Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity, overrideCardTypes = setOf(CardType.ENCHANTMENT)), successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.EXILED)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "287"
        artist = "Isis"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82824d05-5215-459a-aa73-3c5a6be3d464.jpg?1783922688"
        ruling("2022-06-10", "If Myrkul, Lord of Bones is dealt lethal damage at the same time that its controller's life total is reduced to less than or equal to half their starting life total, Myrkul will have indestructible at the time state-based actions are performed and survive.")
        ruling("2022-06-10", "The last ability creates a copy of the card as it last existed in the graveyard, not of the creature as it last existed on the battlefield.")
    }
}
