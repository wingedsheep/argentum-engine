package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MonoxaMidwayManager = card("Monoxa, Midway Manager") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Vampire Employee"
    power = 3
    toughness = 3
    oracleText = "Whenever you roll a 3 or higher, Monoxa gains first strike until end of turn. If the roll was 4 or higher, it gains menace until end of turn. If the roll was 5 or higher, it gains lifelink until end of turn.\n" +
        "{6}: Roll a six-sided die."

    triggeredAbility {
        trigger = Triggers.you.rollsDie(minimumResult = 3)
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.triggerDieResult(), ComparisonOperator.GTE, 4),
                Effects.GrantKeyword(Keyword.MENACE, EffectTarget.Self)
            ) then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.triggerDieResult(), ComparisonOperator.GTE, 5),
                Effects.GrantKeyword(Keyword.LIFELINK, EffectTarget.Self)
            )
    }

    activatedAbility {
        cost = Costs.Mana("{6}")
        effect = Effects.RollDice()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "173"
        artist = "Igor Grechanyi"
        flavorText = "\"Can we get this ghost 11% spookier?\""
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90b43168-44fb-439f-80e7-cb2539ca511f.jpg?1783920538"
        ruling("2022-10-07", "If a die is rerolled, the original roll essentially never happened: it doesn't cause any abilities to trigger, and no effect that cares about die rolls will consider it.")
        ruling("2022-10-07", "The die roll caused by the activated ability has no inherent effect: you just roll a six-sided die, but any ability that triggers whenever you roll a die will trigger. Abilities that trigger whenever you roll a specific result, such as Monoxa's first ability, may also trigger.")
        ruling("2022-10-07", "Each die is identified by the number of faces it has. A six-sided die is a die with six equally likely outcomes: 1, 2, 3, 4, 5, and 6. The roll must be fair. Although physical dice are recommended, digital substitutes are allowed except in cases where the physical die is required for the effect.")
        ruling("2022-10-07", "Results can be numbers not ordinarily possible on a six-sided die. Spells like Scooch can change the result to 0 or 7, for example.")
        ruling("2022-10-07", "If an ability triggers \"whenever you roll a die,\" it will trigger whenever you roll any die, including the planar die. This is a change from previous Un- rules. Some abilities use the result to determine part of the effect. If you get a non-numerical result (currently just the planar die, but the future is long), that part of the effect won't do anything.")
        ruling("2022-10-07", "Some effects may modify the result of a die roll. This may be part of the instruction to roll a die, or it may come from other cards. Anything that references the \"result\" of a die roll is looking for the result after these modifications.")
        ruling("2022-10-07", "Something in the game must tell you to roll a die. If you roll a die for any other reason (to simulate a coin flip, to choose pizza toppings, to create alternate timelines), that roll doesn't count.")
    }
}
