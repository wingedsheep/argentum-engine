package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheDestinedThief = card("The Destined Thief") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Rogue"
    power = 2
    toughness = 2
    oracleText = "The Destined Thief can't be blocked.\n" +
        "{U}, {T}: Another target creature you control can't be blocked this turn.\n" +
        "Whenever one or more creatures you control deal combat damage to one or more players, draw a " +
        "card, then discard a card. If you have a full party, instead draw three cards."

    staticAbility {
        ability = CantBeBlocked()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val t = target(TargetFilter.OtherCreatureYouControl)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl()).dealCombatDamageToOneOrMorePlayers()
        effect = Effects.If(Conditions.FullParty(),
            Effects.DrawCards(3),
            Effects.DrawCards(1) then Effects.Discard(1)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "446"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/de95250d-294d-4a0e-8049-e0a877078e2e.jpg?1783904655"
        ruling("2025-10-02", "Once a creature you control has been blocked, activating The Destined Thief's second ability targeting that creature won't cause it to become unblocked.")
        ruling("2025-10-02", "If a creature has more than one party creature type, and there are multiple ways to count that creature that could result in a different number of creatures in your party, the highest such number is used. For example, if you control a Cleric and a Cleric Wizard, the number of creatures in your party is two. You can't choose to have it be just one by counting the Cleric Wizard first as a Cleric.")
        ruling("2025-10-02", "To determine \"the number of creatures in your party,\" check whether you control a Cleric, whether you control a Rogue, whether you control a Warrior, and whether you control a Wizard. The number is the total number of those checks to which you answered yes. Each creature you control can be counted for only one of those checks.")
        ruling("2025-10-02", "Some cards refer to you having a \"full party.\" This is true if the number of creatures in your party is four.")
        ruling("2025-10-02", "If you have a full party, you won't discard at all when The Destined Thief's last ability resolves.")
    }
}
