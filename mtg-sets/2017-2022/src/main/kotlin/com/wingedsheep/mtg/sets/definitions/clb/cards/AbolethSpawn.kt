package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AbolethSpawn = card("Aboleth Spawn") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Fish Horror"
    power = 2
    toughness = 3
    oracleText = "Flash\n" +
        "Ward {2}\n" +
        "Probing Telepathy — Whenever a creature entering under an opponent's control causes a triggered " +
        "ability of that creature to trigger, you may copy that ability. You may choose new targets for " +
        "the copy."

    keywords(Keyword.FLASH)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.anOpponent.permanentEnteringTriggersAbility(ofEntering = GameObjectFilter.Creature)
        triggerRestriction = Conditions.EntityMatches(EffectTarget.SourceOfAbility(EffectTarget.TriggeringEntity), GameObjectFilter.Creature.opponentControls())
        effect = Effects.May(Effects.CopyTargetTriggeredAbility(EffectTarget.TriggeringEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "612"
        artist = "Sam Burley"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01693860-2f79-4777-b2f5-5ebfbff8ad42.jpg?1783922545"
        ruling("2022-06-10", "Aboleth Spawn's ability cares only about triggered abilities of the creature that's entering, not abilities of other permanents that trigger when that creature enters the battlefield.")
        ruling("2022-06-10", "Triggered abilities use the words \"when,\" \"whenever,\" or \"at.\" They're often written as \"[Trigger condition],[effect].\"")
        ruling("2022-06-10", "If the ability is modal (that is, it has a bulleted list of choices), the copy will have the same mode(s). You can't choose new ones.")
        ruling("2022-06-10", "Effects that modify how a creature enters the battlefield are not triggered abilities and are not affected by Aboleth Spawn's ability. These include (but aren't limited to) entering the battlefield as a copy of another permanent, entering the battlefield with counters, and entering the battlefield tapped.")
        ruling("2022-06-10", "Aboleth Spawn's ability will always go on the stack on top of the entering creature's triggered ability that caused it to trigger. The copy it creates will be created on the stack on top of the entering creature's triggered ability and the copy will resolve before that ability.")
        ruling("2022-06-10", "The copy will have the same targets as the ability it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If, for one of the targets, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
    }
}
