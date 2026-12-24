package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LoyalUnicorn = card("Loyal Unicorn") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Unicorn"
    power = 3
    toughness = 4
    oracleText = "Vigilance\n" +
        "Lieutenant — At the beginning of combat on your turn, if you control your commander, prevent all " +
        "combat damage that would be dealt to creatures you control this turn. Other creatures you control " +
        "gain vigilance until end of turn."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouControl(GameObjectFilter.Permanent.commander().ownedByYou())
        effect = Effects.PreventDamage(combatOnly = true, toGroup = GameObjectFilter.Creature.youControl()) then
            Effects.ForEachInGroup(GroupFilter.OtherCreaturesYouControl, Effects.GrantKeyword(Keyword.VIGILANCE, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "4"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d2fb006-3376-4322-8473-69de9b745412.jpg?1783934344"
        ruling("2018-07-13", "Once Loyal Unicorn’s lieutenant ability has resolved while you control your commander, its effects persist this turn even if you lose control of your commander or Loyal Unicorn.")
        ruling("2018-07-13", "Loyal Unicorn’s effect will prevent all combat damage that would be dealt to creatures you control, even if those creatures weren’t on the battlefield or weren’t creatures when the effect resolved.")
        ruling("2018-07-13", "If you don’t control your commander as the lieutenant ability resolves, you won’t get its effect.")
        ruling("2018-07-13", "The lieutenant effect happens only once each combat, even if you somehow control multiple commanders (perhaps because you have two commanders with a partner ability from the Battlebond™ set).")
        ruling("2018-07-13", "If you have multiple commanders, you need to control only one for the lieutenant effect to happen.")
    }
}
