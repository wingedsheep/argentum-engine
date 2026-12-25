package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FearOfSleepParalysis = card("Fear of Sleep Paralysis") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment Creature — Nightmare"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "Eerie — Whenever this creature or another enchantment you control enters and whenever you fully " +
        "unlock a Room, tap up to one target creature and put a stun counter on it.\n" +
        "Stun counters can't be removed from permanents your opponents control. (They won't untap if they " +
        "have stun counters.)"

    keywords(Keyword.FLYING, Keyword.EERIE)

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.a(GameObjectFilter.Enchantment.youControl()).enters(),
            Triggers.you.fullyUnlocksARoom()
        )
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.Tap(t) then Effects.AddCounters(CounterType.STUN, 1, t)
    }

    staticAbility {
        ability = GrantKeyword(
            AbilityFlag.CANT_REMOVE_STUN_COUNTERS.name,
            GroupFilter(GameObjectFilter.Permanent.opponentControls())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Joshua Raphael"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/845e9d68-11a9-4759-a031-13464d337e12.jpg?1783909663"
        ruling("2024-09-20", "While you control Fear of Sleep Paralysis, if a permanent an opponent controls with a stun counter would untap, it doesn't untap and the stun counter isn't removed.")
        ruling("2024-09-20", "If a permanent with an eerie ability enters at the same time as one or more enchantments, its ability will trigger for each of those enchantments.")
        ruling("2024-09-20", "An ability that triggers \"whenever you fully unlock a Room\" triggers when a door becomes unlocked and the other door of that Room is already unlocked, or when both doors of that Room become unlocked simultaneously.")
        ruling("2024-09-20", "While you control Fear of Sleep Paralysis, opponents can't use tapped permanents with stun counters on them to pay costs that include untapping a permanent. This includes costs that use the {Q} (untap) symbol.")
        ruling("2024-09-20", "If an ability tries to move a stun counter from a permanent an opponent controls to another permanent while you control Fear of Sleep Paralysis, that counter won't move. No stun counters will be removed from or put onto anything.")
    }
}
