package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MeTheImmortal = card("Me, the Immortal") {
    manaCost = "{2}{G}{U}{R}"
    colorIdentity = "URG"
    typeLine = "Legendary Creature — Human Rogue"
    power = 3
    toughness = 3
    oracleText = "At the beginning of combat on your turn, put your choice of a +1/+1, first strike, vigilance, or " +
        "menace counter on Me.\n" +
        "Counters remain on Me as it moves to any zone other than a player's hand or library.\n" +
        "You may cast this card from your graveyard by discarding two cards in addition to paying its " +
        "other costs."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.ChooseAction(listOf(
            EffectChoice("+1/+1", Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)),
            EffectChoice("First_Strike", Effects.AddCounters(CounterType.FIRST_STRIKE, 1, EffectTarget.Self)),
            EffectChoice("Vigilance", Effects.AddCounters(CounterType.VIGILANCE, 1, EffectTarget.Self)),
            EffectChoice("Menace", Effects.AddCounters(CounterType.MENACE, 1, EffectTarget.Self))
        ))
    }

    flags(AbilityFlag.RETAIN_COUNTERS_EXCEPT_HAND_AND_LIBRARY)

    staticAbility {
        ability = MayCastSelfFromZones(zones = listOf(Zone.GRAVEYARD), additionalCost = Costs.additional.DiscardCards(2))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "147"
        artist = "Yuliya Litvinova"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/ddfbf6bf-c0e1-48a1-9223-73099fe470aa.jpg?1783914627"
        ruling("2023-10-13", "The counters that remain on Me as it changes zones aren't \"put\" on that card. Effects like Doubling Season's won't affect those counters.")
        ruling("2023-10-13", "If a card becomes a copy of Me, counters will remain on that card as the copy leaves the battlefield (unless it goes to your hand or library). Once it does so, it stops being a copy of Me, so those counters will cease to exist when that card next changes zones.")
        ruling("2023-10-13", "Me's second ability only works if it has that ability in the zone it's moving from. For example, with Yixlid Jailer (\"Cards in graveyards lose all abilities\") on the battlefield, a Me with a counter on it in a graveyard loses that counter when it's put onto the battlefield. Conversely, that Me moving from the graveyard to the battlefield would retain that counter if Humility (\"All creatures lose all abilities and are 1/1\") were on the battlefield; if Me then left the battlefield with Humility still on the battlefield, it would lose the counter.")
        ruling("2023-10-13", "You must follow all normal timing rules when casting Me from your graveyard using Me's last ability.")
        ruling("2023-10-13", "Effects that last \"for as long as that creature has a [kind of] counter on it,\" such as Aven Mimeomancer's, stop applying to Me, the immortal once it leaves the battlefield. Even though it retains the counters, it becomes a new object with no relation to its last existence in its previous zone.")
        ruling("2023-10-13", "Ashildr retains . . . I mean Me, the Immortal retains all counters, not just those granted by the first ability.")
        ruling("2023-10-13", "Counters that adjust power and/or toughness affect Me's power and/or toughness in zones other than the battlefield. For example, a Me in the command zone with a +1/+1 counter on it will be 4/4.")
    }
}
