package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkullbriarTheWalkingGrave = card("Skullbriar, the Walking Grave") {
    manaCost = "{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Zombie Elemental"
    power = 1
    toughness = 1
    oracleText = "Haste\n" +
        "Whenever Skullbriar deals combat damage to a player, put a +1/+1 counter on it.\n" +
        "Counters remain on Skullbriar as it moves to any zone other than a player's hand or library."

    keywords(Keyword.HASTE)
    flags(AbilityFlag.RETAIN_COUNTERS_EXCEPT_HAND_AND_LIBRARY)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "227"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/6724ff50-717c-4334-8014-0ee897d7735a.jpg?1783941167"
        ruling("2011-09-22", "The counters that remain on Skullbriar as it changes zones aren't \"placed\" on Skullbriar. Effects like Doubling Season's and Melira, Sylvok Outcast's won't affect those counters.")
        ruling("2011-09-22", "Skullbriar's last ability only works if it has that ability in the zone it's moving from. For example, with Yixlid Jailer (\"Cards in graveyards lose all abilities\") on the battlefield, a Skullbriar with a counter on it in a graveyard loses that counter when it's put onto the battlefield. Conversely, that Skullbriar moving from the graveyard to the battlefield would retain that counter if Humility (\"All creatures lose all abilities and are 1/1\") were on the battlefield; if Skullbriar then left the battlefield with Humility still on the battlefield, it would lose the counter.")
        ruling("2011-09-22", "Counters that adjust power and/or toughness affect Skullbriar's power and/or toughness in zones other than the battlefield. For example, a Skullbriar in the command zone with a +1/+1 counter on it will be 2/2.")
        ruling("2011-09-22", "Effects that last \"for as long as that creature has a [kind of] counter on it,\" such as Aven Mimeomancer's, stop applying to Skullbriar once it leaves the battlefield. Even though Skullbriar retains the counters, it becomes a new object with no relation to its last existence in its previous zone.")
        ruling("2011-09-22", "If a card becomes a copy of Skullbriar, counters will remain on that card when it leaves the battlefield (unless it goes to your hand or library). Once it does so, it stops being a copy of Skullbriar, so those counters will cease to exist when that card next changes zones.")
        ruling("2011-09-22", "Skullbriar retains all counters, not just +1/+1 counters.")
        ruling("2011-09-22", "Skullbriar will get one +1/+1 counter each time it deals combat damage to a player (including you if its combat damage gets redirected), regardless of how much damage is dealt.")
    }
}
