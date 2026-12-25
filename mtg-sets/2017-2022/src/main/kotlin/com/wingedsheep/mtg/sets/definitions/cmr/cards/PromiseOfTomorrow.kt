package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PromiseOfTomorrow = card("Promise of Tomorrow") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control dies, exile it.\n" +
        "At the beginning of each end step, if you control no creatures, sacrifice this enchantment and " +
        "return all cards exiled with it to the battlefield under your control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dies()
        effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.EXILE, fromZone = Zone.GRAVEYARD, linkToSource = true)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.YouControl(GameObjectFilter.Creature, negate = true)
        effect = Effects.SacrificeTarget(EffectTarget.Self) then Patterns.Exile.returnLinkedExile()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Seb McKinnon"
        flavorText = "Death can wait."
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0ccffa9d-8896-4364-bc5c-37592d2714f9.jpg?1783928878"
        ruling("2020-11-10", "If a creature you control dies, but it isn't a creature card in the graveyard (perhaps because it was a noncreature that became a creature), Promise of Tomorrow will still exile it, and it may return it to the battlefield later.")
        ruling("2020-11-10", "Similarly, if you control more than one Promise of Tomorrow, they will each trigger at the beginning of the end step if you control no creatures. These abilities can be put on the stack in any order, and the first one to resolve will be sacrificed and return cards to the battlefield if appropriate. The next ability to try and resolve will check to see if you control any creatures at that time. If you do, the ability won't resolve, Promise of Tomorrow won't be sacrificed, and it won't return any cards.")
        ruling("2020-11-10", "Players can respond to the first ability of Promise of Tomorrow to try and move the card to another zone (even exile) before Promise of Tomorrow exiles it.")
        ruling("2020-11-10", "If you control more than one Promise of Tomorrow, each creature you control that dies will cause the triggered ability of each of them to trigger. Those abilities can be put on the stack in any order, and the first one to resolve is the one that exiles the creature card. That creature card will be exiled by that Promise of Tomorrow, and only that Promise of Tomorrow can return it.")
    }
}
