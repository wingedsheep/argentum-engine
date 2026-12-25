package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KamizObscuraOculus = card("Kamiz, Obscura Oculus") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Creature — Octopus Rogue"
    power = 2
    toughness = 4
    oracleText = "Whenever you attack, target attacking creature can't be blocked this turn. It connives. Then " +
        "choose another attacking creature with lesser power. That creature gains double strike until end " +
        "of turn. (To have a creature connive, draw a card, then discard a card. If you discarded a " +
        "nonland card, put a +1/+1 counter on that creature.)"

    triggeredAbility {
        trigger = Triggers.you.attacks()
        val t = target(TargetFilter(GameObjectFilter.Creature.attacking()))
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t) then
            Effects.Connive(t) then
            Effects.Pipeline {
            val others = gather(GameObjectFilter.Creature.attacking().powerLessThanEntity(t))
            val chosen = chooseExactly(1, others, prompt = "Choose an attacker with lesser power", useTargetingUI = true)
            run(Effects.GrantKeyword(Keyword.DOUBLE_STRIKE, chosen.asTarget))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74b8ae28-e169-46be-8180-ebdaf80efd81.jpg?1783923381"
        ruling("2022-04-29", "Once an ability that causes a creature to connive begins to resolve, no player may take any other actions until it's done. Notably, opponents can't try to remove the conniving creature after you discard a nonland card but before it receives a counter.")
        ruling("2022-04-29", "If no card is discarded, most likely because that player's hand is empty and an effect says they can't draw cards, the conniving creature does not receive a +1/+1 counter.")
        ruling("2022-04-29", "If a resolving spell or ability instructs a specific creature to connive but that creature has left the battlefield, the creature still connives. If you discard a nonland card this way, you won't put a +1/+1 counter on anything. Abilities that trigger “when [that creature] connives” will trigger.")
    }
}
