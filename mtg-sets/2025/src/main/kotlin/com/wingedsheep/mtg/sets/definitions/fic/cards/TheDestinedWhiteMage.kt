package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheDestinedWhiteMage = card("The Destined White Mage") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Cleric"
    power = 2
    toughness = 3
    oracleText = "Lifelink\n" +
        "{W}, {T}: Another target creature you control gains lifelink until end of turn.\n" +
        "Whenever you gain life, put a +1/+1 counter on target creature you control. If you have a full " +
        "party, put three +1/+1 counters on that creature instead."

    keywords(Keyword.LIFELINK)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val t = target(TargetFilter.OtherCreatureYouControl)
        effect = Effects.GrantKeyword(Keyword.LIFELINK, t)
    }

    triggeredAbility {
        trigger = Triggers.you.gainsLife()
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.If(Conditions.FullParty(),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, t),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "444"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b52f14c-e6b9-4ad0-8515-6644b201e2ea.jpg?1783904657"
        ruling("2025-10-02", "To determine \"the number of creatures in your party,\" check whether you control a Cleric, whether you control a Rogue, whether you control a Warrior, and whether you control a Wizard. The number is the total number of those checks to which you answered yes. Each creature you control can be counted for only one of those checks.")
        ruling("2025-10-02", "If a creature you control is dealt lethal damage at the same time that you gain life, it can't receive a counter from The Destined White Mage's second ability in time to save it.")
        ruling("2025-10-02", "In a Two-Headed Giant game, life gained by your teammate won't cause The Destined White Mage's third ability to trigger, even though it caused your team's life total to increase.")
        ruling("2025-10-02", "If a creature has more than one party creature type, and there are multiple ways to count that creature that could result in a different number of creatures in your party, the highest such number is used. For example, if you control a Cleric and a Cleric Wizard, the number of creatures in your party is two. You can't choose to have it be just one by counting the Cleric Wizard first as a Cleric.")
        ruling("2025-10-02", "The Destined White Mage's second ability triggers just once for each life-gaining event, whether it's 1 life from Al Bhed Salvagers or 3 life from Balamb T-Rexaur.")
        ruling("2025-10-02", "If you gain an amount of life \"for each\" of something or \"equal to the number\" of something, that life is gained as one event and The Destined White Mage's third ability triggers only once.")
        ruling("2025-10-02", "Some cards refer to you having a \"full party.\" This is true if the number of creatures in your party is four.")
        ruling("2025-10-02", "Each creature with lifelink dealing combat damage causes a separate life-gaining event. For example, if two creatures you control with lifelink deal combat damage at the same time, The Destined White Mage's third ability will trigger twice. However, if a single creature you control with lifelink deals combat damage to multiple creatures, players, planeswalkers, and/or battles at the same time (perhaps because it has trample or was blocked by more than one creature), the ability will trigger only once.")
    }
}
