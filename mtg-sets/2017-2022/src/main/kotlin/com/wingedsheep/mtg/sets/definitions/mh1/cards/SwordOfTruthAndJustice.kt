package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SwordOfTruthAndJustice = card("Sword of Truth and Justice") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +2/+2 and has protection from white and from blue.\n" +
        "Whenever equipped creature deals combat damage to a player, put a +1/+1 counter on a creature you control, then proliferate. (Choose any number of permanents and/or players, then give each another counter of each kind already there.)\n" +
        "Equip {2}"

    staticAbility {
        ability = ModifyStats(2, 2, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantProtection(Color.WHITE, Filters.EquippedCreature)
    }

    staticAbility {
        ability = GrantProtection(Color.BLUE, Filters.EquippedCreature)
    }

    triggeredAbility {
        trigger = Triggers.attached.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val creature = selectTarget(
                TargetObject(filter = TargetFilter.CreatureYouControl),
                nonTargeting = true,
                prompt = "Choose a creature you control to get a +1/+1 counter"
            )
            run(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature.asTarget))
        } then Effects.Proliferate()
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "229"
        artist = "Chris Rahn"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2be8d24e-1370-4e85-90f2-66b6d6e9c4a4.jpg?1783933072"
        ruling("2019-06-14", "Protection from a color means that the equipped creature can't be blocked by creatures of that color, can't be the target of spells of that color or abilities from sources of that color, can't be enchanted or equipped by Auras or Equipment of that color, and all damage that sources of that color would deal to it is prevented. Nothing other than these events is prevented or illegal.")
        ruling("2019-06-14", "If a permanent or player you choose while proliferating has more than one kind of counter on it, it will get one more of each of those kinds. This means that if you put a +1/+1 counter on a creature you control with a -1/-1 counter on it, then choose that creature while proliferating, you'll put another of each of those counters on it before state-based actions remove them.")
        ruling("2023-02-04", "If a player or permanent has more than one kind of counter on it, and you choose for it to get additional counters, it must get one of each kind of counter it already has. You can't have it get just one kind of counter it already has and not the others.")
        ruling("2023-02-04", "An ability that triggers \"Whenever you proliferate\" triggers even if you chose no permanents or players while doing so.")
        ruling("2023-02-04", "To proliferate, you can choose any permanent that has a counter, including ones controlled by opponents. You can choose any player who has a counter, including opponents. You can't choose cards in any zone other than the battlefield, even if they have counters on them.")
        ruling("2023-02-04", "Players can respond to a spell or ability whose effect includes proliferating. Once that spell or ability starts to resolve, however, and its controller chooses which permanents and players will get new counters, it's too late for anyone to respond.")
        ruling("2023-02-04", "If a permanent ever has both +1/+1 counters and -1/-1 counters on it at the same time, they're removed in pairs as a state-based action so that the permanent has only one of those kinds of counters on it.")
        ruling("2023-02-04", "You don't have to choose every permanent or player that has a counter, only the ones you want to add another counter to. Since \"any number\" includes zero, you don't have to choose any permanents at all, and you don't have to choose any players at all.")
    }
}
