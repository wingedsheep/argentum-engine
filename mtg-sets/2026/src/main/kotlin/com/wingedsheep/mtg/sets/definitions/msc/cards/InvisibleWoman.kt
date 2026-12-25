package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val InvisibleWoman = card("Invisible Woman") {
    manaCost = "{2}{W}"
    colorIdentity = "WURG"
    typeLine = "Legendary Creature — Human Hero"
    power = 3
    toughness = 3
    oracleText = "At the beginning of combat on your turn, if you've cast a noncreature spell this turn, create a " +
        "0/3 colorless Wall creature token with defender and reach.\n" +
        "Whenever you attack, you may pay {R}{G}{W}{U}. When you do, target creature gets +1/+0 until end " +
        "of turn for each creature you control and can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Noncreature)
        effect = Effects.CreateToken(
            power = 0, toughness = 3, count = 1,
            creatureTypes = setOf("Wall"),
            keywords = setOf(Keyword.DEFENDER, Keyword.REACH),
            imageUri = "https://cards.scryfall.io/normal/front/a/5/a503235b-1213-4da5-967a-e8159dc313d9.jpg?1783902810"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.ReflexiveTrigger(
            action = Effects.PayMana("{R}{G}{W}{U}"),
            optional = true,
        ) {
            val t = target(TargetFilter.Creature)
            effect = Effects.ModifyStats(DynamicAmounts.creaturesYouControl(), DynamicAmounts.fixed(0), t) then
                Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Erikas Perl"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8e13ecb-98be-4d9b-86a2-24eaa98f7f0d.jpg?1783903304"
    }
}
