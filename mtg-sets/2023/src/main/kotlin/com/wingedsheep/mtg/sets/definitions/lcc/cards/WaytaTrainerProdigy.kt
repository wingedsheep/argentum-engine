package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalDamageTriggers
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

val WaytaTrainerProdigy = card("Wayta, Trainer Prodigy") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Human Warrior"
    power = 1
    toughness = 5
    oracleText = "Haste\n" +
        "{2}{G}, {T}: Target creature you control fights another target creature. This ability costs {2} " +
        "less to activate if it targets two creatures you control.\n" +
        "If a creature you control being dealt damage causes a triggered ability of a permanent you " +
        "control to trigger, that ability triggers an additional time."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}"), Costs.Tap)
        val first = target(TargetFilter.CreatureYouControl)
        val second = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        genericCostReduction = DynamicAmounts.conditional(
            Conditions.TargetMatchesFilter(GameObjectFilter.Creature.youControl(), targetIndex = 1), 2, 0
        )
        effect = Effects.Fight(first, second)
    }

    staticAbility {
        ability = AdditionalDamageTriggers(recipient = Recipient.CreatureYouControl)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Magali Villeneuve"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04f2d7ee-43a4-48e8-af64-d9fad4b9c5f1.jpg?1783913935"
        ruling("2023-11-10", "If you somehow control two copies of Wayta, Trainer Prodigy, a creature you control being dealt damage causes abilities to trigger three times, not four. A third Wayta, Trainer Prodigy causes abilities to trigger four times, a fourth causes abilities to trigger five times, and so on.")
        ruling("2023-11-10", "Wayta, Trainer Prodigy's last ability affects only triggered abilities whose trigger conditions refer specifically to damage being dealt, such as the ability granted by Mephidross Vampire or the last ability of Wrathful Raptors. It does not affect triggered abilities that would trigger because of the results of that damage. For example, if you control an Ajani's Pridemate (\"Whenever you gain life, put a +1/+1 counter on Ajani's Pridemate\") and you activate Wayta, Trainer Prodigy's second ability targeting a creature you control with lifelink and another creature you control, the triggered ability of Ajani's Pridemate will still trigger only once.")
        ruling("2023-11-10", "Wayta, Trainer Prodigy's last ability doesn't copy the triggered ability; it just causes the ability to trigger twice. Any choices made as you put the ability onto the stack, such as modes and targets, are made separately for each instance of the ability. Any choices made on resolution, such as whether to put counters on a permanent, are also made individually.")
    }
}
