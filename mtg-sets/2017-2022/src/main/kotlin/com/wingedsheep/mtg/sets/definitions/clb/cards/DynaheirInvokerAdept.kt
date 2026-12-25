package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DynaheirInvokerAdept = card("Dynaheir, Invoker Adept") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Wizard"
    power = 4
    toughness = 4
    oracleText = "Haste\n" +
        "You may activate abilities of other creatures you control as though those creatures had haste.\n" +
        "{T}: When you next activate an ability that isn't a mana ability this turn by spending four or " +
        "more mana to activate it, copy that ability. You may choose new targets for the copy."

    keywords(Keyword.HASTE)

    staticAbility {
        ability = GrantKeyword(AbilityFlag.MAY_ACTIVATE_ABILITIES_AS_THOUGH_HASTY.name, GroupFilter.OtherCreaturesYouControl)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.CreateDelayedTrigger(
            effect = Effects.CopyTargetSpellOrAbility(EffectTarget.TriggeringEntity), trigger = Triggers.you.activatesAbility(excludeManaAbilities = true, minimumManaSpent = 4), fireOnce = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "273"
        artist = "Caroline Gariba"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c301b389-d802-4a8b-8681-9b50c8667423.jpg?1787770266"
        ruling("2022-06-10", "Dynaheir, Invoker Adept doesn't actually grant haste to creatures you control, nor does it let you attack with them as though they had haste.")
        ruling("2022-06-10", "Dynaheir has received an update to its Oracle text. Specifically, the delayed triggered ability doesn't trigger if you activate a mana ability that costs four or more mana to activate.")
    }
}
